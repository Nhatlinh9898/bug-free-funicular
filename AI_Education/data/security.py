import hashlib
import hmac
import base64
import json
import secrets
from typing import Dict, Any, List
from datetime import datetime, timedelta
from cryptography.fernet import Fernet
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class DataSecurity:
    def __init__(self, config: Dict[str, Any] = None):
        self.config = config or PROCESSING_CONFIG['security']
        self.key = self._generate_key()
        self.fernet = Fernet(self.key)

    def _generate_key(self) -> bytes:
        """Generate encryption key"""
        if self.config.get('use_existing_key'):
            return base64.urlsafe_b64decode(self.config['existing_key'])
        return Fernet.generate_key()

    def encrypt_data(self, data: Dict[str, Any]) -> str:
        """Encrypt sensitive data"""
        data_bytes = json.dumps(data).encode()
        return self.fernet.encrypt(data_bytes).decode()

    def decrypt_data(self, encrypted_data: str) -> Dict[str, Any]:
        """Decrypt sensitive data"""
        try:
            data_bytes = self.fernet.decrypt(encrypted_data.encode())
            return json.loads(data_bytes.decode())
        except Exception as e:
            raise ValueError(f"Decryption failed: {str(e)}")

    def hash_data(self, data: str, salt: str = None) -> str:
        """Hash sensitive data"""
        if salt is None:
            salt = secrets.token_hex(16)
        
        data_with_salt = f"{data}{salt}"
        return {
            'hash': hashlib.sha256(data_with_salt.encode()).hexdigest(),
            'salt': salt
        }

    def verify_hash(self, data: str, stored_hash: str, salt: str) -> bool:
        """Verify hashed data"""
        return self.hash_data(data, salt)['hash'] == stored_hash

    def create_token(self, payload: Dict[str, Any], 
                    expiration_minutes: int = 60) -> str:
        """Create secure token"""
        payload['exp'] = (datetime.utcnow() + 
                        timedelta(minutes=expiration_minutes)).timestamp()
        payload_bytes = json.dumps(payload).encode()
        
        # Create HMAC signature
        signature = hmac.new(
            self.key,
            payload_bytes,
            hashlib.sha256
        ).hexdigest()
        
        return f"{base64.urlsafe_b64encode(payload_bytes).decode()}.{signature}"

    def verify_token(self, token: str) -> Dict[str, Any]:
        """Verify and decode token"""
        try:
            payload_b64, signature = token.split('.')
            payload_bytes = base64.urlsafe_b64decode(payload_b64)
            
            # Verify signature
            expected_signature = hmac.new(
                self.key,
                payload_bytes,
                hashlib.sha256
            ).hexdigest()
            
            if signature != expected_signature:
                raise ValueError("Invalid token signature")
            
            payload = json.loads(payload_bytes)
            
            # Check expiration
            if payload['exp'] < datetime.utcnow().timestamp():
                raise ValueError("Token expired")
            
            return payload
        except Exception as e:
            raise ValueError(f"Token verification failed: {str(e)}")

    def mask_sensitive_data(self, data: Dict[str, Any], 
                          sensitive_fields: List[str]) -> Dict[str, Any]:
        """Mask sensitive fields in data"""
        masked_data = data.copy()
        
        for field in sensitive_fields:
            if field in masked_data:
                masked_data[field] = "*** MASKED ***"
        
        return masked_data

    def audit_log(self, action: str, data: Dict[str, Any]) -> None:
        """Create audit log entry"""
        log_entry = {
            'timestamp': datetime.utcnow().isoformat(),
            'action': action,
            'data': self.mask_sensitive_data(data, self.config['sensitive_fields']),
            'user': self._get_current_user(),
            'ip_address': self._get_ip_address()
        }
        
        # Store audit log
        self._store_audit_log(log_entry)

    def _get_current_user(self) -> str:
        """Get current user from authentication context"""
        # Implement user retrieval logic
        return "system"

    def _get_ip_address(self) -> str:
        """Get client IP address"""
        # Implement IP address retrieval logic
        return "127.0.0.1"

    def _store_audit_log(self, log_entry: Dict[str, Any]) -> None:
        """Store audit log entry"""
        # Implement audit log storage logic
        pass

    def check_access(self, user: str, resource: str, 
                    permissions: List[str]) -> bool:
        """Check user access permissions"""
        # Implement access control logic
        return True

    def encrypt_file(self, file_path: str, output_path: str = None) -> str:
        """Encrypt a file"""
        if output_path is None:
            output_path = f"{file_path}.encrypted"
        
        with open(file_path, 'rb') as f:
            data = f.read()
        
        encrypted_data = self.fernet.encrypt(data)
        
        with open(output_path, 'wb') as f:
            f.write(encrypted_data)
        
        return output_path

    def decrypt_file(self, file_path: str, output_path: str = None) -> str:
        """Decrypt a file"""
        if output_path is None:
            output_path = file_path.replace('.encrypted', '')
        
        with open(file_path, 'rb') as f:
            encrypted_data = f.read()
        
        decrypted_data = self.fernet.decrypt(encrypted_data)
        
        with open(output_path, 'wb') as f:
            f.write(decrypted_data)
        
        return output_path

    def create_secure_backup(self, file_path: str, 
                            backup_path: str = None) -> str:
        """Create secure encrypted backup"""
        if backup_path is None:
            backup_path = f"backup_{datetime.utcnow().strftime('%Y%m%d_%H%M%S')}.encrypted"
        
        return self.encrypt_file(file_path, backup_path)

    def verify_data_integrity(self, data: bytes, 
                            expected_hash: str) -> bool:
        """Verify data integrity using hash"""
        return hashlib.sha256(data).hexdigest() == expected_hash
