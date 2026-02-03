"""
Content management services for handling business logic.
"""

from typing import List, Optional, Type, TypeVar, Dict, Any, Union
from datetime import datetime
import logging
from pathlib import Path
import json

from .models import (
    Content, ContentType, ContentStatus, ContentVisibility,
    BlogPost, Article, Tutorial, DetailPage, ContentMetadata, Author
)
from .repository import ContentRepository, ContentRepositoryFactory
from .versioning import versioning_service, ContentVersion, VersionStatus

# Set up logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

T = TypeVar('T', bound=Content)

class ContentService:
    """Service for managing content operations."""
    
    def __init__(self, storage_base_path: str):
        """Initialize with storage base path."""
        self.storage_base_path = Path(storage_base_path)
        self.storage_base_path.mkdir(parents=True, exist_ok=True)
        self.repositories: Dict[str, ContentRepository] = {}
    
    def _get_repository(self, content_type: str) -> ContentRepository:
        """Get or create repository for content type."""
        if content_type not in self.repositories:
            self.repositories[content_type] = ContentRepositoryFactory.create_repository(
                content_type, str(self.storage_base_path)
            )
        return self.repositories[content_type]
    
    def create_content(self, 
                      content_type: str,
                      metadata: ContentMetadata,
                      content: str,
                      author: Author,
                      create_initial_version: bool = True,
                      version_message: Optional[str] = None,
                      **kwargs) -> Content:
        """Create new content.
        
        Args:
            content_type: Type of content to create
            metadata: Content metadata
            content: Content body
            author: Author of the content
            create_initial_version: Whether to create an initial version
            version_message: Optional message for the initial version
            **kwargs: Additional content attributes
            
        Returns:
            Created content instance
        """
        # Create appropriate content instance based on type
        content_classes = {
            'blog_post': BlogPost,
            'article': Article,
            'tutorial': Tutorial,
            'detail_page': DetailPage
        }
        
        content_class = content_classes.get(content_type, Content)
        
        # Create content instance
        new_content = content_class(
            content_type=content_type,
            metadata=metadata,
            content=content,
            author=author,
            **kwargs
        )
        
        # Save to repository
        repository = self._get_repository(content_type)
        created_content = repository.save(new_content)
        
        # Create initial version
        if create_initial_version:
            versioning_service.create_version(
                created_content,
                created_by=author.id,
                message=version_message or "Initial version"
            )
        
        return created_content
    
    def get_content(self, content_type: str, content_id: str) -> Optional[Content]:
        """Get content by ID."""
        repo = self._get_repository(content_type)
        return repo.get(content_id)
    
    def update_content(self, 
                      content_type: str,
                      content_id: str,
                      updates: dict,
                      updated_by: str,
                      create_version: bool = True,
                      version_message: Optional[str] = None) -> Optional[Content]:
        """Update existing content.
        
        Args:
            content_type: Type of content to update
            content_id: ID of content to update
            updates: Dictionary of fields to update
            updated_by: ID of user making the update
            create_version: Whether to create a new version
            version_message: Optional message for the version
            
        Returns:
            Updated content instance or None if not found
        """
        repository = self._get_repository(content_type)
        existing = repository.get(content_id)
        if not existing:
            return None
            
        # Create version before updating if requested
        if create_version:
            versioning_service.create_version(
                existing,
                created_by=updated_by,
                message=version_message or f"Update at {datetime.utcnow().isoformat()}"
            )
            
        # Apply updates
        for key, value in updates.items():
            if hasattr(existing, key):
                if key == 'metadata' and isinstance(value, dict):
                    # Update metadata fields individually
                    for meta_key, meta_value in value.items():
                        if hasattr(existing.metadata, meta_key):
                            setattr(existing.metadata, meta_key, meta_value)
                else:
                    setattr(existing, key, value)
        
        # Update timestamps
        existing.updated_at = datetime.utcnow()
        
        # Save updated content
        return repository.save(existing)
    
    def delete_content(self, content_type: str, content_id: str) -> bool:
        """Delete content."""
        repo = self._get_repository(content_type)
        return repo.delete(content_id)
    
    def list_content(self, 
                    content_type: str,
                    status: Optional[str] = None,
                    author_id: Optional[str] = None,
                    limit: int = 100,
                    offset: int = 0) -> List[Content]:
        """List content with filtering."""
        repo = self._get_repository(content_type)
        status_enum = ContentStatus(status) if status else None
        return repo.list(
            status=status_enum,
            author_id=author_id,
            limit=limit,
            offset=offset
        )
    
    def search_content(self, 
                      query: str,
                      content_type: Optional[str] = None,
                      limit: int = 20,
                      offset: int = 0) -> List[Content]:
        """Search across all content types."""
        results = []
        
        if content_type:
            # Search in specific content type
            repo = self._get_repository(content_type)
            return repo.search(query, limit=limit, offset=offset)
        else:
            # Search across all content types
            all_results = {}
            
            # Get all content type directories
            for content_dir in self.storage_base_path.iterdir():
                if content_dir.is_dir():
                    content_type = content_dir.name
                    repo = self._get_repository(content_type)
                    
                    # Search in this content type
                    type_results = repo.search(query, limit=limit+offset)
                    
                    # Add to combined results
                    for result in type_results:
                        all_results[result.id] = result
            
            # Convert to list and sort by relevance (simplified)
            results = list(all_results.values())
            results.sort(key=lambda x: x.created_at, reverse=True)
            
            # Apply offset and limit
            return results[offset:offset+limit]
    
    def publish_content(self, content_type: str, content_id: str) -> Optional[Content]:
        """Publish content."""
        repo = self._get_repository(content_type)
        content = repo.get(content_id)
        
        if not content:
            return None
        
        content.publish()
        return repo.save(content)
    
    def archive_content(self, content_type: str, content_id: str) -> Optional[Content]:
        """Archive content."""
        repo = self._get_repository(content_type)
        content = repo.get(content_id)
        
        if not content:
            return None
        
        content.archive()
        return repo.save(content)
    
    def get_content_stats(self) -> dict:
        """Get content statistics."""
        stats = {
            'total_content': 0,
            'by_type': {},
            'by_status': {},
            'recent_activity': [],
            'version_stats': {
                'total_versions': 0,
                'by_status': {},
                'recent_versions': []
            }
        }
        
        # Initialize counts
        for content_type in ContentType:
            stats['by_type'][content_type.value] = 0
            
        for status in ContentStatus:
            stats['by_status'][status.value] = 0
            stats['version_stats']['by_status'][status.value] = 0
        
        all_content = []
        
        # Collect stats from all repositories
        for content_type, repo in self.repositories.items():
            try:
                items = repo.list()
                stats['by_type'][content_type] = len(items)
                stats['total_content'] += len(items)
                all_content.extend(items)
                
                # Count by status and collect versions
                for item in items:
                    stats['by_status'][item.status.value] = stats['by_status'].get(item.status.value, 0) + 1
                    
                    # Get versions for this content
                    versions = versioning_service.list_versions(item.id)
                    stats['version_stats']['total_versions'] += len(versions)
                    
                    # Count versions by status
                    for version in versions:
                        stats['version_stats']['by_status'][version.status.value] = \
                            stats['version_stats']['by_status'].get(version.status.value, 0) + 1
                
                # Get recent activity (up to 10 per content type)
                stats['recent_activity'].extend([
                    {
                        'id': item.id,
                        'type': content_type,
                        'title': item.metadata.title,
                        'status': item.status.value,
                        'updated_at': item.updated_at.isoformat(),
                        'author': item.author.name,
                        'version_count': len(versioning_service.list_versions(item.id))
                    }
                    for item in sorted(
                        items, 
                        key=lambda x: x.updated_at, 
                        reverse=True
                    )[:10]  # Get 10 most recent per type
                ])
                
            except Exception as e:
                logger.error(f"Error getting stats for {content_type}: {str(e)}")
                continue
        
        # Get recent versions across all content
        all_versions = []
        for content in all_content[:20]:  # Limit to first 20 content items to avoid performance issues
            versions = versioning_service.list_versions(content.id, limit=3)  # Get up to 3 versions per content
            all_versions.extend([
                {
                    'content_id': content.id,
                    'content_title': content.metadata.title,
                    'version_id': version.version_id,
                    'created_at': version.created_at.isoformat(),
                    'created_by': version.created_by,
                    'status': version.status.value,
                    'message': version.message
                }
                for version in versions
            ])
        
        # Sort versions by creation date
        all_versions.sort(key=lambda x: x['created_at'], reverse=True)
        stats['version_stats']['recent_versions'] = all_versions[:20]  # Top 20 versions
        
        # Sort recent activity by date
        stats['recent_activity'].sort(
            key=lambda x: x['updated_at'], 
            reverse=True
        )
        stats['recent_activity'] = stats['recent_activity'][:20]  # Top 20 overall
        
        return stats
