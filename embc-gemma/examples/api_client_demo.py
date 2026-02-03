"""
API Client Demo for EMBC Gemma Content Management System.

This script demonstrates how to use the CMS API client to perform various
operations, including content creation, retrieval, updating, and searching.
"""

import os
import sys
import json
import argparse
from typing import Dict, Any, List, Optional
from enum import Enum

# Add the project root to the Python path
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

class ContentType(Enum):
    """Supported content types."""
    BLOG_POST = "blog_post"
    ARTICLE = "article"
    TUTORIAL = "tutorial"
    DETAIL_PAGE = "detail_page"

class ContentManager:
    """Client for interacting with the Content Management System API."""
    
    def __init__(self, base_url: str = "http://127.0.0.1:8000/api"):
        """Initialize the ContentManager with the API base URL."""
        self.base_url = base_url.rstrip('/')
        self.headers = {"Content-Type": "application/json"}
    
    def _make_request(self, method: str, endpoint: str, **kwargs) -> Dict[str, Any]:
        """Make an HTTP request to the API."""
        url = f"{self.base_url}/{endpoint.lstrip('/')}"
        response = method(url, headers=self.headers, **kwargs)
        response.raise_for_status()
        return response.json()
    
    def create_content(self, content_type: ContentType, data: Dict[str, Any]) -> Dict[str, Any]:
        """Create new content."""
        import requests
        return self._make_request(
            requests.post,
            f"content/{content_type.value}",
            json=data
        )
    
    def get_content(self, content_type: ContentType, content_id: str) -> Dict[str, Any]:
        """Get content by ID."""
        import requests
        return self._make_request(
            requests.get,
            f"content/{content_type.value}/{content_id}"
        )
    
    def update_content(
        self,
        content_type: ContentType,
        content_id: str,
        updates: Dict[str, Any],
        updated_by: str,
        create_version: bool = True
    ) -> Dict[str, Any]:
        """Update existing content."""
        import requests
        data = {
            "updates": updates,
            "updated_by": updated_by,
            "create_version": create_version,
            "version_message": f"Updated by {updated_by} via API client"
        }
        return self._make_request(
            requests.put,
            f"content/{content_type.value}/{content_id}",
            json=data
        )
    
    def delete_content(self, content_type: ContentType, content_id: str) -> bool:
        """Delete content."""
        import requests
        url = f"{self.base_url}/content/{content_type.value}/{content_id}"
        response = requests.delete(url, headers=self.headers)
        return response.status_code == 204
    
    def list_content(
        self,
        content_type: Optional[ContentType] = None,
        page: int = 1,
        page_size: int = 10
    ) -> List[Dict[str, Any]]:
        """List content with pagination."""
        import requests
        params = {"page": page, "page_size": page_size}
        if content_type:
            params["content_type"] = content_type.value
            
        return self._make_request(
            requests.get,
            "content",
            params=params
        )
    
    def publish_content(
        self,
        content_type: ContentType,
        content_id: str,
        published_by: str
    ) -> Dict[str, Any]:
        """Publish content."""
        import requests
        data = {
            "published_by": published_by,
            "version_message": f"Published by {published_by} via API client"
        }
        return self._make_request(
            requests.post,
            f"content/{content_type.value}/{content_id}/publish",
            json=data
        )
    
    def get_versions(
        self,
        content_type: ContentType,
        content_id: str
    ) -> List[Dict[str, Any]]:
        """Get version history for content."""
        import requests
        return self._make_request(
            requests.get,
            f"content/{content_type.value}/{content_id}/versions"
        )
    
    def search_content(
        self,
        query: str,
        content_type: Optional[ContentType] = None,
        tag: Optional[str] = None,
        author: Optional[str] = None
    ) -> List[Dict[str, Any]]:
        """Search content with filters."""
        import requests
        params = {"q": query}
        if content_type:
            params["content_type"] = content_type.value
        if tag:
            params["tag"] = tag
        if author:
            params["author"] = author
            
        return self._make_request(
            requests.get,
            "content/search",
            params=params
        )

def print_section(title: str, char: str = "="):
    """Print a section header."""
    print("\n" + char * 80)
    print(f" {title} ".center(80, char))
    print(char * 80)

