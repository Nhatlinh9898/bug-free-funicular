import webrtcvad
import numpy as np
import librosa
import soundfile as sf
from configs.face_recognition_config import FaceRecognitionConfig
import os
import logging
from typing import Dict, Any, Optional
import json

class VoiceVerifier:
    def __init__(self, sample_rate: int = 16000, threshold: float = 0.7):
        """Initialize voice verifier
        
        Args:
            sample_rate (int): Audio sample rate
            threshold (float): Similarity threshold for voice matching
        """
        self.sample_rate = sample_rate
        self.threshold = threshold
        self.known_samples = {}
        self.logger = logging.getLogger(__name__)
        
        # Load existing voice samples
        self._load_samples()

    def _load_samples(self) -> None:
        """Load existing voice samples from storage"""
        try:
            if os.path.exists("data/voice_samples/samples.json"):
                with open("data/voice_samples/samples.json", "r") as f:
                    data = json.load(f)
                    for user_id, features in data.items():
                        self.known_samples[user_id] = np.array(features)
        except Exception as e:
            self.logger.error(f"Error loading voice samples: {str(e)}")

    def _save_samples(self) -> None:
        """Save voice samples to storage"""
        try:
            samples = {k: v.tolist() for k, v in self.known_samples.items()}
            with open("data/voice_samples/samples.json", "w") as f:
                json.dump(samples, f)
        except Exception as e:
            self.logger.error(f"Error saving voice samples: {str(e)}")

    def extract_features(self, audio_path: str) -> Optional[np.ndarray]:
        """Extract voice features from audio file
        
        Args:
            audio_path (str): Path to the audio file
            
        Returns:
            Optional[np.ndarray]: Voice features if successful, None otherwise
        """
        try:
            # Load audio
            y, sr = librosa.load(audio_path, sr=self.sample_rate)
            
            # Extract features
            mfcc = librosa.feature.mfcc(y=y, sr=sr, n_mfcc=13)
            chroma = librosa.feature.chroma_stft(y=y, sr=sr)
            mel = librosa.feature.melspectrogram(y=y, sr=sr)
            
            # Combine features
            features = np.concatenate([
                np.mean(mfcc, axis=1),
                np.mean(chroma, axis=1),
                np.mean(mel, axis=1)
            ])
            
            return features
            
        except Exception as e:
            self.logger.error(f"Error extracting features: {str(e)}")
            return None

    def add_voice_sample(self, audio_path: str, user_id: str) -> bool:
        """Add a new voice sample to the database
        
        Args:
            audio_path (str): Path to the audio file
            user_id (str): User identifier
            
        Returns:
            bool: True if sample was added successfully, False otherwise
        """
        try:
            # Extract features
            features = self.extract_features(audio_path)
            if features is None:
                return False
            
            # Add to known samples
            self.known_samples[user_id] = features
            self._save_samples()
            
            self.logger.info(f"Voice sample added for user {user_id}")
            return True
            
        except Exception as e:
            self.logger.error(f"Error adding voice sample: {str(e)}")
            return False

    def verify_voice(self, audio_path: str, user_id: Optional[str] = None) -> Dict[str, Any]:
        """Verify a voice against known samples
        
        Args:
            audio_path (str): Path to the audio file
            user_id (Optional[str]): Optional user identifier to verify against
            
        Returns:
            Dict[str, Any]: Verification result containing:
                - matched (bool): Whether voice matched
                - user_id (str): Matched user ID if found
                - confidence (float): Confidence score
                - error (str): Error message if any
        """
        try:
            # Extract features from input
            unknown_features = self.extract_features(audio_path)
            if unknown_features is None:
                return {
                    "matched": False,
                    "user_id": None,
                    "confidence": 0.0,
                    "error": "Could not extract voice features"
                }
            
            # If specific user ID is provided, verify against that user
            if user_id and user_id in self.known_samples:
                known_features = self.known_samples[user_id]
                similarity = self._calculate_similarity(known_features, unknown_features)
                confidence = self._calculate_confidence_score(1 - similarity, self.threshold)
                
                return {
                    "matched": similarity >= self.threshold,
                    "user_id": user_id,
                    "confidence": confidence,
                    "error": None
                }
            
            # Otherwise, verify against all known samples
            matches = []
            for uid, known_features in self.known_samples.items():
                similarity = self._calculate_similarity(known_features, unknown_features)
                confidence = self._calculate_confidence_score(1 - similarity, self.threshold)
                matches.append({
                    "user_id": uid,
                    "similarity": similarity,
                    "confidence": confidence
                })
            
            # Find best match
            if matches:
                best_match = max(matches, key=lambda x: x["similarity"])
                return {
                    "matched": best_match["similarity"] >= self.threshold,
                    "user_id": best_match["user_id"],
                    "confidence": best_match["confidence"],
                    "error": None
                }
            
            return {
                "matched": False,
                "user_id": None,
                "confidence": 0.0,
                "error": "No known voice samples to compare against"
            }
            
        except Exception as e:
            self.logger.error(f"Error verifying voice: {str(e)}")
            return {
                "matched": False,
                "user_id": None,
                "confidence": 0.0,
                "error": str(e)
            }

    def _calculate_similarity(self, features1: np.ndarray, features2: np.ndarray) -> float:
        """Calculate similarity between two sets of voice features
        
        Args:
            features1 (np.ndarray): First set of features
            features2 (np.ndarray): Second set of features
            
        Returns:
            float: Similarity score between 0 and 1
        """
        try:
            # Normalize features
            features1 = (features1 - np.mean(features1)) / np.std(features1)
            features2 = (features2 - np.mean(features2)) / np.std(features2)
            
            # Calculate cosine similarity
            dot_product = np.dot(features1, features2)
            norm1 = np.linalg.norm(features1)
            norm2 = np.linalg.norm(features2)
            
            if norm1 == 0 or norm2 == 0:
                return 0.0
                
            similarity = dot_product / (norm1 * norm2)
            return max(0, min(similarity, 1))
            
        except Exception as e:
            self.logger.error(f"Error calculating similarity: {str(e)}")
            return 0.0

    def _calculate_confidence_score(self, distance: float, threshold: float) -> float:
        """Calculate confidence score based on distance and threshold
        
        Args:
            distance (float): Distance between features
            threshold (float): Threshold value
            
        Returns:
            float: Confidence score between 0 and 1
        """
        try:
            # Calculate confidence score
            confidence = 1 - (distance / threshold)
            return max(0, min(confidence, 1))
            
        except Exception as e:
            self.logger.error(f"Error calculating confidence score: {str(e)}")
            return 0.0

    def update_voice_sample(self, user_id: str, audio_path: str) -> bool:
        """Update voice sample for a user
        
        Args:
            user_id (str): User identifier
            audio_path (str): Path to new audio file
            
        Returns:
            bool: True if update was successful, False otherwise
        """
        try:
            if user_id not in self.known_samples:
                self.logger.error(f"User {user_id} not found")
                return False
            
            # Extract features
            features = self.extract_features(audio_path)
            if features is None:
                return False
            
            # Update sample
            self.known_samples[user_id] = features
            self._save_samples()
            
            self.logger.info(f"Voice sample updated for user {user_id}")
            return True
            
        except Exception as e:
            self.logger.error(f"Error updating voice sample: {str(e)}")
            return False

    def get_voice_samples(self) -> Dict[str, List[float]]:
        """Get all voice samples
        
        Returns:
            Dict[str, List[float]]: Dictionary of user IDs and their voice features
        """
        return {k: v.tolist() for k, v in self.known_samples.items()}

    def remove_voice_sample(self, user_id: str) -> bool:
        """Remove voice sample for a user
        
        Args:
            user_id (str): User identifier
            
        Returns:
            bool: True if removal was successful, False otherwise
        """
        try:
            if user_id in self.known_samples:
                del self.known_samples[user_id]
                self._save_samples()
                self.logger.info(f"Voice sample removed for user {user_id}")
                return True
            return False
            
        except Exception as e:
            self.logger.error(f"Error removing voice sample: {str(e)}")
            return False

if __name__ == "__main__":
    # Example usage
    verifier = VoiceVerifier()
    
    # Add a new voice sample
    success = verifier.add_voice_sample("path/to/voice.wav", "user1")
    print(f"Voice sample added: {success}")
    
    # Verify a voice
    result = verifier.verify_voice("path/to/test.wav", "user1")
    print(result)
