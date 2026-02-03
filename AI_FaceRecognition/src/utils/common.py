import os
from typing import Optional
import logging
import uuid
from datetime import datetime
import json

class Utils:
    @staticmethod
    def generate_unique_id() -> str:
        """Generate a unique identifier"""
        return str(uuid.uuid4())

    @staticmethod
    def get_timestamp() -> str:
        """Get current timestamp in ISO format"""
        return datetime.now().isoformat()

    @staticmethod
    def validate_file_extension(filename: str, allowed_extensions: list) -> bool:
        """Validate file extension"""
        return filename.split('.')[-1].lower() in allowed_extensions

    @staticmethod
    def create_directory(path: str) -> bool:
        """Create directory if it doesn't exist"""
        try:
            os.makedirs(path, exist_ok=True)
            return True
        except Exception as e:
            logging.error(f"Error creating directory {path}: {str(e)}")
            return False

    @staticmethod
    def save_to_json(data: dict, filename: str) -> bool:
        """Save data to JSON file"""
        try:
            with open(filename, 'w') as f:
                json.dump(data, f, indent=4)
            return True
        except Exception as e:
            logging.error(f"Error saving to JSON: {str(e)}")
            return False

    @staticmethod
    def load_from_json(filename: str) -> Optional[dict]:
        """Load data from JSON file"""
        try:
            with open(filename, 'r') as f:
                return json.load(f)
        except Exception as e:
            logging.error(f"Error loading JSON: {str(e)}")
            return None

    @staticmethod
    def calculate_confidence_score(distance: float, threshold: float) -> float:
        """Calculate confidence score from distance"""
        if distance <= threshold:
            return 1.0 - (distance / threshold)
        return 0.0

    @staticmethod
    def format_response(
        success: bool,
        data: Optional[dict] = None,
        error: Optional[str] = None
    ) -> dict:
        """Format API response"""
        response = {
            "success": success,
            "timestamp": Utils.get_timestamp()
        }
        
        if data is not None:
            response["data"] = data
        
        if error is not None:
            response["error"] = error
            
        return response

    @staticmethod
    def validate_input(
        data: dict,
        required_fields: list,
        optional_fields: list = None
    ) -> tuple[bool, Optional[str]]:
        """Validate input data"""
        missing_fields = [field for field in required_fields if field not in data]
        
        if missing_fields:
            return False, f"Missing required fields: {', '.join(missing_fields)}"
            
        if optional_fields:
            invalid_fields = [field for field in data if field not in required_fields + optional_fields]
            if invalid_fields:
                return False, f"Invalid fields: {', '.join(invalid_fields)}"
                
        return True, None

# Initialize logger
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)

utils = Utils()
