"""
RESTful API for content management.
"""

from typing import List, Optional, Dict, Any, Union
from fastapi import APIRouter, Depends, HTTPException, status, Query
from pydantic import BaseModel, Field
from datetime import datetime
from pathlib import Path
import uuid

from .models import (
    Content, ContentType, ContentStatus, ContentVisibility,
    BlogPost, Article, Tutorial, DetailPage, 
    ContentMetadata, Author, ContentType as CT
)
from .services import ContentService, get_versioning_service

# Create API router
router = APIRouter(
    prefix="/api/content",
    tags=["content"],
    responses={404: {"description": "Not found"}},
)

# Pydantic models for request/response
class AuthorModel(BaseModel):
    id: str
    name: str
    email: Optional[str] = None
    avatar_url: Optional[str] = None
    bio: Optional[str] = None
    social_links: Dict[str, str] = {}

class ContentMetadataModel(BaseModel):
    title: str
    slug: str
    excerpt: Optional[str] = None
    featured_image: Optional[str] = None
    tags: List[str] = []
    categories: List[str] = []
    seo_title: Optional[str] = None
    seo_description: Optional[str] = None
    seo_keywords: List[str] = []
    custom_fields: Dict[str, Any] = {}

class ContentBaseModel(BaseModel):
    content_type: str
    metadata: ContentMetadataModel
    content: str
    author: AuthorModel
    status: str = ContentStatus.DRAFT.value
    visibility: str = ContentVisibility.PUBLIC.value
    language: str = "vi"
    parent_id: Optional[str] = None

class BlogPostCreateModel(ContentBaseModel):
    read_time: Optional[int] = None
    allow_comments: bool = True
    related_posts: List[str] = []

class ArticleCreateModel(ContentBaseModel):
    references: List[Dict[str, str]] = []
    version: str = "1.0"

class TutorialCreateModel(ContentBaseModel):
    difficulty: str = "beginner"
    prerequisites: List[str] = []
    steps: List[Dict[str, Any]] = []

class DetailPageCreateModel(ContentBaseModel):
    template: str = "default"
    show_title: bool = True
    show_author: bool = True
    show_date: bool = True
    custom_css: Optional[str] = None
    custom_js: Optional[str] = None

class ContentResponseModel(ContentBaseModel):
    id: str
    created_at: datetime
    updated_at: datetime
    published_at: Optional[datetime] = None

# Dependencies
def get_content_service() -> ContentService:
    """Get content service instance."""
    # In a real app, you might get this from a dependency injection container
    storage_path = Path("./content_storage")  # Should be configurable
    return ContentService(str(storage_path))

# Helper functions
def content_to_response(content: Content) -> Dict[str, Any]:
    """Convert Content instance to response dictionary."""
    return {
        "id": content.id,
        "content_type": content.content_type,
        "metadata": content.metadata.__dict__,
        "content": content.content,
        "author": content.author.__dict__,
        "status": content.status.value,
        "visibility": content.visibility.value,
        "created_at": content.created_at,
        "updated_at": content.updated_at,
        "published_at": content.published_at,
        "language": content.language,
        "parent_id": content.parent_id,
        # Add type-specific fields
        **getattr(content, "__dict__", {})
    }

# API Endpoints
@router.get("/types", response_model=List[str])
async def list_content_types():
    """List all available content types."""
    return [t.value for t in ContentType]

@router.post("/{content_type}", status_code=status.HTTP_201_CREATED)
async def create_content(
    content_type: str,
    metadata: ContentMetadata,
    content: str = Body(..., embed=True),
    author: Author = Body(...),
    create_initial_version: bool = Body(True, embed=True),
    version_message: Optional[str] = Body(None, embed=True),
    service: ContentService = Depends(get_content_service)
) -> Dict[str, Any]:
    """Create new content."""
    try:
        created = service.create_content(
            content_type=content_type,
            metadata=metadata,
            content=content,
            author=author,
            create_initial_version=create_initial_version,
            version_message=version_message
        )
        return {
            "id": created.id,
            "content_type": created.content_type,
            "created_at": created.created_at.isoformat(),
            "status": created.status.value
        }
    except ValueError as e:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=str(e)
        )

