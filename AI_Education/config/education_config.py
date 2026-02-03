"""
AI Education System Configuration
"""

from dataclasses import dataclass
from typing import Optional, List, Dict, Any, Tuple
import json
import os
from pathlib import Path

@dataclass
class CourseConfig:
    """Configuration for educational courses"""
    max_students: int = 50
    min_students: int = 5
    max_duration: int = 120  # minutes
    min_duration: int = 30  # minutes
    allowed_formats: List[str] = ["video", "pdf", "ppt", "docx"]
    
    def validate(self) -> bool:
        """Validate course configuration"""
        if self.max_students <= 0:
            return False
        if self.min_students <= 0:
            return False
        if self.max_duration <= 0:
            return False
        if self.min_duration <= 0:
            return False
        return True

@dataclass
class AssessmentConfig:
    """Configuration for assessments"""
    max_questions: int = 50
    min_questions: int = 5
    time_limit: int = 90  # minutes
    passing_score: float = 0.7
    retake_policy: int = 3  # maximum retakes
    
    def validate(self) -> bool:
        """Validate assessment configuration"""
        if self.max_questions <= 0:
            return False
        if self.min_questions <= 0:
            return False
        if self.time_limit <= 0:
            return False
        if self.passing_score < 0 or self.passing_score > 1:
            return False
        if self.retake_policy < 0:
            return False
        return True

@dataclass
class LearningConfig:
    """Configuration for learning analytics"""
    tracking_interval: int = 5  # minutes
    progress_threshold: float = 0.8
    engagement_threshold: float = 0.6
    feedback_frequency: int = 7  # days
    
    def validate(self) -> bool:
        """Validate learning configuration"""
        if self.tracking_interval <= 0:
            return False
        if self.progress_threshold < 0 or self.progress_threshold > 1:
            return False
        if self.engagement_threshold < 0 or self.engagement_threshold > 1:
            return False
        if self.feedback_frequency <= 0:
            return False
        return True

@dataclass
class AIAssistantConfig:
    """Configuration for AI teaching assistant"""
    response_time: int = 5  # seconds
    max_context: int = 2000  # characters
    confidence_threshold: float = 0.8
    feedback_enabled: bool = True
    
    def validate(self) -> bool:
        """Validate AI assistant configuration"""
        if self.response_time <= 0:
            return False
        if self.max_context <= 0:
            return False
        if self.confidence_threshold < 0 or self.confidence_threshold > 1:
            return False
        return True

@dataclass
class EducationConfig:
    """Main education system configuration"""
    course: CourseConfig = CourseConfig()
    assessment: AssessmentConfig = AssessmentConfig()
    learning: LearningConfig = LearningConfig()
    ai_assistant: AIAssistantConfig = AIAssistantConfig()
    
    def validate(self) -> bool:
        """Validate entire education configuration"""
        return (self.course.validate() and
                self.assessment.validate() and
                self.learning.validate() and
                self.ai_assistant.validate())
    
    def to_dict(self) -> dict:
        """Convert configuration to dictionary"""
        return {
            "course": self.course.__dict__,
            "assessment": self.assessment.__dict__,
            "learning": self.learning.__dict__,
            "ai_assistant": self.ai_assistant.__dict__
        }
    
    def to_json(self, file_path: str) -> None:
        """Save configuration to JSON file"""
        os.makedirs(os.path.dirname(file_path), exist_ok=True)
        with open(file_path, 'w') as f:
            json.dump(self.to_dict(), f, indent=4)
    
    @classmethod
    def from_json(cls, file_path: str) -> 'EducationConfig':
        """Load configuration from JSON file"""
        with open(file_path, 'r') as f:
            config_dict = json.load(f)
        
        course = CourseConfig(**config_dict["course"])
        assessment = AssessmentConfig(**config_dict["assessment"])
        learning = LearningConfig(**config_dict["learning"])
        ai_assistant = AIAssistantConfig(**config_dict["ai_assistant"])
        
        return cls(
            course=course,
            assessment=assessment,
            learning=learning,
            ai_assistant=ai_assistant
        )

# Default education configuration
DEFAULT_EDUCATION_CONFIG = EducationConfig()

# Supported course formats
SUPPORTED_FORMATS = {
    "video": "Video lectures",
    "pdf": "PDF documents",
    "ppt": "PowerPoint presentations",
    "docx": "Word documents",
    "quiz": "Interactive quizzes"
}

# Assessment types
ASSESSMENT_TYPES = {
    "quiz": "Multiple choice",
    "essay": "Essay questions",
    "code": "Programming exercises",
    "project": "Project submissions"
}

# Learning analytics
LEARNING_METRICS = {
    "progress": "Course progress",
    "engagement": "Student engagement",
    "performance": "Assessment scores",
    "time": "Study time"
}

# AI assistant capabilities
AI_CAPABILITIES = {
    "qa": "Question answering",
    "feedback": "Learning feedback",
    "recommendation": "Content recommendations",
    "tutoring": "Interactive tutoring"
}

# Configuration validation utilities
def validate_config(config: EducationConfig) -> bool:
    """
    Validate education configuration
    Returns True if configuration is valid, False otherwise
    """
    if not config.validate():
        return False
    
    # Check format support
    for fmt in config.course.allowed_formats:
        if fmt not in SUPPORTED_FORMATS:
            return False
    
    return True

def get_course_directory(config: EducationConfig, course_id: str) -> str:
    """Get course directory path"""
    return os.path.join("courses", course_id)

def get_assessment_directory(config: EducationConfig, assessment_id: str) -> str:
    """Get assessment directory path"""
    return os.path.join("assessments", assessment_id)

def get_student_directory(config: EducationConfig, student_id: str) -> str:
    """Get student directory path"""
    return os.path.join("students", student_id)
