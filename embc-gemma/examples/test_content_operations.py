"""
Test script for content management operations.

This script provides a command-line interface to test various content management
operations including creating, reading, updating, and deleting content.
"""

import sys
import json
import requests
from typing import Dict, Any, List, Optional
from enum import Enum

# API configuration
BASE_URL = "http://127.0.0.1:8000/api"
HEADERS = {"Content-Type": "application/json"}

class ContentType(Enum):
    BLOG_POST = "blog_post"
    ARTICLE = "article"
    TUTORIAL = "tutorial"
    DETAIL_PAGE = "detail_page"

class ContentManager:
    """Class to handle content management operations."""
    
    @staticmethod
    def create_content(content_type: ContentType, data: Dict[str, Any]) -> Dict[str, Any]:
        """Create new content."""
        url = f"{BASE_URL}/content/{content_type.value}"
        response = requests.post(url, json=data, headers=HEADERS)
        response.raise_for_status()
        return response.json()
    
    @staticmethod
    def get_content(content_type: ContentType, content_id: str) -> Dict[str, Any]:
        """Get content by ID."""
        url = f"{BASE_URL}/content/{content_type.value}/{content_id}"
        response = requests.get(url, headers=HEADERS)
        response.raise_for_status()
        return response.json()
    
    @staticmethod
    def update_content(
        content_type: ContentType,
        content_id: str,
        updates: Dict[str, Any],
        updated_by: str,
        create_version: bool = True
    ) -> Dict[str, Any]:
        """Update existing content."""
        url = f"{BASE_URL}/content/{content_type.value}/{content_id}"
        data = {
            "updates": updates,
            "updated_by": updated_by,
            "create_version": create_version,
            "version_message": f"Updated by {updated_by} at {get_current_timestamp()}"
        }
        response = requests.put(url, json=data, headers=HEADERS)
        response.raise_for_status()
        return response.json()
    
    @staticmethod
    def delete_content(content_type: ContentType, content_id: str) -> bool:
        """Delete content."""
        url = f"{BASE_URL}/content/{content_type.value}/{content_id}"
        response = requests.delete(url, headers=HEADERS)
        return response.status_code == 204
    
    @staticmethod
    def list_content(
        content_type: Optional[ContentType] = None,
        page: int = 1,
        page_size: int = 10
    ) -> List[Dict[str, Any]]:
        """List content with pagination."""
        url = f"{BASE_URL}/content?page={page}&page_size={page_size}"
        if content_type:
            url += f"&content_type={content_type.value}"
        
        response = requests.get(url, headers=HEADERS)
        response.raise_for_status()
        return response.json()
    
    @staticmethod
    def publish_content(
        content_type: ContentType,
        content_id: str,
        published_by: str
    ) -> Dict[str, Any]:
        """Publish content."""
        url = f"{BASE_URL}/content/{content_type.value}/{content_id}/publish"
        data = {
            "published_by": published_by,
            "version_message": f"Published by {published_by} at {get_current_timestamp()}"
        }
        response = requests.post(url, json=data, headers=HEADERS)
        response.raise_for_status()
        return response.json()
    
    @staticmethod
    def get_versions(
        content_type: ContentType,
        content_id: str
    ) -> List[Dict[str, Any]]:
        """Get version history for content."""
        url = f"{BASE_URL}/content/{content_type.value}/{content_id}/versions"
        response = requests.get(url, headers=HEADERS)
        response.raise_for_status()
        return response.json()
    
    @staticmethod
    def search_content(
        query: str,
        content_type: Optional[ContentType] = None,
        tag: Optional[str] = None,
        author: Optional[str] = None
    ) -> List[Dict[str, Any]]:
        """Search content with filters."""
        params = {"q": query}
        if content_type:
            params["content_type"] = content_type.value
        if tag:
            params["tag"] = tag
        if author:
            params["author"] = author
            
        url = f"{BASE_URL}/content/search"
        response = requests.get(url, params=params, headers=HEADERS)
        response.raise_for_status()
        return response.json()

def get_current_timestamp() -> str:
    """Get current timestamp in ISO format."""
    from datetime import datetime
    return datetime.utcnow().isoformat()

