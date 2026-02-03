"""
Command-line interface (CLI) modules for the EMBC Gemma project.

This package contains command-line tools for document processing and analysis.
"""

from .document_analyzer_cli import DocumentAnalyzerCLI, main

__all__ = ['DocumentAnalyzerCLI', 'main']
