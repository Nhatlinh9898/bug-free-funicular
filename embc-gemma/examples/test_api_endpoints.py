"""
Example script to test the Content Management System API endpoints.

This script demonstrates how to use the API to manage content, including:
- Creating content
- Listing content
- Updating content
- Versioning content
- Publishing content
- Viewing version history
"""
import os
import sys
import requests
import json
from datetime import datetime
from typing import Dict, Any, List, Optional

# Add the project root to the Python path
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

# API configuration
BASE_URL = "http://127.0.0.1:8000/api"
HEADERS = {"Content-Type": "application/json"}

def print_section(title: str):
    """Print a section header."""
    print("\n" + "=" * 60)
    print(f" {title} ".center(60, "="))
    print("=" * 60)

def create_blog_post(title: str, content: str, author_name: str, tags: List[str] = None) -> Dict[str, Any]:
    """Create a new blog post."""
    url = f"{BASE_URL}/content/blog_post"
    
    payload = {
        "metadata": {
            "title": title,
            "slug": title.lower().replace(" ", "-"),
            "excerpt": f"Excerpt for {title}",
            "tags": tags or ["test", "example"]
        },
        "content": content,
        "author": {
            "id": "author_1",
            "name": author_name,
            "email": f"{author_name.lower().replace(' ', '.')}@example.com"
        },
        "create_initial_version": True,
        "version_message": "Initial version"
    }
    
    response = requests.post(url, json=payload, headers=HEADERS)
    response.raise_for_status()
    return response.json()

def list_content(content_type: str = None) -> List[Dict[str, Any]]:
    """List all content, optionally filtered by type."""
    url = f"{BASE_URL}/content"
    if content_type:
        url += f"?content_type={content_type}"
    
    response = requests.get(url, headers=HEADERS)
    response.raise_for_status()
    return response.json()

def update_content(content_type: str, content_id: str, updates: Dict[str, Any], updated_by: str) -> Dict[str, Any]:
    """Update content and create a new version."""
    url = f"{BASE_URL}/content/{content_type}/{content_id}"
    
    payload = {
        "updates": updates,
        "updated_by": updated_by,
        "create_version": True,
        "version_message": f"Updated by {updated_by} at {datetime.utcnow().isoformat()}"
    }
    
    response = requests.put(url, json=payload, headers=HEADERS)
    response.raise_for_status()
    return response.json()

def publish_content(content_type: str, content_id: str, published_by: str) -> Dict[str, Any]:
    """Publish content."""
    url = f"{BASE_URL}/content/{content_type}/{content_id}/publish"
    
    payload = {
        "published_by": published_by,
        "version_message": "Published to production"
    }
    
    response = requests.post(url, json=payload, headers=HEADERS)
    response.raise_for_status()
    return response.json()

def get_content_versions(content_type: str, content_id: str) -> List[Dict[str, Any]]:
    """Get version history for content."""
    url = f"{BASE_URL}/content/{content_type}/{content_id}/versions"
    
    response = requests.get(url, headers=HEADERS)
    response.raise_for_status()
    return response.json()

def main():
    """Main function to demonstrate API usage."""
    try:
        # 1. Create a new blog post
        print_section("1. Creating a New Blog Post")
        post = create_blog_post(
            title="My First Blog Post",
            content="This is the content of my first blog post.",
            author_name="Test User"
        )
        print("Created blog post:")
        print(json.dumps(post, indent=2))
        
        post_id = post["id"]
        
        # 2. List all blog posts
        print_section("2. Listing All Blog Posts")
        posts = list_content("blog_post")
        print(f"Found {len(posts)} blog posts:")
        for i, p in enumerate(posts, 1):
            print(f"{i}. {p['metadata']['title']} (ID: {p['id']})")
        
        # 3. Update the blog post
        print_section("3. Updating the Blog Post")
        updated = update_content(
            content_type="blog_post",
            content_id=post_id,
            updates={"content": "This is the UPDATED content of my first blog post."},
            updated_by="Test User"
        )
        print("Updated blog post:")
        print(f"Content: {updated['content']}")
        
        # 4. Publish the blog post
        print_section("4. Publishing the Blog Post")
        published = publish_content(
            content_type="blog_post",
            content_id=post_id,
            published_by="Admin User"
        )
        print(f"Published status: {published['status']}")
        
        # 5. View version history
        print_section("5. Viewing Version History")
        versions = get_content_versions("blog_post", post_id)
        print(f"Found {len(versions)} versions:")
        for i, version in enumerate(versions, 1):
            print(f"{i}. {version['message']} - {version['created_at']}")
        
    except requests.exceptions.RequestException as e:
        print(f"Error: {e}")
        if hasattr(e, 'response') and e.response is not None:
            print(f"Response: {e.response.text}")

if __name__ == "__main__":
    main()