@router.get("/{content_type}/{content_id}")
async def get_content(
    content_type: str,
    content_id: str,
    service: ContentService = Depends(get_content_service)
) -> Dict[str, Any]:
    """Get content by ID."""
    content = service.get_content(content_type, content_id)
    if not content:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Content not found"
        )
    return content.dict()

@router.put("/{content_type}/{content_id}")
async def update_content(
    content_type: str,
    content_id: str,
    updates: Dict[str, Any] = Body(...),
    updated_by: str = Body(..., embed=True),
    create_version: bool = Body(True, embed=True),
    version_message: Optional[str] = Body(None, embed=True),
    service: ContentService = Depends(get_content_service)
) -> Dict[str, Any]:
    """Update content."""
    updated = service.update_content(
        content_type=content_type,
        content_id=content_id,
        updates=updates,
        updated_by=updated_by,
        create_version=create_version,
        version_message=version_message
    )
    if not updated:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Content not found"
        )
    return updated.dict()

@router.delete("/{content_type}/{content_id}", status_code=status.HTTP_204_NO_CONTENT)
async def delete_content(
    content_type: str,
    content_id: str,
    soft_delete: bool = Query(True, description="If true, content will be archived instead of deleted"),
    service: ContentService = Depends(get_content_service)
) -> None:
    """Delete content.
    
    Args:
        content_type: Type of content to delete
        content_id: ID of content to delete
        soft_delete: If True, content will be archived instead of permanently deleted
    """
    if not service.delete_content(content_type, content_id, soft_delete=soft_delete):
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Content not found"
        )

@router.get("/{content_type}", response_model=List[Dict[str, Any]])
async def list_content(
    content_type: str,
    status: Optional[ContentStatus] = None,
    author_id: Optional[str] = None,
    limit: int = Query(10, ge=1, le=100),
    offset: int = Query(0, ge=0),
    service: ContentService = Depends(get_content_service)
) -> List[Dict[str, Any]]:
    """List content with optional filtering."""
    items = service.list_content(
        content_type=content_type,
        status=status,
        author_id=author_id,
        limit=limit,
        offset=offset
    )
    return [item.dict() for item in items]

@router.get("/search", response_model=List[Dict[str, Any]])
async def search_content(
    q: str,
    content_type: Optional[str] = None,
    limit: int = Query(10, ge=1, le=100),
    offset: int = Query(0, ge=0),
    service: ContentService = Depends(get_content_service)
) -> List[Dict[str, Any]]:
    """Search content by query."""
    results = service.search_content(
        query=q,
        content_type=content_type,
        limit=limit,
        offset=offset
    )
    return [content_to_response(item) for item in results]

