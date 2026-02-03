import librosa
import numpy as np
import os
from configs.face_recognition_config import FaceRecognitionConfig
from src.blockchain.blockchain_manager import BlockchainManager

class SpeechVerification:
    def __init__(self):
        self.config = FaceRecognitionConfig()
        self.blockchain = BlockchainManager()
        self.known_voices = {}
        self.load_known_voices()

    def load_known_voices(self):
        """Load known voice samples from database"""
        voice_path = os.path.join(self.config.DATABASE_PATH, "voice_samples/")
        if os.path.exists(voice_path):
            for filename in os.listdir(voice_path):
                if filename.endswith(".npy"):
                    user_id = filename.split("_")[0]
                    self.known_voices[user_id] = np.load(os.path.join(voice_path, filename))

    def extract_features(self, audio_path):
        """Extract voice features from audio"""
        try:
            y, sr = librosa.load(audio_path, sr=16000)
            mfcc = librosa.feature.mfcc(y=y, sr=sr, n_mfcc=13)
            mfcc_scaled = librosa.power_to_db(mfcc)
            return np.mean(mfcc_scaled.T, axis=0)
        except Exception as e:
            print(f"Error extracting features: {str(e)}")
            return None

    def verify_voice(self, audio_path):
        """Verify voice identity"""
        try:
            # Extract features from input audio
            input_features = self.extract_features(audio_path)
            if input_features is None:
                return {"success": False, "message": "Failed to extract features"}

            # Compare with known voices
            best_match = None
            best_score = 0
            
            for user_id, voice_features in self.known_voices.items():
                score = np.dot(input_features, voice_features) / \
                         (np.linalg.norm(input_features) * np.linalg.norm(voice_features))
                
                if score > best_score:
                    best_score = score
                    best_match = user_id

            # Check if score meets threshold
            if best_score >= self.config.RECOGNITION_THRESHOLD:
                # Verify with blockchain
                blockchain_verified = self.blockchain.verify_user_profile(best_match)
                
                return {
                    "success": True,
                    "user_id": best_match,
                    "confidence": float(best_score),
                    "blockchain_verified": blockchain_verified
                }
            
            return {
                "success": False,
                "message": "Voice not recognized"
            }

        except Exception as e:
            print(f"Error verifying voice: {str(e)}")
            return {"success": False, "message": str(e)}

    def add_voice_sample(self, audio_path, user_id):
        """Add new voice sample to database"""
        try:
            # Extract features
            features = self.extract_features(audio_path)
            if features is None:
                return False

            # Save features
            voice_path = os.path.join(self.config.DATABASE_PATH, "voice_samples/")
            os.makedirs(voice_path, exist_ok=True)
            
            filename = f"{user_id}_voice.npy"
            np.save(os.path.join(voice_path, filename), features)
            
            # Update known voices
            self.known_voices[user_id] = features
            
            return True

        except Exception as e:
            print(f"Error adding voice sample: {str(e)}")
            return False
