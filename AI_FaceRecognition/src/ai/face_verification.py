import face_recognition
import cv2
import numpy as np
from configs.face_recognition_config import FaceRecognitionConfig
import os
from typing import Dict, Any, Optional
import logging

logger = logging.getLogger(__name__)

class FaceVerifier:
    def __init__(self, config_path: str = "configs/face_recognition_config.py"):
        self.config = FaceRecognitionConfig()
        self.known_encodings = {}
        self.load_known_faces()

    def load_known_faces(self):
        """Load known face encodings from database"""
        database_path = os.path.join(self.config.DATABASE_PATH, "face_encodings")
        if os.path.exists(database_path):
            for filename in os.listdir(database_path):
                if filename.endswith(".npy"):
                    user_id = filename.split("_")[0]
                    encoding_path = os.path.join(database_path, filename)
                    self.known_encodings[user_id] = np.load(encoding_path)

    def save_face_encoding(self, user_id: str, encoding: np.ndarray):
        """Save face encoding to database"""
        database_path = os.path.join(self.config.DATABASE_PATH, "face_encodings")
        os.makedirs(database_path, exist_ok=True)
        
        filename = f"{user_id}_encoding.npy"
        encoding_path = os.path.join(database_path, filename)
        np.save(encoding_path, encoding)
        
        self.known_encodings[user_id] = encoding

    def process_image(self, image_path: str) -> Optional[np.ndarray]:
        """Process image and extract face encoding"""
        try:
            # Load image
            image = face_recognition.load_image_file(image_path)
            
            # Detect faces
            face_locations = face_recognition.face_locations(image)
            
            # If no face is detected
            if len(face_locations) == 0:
                logger.warning(f"No face detected in image: {image_path}")
                return None
            
            # If multiple faces are detected
            if len(face_locations) > 1:
                logger.warning(f"Multiple faces detected in image: {image_path}")
                return None
            
            # Get face encoding
            face_encoding = face_recognition.face_encodings(image, face_locations)[0]
            return face_encoding
            
        except Exception as e:
            logger.error(f"Error processing image {image_path}: {str(e)}")
            return None

    def verify_face(self, image_path: str, user_id: Optional[str] = None) -> Dict[str, Any]:
        """Verify face against known faces"""
        try:
            # Process the input image
            unknown_encoding = self.process_image(image_path)
            if unknown_encoding is None:
                return {
                    "success": False,
                    "message": "No valid face detected in image"
                }

            # If specific user is provided, verify against that user
            if user_id and user_id in self.known_encodings:
                known_encoding = self.known_encodings[user_id]
                result = face_recognition.compare_faces(
                    [known_encoding],
                    unknown_encoding,
                    tolerance=1 - self.config.RECOGNITION_THRESHOLD
                )
                
                return {
                    "success": True,
                    "matched": result[0],
                    "user_id": user_id,
                    "confidence": self.calculate_confidence(known_encoding, unknown_encoding)
                }

            # Otherwise, verify against all known faces
            best_match = None
            best_score = 0
            
            for known_user_id, known_encoding in self.known_encodings.items():
                score = face_recognition.face_distance(
                    [known_encoding],
                    unknown_encoding
                )[0]
                
                if score < best_score:
                    best_score = score
                    best_match = known_user_id

            # Check if best match meets threshold
            if best_match and best_score < 1 - self.config.RECOGNITION_THRESHOLD:
                return {
                    "success": True,
                    "matched": True,
                    "user_id": best_match,
                    "confidence": 1 - best_score
                }
            
            return {
                "success": True,
                "matched": False,
                "user_id": None,
                "confidence": 1 - best_score
            }

        except Exception as e:
            logger.error(f"Error verifying face: {str(e)}")
            return {
                "success": False,
                "message": str(e)
            }

    def calculate_confidence(self, known_encoding: np.ndarray, unknown_encoding: np.ndarray) -> float:
        """Calculate confidence score between 0 and 1"""
        distance = face_recognition.face_distance([known_encoding], unknown_encoding)[0]
        confidence = 1 - distance
        return max(0, min(confidence, 1))

    def add_face(self, image_path: str, user_id: str) -> bool:
        """Add a new face to the database"""
        try:
            # Process the image
            encoding = self.process_image(image_path)
            if encoding is None:
                return False

            # Save the encoding
            self.save_face_encoding(user_id, encoding)
            return True

        except Exception as e:
            logger.error(f"Error adding face: {str(e)}")
            return False

if __name__ == "__main__":
    # Example usage
    verifier = FaceVerifier()
    
    # Add a new face
    verifier.add_face("path/to/user1.jpg", "user1")
    
    # Verify a face
    result = verifier.verify_face("path/to/test.jpg")
    print(result)
