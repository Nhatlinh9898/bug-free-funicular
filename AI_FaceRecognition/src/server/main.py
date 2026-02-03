from fastapi import FastAPI, UploadFile, File, Form
from fastapi.responses import JSONResponse
from fastapi.middleware.cors import CORSMiddleware
from src.ai.face_recognition import FaceVerifier
from src.ai.voice_verification import VoiceVerifier
from src.blockchain.blockchain_manager import BlockchainManager
from configs.face_recognition_config import FaceRecognitionConfig
import logging
import os
from typing import Optional

# Initialize logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# Create necessary directories
os.makedirs('data/uploads', exist_ok=True)
os.makedirs('data/face_encodings', exist_ok=True)
os.makedirs('data/voice_samples', exist_ok=True)

# Initialize components
config = FaceRecognitionConfig()
face_verifier = FaceVerifier()
voice_verifier = VoiceVerifier()
blockchain = BlockchainManager()

# Create FastAPI app
app = FastAPI(title="AI Verification System")

# Configure CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.post("/verify-face")
async def verify_face(
    image: UploadFile = File(...),
    user_id: Optional[str] = Form(None)
):
    """Verify face identity from image"""
    try:
        # Save uploaded image
        image_path = f"data/uploads/face_{os.urandom(16).hex()}.jpg"
        with open(image_path, "wb") as buffer:
            content = await image.read()
            buffer.write(content)

        # Verify face
        result = face_verifier.verify_face(image_path, user_id)
        
        # If user is verified, check blockchain status
        if result['matched']:
            blockchain_verified = blockchain.isVerified(result.get('user_id'))
            result['blockchain_verified'] = blockchain_verified

        # Clean up temporary file
        os.remove(image_path)

        return JSONResponse(content={
            "success": True,
            "result": result
        })

    except Exception as e:
        logger.error(f"Error verifying face: {str(e)}")
        return JSONResponse(
            content={
                "success": False,
                "error": str(e)
            },
            status_code=500
        )

@app.post("/verify-voice")
async def verify_voice(
    audio: UploadFile = File(...),
    user_id: Optional[str] = Form(None)
):
    """Verify voice identity from audio"""
    try:
        # Save uploaded audio
        audio_path = f"data/uploads/voice_{os.urandom(16).hex()}.wav"
        with open(audio_path, "wb") as buffer:
            content = await audio.read()
            buffer.write(content)

        # Verify voice
        result = voice_verifier.verify_voice(audio_path, user_id)
        
        # If user is verified, check blockchain status
        if result['matched'] and result.get('user_id'):
            blockchain_verified = blockchain.isVerified(result['user_id'])
            result['blockchain_verified'] = blockchain_verified

        # Clean up temporary file
        os.remove(audio_path)

        return JSONResponse(content={
            "success": True,
            "result": result
        })

    except Exception as e:
        logger.error(f"Error verifying voice: {str(e)}")
        return JSONResponse(
            content={
                "success": False,
                "error": str(e)
            },
            status_code=500
        )

@app.post("/verify-identity")
async def verify_identity(
    image: UploadFile = File(...),
    audio: UploadFile = File(...)
):
    """Verify both face and voice identity"""
    try:
        # Save files with unique names
        image_path = f"data/uploads/face_{os.urandom(16).hex()}.jpg"
        audio_path = f"data/uploads/voice_{os.urandom(16).hex()}.wav"

        # Save files
        with open(image_path, "wb") as img_buffer:
            img_content = await image.read()
            img_buffer.write(img_content)

        with open(audio_path, "wb") as audio_buffer:
            audio_content = await audio.read()
            audio_buffer.write(audio_content)

        # Verify face
        face_result = face_verifier.verify_face(image_path)
        
        # Verify voice
        voice_result = voice_verifier.verify_voice(audio_path)

        # Check if both verifications passed
        if face_result['matched'] and voice_result['matched']:
            user_id = face_result.get('user_id')
            if user_id:
                # Verify with blockchain
                blockchain_verified = blockchain.isVerified(user_id)
                
                return JSONResponse(content={
                    "success": True,
                    "verified": True,
                    "user_id": user_id,
                    "face_confidence": face_result['confidence'],
                    "voice_confidence": voice_result['confidence'],
                    "blockchain_verified": blockchain_verified
                })

        # Clean up temporary files
        os.remove(image_path)
        os.remove(audio_path)

        return JSONResponse(content={
            "success": True,
            "verified": False,
            "face_result": face_result,
            "voice_result": voice_result
        })

    except Exception as e:
        logger.error(f"Error verifying identity: {str(e)}")
        return JSONResponse(
            content={
                "success": False,
                "error": str(e)
            },
            status_code=500
        )