def print_json(data: Any):
    """Print data as formatted JSON."""
    print(json.dumps(data, indent=2, ensure_ascii=False))

def test_create_blog_post():
    """Test creating a blog post."""
    print("\n=== Testing Blog Post Creation ===")
    
    data = {
        "metadata": {
            "title": "Test Blog Post",
            "slug": "test-blog-post",
            "excerpt": "This is a test blog post",
            "tags": ["test", "demo"]
        },
        "content": "This is the content of the test blog post.",
        "author": {
            "id": "user123",
            "name": "Test User",
            "email": "test@example.com"
        },
        "create_initial_version": True,
        "version_message": "Initial version"
    }
    
    try:
        result = ContentManager.create_content(ContentType.BLOG_POST, data)
        print("✅ Blog post created successfully!")
        print("Blog Post ID:", result["id"])
        return result["id"]
    except Exception as e:
        print(f"❌ Error creating blog post: {e}")
        return None

def test_get_blog_post(post_id: str):
    """Test getting a blog post by ID."""
    print("\n=== Testing Blog Post Retrieval ===")
    
    try:
        result = ContentManager.get_content(ContentType.BLOG_POST, post_id)
        print("✅ Blog post retrieved successfully!")
        print("Title:", result["metadata"]["title"])
        print("Content:", result["content"][:50] + "...")
    except Exception as e:
        print(f"❌ Error retrieving blog post: {e}")

def test_update_blog_post(post_id: str):
    """Test updating a blog post."""
    print("\n=== Testing Blog Post Update ===")
    
    updates = {
        "content": "This is the UPDATED content of the test blog post.",
        "metadata": {
            "title": "UPDATED: Test Blog Post",
            "tags": ["test", "demo", "updated"]
        }
    }
    
    try:
        result = ContentManager.update_content(
            ContentType.BLOG_POST,
            post_id,
            updates,
            "test_user"
        )
        print("✅ Blog post updated successfully!")
        print("Updated Title:", result["metadata"]["title"])
        print("Updated Tags:", result["metadata"]["tags"])
    except Exception as e:
        print(f"❌ Error updating blog post: {e}")

def test_publish_blog_post(post_id: str):
    """Test publishing a blog post."""
    print("\n=== Testing Blog Post Publishing ===")
    
    try:
        result = ContentManager.publish_content(
            ContentType.BLOG_POST,
            post_id,
            "admin"
        )
        print("✅ Blog post published successfully!")
        print("Status:", result["status"])
        print("Published At:", result.get("published_at", "N/A"))
    except Exception as e:
        print(f"❌ Error publishing blog post: {e}")

def test_list_blog_posts():
    """Test listing blog posts."""
    print("\n=== Testing Blog Post Listing ===")
    
    try:
        result = ContentManager.list_content(ContentType.BLOG_POST)
        print(f"✅ Found {len(result)} blog posts:")
        for i, post in enumerate(result, 1):
            print(f"{i}. {post['metadata']['title']} (ID: {post['id']})")
    except Exception as e:
        print(f"❌ Error listing blog posts: {e}")

def test_search_content():
    """Test content search functionality."""
    print("\n=== Testing Content Search ===")
    
    try:
        # Search by keyword
        print("\nSearching for 'test':")
        results = ContentManager.search_content("test")
        print(f"Found {len(results)} results:")
        for i, result in enumerate(results, 1):
            print(f"{i}. {result['metadata']['title']} (Type: {result['type']})")
        
        # Search by tag
        print("\nSearching by tag 'demo':")
        results = ContentManager.search_content("", tag="demo")
        print(f"Found {len(results)} results:")
        for i, result in enumerate(results, 1):
            print(f"{i}. {result['metadata']['title']} (Tags: {', '.join(result['metadata']['tags'])})")
            
    except Exception as e:
        print(f"❌ Error searching content: {e}")

def main():
    """Main function to run all tests."""
    print("=== Starting Content Management System Tests ===")
    
    # Run tests
    post_id = test_create_blog_post()
    
    if post_id:
        test_get_blog_post(post_id)
        test_update_blog_post(post_id)
        test_publish_blog_post(post_id)
    
    test_list_blog_posts()
    test_search_content()
    
    print("\n=== Test Completed ===")

if __name__ == "__main__":
    main()
