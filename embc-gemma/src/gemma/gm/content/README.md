# EMBC Gemma Content Management System

A flexible and extensible content management system for managing various types of content including blog posts, articles, tutorials, and custom pages.

## Features

- **Multiple Content Types**: Support for blog posts, articles, tutorials, and custom detail pages
- **Rich Metadata**: Comprehensive metadata support including SEO fields, tags, and categories
- **Author Management**: Built-in author profiles with social links and avatars
- **Content Workflow**: Draft, published, and archived states with publication scheduling
- **Search & Filtering**: Powerful search and filtering capabilities
- **RESTful API**: Fully-featured API for programmatic access
- **CLI Tool**: Command-line interface for content management
- **Extensible**: Easy to add new content types and custom fields

## Installation

1. Install the required dependencies:

```bash
pip install fastapi uvicorn typer python-multipart
```

2. Create a directory for content storage:

```bash
mkdir -p content_storage
```

## Usage

### Starting the API Server

```bash
uvicorn gemma.gm.content.app:app --reload
```

The API will be available at `http://localhost:8000` with interactive documentation at `http://localhost:8000/api/docs`.

### Using the CLI

The CLI provides a convenient way to manage content from the command line:

```bash
# Create new content
python -m gemma.gm.content.cli create blog_post --title "My First Post" --content "Hello World!" --author "John Doe"

# List content
python -m gemma.gm.content.cli list blog_post

# Get content by ID
python -m gemma.gm.content.cli get blog_post CONTENT_ID

# Publish content
python -m gemma.gm.content.cli publish blog_post CONTENT_ID

# Delete content
python -m gemma.gm.content.cli delete blog_post CONTENT_ID

# Show statistics
python -m gemma.gm.content.cli stats
```

### Available Content Types

1. **Blog Post**
   - For regular blog entries
   - Supports comments and related posts
   - Read time estimation

2. **Article**
   - For long-form, structured content
   - Supports references and versioning
   - Ideal for documentation and research papers

3. **Tutorial**
   - Step-by-step guides
   - Difficulty levels
   - Prerequisites

4. **Detail Page**
   - Custom pages with flexible layouts
   - Custom CSS/JS support
   - Template system

## API Reference

### Content Types

- `GET /api/content/types` - List all available content types

### Content Operations

- `POST /api/content/{content_type}` - Create new content
- `GET /api/content/{content_type}/{content_id}` - Get content by ID
- `PUT /api/content/{content_type}/{content_id}` - Update content
- `DELETE /api/content/{content_type}/{content_id}` - Delete content
- `GET /api/content/{content_type}` - List content with filtering

### Search

- `GET /api/content/search?q=query` - Search across all content

### Publishing

- `POST /api/content/{content_type}/{content_id}/publish` - Publish content

### Statistics

- `GET /api/content/stats` - Get content statistics

## Extending the System

### Adding a New Content Type

1. Create a new model class in `models.py` that inherits from `Content`
2. Add the new type to the `ContentType` enum
3. Update the repository factory to support the new type
4. Add API endpoints if needed

### Custom Fields

Use the `custom_fields` dictionary in `ContentMetadata` to store additional fields:

```python
metadata = ContentMetadata(
    title="My Content",
    slug="my-content",
    custom_fields={
        "custom_field_1": "value1",
        "custom_field_2": 123,
        "custom_field_3": ["item1", "item2"]
    }
)
```

## Examples

### Creating a Blog Post

```python
from gemma.gm.content.models import ContentMetadata, Author, BlogPost
from gemma.gm.content.services import ContentService

# Initialize service
service = ContentService("./content_storage")

# Create metadata
metadata = ContentMetadata(
    title="My First Blog Post",
    slug="my-first-blog-post",
    excerpt="A brief excerpt of the blog post",
    tags=["python", "programming"],
    categories=["tutorials"],
    seo_title="My First Blog Post | EMBC Gemma",
    seo_description="Learn how to create your first blog post with EMBC Gemma"
)

# Create author
author = Author(
    id="john-doe",
    name="John Doe",
    email="john@example.com",
    bio="Python developer and tech enthusiast",
    social_links={
        "twitter": "https://twitter.com/johndoe",
        "github": "https://github.com/johndoe"
    }
)

# Create content
blog_post = service.create_content(
    content_type="blog_post",
    metadata=metadata,
    content="<h1>Welcome to My Blog</h1><p>This is my first blog post!</p>",
    author=author,
    status="draft",
    read_time=5,
    allow_comments=True
)

# Publish the post
published_post = service.publish_content("blog_post", blog_post.id)
```

### Searching for Content

```python
# Search across all content types
results = service.search_content("python tutorial", limit=10)

# Search within a specific content type
python_articles = service.search_content("python", content_type="article")
```

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
