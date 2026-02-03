"""
Example script to test content versioning functionality.
"""
import sys
import os
from datetime import datetime

# Add the project root to the Python path
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

from gemma.gm.content.models import ContentMetadata, Author, BlogPost
from gemma.gm.content.versioning import versioning_service, VersionStatus

def print_header(text):
    """Print a formatted header."""
    print("\n" + "=" * 50)
    print(f" {text} ".center(50, "="))
    print("=" * 50)

def test_versioning():
    """Test the versioning functionality."""
    # Create a sample author
    author = Author(
        id="test_author_1",
        name="Test Author",
        email="author@example.com"
    )
    
    # Create a sample blog post
    metadata = ContentMetadata(
        title="My First Blog Post",
        slug="my-first-blog-post",
        excerpt="This is my first blog post"
    )
    
    post = BlogPost(
        metadata=metadata,
        content="This is the initial content of my blog post.",
        author=author
    )
    
    print_header("1. Created initial blog post")
    print(f"Post ID: {post.id}")
    print(f"Content: {post.content}")
    
    # Create first version
    version1 = versioning_service.create_version(
        post,
        created_by=author.id,
        message="Initial version"
    )
    
    print_header("2. Created first version")
    print(f"Version ID: {version1.version_id}")
    print(f"Created by: {version1.created_by}")
    print(f"Message: {version1.message}")
    
    # Update the content and create a new version
    post.content = "This is the updated content of my blog post."
    version2 = versioning_service.create_version(
        post,
        created_by=author.id,
        message="Updated content"
    )
    
    print_header("3. Created second version after update")
    print(f"Version ID: {version2.version_id}")
    print(f"New content: {post.content}")
    
    # Tag the version
    versioning_service.tag_version(
        post.id,
        version2.version_id,
        "first-update"
    )
    
    # List all versions
    versions = versioning_service.list_versions(post.id)
    print_header("4. All versions")
    for i, v in enumerate(versions, 1):
        print(f"{i}. {v.version_id} - {v.message} - {v.created_at}")
    
    # Get version by tag
    tagged_version = versioning_service.get_version_by_tag(
        post.id,
        "first-update"
    )
    
    print_header("5. Version retrieved by tag")
    print(f"Tagged version ID: {tagged_version.version_id}")
    print(f"Tags: {', '.join(tagged_version.tags)}")
    
    # Restore first version
    print_header("6. Restoring to first version")
    restored = versioning_service.restore_version(
        post.id,
        version1.version_id,
        BlogPost
    )
    
    print(f"Restored content: {restored.content}")
    
    # Verify the content was restored
    assert restored.content == version1.content_data["content"]
    print("✓ Content successfully restored to first version")
    
    print_header("Test completed successfully!")

if __name__ == "__main__":
    test_versioning()
