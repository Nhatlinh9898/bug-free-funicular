"""
Integration tests for the Content Management System.

This test suite verifies the end-to-end functionality of the CMS,
including content creation, versioning, publishing, and search.
"""

import os
import sys
import unittest
import json
from datetime import datetime, timedelta
from typing import Dict, Any, List, Optional

# Add the project root to the Python path
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

# Import the ContentManager from our example
from examples.test_content_operations import ContentManager, ContentType

class TestContentManagementSystem(unittest.TestCase):
    """Test suite for the Content Management System."""
    
    @classmethod
    def setUpClass(cls):
        """Set up test data before any tests run."""
        cls.manager = ContentManager
        cls.test_posts = []
        
        # Create test content
        cls.test_author = {
            "id": "test_user_123",
            "name": "Test User",
            "email": "test@example.com"
        }
    
    def test_01_create_blog_post(self):
        """Test creating a new blog post."""
        test_data = {
            "metadata": {
                "title": "Integration Test Blog Post",
                "slug": "integration-test-blog-post",
                "excerpt": "This is a test blog post for integration testing",
                "tags": ["test", "integration", "blog"]
            },
            "content": "This is the content of the integration test blog post.",
            "author": self.test_author,
            "create_initial_version": True,
            "version_message": "Initial version for testing"
        }
        
        # Create the post
        result = self.manager.create_content(ContentType.BLOG_POST, test_data)
        
        # Store the created post ID for later tests
        self.test_posts.append(result["id"])
        
        # Verify the response
        self.assertIn("id", result)
        self.assertEqual(result["metadata"]["title"], test_data["metadata"]["title"])
        self.assertEqual(result["content"], test_data["content"])
        self.assertEqual(result["status"], "draft")
        
        print("✅ test_01_create_blog_post: PASSED")
        return result["id"]
    
    def test_02_retrieve_blog_post(self):
        """Test retrieving a blog post by ID."""
        if not self.test_posts:
            self.skipTest("No test posts available")
            
        post_id = self.test_posts[0]
        result = self.manager.get_content(ContentType.BLOG_POST, post_id)
        
        # Verify the response
        self.assertEqual(result["id"], post_id)
        self.assertEqual(result["metadata"]["title"], "Integration Test Blog Post")
        
        print("✅ test_02_retrieve_blog_post: PASSED")
    
    def test_03_update_blog_post(self):
        """Test updating a blog post and versioning."""
        if not self.test_posts:
            self.skipTest("No test posts available")
            
        post_id = self.test_posts[0]
        
        # Get current version count
        versions_before = self.manager.get_versions(ContentType.BLOG_POST, post_id)
        
        # Update the post
        updates = {
            "content": "This is the UPDATED content for the test blog post.",
            "metadata": {
                "title": "UPDATED: Integration Test Blog Post",
                "tags": ["test", "integration", "blog", "updated"]
            }
        }
        
        result = self.manager.update_content(
            ContentType.BLOG_POST,
            post_id,
            updates,
            "test_user",
            create_version=True
        )
        
        # Get updated version count
        versions_after = self.manager.get_versions(ContentType.BLOG_POST, post_id)
        
        # Verify the update
        self.assertEqual(result["content"], updates["content"])
        self.assertEqual(result["metadata"]["title"], updates["metadata"]["title"])
        self.assertEqual(len(versions_after), len(versions_before) + 1)
        
        print("✅ test_03_update_blog_post: PASSED")
    
    def test_04_publish_blog_post(self):
        """Test publishing a blog post."""
        if not self.test_posts:
            self.skipTest("No test posts available")
            
        post_id = self.test_posts[0]
        
        # Publish the post
        result = self.manager.publish_content(
            ContentType.BLOG_POST,
            post_id,
            "admin_user"
        )
        
        # Verify the publication
        self.assertEqual(result["status"], "published")
        self.assertIn("published_at", result)
        
        # Get the post to verify status
        post = self.manager.get_content(ContentType.BLOG_POST, post_id)
        self.assertEqual(post["status"], "published")
        
        print("✅ test_04_publish_blog_post: PASSED")
    
    def test_05_version_history(self):
        """Test version history functionality."""
        if not self.test_posts:
            self.skipTest("No test posts available")
            
        post_id = self.test_posts[0]
        
        # Get version history
        versions = self.manager.get_versions(ContentType.BLOG_POST, post_id)
        
        # Verify we have at least 2 versions (create + update)
        self.assertGreaterEqual(len(versions), 2)
        
        # Verify version order (newest first)
        if len(versions) > 1:
            first_version = versions[0]
            second_version = versions[1]
            self.assertGreaterEqual(
                datetime.fromisoformat(first_version["created_at"]),
                datetime.fromisoformat(second_version["created_at"])
            )
        
        print("✅ test_05_version_history: PASSED")
    
    def test_06_search_content(self):
        """Test content search functionality."""
        if not self.test_posts:
            self.skipTest("No test posts available")
        
        # Search by keyword
        results = self.manager.search_content("integration")
        self.assertGreaterEqual(len(results), 1)
        
        # Search by tag
        results = self.manager.search_content("", tag="blog")
        self.assertGreaterEqual(len(results), 1)
        
        # Verify our test post is in the results
        post_ids = [post["id"] for post in results]
        self.assertIn(self.test_posts[0], post_ids)
        
        print("✅ test_06_search_content: PASSED")
    
    def test_07_list_content(self):
        """Test listing content with pagination."""
        results = self.manager.list_content(ContentType.BLOG_POST, page=1, page_size=10)
        
        # Verify we get a list of posts
        self.assertIsInstance(results, list)
        
        # If we have test posts, verify they're in the list
        if self.test_posts:
            post_ids = [post["id"] for post in results]
            for test_post_id in self.test_posts:
                self.assertIn(test_post_id, post_ids)
        
        print("✅ test_07_list_content: PASSED")
    
    @classmethod
    def tearDownClass(cls):
        """Clean up test data after all tests have run."""
        # In a real test environment, you might want to clean up test data
        pass

if __name__ == "__main__":
    unittest.main(verbosity=2)