def demo_create_blog_post(manager: ContentManager):
    """Demonstrate creating a blog post."""
    print_section("1. CREATING A BLOG POST")
    
    blog_data = {
        "metadata": {
            "title": "API Client Demo: Getting Started with EMBC Gemma",
            "slug": "api-client-demo-embc-gemma",
            "excerpt": "Learn how to use the EMBC Gemma API client",
            "tags": ["api", "demo", "tutorial"]
        },
        "content": "This is a demo blog post created using the API client.",
        "author": {
            "id": "api_demo_user",
            "name": "API Demo User",
            "email": "api.demo@example.com"
        },
        "create_initial_version": True,
        "version_message": "Initial version created via API client"
    }
    
    try:
        result = manager.create_content(ContentType.BLOG_POST, blog_data)
        print("✅ Blog post created successfully!")
        print(f"ID: {result['id']}")
        print(f"Title: {result['metadata']['title']}")
        return result["id"]
    except Exception as e:
        print(f"❌ Error creating blog post: {e}")
        return None

def demo_update_blog_post(manager: ContentManager, post_id: str):
    """Demonstrate updating a blog post."""
    print_section("2. UPDATING A BLOG POST")
    
    updates = {
        "content": "This is the UPDATED content of the demo blog post. "
                  "We've added more details about the API client.",
        "metadata": {
            "title": "UPDATED: API Client Demo - Getting Started with EMBC Gemma",
            "tags": ["api", "demo", "tutorial", "updated"]
        }
    }
    
    try:
        result = manager.update_content(
            ContentType.BLOG_POST,
            post_id,
            updates,
            "api_demo_user"
        )
        print("✅ Blog post updated successfully!")
        print(f"Updated Title: {result['metadata']['title']}")
        print(f"Updated Tags: {', '.join(result['metadata']['tags'])}")
    except Exception as e:
        print(f"❌ Error updating blog post: {e}")

def demo_publish_blog_post(manager: ContentManager, post_id: str):
    """Demonstrate publishing a blog post."""
    print_section("3. PUBLISHING A BLOG POST")
    
    try:
        result = manager.publish_content(
            ContentType.BLOG_POST,
            post_id,
            "api_admin"
        )
        print("✅ Blog post published successfully!")
        print(f"Status: {result['status']}")
        print(f"Published At: {result.get('published_at', 'N/A')}")
    except Exception as e:
        print(f"❌ Error publishing blog post: {e}")

def demo_list_blog_posts(manager: ContentManager):
    """Demonstrate listing blog posts."""
    print_section("4. LISTING BLOG POSTS")
    
    try:
        result = manager.list_content(ContentType.BLOG_POST)
        print(f"Found {len(result)} blog posts:")
        for i, post in enumerate(result, 1):
            print(f"{i}. {post['metadata']['title']} (ID: {post['id']})")
    except Exception as e:
        print(f"❌ Error listing blog posts: {e}")

def demo_search_content(manager: ContentManager):
    """Demonstrate searching content."""
    print_section("5. SEARCHING CONTENT")
    
    try:
        # Search by keyword
        print("\nSearching for 'api':")
        results = manager.search_content("api")
        print(f"Found {len(results)} results:")
        for i, result in enumerate(results, 1):
            print(f"{i}. {result['metadata']['title']} (Type: {result['type']})")
        
        # Search by tag
        print("\nSearching by tag 'demo':")
        results = manager.search_content("", tag="demo")
        print(f"Found {len(results)} results:")
        for i, result in enumerate(results, 1):
            print(f"{i}. {result['metadata']['title']} (Tags: {', '.join(result['metadata']['tags'])})")
            
    except Exception as e:
        print(f"❌ Error searching content: {e}")

def main():
    """Main function to run the API client demo."""
    parser = argparse.ArgumentParser(description='EMBC Gemma API Client Demo')
    parser.add_argument(
        '--base-url',
        default='http://127.0.0.1:8000/api',
        help='Base URL of the API server'
    )
    args = parser.parse_args()
    
    print_section("EMBC GEMMA CONTENT MANAGEMENT SYSTEM - API CLIENT DEMO")
    
    # Initialize the API client
    manager = ContentManager(base_url=args.base_url)
    
    try:
        # Run the demo steps
        post_id = demo_create_blog_post(manager)
        
        if post_id:
            demo_update_blog_post(manager, post_id)
            demo_publish_blog_post(manager, post_id)
        
        demo_list_blog_posts(manager)
        demo_search_content(manager)
        
        print_section("DEMO COMPLETED SUCCESSFULLY!")
        
    except Exception as e:
        print(f"\n❌ An error occurred during the demo: {e}")
        return 1
    
    return 0

if __name__ == "__main__":
    sys.exit(main())
