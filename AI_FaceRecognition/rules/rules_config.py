"""
Rules configuration for AI Face Recognition System
"""

from dataclasses import dataclass
from typing import Optional, List, Dict, Any, Tuple
import json
import os
from pathlib import Path

@dataclass
class AccessRules:
    """Configuration for access rules"""
    max_attempts: int = 3
    lockout_duration: int = 300  # seconds
    allowed_times: List[Tuple[int, int]] = [(0, 23)]  # 24-hour format
    allowed_days: List[str] = ["mon", "tue", "wed", "thu", "fri", "sat", "sun"]
    max_concurrent_access: int = 5
    
    def validate(self) -> bool:
        """Validate access rules"""
        if self.max_attempts <= 0:
            return False
        if self.lockout_duration <= 0:
            return False
        if self.max_concurrent_access <= 0:
            return False
        return True

@dataclass
class VerificationRules:
    """Configuration for verification rules"""
    face_threshold: float = 0.7
    voice_threshold: float = 0.7
    combined_threshold: float = 0.85
    max_verification_time: int = 10  # seconds
    retry_attempts: int = 3
    retry_delay: int = 5  # seconds
    
    def validate(self) -> bool:
        """Validate verification rules"""
        if self.face_threshold < 0 or self.face_threshold > 1:
            return False
        if self.voice_threshold < 0 or self.voice_threshold > 1:
            return False
        if self.combined_threshold < 0 or self.combined_threshold > 1:
            return False
        if self.max_verification_time <= 0:
            return False
        if self.retry_attempts <= 0:
            return False
        if self.retry_delay <= 0:
            return False
        return True

@dataclass
class SecurityRules:
    """Configuration for security rules"""
    encryption_required: bool = True
    antivirus_scan: bool = True
    malware_scan: bool = True
    max_file_age: int = 30  # days
    audit_log_retention: int = 90  # days
    
    def validate(self) -> bool:
        """Validate security rules"""
        if self.max_file_age <= 0:
            return False
        if self.audit_log_retention <= 0:
            return False
        return True

@dataclass
class ComplianceRules:
    """Configuration for compliance rules"""
    gdpr_compliant: bool = True
    ccpa_compliant: bool = True
    retention_policy: int = 365  # days
    audit_frequency: int = 30  # days
    max_storage: int = 100 * 1024 * 1024 * 1024  # 100GB
    
    def validate(self) -> bool:
        """Validate compliance rules"""
        if self.retention_policy <= 0:
            return False
        if self.audit_frequency <= 0:
            return False
        if self.max_storage <= 0:
            return False
        return True

@dataclass
class RulesConfig:
    """Main rules configuration"""
    access: AccessRules = AccessRules()
    verification: VerificationRules = VerificationRules()
    security: SecurityRules = SecurityRules()
    compliance: ComplianceRules = ComplianceRules()
    
    def validate(self) -> bool:
        """Validate entire rules configuration"""
        return (self.access.validate() and
                self.verification.validate() and
                self.security.validate() and
                self.compliance.validate())
    
    def to_dict(self) -> dict:
        """Convert configuration to dictionary"""
        return {
            "access": self.access.__dict__,
            "verification": self.verification.__dict__,
            "security": self.security.__dict__,
            "compliance": self.compliance.__dict__
        }
    
    def to_json(self, file_path: str) -> None:
        """Save configuration to JSON file"""
        os.makedirs(os.path.dirname(file_path), exist_ok=True)
        with open(file_path, 'w') as f:
            json.dump(self.to_dict(), f, indent=4)
    
    @classmethod
    def from_json(cls, file_path: str) -> 'RulesConfig':
        """Load configuration from JSON file"""
        with open(file_path, 'r') as f:
            config_dict = json.load(f)
        
        access = AccessRules(**config_dict["access"])
        verification = VerificationRules(**config_dict["verification"])
        security = SecurityRules(**config_dict["security"])
        compliance = ComplianceRules(**config_dict["compliance"])
        
        return cls(
            access=access,
            verification=verification,
            security=security,
            compliance=compliance
        )

# Default rules configuration
DEFAULT_RULES_CONFIG = RulesConfig()

# Supported time formats
SUPPORTED_TIME_FORMATS = {
    "24h": "24-hour format",
    "12h": "12-hour format"
}

# Supported day formats
SUPPORTED_DAYS = {
    "mon": "Monday",
    "tue": "Tuesday",
    "wed": "Wednesday",
    "thu": "Thursday",
    "fri": "Friday",
    "sat": "Saturday",
    "sun": "Sunday"
}

# Rules validation utilities
def validate_config(config: RulesConfig) -> bool:
    """
    Validate rules configuration
    Returns True if configuration is valid, False otherwise
    """
    if not config.validate():
        return False
    
    # Check time format
    for time_range in config.access.allowed_times:
        if len(time_range) != 2:
            return False
        if time_range[0] < 0 or time_range[0] > 23:
            return False
        if time_range[1] < 0 or time_range[1] > 23:
            return False
    
    # Check day format
    for day in config.access.allowed_days:
        if day not in SUPPORTED_DAYS:
            return False
    
    return True
