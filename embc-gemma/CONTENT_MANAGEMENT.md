# EMBC Gemma - Content Management System

A comprehensive content management system for managing various types of content including blog posts, articles, tutorials, and detail pages with full versioning support.

## Features

- **Content Types**: Support for multiple content types (Blog Posts, Articles, Tutorials, Detail Pages)
- **Versioning**: Full version control for all content with history tracking
- **RESTful API**: Built with FastAPI for easy integration
- **CLI Tools**: Command-line interface for content management
- **Search & Filtering**: Advanced search and filtering capabilities
- **SEO Support**: Built-in SEO optimization features
- **Multi-language**: Support for multiple languages

## Prerequisites

- Python 3.11 or higher
- pip (Python package manager)
- Git (for version control)

## Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd embc-gemma
```

### 2. Set Up Virtual Environment (Recommended)

On Windows:
```bash
# Create virtual environment
python -m venv .venv

# Activate virtual environment
.\\.venv\Scripts\Activate.ps1
```

On macOS/Linux:
```bash
# Create virtual environment
python3 -m venv .venv

# Activate virtual environment
source .venv/bin/activate
```

### 3. Install Dependencies

```bash
pip install -r requirements.txt
```

### 4. Run the Setup Script (Windows)

```powershell
# Run PowerShell as Administrator if needed
Set-ExecutionPolicy RemoteSigned -Scope CurrentUser
.\setup.ps1
```

## Running the Application

### Start the API Server

```bash
uvicorn gemma.gm.content.api:app --reload
```

The API will be available at `http://127.0.0.1:8000`

### Access API Documentation

- Swagger UI: `http://127.0.0.1:8000/docs`
- ReDoc: `http://127.0.0.1:8000/redoc`

## Using the CLI

The content management system includes a command-line interface for common tasks:

```bash
# List all content
python -m gemma.gm.content.cli list

# Create new content
python -m gemma.gm.content.cli create --type blog_post --title "My First Post"

# Publish content
python -m gemma.gm.content.cli publish <content_id>

# View content history
python -m gemma.gm.content.cli history <content_id>
```

## API Endpoints

### Content Management

- `GET /api/content` - List all content
- `POST /api/content` - Create new content
- `GET /api/content/{content_id}` - Get content by ID
- `PUT /api/content/{content_id}` - Update content
- `DELETE /api/content/{content_id}` - Delete content

### Versioning

- `POST /api/content/{content_id}/publish` - Publish content
- `GET /api/content/{content_id}/versions` - List versions
- `GET /api/content/{content_id}/versions/{version_id}` - Get specific version
- `POST /api/content/{content_id}/versions/{version_id}/restore` - Restore version
- `POST /api/content/{content_id}/versions/{version_id}/tag` - Tag version
- `GET /api/content/{content_id}/versions/tag/{tag}` - Get version by tag

## Development

### Running Tests

```bash
pytest tests/
```

### Code Style

We use `black` for code formatting and `flake8` for linting:

```bash
# Format code
black .

# Check code style
flake8
```

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Support

For support, please open an issue in the repository or contact the development team.

---

*Last updated: June 2025*
