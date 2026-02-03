import face_recognition
import cv2
import numpy as np
from configs.face_recognition_config import FaceRecognitionConfig
import os
import argparse
import json
from typing import Dict, Any, Optional
import logging
from src.utils.common import Utils

logger = logging.getLogger(__name__)

class FaceVerifier:
    def __init__(self, model: str = "small", threshold: float = 0.6):
        """Initialize face verifier
        
        Args:
            model (str): Face recognition model ("small" or "large")
            threshold (float): Distance threshold for face matching
        """
        self.model = model
        self.threshold = threshold
        self.known_encodings = {}
        self.logger = logging.getLogger(__name__)
        
        # Load existing encodings
        self._load_encodings()

    def _load_encodings(self) -> None:
        """Load existing face encodings from storage"""
        try:
            if os.path.exists("data/face_encodings/encodings.json"):
                with open("data/face_encodings/encodings.json", "r") as f:
                    data = json.load(f)
                    for user_id, encoding in data.items():
                        self.known_encodings[user_id] = np.array(encoding)
        except Exception as e:
            self.logger.error(f"Error loading face encodings: {str(e)}")

    def _save_encodings(self) -> None:
        """Save face encodings to storage"""
        try:
            encodings = {k: v.tolist() for k, v in self.known_encodings.items()}
            with open("data/face_encodings/encodings.json", "w") as f:
                json.dump(encodings, f)
        except Exception as e:
            self.logger.error(f"Error saving face encodings: {str(e)}")

    def process_image(self, image_path: str) -> Optional[np.ndarray]:
        """Process image and extract face encodings
        
        Args:
            image_path (str): Path to the input image
            
        Returns:
            Optional[np.ndarray]: Face encoding if found, None otherwise
        """
        try:
            # Load image
            image = face_recognition.load_image_file(image_path)
            
            # Find face locations
            face_locations = face_recognition.face_locations(image, model=self.model)
            
            if not face_locations:
                self.logger.warning("No faces found in image")
                return None
            
            # Get face encodings
            face_encodings = face_recognition.face_encodings(
                image, face_locations, model=self.model
            )
            
            if not face_encodings:
                self.logger.warning("Could not extract face encodings")
                return None
            
            return face_encodings[0]  # Return first face encoding
            
        except Exception as e:
            self.logger.error(f"Error processing image: {str(e)}")
            return None

    def add_face(self, image_path: str, user_id: str) -> bool:
        """Add a new face to the database
        
        Args:
            image_path (str): Path to the face image
            user_id (str): User identifier
            
        Returns:
            bool: True if face was added successfully, False otherwise
        """
        try:
            # Process image
            encoding = self.process_image(image_path)
            if encoding is None:
                return False
            
            # Add to known encodings
            self.known_encodings[user_id] = encoding
            self._save_encodings()
            
            self.logger.info(f"Face added for user {user_id}")
            return True
            
        except Exception as e:
            self.logger.error(f"Error adding face: {str(e)}")
            return False

    def verify_face(self, image_path: str, user_id: Optional[str] = None) -> Dict[str, Any]:
        """Verify a face against known faces
        
        Args:
            image_path (str): Path to the face image
            user_id (Optional[str]): Optional user identifier to verify against
            
        Returns:
            Dict[str, Any]: Verification result containing:
                - matched (bool): Whether face matched
                - user_id (str): Matched user ID if found
                - confidence (float): Confidence score
                - error (str): Error message if any
        """
        try:
            # Process image
            unknown_encoding = self.process_image(image_path)
            if unknown_encoding is None:
                return {
                    "matched": False,
                    "user_id": None,
                    "confidence": 0.0,
                    "error": "No face found in image"
                }
            
            # If specific user ID is provided, verify against that user
            if user_id and user_id in self.known_encodings:
                known_encoding = self.known_encodings[user_id]
                distance = face_recognition.face_distance([known_encoding], unknown_encoding)[0]
                confidence = Utils.calculate_confidence_score(distance, self.threshold)
                
                return {
                    "matched": distance <= self.threshold,
                    "user_id": user_id,
                    "confidence": confidence,
                    "error": None
                }
            
            # Otherwise, verify against all known faces
            matches = []
            for uid, known_encoding in self.known_encodings.items():
                distance = face_recognition.face_distance([known_encoding], unknown_encoding)[0]
                confidence = Utils.calculate_confidence_score(distance, self.threshold)
                matches.append({
                    "user_id": uid,
                    "distance": distance,
                    "confidence": confidence
                })
            
            # Find best match
            if matches:
                best_match = min(matches, key=lambda x: x["distance"])
                return {
                    "matched": best_match["distance"] <= self.threshold,
                    "user_id": best_match["user_id"],
                    "confidence": best_match["confidence"],
                    "error": None
                }
            
            return {
                "matched": False,
                "user_id": None,
                "confidence": 0.0,
                "error": "No known faces to compare against"
            }
            
        except Exception as e:
            self.logger.error(f"Error verifying face: {str(e)}")
            return {
                "matched": False,
                "user_id": None,
                "confidence": 0.0,
                "error": str(e)
            }

    def update_face(self, user_id: str, image_path: str) -> bool:
        """Update face encoding for a user
        
        Args:
            user_id (str): User identifier
            image_path (str): Path to new face image
            
        Returns:
            bool: True if update was successful, False otherwise
        """
        try:
            if user_id not in self.known_encodings:
                self.logger.error(f"User {user_id} not found")
                return False
            
            # Process image
            encoding = self.process_image(image_path)
            if encoding is None:
                return False
            
            # Update encoding
            self.known_encodings[user_id] = encoding
            self._save_encodings()
            
            self.logger.info(f"Face updated for user {user_id}")
            return True
            
        except Exception as e:
            self.logger.error(f"Error updating face: {str(e)}")
            return False

    def get_face_encodings(self) -> Dict[str, List[float]]:
        """Get all face encodings
        
        Returns:
            Dict[str, List[float]]: Dictionary of user IDs and their face encodings
        """
        return {k: v.tolist() for k, v in self.known_encodings.items()}

    def remove_face(self, user_id: str) -> bool:
        """Remove face encoding for a user
        
        Args:
            user_id (str): User identifier
            
        Returns:
            bool: True if removal was successful, False otherwise
        """
        try:
            if user_id in self.known_encodings:
                del self.known_encodings[user_id]
                self._save_encodings()
                self.logger.info(f"Face removed for user {user_id}")
                return True
            return False
            
        except Exception as e:
            self.logger.error(f"Error removing face: {str(e)}")
            return False

if __name__ == "__main__":
    # Set up argument parser
    parser = argparse.ArgumentParser(description='Face Recognition System')
    parser.add_argument('image_path', help='Path to the image file')
    parser.add_argument('--user-id', help='User ID to verify against')
    parser.add_argument('--add', action='store_true', help='Add new face to database')
    parser.add_argument('--new-user-id', help='User ID for new face when adding')
    
    args = parser.parse_args()
    
    # Initialize verifier
    verifier = FaceVerifier()
    
    if args.add:
        if not args.new_user_id:
            print("Error: --new-user-id is required when adding a new face")
            exit(1)
            
        success = verifier.add_face(args.image_path, args.new_user_id)
        if success:
            print(f"Successfully added face for user: {args.new_user_id}")
        else:
            print("Failed to add face")
    else:
        # Verify face
        result = verifier.verify_face(args.image_path, args.user_id)
        
        if result['success']:
            if result['matched']:
                print(f"Face verified! User: {result.get('user_id', 'Unknown')}")
                print(f"Confidence: {result['confidence']:.2f}")
            else:
                print("Face not verified")
                print(f"Confidence: {result['confidence']:.2f}")
        else:
            print(f"Error: {result['message']}")
