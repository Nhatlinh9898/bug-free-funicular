"""
Tests for content versioning functionality.
"""
import pytest
from datetime import datetime, timedelta
from gemma.gm.content.models import Content, ContentMetadata, Author, BlogPost
from gemma.gm.content.versioning import (
    VersioningService, 
    ContentVersion, 
    VersionStatus,
    versioning_service
)

@pytest.fixture
def sample_author():
    return Author(
        id="author1",
        name="Test Author",
        email="author@example.com"
    )

@pytest.fixture
def sample_blog_post(sample_author):
    metadata = ContentMetadata(
        title="Test Blog Post",
        slug="test-blog-post",
        excerpt="A test blog post"
    )
    return BlogPost(
        metadata=metadata,
        content="This is a test blog post content",
        author=sample_author
    )

class TestVersioningService:
    def test_create_version(self, sample_blog_post):
        """Test creating a new version of content."""
        version = versioning_service.create_version(
            sample_blog_post,
            created_by="test_user",
            message="Initial version"
        )
        
        assert isinstance(version, ContentVersion)
        assert version.content_id == sample_blog_post.id
        assert version.created_by == "test_user"
        assert version.message == "Initial version"
        assert version.status == VersionStatus.DRAFT
        
        # Verify the version can be retrieved
        retrieved = versioning_service.get_version(
            sample_blog_post.id, 
            version.version_id
        )
        assert retrieved is not None
        assert retrieved.version_id == version.version_id

    def test_list_versions(self, sample_blog_post):
        """Test listing versions of content."""
        # Create multiple versions
        versions = []
        for i in range(3):
            sample_blog_post.content = f"Updated content {i}"
            version = versioning_service.create_version(
                sample_blog_post,
                created_by=f"user_{i}",
                message=f"Update {i}"
            )
            versions.append(version)
        
        # List versions
        all_versions = versioning_service.list_versions(sample_blog_post.id)
        assert len(all_versions) == 3
        
        # Verify order (newest first)
        assert all_versions[0].version_id == versions[-1].version_id
        assert all_versions[-1].version_id == versions[0].version_id

    def test_restore_version(self, sample_blog_post):
        """Test restoring a previous version."""
        # Create initial version
        v1 = versioning_service.create_version(
            sample_blog_post,
            created_by="user1",
            message="Initial version"
        )
        
        # Update content and create new version
        sample_blog_post.content = "Updated content"
        v2 = versioning_service.create_version(
            sample_blog_post,
            created_by="user1",
            message="Update content"
        )
        
        # Restore to first version
        restored = versioning_service.restore_version(
            sample_blog_post.id,
            v1.version_id,
            BlogPost
        )
        
        assert restored.content == v1.content_data["content"]
        assert restored.updated_at > sample_blog_post.updated_at

    def test_tag_version(self, sample_blog_post):
        """Test tagging a version."""
        version = versioning_service.create_version(
            sample_blog_post,
            created_by="user1",
            message="Version to tag"
        )
        
        # Add tag
        versioning_service.tag_version(
            sample_blog_post.id,
            version.version_id,
            "release-1.0"
        )
        
        # Get by tag
        tagged = versioning_service.get_version_by_tag(
            sample_blog_post.id,
            "release-1.0"
        )
        
        assert tagged is not None
        assert tagged.version_id == version.version_id
        assert "release-1.0" in tagged.tags

    def test_delete_version(self, sample_blog_post):
        """Test deleting a version."""
        version = versioning_service.create_version(
            sample_blog_post,
            created_by="user1",
            message="Version to delete"
        )
        
        # Delete the version
        versioning_service.delete_version(sample_blog_post.id, version.version_id)
        
        # Verify it's gone
        deleted = versioning_service.get_version(
            sample_blog_post.id, 
            version.version_id
        )
        assert deleted is None

    def test_version_status(self, sample_blog_post):
        """Test version status management."""
        version = versioning_service.create_version(
            sample_blog_post,
            created_by="user1",
            message="Test status"
        )
        
        # Update status
        version.status = VersionStatus.PUBLISHED
        versioning_service._save_version(version)
        
        # Verify status was saved
        updated = versioning_service.get_version(
            sample_blog_post.id,
            version.version_id
        )
        assert updated.status == VersionStatus.PUBLISHED