@app.post("/register-user")
async def register_user(
    name: str = Form(...),
    image: UploadFile = File(...),
    audio: UploadFile = File(...)
):
    """Register a new user with face and voice samples"""
    try:
        # Generate unique filenames
        image_path = f"data/uploads/face_{os.urandom(16).hex()}.jpg"
        audio_path = f"data/uploads/voice_{os.urandom(16).hex()}.wav"

        # Save files
        with open(image_path, "wb") as img_buffer:
            img_content = await image.read()
            img_buffer.write(img_content)

        with open(audio_path, "wb") as audio_buffer:
            audio_content = await audio.read()
            audio_buffer.write(audio_content)

        # Add face
        face_success = face_verifier.add_face(image_path, name)
        if not face_success:
            raise Exception("Failed to add face sample")

        # Add voice
        voice_success = voice_verifier.add_voice_sample(audio_path, name)
        if not voice_success:
            raise Exception("Failed to add voice sample")

        # Register in blockchain
        blockchain.register_user(name)

        # Clean up temporary files
        os.remove(image_path)
        os.remove(audio_path)

        return JSONResponse(content={
            "success": True,
            "message": "User registered successfully"
        })

    except Exception as e:
        logger.error(f"Error registering user: {str(e)}")
        return JSONResponse(
            content={
                "success": False,
                "error": str(e)
            },
            status_code=500
        )

@app.post("/update-profile")
async def update_profile(
    user_id: str = Form(...),
    image: Optional[UploadFile] = File(None),
    audio: Optional[UploadFile] = File(None)
):
    """Update user profile with new face or voice sample"""
    try:
        # Update face if provided
        if image:
            image_path = f"data/uploads/face_{os.urandom(16).hex()}.jpg"
            with open(image_path, "wb") as buffer:
                content = await image.read()
                buffer.write(content)
            
            face_verifier.update_face(user_id, image_path)
            os.remove(image_path)

        # Update voice if provided
        if audio:
            audio_path = f"data/uploads/voice_{os.urandom(16).hex()}.wav"
            with open(audio_path, "wb") as buffer:
                content = await audio.read()
                buffer.write(content)
            
            voice_verifier.update_voice(user_id, audio_path)
            os.remove(audio_path)

        return JSONResponse(content={
            "success": True,
            "message": "Profile updated successfully"
        })

    except Exception as e:
        logger.error(f"Error updating profile: {str(e)}")
        return JSONResponse(
            content={
                "success": False,
                "error": str(e)
            },
            status_code=500
        )

@app.get("/user-profile/{user_id}")
async def get_user_profile(user_id: str):
    """Get user profile information"""
    try:
        # Get blockchain profile
        profile = blockchain.getUserProfile(user_id)
        
        # Get verification status
        is_verified = blockchain.isVerified(user_id)
        
        return JSONResponse(content={
            "success": True,
            "profile": {
                "user_id": user_id,
                "is_verified": is_verified,
                "verification_timestamp": profile.get('verificationTimestamp'),
                "last_update": profile.get('lastUpdate'),
                "is_suspended": profile.get('isSuspended')
            }
        })

    except Exception as e:
        logger.error(f"Error getting user profile: {str(e)}")
        return JSONResponse(
            content={
                "success": False,
                "error": str(e)
            },
            status_code=500
        )
