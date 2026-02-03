from flask import Flask, request, jsonify
from flask_cors import CORS
from src.ai.face_recognition import FaceVerifier
from src.ai.voice_verification import VoiceVerifier
from configs.face_recognition_config import FaceRecognitionConfig
import logging
import os

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = Flask(__name__)
CORS(app)  # Enable CORS for all routes

# Initialize verifiers
face_verifier = FaceVerifier()
voice_verifier = VoiceVerifier()

@app.route('/login', methods=['POST'])
def login():
    try:
        # Check if files are present
        if 'face' not in request.files or 'voice' not in request.files:
            return jsonify({
                "status": "error",
                "message": "Both face and voice files are required"
            }), 400

        face_file = request.files['face']
        voice_file = request.files['voice']

        # Save files temporarily
        face_path = os.path.join('data', 'uploads', f"face_{os.urandom(16).hex()}.jpg")
        voice_path = os.path.join('data', 'uploads', f"voice_{os.urandom(16).hex()}.wav")

        face_file.save(face_path)
        voice_file.save(voice_path)

        # Verify face
        face_result = face_verifier.verify_face(face_path)
        if not face_result['success']:
            return jsonify({
                "status": "error",
                "message": f"Face verification failed: {face_result['message']}"
            }), 400

        # Verify voice
        voice_result = voice_verifier.verify_voice(voice_path)
        if not voice_result['success']:
            return jsonify({
                "status": "error",
                "message": f"Voice verification failed: {voice_result['message']}"
            }), 400

        # Check if both verifications passed
        if not face_result['matched'] or not voice_result['matched']:
            return jsonify({
                "status": "error",
                "message": "Xác minh danh tính thất bại!",
                "details": {
                    "face_confidence": face_result.get('confidence', 0),
                    "voice_confidence": voice_result.get('confidence', 0)
                }
            }), 401

        # Both verifications passed
        return jsonify({
            "status": "success",
            "message": "Xác minh danh tính thành công!",
            "details": {
                "user_id": face_result.get('user_id'),
                "face_confidence": face_result['confidence'],
                "voice_confidence": voice_result['confidence']
            }
        })

    except Exception as e:
        logger.error(f"Error in login: {str(e)}")
        return jsonify({
            "status": "error",
            "message": "Internal server error",
            "details": str(e)
        }), 500
    finally:
        # Clean up temporary files
        if 'face_path' in locals():
            os.remove(face_path)
        if 'voice_path' in locals():
            os.remove(voice_path)

@app.route('/register', methods=['POST'])
def register():
    try:
        # Check required parameters
        if 'face' not in request.files or 'voice' not in request.files or 'user_id' not in request.form:
            return jsonify({
                "status": "error",
                "message": "Face, voice, and user_id are required"
            }), 400

        user_id = request.form['user_id']
        face_file = request.files['face']
        voice_file = request.files['voice']

        # Save files temporarily
        face_path = os.path.join('data', 'uploads', f"face_{os.urandom(16).hex()}.jpg")
        voice_path = os.path.join('data', 'uploads', f"voice_{os.urandom(16).hex()}.wav")

        face_file.save(face_path)
        voice_file.save(voice_path)

        # Add face
        face_success = face_verifier.add_face(face_path, user_id)
        if not face_success:
            return jsonify({
                "status": "error",
                "message": "Failed to add face sample"
            }), 400

        # Add voice
        voice_success = voice_verifier.add_voice_sample(voice_path, user_id)
        if not voice_success:
            return jsonify({
                "status": "error",
                "message": "Failed to add voice sample"
            }), 400

        return jsonify({
            "status": "success",
            "message": "Đăng ký thành công!",
            "user_id": user_id
        })

    except Exception as e:
        logger.error(f"Error in register: {str(e)}")
        return jsonify({
            "status": "error",
            "message": "Internal server error",
            "details": str(e)
        }), 500
    finally:
        # Clean up temporary files
        if 'face_path' in locals():
            os.remove(face_path)
        if 'voice_path' in locals():
            os.remove(voice_path)

if __name__ == '__main__':
    # Create necessary directories
    os.makedirs('data/uploads', exist_ok=True)
    os.makedirs('data/face_encodings', exist_ok=True)
    os.makedirs('data/voice_samples', exist_ok=True)
    
    logger.info("Starting authentication server...")
    app.run(host='0.0.0.0', port=5000, debug=True)
