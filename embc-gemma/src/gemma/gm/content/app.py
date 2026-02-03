"""
FastAPI application for the Content Management System.
"""

from fastapi import FastAPI, HTTPException, Depends
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles
from fastapi.responses import HTMLResponse, JSONResponse
from pathlib import Path
import uvicorn
import os

from .api import router as content_router

# Create FastAPI app
app = FastAPI(
    title="EMBC Gemma Content Management API",
    description="API for managing blog posts, articles, and other content types",
    version="1.0.0",
    docs_url="/api/docs",
    redoc_url="/api/redoc",
    openapi_url="/api/openapi.json"
)

# Configure CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # In production, replace with specific origins
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Include routers
app.include_router(content_router)

# Create storage directory if it doesn't exist
STORAGE_PATH = Path("./content_storage")
STORAGE_PATH.mkdir(parents=True, exist_ok=True)

# Mount static files (for uploaded content)
app.mount("/static", StaticFiles(directory=STORAGE_PATH), name="static")

@app.get("/", response_class=HTMLResponse)
async def read_root():
    """Root endpoint with API documentation link."""
    return """
    <html>
        <head>
            <title>EMBC Gemma Content Management</title>
            <style>
                body {
                    font-family: Arial, sans-serif;
                    max-width: 800px;
                    margin: 0 auto;
                    padding: 2rem;
                    line-height: 1.6;
                }
                h1 {
                    color: #2c3e50;
                }
                .container {
                    background-color: #f9f9f9;
                    padding: 2rem;
                    border-radius: 8px;
                    margin-top: 2rem;
                }
                .btn {
                    display: inline-block;
                    background-color: #3498db;
                    color: white;
                    padding: 0.5rem 1rem;
                    text-decoration: none;
                    border-radius: 4px;
                    margin-top: 1rem;
                }
                .btn:hover {
                    background-color: #2980b9;
                }
            </style>
        </head>
        <body>
            <h1>EMBC Gemma Content Management System</h1>
            <p>Welcome to the EMBC Gemma Content Management System API.</p>
            
            <div class="container">
                <h2>API Documentation</h2>
                <p>Explore the API documentation to get started:</p>
                <a href="/api/docs" class="btn">OpenAPI Documentation</a>
                <a href="/api/redoc" class="btn" style="margin-left: 1rem;">ReDoc Documentation</a>
                
                <h3 style="margin-top: 2rem;">Available Endpoints</h3>
                <ul>
                    <li><strong>GET /api/content/types</strong> - List all available content types</li>
                    <li><strong>POST /api/content/{content_type}</strong> - Create new content</li>
                    <li><strong>GET /api/content/{content_type}/{content_id}</strong> - Get content by ID</li>
                    <li><strong>PUT /api/content/{content_type}/{content_id}</strong> - Update content</li>
                    <li><strong>DELETE /api/content/{content_type}/{content_id}</strong> - Delete content</li>
                    <li><strong>GET /api/content/{content_type}</strong> - List content with filtering</li>
                    <li><strong>GET /api/content/search?q=query</strong> - Search content</li>
                    <li><strong>POST /api/content/{content_type}/{content_id}/publish</strong> - Publish content</li>
                    <li><strong>GET /api/content/stats</strong> - Get content statistics</li>
                </ul>
            </div>
        </body>
    </html>
    """

@app.get("/health", response_class=JSONResponse)
async def health_check():
    """Health check endpoint."""
    return {
        "status": "healthy",
        "service": "content-management",
        "version": "1.0.0"
    }

def run_server(host: str = "0.0.0.0", port: int = 8000, reload: bool = False):
    """Run the FastAPI server."""
    uvicorn.run(
        "gemma.gm.content.app:app",
        host=host,
        port=port,
        reload=reload,
        log_level="info"
    )

if __name__ == "__main__":
    run_server()
