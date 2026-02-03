"""
Content models for the EMBC Gemma Content Management System.
"""

from dataclasses import dataclass, field, asdict
from datetime import datetime
from typing import List, Dict, Optional, Any, Union
from enum import Enum
import uuid
import json

class ContentStatus(str, Enum):
    """Publication status of content."""
    DRAFT = "draft"
    PUBLISHED = "published"
    ARCHIVED = "archived"
    SCHEDULED = "scheduled"

class ContentVisibility(str, Enum):
    """Visibility options for content."""
    PUBLIC = "public"
    PRIVATE = "private"
    PASSWORD_PROTECTED = "password_protected"
    MEMBERS_ONLY = "members_only"

@dataclass
class Author:
    """Author information for content."""
    id: str
    name: str
    email: Optional[str] = None
    avatar_url: Optional[str] = None
    bio: Optional[str] = None
    social_links: Dict[str, str] = field(default_factory=dict)
    
    def to_dict(self) -> Dict[str, Any]:
        """Convert author to dictionary."""
        return asdict(self)
    
    @classmethod
    def from_dict(cls, data: Dict[str, Any]) -> 'Author':
        """Create Author from dictionary."""
        return cls(**data)

@dataclass
class ContentMetadata:
    """Metadata for content items."""
    title: str
    slug: str
    excerpt: Optional[str] = None
    featured_image: Optional[str] = None
    tags: List[str] = field(default_factory=list)
    categories: List[str] = field(default_factory=list)
    seo_title: Optional[str] = None
    seo_description: Optional[str] = None
    seo_keywords: List[str] = field(default_factory=list)
    custom_fields: Dict[str, Any] = field(default_factory=dict)
    
    def to_dict(self) -> Dict[str, Any]:
        """Convert metadata to dictionary."""
        return asdict(self)
    
    @classmethod
    def from_dict(cls, data: Dict[str, Any]) -> 'ContentMetadata':
        """Create ContentMetadata from dictionary."""
        return cls(**data)

@dataclass
class Content:
    """Base content model for all content types."""
    content_type: str
    metadata: ContentMetadata
    content: str
    author: Author
    status: ContentStatus = ContentStatus.DRAFT
    visibility: ContentVisibility = ContentVisibility.PUBLIC
    created_at: datetime = field(default_factory=datetime.utcnow)
    updated_at: datetime = field(default_factory=datetime.utcnow)
    published_at: Optional[datetime] = None
    id: str = field(default_factory=lambda: str(uuid.uuid4()))
    parent_id: Optional[str] = None
    language: str = "vi"
    
    def to_dict(self) -> Dict[str, Any]:
        """Convert content to dictionary."""
        data = asdict(self)
        # Convert datetime objects to ISO format strings
        for field in ['created_at', 'updated_at', 'published_at']:
            if data[field]:
                data[field] = data[field].isoformat()
        data['metadata'] = self.metadata.to_dict()
        data['author'] = self.author.to_dict()
        data['status'] = self.status.value
        data['visibility'] = self.visibility.value
        return data
    
    @classmethod
    def from_dict(cls, data: Dict[str, Any]) -> 'Content':
        """Create Content from dictionary."""
        # Handle datetime strings
        for field in ['created_at', 'updated_at', 'published_at']:
            if field in data and isinstance(data[field], str):
                data[field] = datetime.fromisoformat(data[field])
        
        # Create nested objects
        data['metadata'] = ContentMetadata.from_dict(data['metadata'])
        data['author'] = Author.from_dict(data['author'])
        data['status'] = ContentStatus(data['status'])
        data['visibility'] = ContentVisibility(data['visibility'])
        
        return cls(**data)
    
    def publish(self) -> None:
        """Publish the content."""
        self.status = ContentStatus.PUBLISHED
        if not self.published_at:
            self.published_at = datetime.utcnow()
        self.updated_at = datetime.utcnow()
    
    def archive(self) -> None:
        """Archive the content."""
        self.status = ContentStatus.ARCHIVED
        self.updated_at = datetime.utcnow()
    
    def update_content(self, new_content: str) -> None:
        """Update the content and refresh timestamps."""
        self.content = new_content
        self.updated_at = datetime.utcnow()

# Specific content types
@dataclass
class BlogPost(Content):
    """Blog post content type."""
    content_type: str = "blog_post"
    read_time: Optional[int] = None  # in minutes
    allow_comments: bool = True
    related_posts: List[str] = field(default_factory=list)

@dataclass
class Article(Content):
    """Article content type."""
    content_type: str = "article"
    references: List[Dict[str, str]] = field(default_factory=list)
    version: str = "1.0"
    
    def add_reference(self, title: str, url: str, author: Optional[str] = None) -> None:
        """Add a reference to the article."""
        self.references.append({
            'title': title,
            'url': url,
            'author': author
        })
        self.updated_at = datetime.utcnow()

@dataclass
class Tutorial(Content):
    """Tutorial content type."""
    content_type: str = "tutorial"
    difficulty: str = "beginner"  # beginner, intermediate, advanced
    prerequisites: List[str] = field(default_factory=list)
    steps: List[Dict[str, Any]] = field(default_factory=list)
    
    def add_step(self, title: str, content: str, order: int) -> None:
        """Add a step to the tutorial."""
        self.steps.append({
            'id': str(uuid.uuid4()),
            'title': title,
            'content': content,
            'order': order
        })
        self.updated_at = datetime.utcnow()

@dataclass
class DetailPage(Content):
    """Detail page content type."""
    content_type: str = "detail_page"
    template: str = "default"
    show_title: bool = True
    show_author: bool = True
    show_date: bool = True
    custom_css: Optional[str] = None
    custom_js: Optional[str] = None

# Type alias for all content types
ContentType = Union[Content, BlogPost, Article, Tutorial, DetailPage]