@router.post("/{content_type}/{content_id}/publish", response_model=Dict[str, Any])
async def publish_content(
    content_type: str,
    content_id: str,
    published_by: str = Body(..., embed=True),
    version_message: Optional[str] = Body(None, embed=True),
    service: ContentService = Depends(get_content_service),
    versioning_service = Depends(get_versioning_service)
) -> Dict[str, Any]:
    """Publish content and create a published version.
    
    Args:
        content_type: Type of content (blog_post, article, etc.)
        content_id: ID of the content to publish
        published_by: ID of the user publishing the content
        version_message: Optional message describing the changes in this version
        
    Returns:
        The published content with version information
    """
    try:
        # 1. Get the current content to validate
        current_content = service.get_content(content_type, content_id)
        if not current_content:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Content not found with ID: {content_id}"
            )
            
        # 2. Validate content before publishing
        validation_errors = []
        
        # 2.1 Check content status
        if current_content.status == ContentStatus.PUBLISHED:
            validation_errors.append("Content is already published")
        elif current_content.status == ContentStatus.ARCHIVED:
            validation_errors.append("Cannot publish archived content")
            
        # 2.2 Validate required fields
        required_fields = [
            ("title", "Title"),
            ("content", "Content"),
            ("slug", "URL Slug")
        ]
        
        for field, display_name in required_fields:
            if not getattr(current_content, field, None):
                validation_errors.append(f"{display_name} is required for publishing")
                
        # 2.3 Validate metadata if exists
        if hasattr(current_content, 'metadata') and current_content.metadata:
            metadata = current_content.metadata
            
            # 2.3.1 Required metadata fields for all content types
            required_metadata = {
                'seo_title': {
                    'max_length': 120,
                    'error_too_long': 'SEO title should be 120 characters or less',
                    'error_missing': 'SEO title is required for publishing'
                },
                'seo_description': {
                    'max_length': 160,
                    'error_too_long': 'SEO description should be 160 characters or less',
                    'error_missing': 'SEO description is required for publishing'
                }
            }
            
            # 2.3.2 Content-type specific metadata requirements
            content_type_metadata = {
                'blog_post': {
                    'featured_image': {
                        'required': True,
                        'error_missing': 'Featured image is required for blog posts',
                        'validate_url': True
                    },
                    'categories': {
                        'required': True,
                        'min_items': 1,
                        'error_missing': 'At least one category is required for blog posts',
                        'error_empty': 'Categories list cannot be empty'
                    }
                },
                'article': {
                    'author': {
                        'required': True,
                        'type': 'object',
                        'fields': {
                            'name': {
                                'required': True,
                                'error_missing': 'Author name is required for articles',
                                'max_length': 100,
                                'error_too_long': 'Author name should be 100 characters or less'
                            },
                            'bio': {
                                'required': True,
                                'error_missing': 'Author bio is required for articles',
                                'max_length': 500,
                                'error_too_long': 'Author bio should be 500 characters or less'
                            },
                            'avatar': {
                                'required': False,
                                'validate_url': True,
                                'error_invalid': 'Author avatar must be a valid URL'
                            },
                            'title': {
                                'required': False,
                                'max_length': 100,
                                'error_too_long': 'Author title should be 100 characters or less'
                            }
                        }
                    },
                    'publication_date': {
                        'required': True,
                        'type': 'datetime',
                        'error_missing': 'Publication date is required for articles',
                        'error_invalid': 'Publication date must be a valid ISO 8601 datetime string'
                    },
                    'reading_time': {
                        'required': True,
                        'type': 'integer',
                        'min_value': 1,
                        'error_missing': 'Reading time is required for articles',
                        'error_invalid': 'Reading time must be a positive integer (in minutes)'
                    },
                    'word_count': {
                        'required': True,
                        'type': 'integer',
                        'min_value': 100,
                        'max_value': 10000,
                        'error_missing': 'Word count is required for articles',
                        'error_too_short': 'Article must be at least 100 words',
                        'error_too_long': 'Article cannot exceed 10,000 words'
                    },
                    'keywords': {
                        'required': True,
                        'type': 'list',
                        'min_items': 3,
                        'max_items': 10,
                        'item_type': 'string',
                        'error_missing': 'Keywords are required for articles',
                        'error_too_few': 'At least 3 keywords are required',
                        'error_too_many': 'Maximum 10 keywords allowed',
                        'error_item_type': 'Keywords must be strings'
                    },
                    'citation_style': {
                        'required': False,
                        'allowed': ['apa', 'mla', 'chicago', 'ieee', 'harvard'],
                        'error_invalid': 'Invalid citation style. Must be one of: apa, mla, chicago, ieee, harvard'
                    },
                    'license': {
                        'required': True,
                        'allowed': ['all-rights-reserved', 'cc-by', 'cc-by-sa', 'cc-by-nd', 'cc-by-nc', 'cc-by-nc-sa', 'cc-by-nc-nd', 'public-domain'],
                        'error_missing': 'License is required for articles',
                        'error_invalid': 'Invalid license type. Must be one of: all-rights-reserved, cc-by, cc-by-sa, cc-by-nd, cc-by-nc, cc-by-nc-sa, cc-by-nc-nd, public-domain'
                    },
                    'peer_reviewed': {
                        'required': False,
                        'type': 'boolean',
                        'error_invalid': 'Peer reviewed must be true or false'
                    },
                    'doi': {
                        'required': False,
                        'pattern': r'^10\\.\\d{4,9}/[-._;()/:A-Z0-9]+$',
                        'error_invalid': 'Invalid DOI format. Must follow the pattern: 10.XXXX/YYYYYY'
                    },
                    'language': {
                        'required': True,
                        'default': 'en',
                        'allowed': ['vi', 'en', 'fr', 'es', 'zh', 'ja', 'ko'],
                        'error_invalid': 'Invalid language code. Must be one of: vi, en, fr, es, zh, ja, ko'
                    },
                    'original_publish_date': {
                        'required': False,
                        'type': 'datetime',
                        'error_invalid': 'Original publish date must be a valid ISO 8601 datetime string'
                    },
                    'canonical_url': {
                        'required': False,
                        'validate_url': True,
                        'error_invalid': 'Canonical URL must be a valid URL'
                    },
                    'featured_image': {
                        'required': True,
                        'validate_url': True,
                        'error_missing': 'Featured image is required for articles',
                        'error_invalid': 'Featured image must be a valid URL or path'
                    },
                    'featured_image_alt': {
                        'required': True,
                        'max_length': 125,
                        'error_missing': 'Featured image alt text is required for accessibility',
                        'error_too_long': 'Alt text should be 125 characters or less'
                    },
                    'featured_image_caption': {
                        'required': False,
                        'max_length': 255,
                        'error_too_long': 'Image caption should be 255 characters or less'
                    },
                    'social_sharing': {
                        'required': False,
                        'type': 'object',
                        'fields': {
                            'title': {
                                'max_length': 100,
                                'error_too_long': 'Social sharing title should be 100 characters or less'
                            },
                            'description': {
                                'max_length': 200,
                                'error_too_long': 'Social sharing description should be 200 characters or less'
                            },
                            'image': {
                                'validate_url': True,
                                'error_invalid': 'Social sharing image must be a valid URL'
                            }
                        }
                    },
                    'references': {
                        'required': True,
                        'min_items': 1,
                        'error_missing': 'At least one reference is required for articles',
                        'error_empty': 'References list cannot be empty',
                        'fields': {
                            'title': {
                                'required': True,
                                'max_length': 500,
                                'error_missing': 'Reference title is required',
                                'error_too_long': 'Reference title should be 500 characters or less'
                            },
                            'url': {
                                'required': False,
                                'validate_url': True,
                                'error_invalid': 'Reference URL must be a valid URL'
                            },
                            'authors': {
                                'required': False,
                                'type': 'list',
                                'item_type': 'string',
                                'error_item_type': 'Authors must be a list of strings'
                            },
                            'publisher': {
                                'required': False,
                                'max_length': 200,
                                'error_too_long': 'Publisher name should be 200 characters or less'
                            },
                            'publication_date': {
                                'required': False,
                                'type': 'date',
                                'error_invalid': 'Publication date must be a valid date (YYYY-MM-DD)'
                            }
                        }
                    }
                },
                'tutorial': {
                    'difficulty': {
                        'required': True,
                        'allowed': ['beginner', 'intermediate', 'advanced'],
                        'error_missing': 'Difficulty level is required for tutorials',
                        'error_invalid': 'Invalid difficulty level. Must be one of: beginner, intermediate, advanced'
                    },
                    'prerequisites': {
                        'required': False,
                        'error_invalid': 'Prerequisites must be a list of strings'
                    }
                }
            }
            
            # 2.3.3 Validate common metadata fields
            for field, rules in required_metadata.items():
                value = metadata.get(field)
                if not value:
                    validation_errors.append(rules['error_missing'])
                elif len(str(value)) > rules['max_length']:
                    validation_errors.append(rules['error_too_long'])
            
            # 2.3.4 Validate content-type specific metadata
            if content_type in content_type_metadata:
                for field, rules in content_type_metadata[content_type].items():
                    value = metadata.get(field)
                    
                    # Check required fields
                    if rules.get('required', False) and not value:
                        validation_errors.append(rules.get('error_missing', f"{field} is required"))
                        continue
                        
                    # Skip further validation if field is not required and not provided
                    if value is None:
                        continue
                        
                    # Validate list fields
                    if isinstance(value, list):
                        if 'min_items' in rules and len(value) < rules['min_items']:
                            validation_errors.append(rules.get('error_empty', f"{field} cannot be empty"))
                    
                    # Validate allowed values
                    if 'allowed' in rules and value not in rules['allowed']:
                        validation_errors.append(rules.get('error_invalid', f"Invalid value for {field}"))
                    
                    # Validate URLs
                    if rules.get('validate_url', False) and not str(value).startswith(('http://', 'https://', '/')):
                        validation_errors.append(f"{field} must be a valid URL or path")
        
        # 2.4 Content-specific validations
        if content_type == 'blog_post':
            if not hasattr(current_content, 'read_time') or not current_content.read_time:
                validation_errors.append("Read time is required for blog posts")
                
            if hasattr(current_content, 'categories') and not current_content.categories:
                validation_errors.append("At least one category is required for blog posts")
                
        elif content_type == 'article':
            if not hasattr(current_content, 'references') or not current_content.references:
                validation_errors.append("References are required for articles")
                
        # 2.5 Validate content length
        if hasattr(current_content, 'content'):
            content_length = len(current_content.content.strip())
            if content_length < 100:
                validation_errors.append("Content is too short (minimum 100 characters)")
            elif content_length > 100000:
                validation_errors.append("Content is too long (maximum 100,000 characters)")
        
        # 2.6 Check for duplicate slugs if needed
        try:
            slug = getattr(current_content, 'slug', '').strip()
            if not slug:
                validation_errors.append("URL slug cannot be empty")
            else:
                # Validate slug format
                import re
                if not re.match(r'^[a-z0-9]+(?:-[a-z0-9]+)*$', slug):
                    validation_errors.append(
                        "URL slug can only contain lowercase letters, numbers, and hyphens"
                    )
                
                # Check for duplicates
                existing = service.get_content_by_field(
                    content_type=content_type,
                    field="slug",
                    value=slug
                )
                if existing and existing.id != content_id:
                    validation_errors.append(f"URL slug '{slug}' is already in use")
        except Exception as e:
            # Log but don't fail on this check
            print(f"Warning: Failed to validate slug: {str(e)}")
            validation_errors.append("Failed to validate URL slug")
        
        # 2.5 Raise all validation errors if any
        if validation_errors:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail={
                    "message": "Content validation failed",
                    "errors": validation_errors
                }
            )
            
        # 3. Update the status to published
        updated = service.update_content(
            content_type=content_type,
            content_id=content_id,
            updates={
                "status": ContentStatus.PUBLISHED,
                "published_at": datetime.utcnow(),
                "published_by": published_by
            },
            updated_by=published_by,
            create_version=True,
            version_message=version_message or "Published"
        )
        
        if not updated:
            raise HTTPException(
                status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
                detail="Failed to update content status"
            )
            
        # 4. Tag the latest version as published
        try:
            versions = versioning_service.list_versions(content_id, limit=1)
            if versions:
                versioning_service.tag_version(
                    content_id=content_id,
                    version_id=versions[0].version_id,
                    tag="published"
                )
                
                # Remove 'published' tag from any other versions
                all_versions = versioning_service.list_versions(content_id)
                for version in all_versions[1:]:  # Skip the first one we just tagged
                    if "published" in (version.tags or []):
                        try:
                            versioning_service.untag_version(
                                content_id=content_id,
                                version_id=version.version_id,
                                tag="published"
                            )
                        except Exception as e:
                            # Log error but don't fail the publish operation
                            print(f"Warning: Failed to untag version {version.version_id}: {str(e)}")
        except Exception as e:
            # Log error but don't fail the publish operation
            print(f"Warning: Version tagging failed: {str(e)}")
        
        # 5. Get the updated content with version info
        content = service.get_content(content_type, content_id)
        if not content:
            raise HTTPException(
                status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
                detail="Failed to retrieve published content"
            )
            
        # 6. Prepare the response
        response = content.dict()
        response["published_version"] = versions[0].version_id if versions else None
        response["published_at"] = content.published_at.isoformat() if content.published_at else None
        response["published_by"] = getattr(content, "published_by", published_by)
        
        return response
        
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Failed to publish content: {str(e)}"
        )

