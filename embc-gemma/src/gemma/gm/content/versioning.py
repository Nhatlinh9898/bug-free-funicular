"""
Content versioning system for tracking changes and managing revisions.
"""

from typing import List, Dict, Optional, Type, TypeVar, Any
from datetime import datetime
import json
import hashlib
from pathlib import Path
import shutil
from dataclasses import dataclass, asdict, field
from enum import Enum

from .models import Content, ContentMetadata, Author

T = TypeVar('T', bound=Content)

class VersionStatus(str, Enum):
    """Status of a content version."""
    DRAFT = "draft"
    PUBLISHED = "published"
    ARCHIVED = "archived"

@dataclass
class ContentVersion:
    """Represents a version of content."""
    version_id: str
    content_id: str
    content_type: str
    content_data: dict
    created_at: datetime
    created_by: str
    status: VersionStatus = VersionStatus.DRAFT
    message: Optional[str] = None
    tags: List[str] = field(default_factory=list)
    metadata: dict = field(default_factory=dict)

    @classmethod
    def from_content(cls, content: Content, created_by: str, message: Optional[str] = None) -> 'ContentVersion':
        """Create a version from a content object."""
        # Generate a deterministic version ID based on content hash
        content_json = json.dumps(content.to_dict(), sort_keys=True).encode('utf-8')
        version_id = hashlib.sha256(content_json).hexdigest()[:12]
        
        return cls(
            version_id=version_id,
            content_id=content.id,
            content_type=content.content_type,
            content_data=content.to_dict(),
            created_at=datetime.utcnow(),
            created_by=created_by,
            message=message,
            status=VersionStatus.DRAFT
        )

class ContentVersioningError(Exception):
    """Base exception for versioning related errors."""
    pass

class VersioningService:
    """Service for managing content versions."""
    
    def __init__(self, storage_path: str):
        """Initialize with storage path for versions."""
        self.storage_path = Path(storage_path) / "versions"
        self.storage_path.mkdir(parents=True, exist_ok=True)
    
    def _get_version_path(self, content_id: str, version_id: str) -> Path:
        """Get the file path for a specific version."""
        content_dir = self.storage_path / content_id
        return content_dir / f"{version_id}.json"
    
    def create_version(self, content: Content, created_by: str, message: Optional[str] = None) -> ContentVersion:
        """Create a new version of the content."""
        version = ContentVersion.from_content(content, created_by, message)
        version_path = self._get_version_path(content.id, version.version_id)
        
        # Ensure version directory exists
        version_path.parent.mkdir(parents=True, exist_ok=True)
        
        # Save version data
        with open(version_path, 'w', encoding='utf-8') as f:
            json.dump({
                'version_id': version.version_id,
                'content_id': version.content_id,
                'content_type': version.content_type,
                'content_data': version.content_data,
                'created_at': version.created_at.isoformat(),
                'created_by': version.created_by,
                'status': version.status.value,
                'message': version.message,
                'tags': version.tags,
                'metadata': version.metadata
            }, f, ensure_ascii=False, indent=2)
        
        return version
    
    def get_version(self, content_id: str, version_id: str) -> Optional[ContentVersion]:
        """Get a specific version of content."""
        version_path = self._get_version_path(content_id, version_id)
        
        if not version_path.exists():
            return None
            
        with open(version_path, 'r', encoding='utf-8') as f:
            data = json.load(f)
        
        return ContentVersion(
            version_id=data['version_id'],
            content_id=data['content_id'],
            content_type=data['content_type'],
            content_data=data['content_data'],
            created_at=datetime.fromisoformat(data['created_at']),
            created_by=data['created_by'],
            status=VersionStatus(data['status']),
            message=data.get('message'),
            tags=data.get('tags', []),
            metadata=data.get('metadata', {})
        )
    
    def list_versions(self, content_id: str, limit: int = 100, offset: int = 0) -> List[ContentVersion]:
        """List all versions of content, sorted by creation date (newest first)."""
        content_dir = self.storage_path / content_id
        
        if not content_dir.exists():
            return []
        
        versions = []
        for version_file in sorted(content_dir.glob("*.json"), key=lambda x: x.stat().st_mtime, reverse=True):
            try:
                version = self.get_version(content_id, version_file.stem)
                if version:
                    versions.append(version)
            except Exception as e:
                continue
        
        return versions[offset:offset+limit]
    
    def restore_version(self, content_id: str, version_id: str, content_class: Type[T]) -> Optional[T]:
        """Restore content from a specific version."""
        version = self.get_version(content_id, version_id)
        if not version:
            return None
        
        # Create content instance from version data
        content_data = version.content_data
        return content_class.from_dict(content_data)
    
    def delete_version(self, content_id: str, version_id: str) -> bool:
        """Delete a specific version."""
        version_path = self._get_version_path(content_id, version_id)
        
        if not version_path.exists():
            return False
            
        try:
            version_path.unlink()
            
            # Remove directory if empty
            content_dir = version_path.parent
            if content_dir.exists() and not any(content_dir.iterdir()):
                content_dir.rmdir()
                
            return True
        except Exception as e:
            return False
    
    def tag_version(self, content_id: str, version_id: str, tag: str) -> bool:
        """Add a tag to a version."""
        version = self.get_version(content_id, version_id)
        if not version:
            return False
            
        if tag not in version.tags:
            version.tags.append(tag)
            
            # Save updated version
            version_path = self._get_version_path(content_id, version_id)
            with open(version_path, 'r+', encoding='utf-8') as f:
                data = json.load(f)
                data['tags'] = version.tags
                f.seek(0)
                json.dump(data, f, ensure_ascii=False, indent=2)
                f.truncate()
                
        return True
    
    def get_version_by_tag(self, content_id: str, tag: str) -> Optional[ContentVersion]:
        """Get a version by its tag."""
        versions = self.list_versions(content_id)
        for version in versions:
            if tag in version.tags:
                return version
        return None

# Singleton instance
versioning_service = VersioningService("./content_storage")
