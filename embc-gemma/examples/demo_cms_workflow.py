"""
Demo script showing a complete workflow for the Content Management System.

This script demonstrates:
1. Creating different types of content
2. Managing content versions
3. Publishing content
4. Searching and filtering content
"""

import os
import sys
import time
from typing import Dict, Any, List, Optional
import requests
from pprint import pprint

# Add the project root to the Python path
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

# API configuration
BASE_URL = "http://127.0.0.1:8000/api"
HEADERS = {"Content-Type": "application/json"}

def print_section(title: str, char: str = "="):
    """Print a section header."""
    print("\n" + char * 80)
    print(f" {title} ".center(80, char))
    print(char * 80)

def create_content(content_type: str, data: Dict[str, Any]) -> Dict[str, Any]:
    """Create a new content item."""
    url = f"{BASE_URL}/content/{content_type}"
    response = requests.post(url, json=data, headers=HEADERS)
    response.raise_for_status()
    return response.json()

def get_content(content_type: str, content_id: str) -> Dict[str, Any]:
    """Get a content item by ID."""
    url = f"{BASE_URL}/content/{content_type}/{content_id}"
    response = requests.get(url, headers=HEADERS)
    response.raise_for_status()
    return response.json()

def update_content(content_type: str, content_id: str, updates: Dict[str, Any]) -> Dict[str, Any]:
    """Update a content item."""
    url = f"{BASE_URL}/content/{content_type}/{content_id}"
    response = requests.put(url, json=updates, headers=HEADERS)
    response.raise_for_status()
    return response.json()

def publish_content(content_type: str, content_id: str, published_by: str) -> Dict[str, Any]:
    """Publish a content item."""
    url = f"{BASE_URL}/content/{content_type}/{content_id}/publish"
    data = {
        "published_by": published_by,
        "version_message": "Published via demo script"
    }
    response = requests.post(url, json=data, headers=HEADERS)
    response.raise_for_status()
    return response.json()

def get_versions(content_type: str, content_id: str) -> List[Dict[str, Any]]:
    """Get version history for a content item."""
    url = f"{BASE_URL}/content/{content_type}/{content_id}/versions"
    response = requests.get(url, headers=HEADERS)
    response.raise_for_status()
    return response.json()

def search_content(query: str, content_type: Optional[str] = None) -> List[Dict[str, Any]]:
    """Search for content."""
    url = f"{BASE_URL}/content/search?q={query}"
    if content_type:
        url += f"&content_type={content_type}"
    
    response = requests.get(url, headers=HEADERS)
    response.raise_for_status()
    return response.json()

def demo_blog_post_workflow():
    """Demonstrate blog post workflow."""
    print_section("1. CREATING A BLOG POST")
    
    # Create a blog post
    blog_data = {
        "metadata": {
            "title": "Getting Started with EMBC Gemma",
            "slug": "getting-started-embc-gemma",
            "excerpt": "Learn how to use EMBC Gemma for content management",
            "tags": ["tutorial", "gemma", "cms"]
        },
        "content": "This is the initial content of the blog post.",
        "author": {
            "id": "user123",
            "name": "Demo User",
            "email": "demo@example.com"
        },
        "create_initial_version": True,
        "version_message": "Initial version"
    }
    
    blog_post = create_content("blog_post", blog_data)
    print("✅ Created blog post:")
    pprint(blog_post)
    
    # Update the blog post
    print_section("2. UPDATING THE BLOG POST")
    
    update_data = {
        "updates": {
            "content": "This is the UPDATED content of the blog post with more details.",
            "metadata": {
                "tags": ["tutorial", "gemma", "cms", "updated"]
            }
        },
        "updated_by": "demo_user",
        "create_version": True,
        "version_message": "Added more details to the content"
    }
    
    updated_post = update_content("blog_post", blog_post["id"], update_data)
    print("✅ Updated blog post:")
    print(f"Content: {updated_post['content']}")
    print(f"Tags: {updated_post['metadata']['tags']}")
    
    # Publish the blog post
    print_section("3. PUBLISHING THE BLOG POST")
    
    published = publish_content("blog_post", blog_post["id"], "admin")
    print("✅ Published blog post:")
    print(f"Status: {published['status']}")
    print(f"Published at: {published.get('published_at', 'N/A')}")
    
    # View version history
    print_section("4. VIEWING VERSION HISTORY")
    
    versions = get_versions("blog_post", blog_post["id"])
    print(f"Found {len(versions)} versions:")
    for i, version in enumerate(versions, 1):
        print(f"{i}. {version['message']} - {version['created_at']}")
    
    return blog_post["id"]

def demo_search():
    """Demonstrate search functionality."""
    print_section("SEARCHING CONTENT")
    
    # Create some test content
    test_posts = [
        {
            "metadata": {
                "title": f"Test Post {i}",
                "slug": f"test-post-{i}",
                "excerpt": f"Test post number {i}",
                "tags": ["test", f"tag{i}"]
            },
            "content": f"This is test content for post {i}.",
            "author": {
                "id": "test_user",
                "name": "Test User",
                "email": "test@example.com"
            },
            "create_initial_version": True,
            "version_message": f"Initial version of test post {i}"
        }
        for i in range(1, 4)
    ]
    
    print("Creating test posts...")
    for post in test_posts:
        create_content("blog_post", post)
    
    # Search for content
    print("\nSearching for 'test':")
    results = search_content("test")
    print(f"Found {len(results)} results:")
    for i, result in enumerate(results, 1):
        print(f"{i}. {result['metadata']['title']} (ID: {result['id']})")
    
    # Search by tag
    print("\nSearching for tag 'tag2':")
    results = search_content("tag2")
    print(f"Found {len(results)} results:")
    for i, result in enumerate(results, 1):
        print(f"{i}. {result['metadata']['title']} (Tags: {', '.join(result['metadata']['tags'])})")

def main():
    """Run the demo workflow."""
    try:
        # Check if API is running
        print("Checking API status...")
        response = requests.get(f"{BASE_URL}/health")
        if response.status_code != 200:
            print("❌ API is not running. Please start the server first.")
            print("Run: uvicorn gemma.gm.content.api:app --reload")
            return
        
        print("✅ API is running")
        
        # Run the blog post workflow
        post_id = demo_blog_post_workflow()
        
        # Demo search functionality
        demo_search()
        
        print_section("DEMO COMPLETED SUCCESSFULLY!")
        print(f"\nYou can view the API documentation at: http://127.0.0.1:8000/docs")
        print(f"Or view the created blog post at: http://127.0.0.1:8000/api/content/blog_post/{post_id}")
        
    except requests.exceptions.RequestException as e:
        print(f"❌ Error: {e}")
        if hasattr(e, 'response') and e.response is not None:
            print(f"Response: {e.response.text}")
        print("\nMake sure the API server is running and accessible at http://127.0.0.1:8000")

if __name__ == "__main__":
    main()