@router.get("/{content_type}/{content_id}/versions", response_model=List[Dict[str, Any]])
async def list_content_versions(
    content_type: str,
    content_id: str,
    limit: int = Query(10, ge=1, le=100),
    offset: int = Query(0, ge=0),
    service: ContentService = Depends(get_content_service),
    versioning_service = Depends(get_versioning_service)
) -> List[Dict[str, Any]]:
    """List all versions of a content item.
    
    Args:
        content_type: Type of content (blog_post, article, etc.)
        content_id: ID of the content
        limit: Maximum number of versions to return (1-100)
        offset: Number of versions to skip for pagination
        
    Returns:
        List of version information dictionaries
    """
    try:
        # Verify content exists
        content = service.get_content(content_type, content_id)
        if not content:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Content not found with ID: {content_id}"
            )
            
        versions = versioning_service.list_versions(content_id, limit=limit, offset=offset)
        return [
            {
                "version_id": v.version_id,
                "content_type": content_type,
                "content_id": content_id,
                "created_at": v.created_at.isoformat(),
                "created_by": v.created_by,
                "status": v.status.value,
                "message": v.message,
                "tags": v.tags,
                "is_published": "published" in (v.tags or [])
            }
            for v in versions
        ]
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Failed to list versions: {str(e)}"
        )

