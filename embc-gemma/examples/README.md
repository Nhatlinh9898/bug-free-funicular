# EMBC Gemma - Content Management System Examples

This directory contains example scripts to demonstrate the functionality of the EMBC Gemma Content Management System.

## Available Examples

### 1. `check_api.py`
A utility script to check if the API server is running and list all available endpoints.

**Usage:**
```bash
python examples/check_api.py
```

### 2. `test_api_endpoints.py`
A comprehensive example demonstrating basic API operations including creating, updating, publishing content, and viewing version history.

**Usage:**
```bash
python examples/test_api_endpoints.py
```

### 3. `demo_cms_workflow.py`
An end-to-end demonstration of the content management workflow, including creating test data and demonstrating search functionality.

**Usage:**
```bash
python examples/demo_cms_workflow.py
```

### 4. `test_content_operations.py`
A script with a comprehensive test suite for content management operations, including:
- Content creation
- Retrieval
- Updating
- Publishing
- Listing
- Searching

**Usage:**
```bash
python examples/test_content_operations.py
```

## Prerequisites

1. Python 3.11 or higher
2. Required Python packages (install with `pip install -r requirements.txt`)
3. The API server must be running (see main README for setup instructions)

## Running the Examples

1. Start the API server in one terminal:
   ```bash
   # Activate virtual environment
   .\.venv\Scripts\Activate
   
   # Start the server
   uvicorn gemma.gm.content.api:app --reload
   ```

2. In another terminal, run any of the example scripts:
   ```bash
   # Activate virtual environment
   .\.venv\Scripts\Activate
   
   # Run an example
   python examples/test_content_operations.py
   ```

## Expected Output

Each script will output the results of its operations to the console. For example, running `test_content_operations.py` will show:

```
=== Starting Content Management System Tests ===

=== Testing Blog Post Creation ===
✅ Blog post created successfully!
Blog Post ID: abc123-xyz-456

=== Testing Blog Post Retrieval ===
✅ Blog post retrieved successfully!
Title: Test Blog Post
Content: This is the content of the test blog post...

=== Testing Blog Post Update ===
✅ Blog post updated successfully!
Updated Title: UPDATED: Test Blog Post
Updated Tags: ['test', 'demo', 'updated']

=== Testing Blog Post Publishing ===
✅ Blog post published successfully!
Status: published
Published At: 2025-06-13T12:34:56.789Z

=== Testing Blog Post Listing ===
✅ Found 5 blog posts:
1. UPDATED: Test Blog Post (ID: abc123-xyz-456)
2. Getting Started with EMBC Gemma (ID: def456-uvw-789)
...

=== Testing Content Search ===

Searching for 'test':
Found 3 results:
1. UPDATED: Test Blog Post (Type: blog_post)
2. Test Article (Type: article)
3. Testing 123 (Type: blog_post)

Searching by tag 'demo':
Found 2 results:
1. UPDATED: Test Blog Post (Tags: test, demo, updated)
2. Demo Tutorial (Tags: tutorial, demo)

=== Test Completed ===
```

## Troubleshooting

1. **API Connection Errors**:
   - Make sure the API server is running
   - Check that the `BASE_URL` in the script matches your API server URL

2. **Authentication Errors**:
   - Some endpoints may require authentication
   - Make sure to include any required API keys or tokens

3. **Dependency Errors**:
   - Make sure all required packages are installed
   - Run `pip install -r requirements.txt`

## License

This project is licensed under the MIT License - see the [LICENSE](../LICENSE) file for details.
