"""
Content repository for managing content storage and retrieval.
"""

from abc import ABC, abstractmethod
from typing import List, Dict, Optional, Type, TypeVar, Generic, Any
from datetime import datetime
import json
import os
from pathlib import Path

from .models import Content, ContentType, ContentStatus, BlogPost, Article, Tutorial, DetailPage, ContentMetadata, Author

T = TypeVar('T', bound=Content)

class ContentRepository(ABC, Generic[T]):
    """Abstract base class for content repositories."""
    
    @abstractmethod
    def save(self, content: T) -> T:
        """Save content to the repository."""
        pass
    
    @abstractmethod
    def get(self, content_id: str) -> Optional[T]:
        """Get content by ID."""
        pass
    
    @abstractmethod
    def list(self, 
             content_type: Optional[str] = None,
             status: Optional[ContentStatus] = None,
             author_id: Optional[str] = None,
             limit: int = 100,
             offset: int = 0) -> List[T]:
        """List content with optional filtering."""
        pass
    
    @abstractmethod
    def delete(self, content_id: str) -> bool:
        """Delete content by ID."""
        pass
    
    @abstractmethod
    def search(self, 
              query: str,
              content_type: Optional[str] = None,
              limit: int = 20,
              offset: int = 0) -> List[T]:
        """Search content by query."""
        pass

class FileSystemContentRepository(ContentRepository[T]):
    """File system based content repository."""
    
    def __init__(self, storage_path: str, content_class: Type[T]):
        """Initialize with storage path and content class."""
        self.storage_path = Path(storage_path)
        self.content_class = content_class
        self._ensure_storage()
    
    def _ensure_storage(self) -> None:
        """Ensure storage directory exists."""
        self.storage_path.mkdir(parents=True, exist_ok=True)
    
    def _get_content_path(self, content_id: str) -> Path:
        """Get file path for content ID."""
        return self.storage_path / f"{content_id}.json"
    
    def save(self, content: T) -> T:
        """Save content to file system."""
        content.updated_at = datetime.utcnow()
        content_dict = content.to_dict()
        
        file_path = self._get_content_path(content.id)
        with open(file_path, 'w', encoding='utf-8') as f:
            json.dump(content_dict, f, ensure_ascii=False, indent=2)
        
        return content
    
    def get(self, content_id: str) -> Optional[T]:
        """Get content by ID from file system."""
        file_path = self._get_content_path(content_id)
        
        if not file_path.exists():
            return None
            
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content_dict = json.load(f)
            return self.content_class.from_dict(content_dict)
        except (json.JSONDecodeError, FileNotFoundError):
            return None
    
    def list(self, 
             content_type: Optional[str] = None,
             status: Optional[ContentStatus] = None,
             author_id: Optional[str] = None,
             limit: int = 100,
             offset: int = 0) -> List[T]:
        """List content with filtering."""
        results = []
        
        for file_path in self.storage_path.glob('*.json'):
            try:
                with open(file_path, 'r', encoding='utf-8') as f:
                    content_dict = json.load(f)
                
                # Apply filters
                if content_type and content_dict.get('content_type') != content_type:
                    continue
                if status and content_dict.get('status') != status.value:
                    continue
                if author_id and content_dict.get('author', {}).get('id') != author_id:
                    continue
                
                content = self.content_class.from_dict(content_dict)
                results.append(content)
                
                # Apply limit
                if len(results) >= (offset + limit):
                    break
                    
            except (json.JSONDecodeError, KeyError):
                continue
        
        # Sort by creation date, newest first
        results.sort(key=lambda x: x.created_at, reverse=True)
        
        # Apply offset and limit
        return results[offset:offset+limit]
    
    def delete(self, content_id: str) -> bool:
        """Delete content by ID."""
        file_path = self._get_content_path(content_id)
        
        if file_path.exists():
            file_path.unlink()
            return True
        return False
    
    def search(self, 
              query: str,
              content_type: Optional[str] = None,
              limit: int = 20,
              offset: int = 0) -> List[T]:
        """Search content by query (simple string matching)."""
        results = []
        query = query.lower()
        
        for file_path in self.storage_path.glob('*.json'):
            try:
                with open(file_path, 'r', encoding='utf-8') as f:
                    content_dict = json.load(f)
                
                # Apply content type filter
                if content_type and content_dict.get('content_type') != content_type:
                    continue
                
                # Simple string search in title and content
                title_matches = query in content_dict.get('metadata', {}).get('title', '').lower()
                content_matches = query in content_dict.get('content', '').lower()
                
                if title_matches or content_matches:
                    content = self.content_class.from_dict(content_dict)
                    results.append(content)
                
                # Apply limit
                if len(results) >= (offset + limit):
                    break
                    
            except (json.JSONDecodeError, KeyError):
                continue
        
        # Sort by relevance (title matches first, then content matches)
        results.sort(
            key=lambda x: (
                not query in x.metadata.title.lower(),  # Title matches first
                x.created_at  # Then by date
            ),
            reverse=True
        )
        
        # Apply offset and limit
        return results[offset:offset+limit]

class ContentRepositoryFactory:
    """Factory for creating content repositories."""
    
    @staticmethod
    def create_repository(content_type: str, storage_base_path: str) -> ContentRepository:
        """Create a repository for the specified content type."""
        storage_path = Path(storage_base_path) / content_type
        
        # Map content types to their respective classes
        content_classes = {
            'blog_post': BlogPost,
            'article': Article,
            'tutorial': Tutorial,
            'detail_page': DetailPage
        }
        
        content_class = content_classes.get(content_type, Content)
        return FileSystemContentRepository(storage_path, content_class)
