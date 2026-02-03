"""
Command-line interface for the Content Management System.
"""

import typer
from typing import Optional, List
from pathlib import Path
import json
from datetime import datetime

from .services import ContentService
from .models import ContentMetadata, Author, ContentStatus, ContentType

app = typer.Typer(help="EMBC Gemma Content Management System CLI")

# Global service instance
SERVICE = None

def get_service():
    """Get or create content service instance."""
    global SERVICE
    if SERVICE is None:
        storage_path = Path("./content_storage")
        storage_path.mkdir(parents=True, exist_ok=True)
        SERVICE = ContentService(str(storage_path))
    return SERVICE

@app.command()
def create(
    content_type: str = typer.Argument(..., help="Content type (blog_post, article, tutorial, detail_page)"),
    title: str = typer.Option(..., "--title", "-t", help="Content title"),
    content: str = typer.Option(..., "--content", "-c", help="Content body"),
    author_name: str = typer.Option(..., "--author", "-a", help="Author name"),
    author_email: str = typer.Option("", "--email", "-e", help="Author email"),
    status: str = typer.Option("draft", "--status", "-s", help="Content status (draft, published, archived)"),
    output: Path = typer.Option(None, "--output", "-o", help="Output file path")
):
    """Create new content."""
    service = get_service()
    
    # Create metadata
    slug = title.lower().replace(" ", "-")
    metadata = ContentMetadata(
        title=title,
        slug=slug,
        excerpt=content[:150] + "..." if len(content) > 150 else content
    )
    
    # Create author
    author = Author(
        id=author_email or f"author-{hash(author_name) % 10000}",
        name=author_name,
        email=author_email or None
    )
    
    # Create content
    try:
        content = service.create_content(
            content_type=content_type,
            metadata=metadata,
            content=content,
            author=author,
            status=ContentStatus(status)
        )
        
        result = {
            "status": "success",
            "content_id": content.id,
            "content_type": content.content_type,
            "title": content.metadata.title,
            "slug": content.metadata.slug,
            "status": content.status.value,
            "created_at": content.created_at.isoformat(),
            "author": content.author.name
        }
        
        if output:
            with open(output, 'w', encoding='utf-8') as f:
                json.dump(result, f, indent=2, ensure_ascii=False)
            typer.echo(f"Content created and saved to {output}")
        else:
            typer.echo(json.dumps(result, indent=2, ensure_ascii=False))
            
    except Exception as e:
        typer.echo(f"Error creating content: {str(e)}", err=True)
        raise typer.Exit(1)

@app.command("list")
def list_content(
    content_type: str = typer.Argument(..., help="Content type (blog_post, article, tutorial, detail_page)"),
    status: str = typer.Option(None, "--status", "-s", help="Filter by status"),
    limit: int = typer.Option(10, "--limit", "-l", help="Maximum number of items to return"),
    offset: int = typer.Option(0, "--offset", "-o", help="Offset for pagination"),
    output: Path = typer.Option(None, "--output", "-o", help="Output file path")
):
    """List content items."""
    service = get_service()
    
    try:
        items = service.list_content(
            content_type=content_type,
            status=status,
            limit=limit,
            offset=offset
        )
        
        result = {
            "status": "success",
            "count": len(items),
            "items": [
                {
                    "id": item.id,
                    "title": item.metadata.title,
                    "slug": item.metadata.slug,
                    "status": item.status.value,
                    "created_at": item.created_at.isoformat(),
                    "updated_at": item.updated_at.isoformat(),
                    "author": item.author.name
                }
                for item in items
            ]
        }
        
        if output:
            with open(output, 'w', encoding='utf-8') as f:
                json.dump(result, f, indent=2, ensure_ascii=False)
            typer.echo(f"Content list saved to {output}")
        else:
            typer.echo(json.dumps(result, indent=2, ensure_ascii=False))
            
    except Exception as e:
        typer.echo(f"Error listing content: {str(e)}", err=True)
        raise typer.Exit(1)

@app.command()
def get(
    content_type: str = typer.Argument(..., help="Content type"),
    content_id: str = typer.Argument(..., help="Content ID"),
    output: Path = typer.Option(None, "--output", "-o", help="Output file path")
):
    """Get content by ID."""
    service = get_service()
    
    try:
        content = service.get_content(content_type, content_id)
        if not content:
            typer.echo(f"Content not found: {content_id}", err=True)
            raise typer.Exit(1)
            
        result = {
            "status": "success",
            "data": {
                "id": content.id,
                "content_type": content.content_type,
                "metadata": {
                    "title": content.metadata.title,
                    "slug": content.metadata.slug,
                    "excerpt": content.metadata.excerpt,
                    "tags": content.metadata.tags,
                    "categories": content.metadata.categories
                },
                "content": content.content,
                "status": content.status.value,
                "created_at": content.created_at.isoformat(),
                "updated_at": content.updated_at.isoformat(),
                "author": {
                    "id": content.author.id,
                    "name": content.author.name,
                    "email": content.author.email
                }
            }
        }
        
        if output:
            with open(output, 'w', encoding='utf-8') as f:
                json.dump(result, f, indent=2, ensure_ascii=False)
            typer.echo(f"Content saved to {output}")
        else:
            typer.echo(json.dumps(result, indent=2, ensure_ascii=False))
            
    except Exception as e:
        typer.echo(f"Error getting content: {str(e)}", err=True)
        raise typer.Exit(1)

@app.command()
def delete(
    content_type: str = typer.Argument(..., help="Content type"),
    content_id: str = typer.Argument(..., help="Content ID")
):
    """Delete content by ID."""
    service = get_service()
    
    try:
        success = service.delete_content(content_type, content_id)
        if not success:
            typer.echo(f"Content not found: {content_id}", err=True)
            raise typer.Exit(1)
            
        typer.echo(f"Successfully deleted content: {content_id}")
        
    except Exception as e:
        typer.echo(f"Error deleting content: {str(e)}", err=True)
        raise typer.Exit(1)

@app.command()
def publish(
    content_type: str = typer.Argument(..., help="Content type"),
    content_id: str = typer.Argument(..., help="Content ID")
):
    """Publish content."""
    service = get_service()
    
    try:
        content = service.publish_content(content_type, content_id)
        if not content:
            typer.echo(f"Content not found: {content_id}", err=True)
            raise typer.Exit(1)
            
        typer.echo(f"Successfully published content: {content_id}")
        typer.echo(f"Title: {content.metadata.title}")
        typer.echo(f"Published at: {content.published_at}")
        
    except Exception as e:
        typer.echo(f"Error publishing content: {str(e)}", err=True)
        raise typer.Exit(1)

@app.command()
def stats():
    """Show content statistics."""
    service = get_service()
    
    try:
        stats = service.get_content_stats()
        
        typer.echo("Content Statistics")
        typer.echo("=" * 50)
        typer.echo(f"Total content items: {stats['total_content']}")
        typer.echo("\nBy content type:")
        for content_type, count in stats['by_type'].items():
            typer.echo(f"  - {content_type}: {count}")
            
        typer.echo("\nBy status:")
        for status, count in stats['by_status'].items():
            typer.echo(f"  - {status}: {count}")
            
        if stats['recent_activity']:
            typer.echo("\nRecent activity:")
            for activity in stats['recent_activity'][:5]:  # Show only 5 most recent
                typer.echo(f"  - {activity['updated_at']} | {activity['type']} | {activity['title']} ({activity['status']})")
                
    except Exception as e:
        typer.echo(f"Error getting statistics: {str(e)}", err=True)
        raise typer.Exit(1)

if __name__ == "__main__":
    app()