@router.get("/{content_type}/{content_id}/versions/{version_id}", response_model=Dict[str, Any])
async def get_content_version(
    content_type: str,
    content_id: str,
    version_id: str,
    service: ContentService = Depends(get_content_service),
    versioning_service = Depends(get_versioning_service)
) -> Dict[str, Any]:
    """Get a specific version of content.
    
    Args:
        content_type: Type of content (blog_post, article, etc.)
        content_id: ID of the content
        version_id: ID of the version to retrieve
        
    Returns:
        Detailed information about the specific version
    """
    try:
        # Verify content exists
        content = service.get_content(content_type, content_id)
        if not content:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Content not found with ID: {content_id}"
            )
            
        version = versioning_service.get_version(content_id, version_id)
        if not version:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Version not found with ID: {version_id}"
            )
            
        return {
            "version_id": version.version_id,
            "content_id": version.content_id,
            "content_type": content_type,
            "created_at": version.created_at.isoformat(),
            "created_by": version.created_by,
            "status": version.status.value,
            "message": version.message,
            "tags": version.tags or [],
            "is_published": "published" in (version.tags or []),
            "metadata": version.metadata or {},
            "content_data": version.content_data or {}
        }
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Failed to get version: {str(e)}"
        )

@router.post("/{content_type}/{content_id}/versions/{version_id}/restore", response_model=Dict[str, Any])
async def restore_content_version(
    content_type: str,
    content_id: str,
    version_id: str,
    restored_by: str = Body(..., embed=True),
    version_message: Optional[str] = Body(None, embed=True),
    service: ContentService = Depends(get_content_service),
    versioning_service = Depends(get_versioning_service)
) -> Dict[str, Any]:
    """Restore a specific version of content.
    
    Args:
        content_type: Type of content (blog_post, article, etc.)
        content_id: ID of the content to restore
        version_id: ID of the version to restore
        restored_by: ID of the user restoring the version
        version_message: Optional message describing the restore action
        
    Returns:
        The restored content with version information
    """
    try:
        # Verify content exists
        content = service.get_content(content_type, content_id)
        if not content:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Content not found with ID: {content_id}"
            )
            
        # Get the version to restore
        version = versioning_service.get_version(content_id, version_id)
        if not version:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Version not found with ID: {version_id}"
            )
        
        # Determine the content class based on content type
        content_class = {
            'blog_post': BlogPost,
            'article': Article,
            'tutorial': Tutorial,
            'detail_page': DetailPage
        }.get(content_type, Content)
        
        # Restore the version
        restored_content = versioning_service.restore_version(
            content_id, version_id, content_class
        )
        
        if not restored_content:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="Failed to restore content version"
            )
        
        # Update the restored content with new metadata
        restored_content.updated_at = datetime.utcnow()
        restored_content.updated_by = restored_by
        
        # Save the restored content
        repository = service._get_repository(content_type)
        restored = repository.save(restored_content)
        
        # Create a new version for the restore action
        if version_message is None:
            version_message = f"Restored version {version_id}"
            
        service.update_content(
            content_type=content_type,
            content_id=content_id,
            updates=restored.dict(),
            updated_by=restored_by,
            create_version=True,
            version_message=version_message
        )
        
        # Get the updated content with version info
        updated_content = service.get_content(content_type, content_id)
        if not updated_content:
            raise HTTPException(
                status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
                detail="Failed to retrieve restored content"
            )
            
        # Include version information in the response
        versions = versioning_service.list_versions(content_id, limit=1)
        response = updated_content.dict()
        response["restored_from_version"] = version_id
        response["current_version"] = versions[0].version_id if versions else None
        
        return response
        
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Failed to restore version: {str(e)}"
        )
    # Create a new version for the restore action
    versioning_service.create_version(
        restored,
        created_by=restored_by,
        message=f"Restored from version {version_id}",
    )
    
    return restored.dict()

@router.post("/{content_type}/{content_id}/versions/{version_id}/tag", response_model=Dict[str, str])
async def tag_content_version(
    content_type: str,
    content_id: str,
    version_id: str,
    tag: str = Body(..., embed=True)
) -> Dict[str, str]:
    """Add a tag to a content version."""
    success = versioning_service.tag_version(content_id, version_id, tag)
    if not success:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Version not found"
        )
    return {"status": "success", "message": f"Tag '{tag}' added to version {version_id}"}

@router.get("/{content_type}/{content_id}/versions/tag/{tag}", response_model=Dict[str, Any])
async def get_content_version_by_tag(
    content_type: str,
    content_id: str,
    tag: str
) -> Dict[str, Any]:
    """Get a content version by its tag."""
    version = versioning_service.get_version_by_tag(content_id, tag)
    if not version:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No version found with tag '{tag}'"
        )
    return {
        "version_id": version.version_id,
        "content_id": version.content_id,
        "content_type": version.content_type,
        "created_at": version.created_at.isoformat(),
        "created_by": version.created_by,
        "status": version.status.value,
        "message": version.message,
        "tags": version.tags,
        "metadata": version.metadata
    }

@router.get("/stats", response_model=Dict[str, Any])
async def get_content_stats(
    service: ContentService = Depends(get_content_service)
) -> Dict[str, Any]:
    """Get content statistics including versioning information."""
    try:
        stats = service.get_content_stats()
        return {"status": "success", "data": stats}
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=str(e)
        )
