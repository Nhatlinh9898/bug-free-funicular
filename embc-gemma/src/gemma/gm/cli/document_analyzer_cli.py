"""
Document Analyzer CLI

A command-line interface for analyzing various types of documents including
financial reports, technical documents, legal contracts, and SEO content.
"""

import os
import sys
import json
import argparse
from pathlib import Path
from typing import Optional, Dict, Any, List

# Add the parent directory to the Python path
sys.path.append(str(Path(__file__).parent.parent.parent.parent))

try:
    from gemma.gm.lang.document_processor import DocumentProcessor, DocumentCategory
    from gemma.gm.lang.enhanced_content_library import (
        LegalDocument,
        SEODocument,
        ContentDocument,
        DocumentType,
        DocumentMetadata
    )
    from gemma.gm.lang.document_analysis import (
        FinancialDocumentAnalyzer,
        TechnicalDocumentAnalyzer
    )
except ImportError as e:
    print(f"Error importing required modules: {e}")
    print("Please make sure you have installed all required dependencies.")
    sys.exit(1)

# Version
VERSION = "1.0.0"

# Output formats
OUTPUT_FORMATS = ["json", "text", "table"]

def print_error(message: str) -> None:
    """Print an error message to stderr."""
    print(f"\033[91m[ERROR] {message}\033[0m", file=sys.stderr)

def print_success(message: str) -> None:
    """Print a success message."""
    print(f"\033[92m[SUCCESS] {message}\033[0m")

def print_warning(message: str) -> None:
    """Print a warning message."""
    print(f"\033[93m[WARNING] {message}\033[0m")

def print_info(message: str) -> None:
    """Print an info message."""
    print(f"[INFO] {message}")

def format_output(data: Any, output_format: str = "text") -> str:
    """Format the output based on the specified format."""
    if output_format == "json":
        return json.dumps(data, indent=2, ensure_ascii=False)
    elif output_format == "table":
        return format_as_table(data)
    else:  # text
        return format_as_text(data)

def format_as_text(data: Any) -> str:
    """Format data as human-readable text."""
    if isinstance(data, dict):
        return "\n".join(f"{k}: {v}" for k, v in data.items())
    elif isinstance(data, list):
        return "\n".join(f"- {item}" for item in data)
    return str(data)

def format_as_table(data: Any) -> str:
    """Format data as a table."""
    if not data:
        return "No data to display"
    
    if isinstance(data, list):
        if not data:
            return "No items to display"
        
        # If it's a list of dictionaries, create a table
        if all(isinstance(item, dict) for item in data):
            headers = list(data[0].keys())
            rows = [[str(item.get(header, "")) for header in headers] for item in data]
            
            # Calculate column widths
            col_widths = [
                max(len(str(header)), max(len(str(row[i])) for row in rows))
                for i, header in enumerate(headers)
            ]
            
            # Build the table
            separator = "+" + "+".join(["-" * (width + 2) for width in col_widths]) + "+"
            header_row = "| " + " | ".join(
                header.ljust(col_widths[i]) for i, header in enumerate(headers)
            ) + " |"
            
            table = [separator, header_row, separator]
            
            for row in rows:
                row_str = "| " + " | ".join(
                    cell.ljust(col_widths[i]) for i, cell in enumerate(row)
                ) + " |"
                table.append(row_str)
            
            table.append(separator)
            return "\n".join(table)
    
    # Fall back to text representation
    return format_as_text(data)

class DocumentAnalyzerCLI:
    """Command-line interface for document analysis."""
    
    def __init__(self):
        """Initialize the CLI."""
        self.processor = DocumentProcessor()
        self.parser = self._create_parser()
    
    def _create_parser(self) -> argparse.ArgumentParser:
        """Create the argument parser."""
        parser = argparse.ArgumentParser(
            description="Document Analyzer CLI - Analyze various types of documents",
            formatter_class=argparse.ArgumentDefaultsHelpFormatter
        )
        
        # Global arguments
        parser.add_argument(
            "-v", "--version",
            action="version",
            version=f"%(prog)s {VERSION}"
        )
        parser.add_argument(
            "-o", "--output",
            type=str,
            help="Output file (default: stdout)"
        )
        parser.add_argument(
            "--format",
            choices=OUTPUT_FORMATS,
            default="text",
            help="Output format"
        )
        parser.add_argument(
            "--verbose",
            action="store_true",
            help="Enable verbose output"
        )
        
        # Subparsers for different commands
        subparsers = parser.add_subparsers(dest="command", help="Command to run")
        
        # Analyze command
        analyze_parser = subparsers.add_parser(
            "analyze",
            help="Analyze a document"
        )
        analyze_parser.add_argument(
            "file",
            type=str,
            help="Path to the document file"
        )
        analyze_parser.add_argument(
            "--type",
            type=str,
            choices=[t.value for t in DocumentType],
            help="Document type (auto-detected if not specified)"
        )
        
        # Batch analyze command
        batch_parser = subparsers.add_parser(
            "batch",
            help="Analyze multiple documents in a directory"
        )
        batch_parser.add_argument(
            "directory",
            type=str,
            help="Directory containing documents to analyze"
        )
        batch_parser.add_argument(
            "--recursive",
            action="store_true",
            help="Process files in subdirectories recursively"
        )
        batch_parser.add_argument(
            "--pattern",
            type=str,
            default="*",
            help="File pattern to match (e.g., '*.txt' or 'report_*.pdf')"
        )
        
        # Financial analysis command
        financial_parser = subparsers.add_parser(
            "financial",
            help="Perform financial analysis on a document"
        )
        financial_parser.add_argument(
            "file",
            type=str,
            help="Path to the financial document"
        )
        
        # Technical analysis command
        technical_parser = subparsers.add_parser(
            "technical",
            help="Perform technical analysis on a document"
        )
        technical_parser.add_argument(
            "file",
            type=str,
            help="Path to the technical document"
        )
        
        # Legal analysis command
        legal_parser = subparsers.add_parser(
            "legal",
            help="Perform legal analysis on a document"
        )
        legal_parser.add_argument(
            "file",
            type=str,
            help="Path to the legal document"
        )
        
        # SEO analysis command
        seo_parser = subparsers.add_parser(
            "seo",
            help="Perform SEO analysis on a document"
        )
        seo_parser.add_argument(
            "file",
            type=str,
            help="Path to the document to analyze for SEO"
        )
        
        return parser
    
    def run(self, args=None):
        """Run the CLI with the given arguments."""
        if args is None:
            args = sys.argv[1:]
        
        # Parse arguments
        parsed_args = self.parser.parse_args(args)
        
        # Handle no command
        if not hasattr(parsed_args, 'command') or not parsed_args.command:
            self.parser.print_help()
            return 1
        
        try:
            # Route to the appropriate handler
            if parsed_args.command == "analyze":
                result = self.handle_analyze(parsed_args)
            elif parsed_args.command == "batch":
                result = self.handle_batch(parsed_args)
            elif parsed_args.command == "financial":
                result = self.handle_financial(parsed_args)
            elif parsed_args.command == "technical":
                result = self.handle_technical(parsed_args)
            elif parsed_args.command == "legal":
                result = self.handle_legal(parsed_args)
            elif parsed_args.command == "seo":
                result = self.handle_seo(parsed_args)
            else:
                print_error(f"Unknown command: {parsed_args.command}")
                return 1
            
            # Output the result
            output = format_output(result, parsed_args.format)
            
            if parsed_args.output:
                with open(parsed_args.output, 'w', encoding='utf-8') as f:
                    f.write(output)
                print_success(f"Results saved to {parsed_args.output}")
            else:
                print(output)
            
            return 0
            
        except Exception as e:
            print_error(f"An error occurred: {str(e)}")
            if parsed_args.verbose:
                import traceback
                traceback.print_exc()
            return 1
    
    def handle_analyze(self, args) -> Dict[str, Any]:
        """Handle the analyze command."""
        if not os.path.isfile(args.file):
            raise FileNotFoundError(f"File not found: {args.file}")
        
        print_info(f"Analyzing document: {args.file}")
        
        # Read the file
        with open(args.file, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Analyze the document
        doc_type = DocumentType(args.type) if args.type else None
        document = self.processor.create_document(
            content,
            doc_type=doc_type,
            source_file=args.file
        )
        
        return self.processor.analyze_document(document)
    
    def handle_batch(self, args) -> Dict[str, Any]:
        """Handle the batch command."""
        if not os.path.isdir(args.directory):
            raise NotADirectoryError(f"Directory not found: {args.directory}")
        
        # Find files matching the pattern
        pattern = args.pattern
        if not pattern.startswith('*'):
            pattern = f"*{pattern}*"
        
        files = []
        if args.recursive:
            for root, _, filenames in os.walk(args.directory):
                for filename in filenames:
                    if args.pattern == "*" or filename.lower().endswith(tuple(args.pattern.lstrip('*'))):
                        files.append(os.path.join(root, filename))
        else:
            import glob
            files = glob.glob(os.path.join(args.directory, pattern))
        
        if not files:
            print_warning(f"No files found matching pattern: {args.pattern}")
            return {"status": "no_files_found", "directory": args.directory, "pattern": args.pattern}
        
        print_info(f"Found {len(files)} files to process")
        
        # Process each file
        results = {}
        for i, file_path in enumerate(files, 1):
            try:
                print_info(f"Processing file {i}/{len(files)}: {os.path.basename(file_path)}")
                with open(file_path, 'r', encoding='utf-8') as f:
                    content = f.read()
                
                doc_type = self.processor.detect_document_type(content)
                document = self.processor.create_document(
                    content,
                    doc_type=doc_type,
                    source_file=file_path
                )
                
                analysis = self.processor.analyze_document(document)
                results[file_path] = {
                    "status": "success",
                    "document_type": doc_type.value,
                    "analysis": analysis
                }
                
            except Exception as e:
                results[file_path] = {
                    "status": "error",
                    "error": str(e)
                }
                print_warning(f"Error processing {file_path}: {str(e)}")
        
        return {
            "status": "completed",
            "processed_files": len(files),
            "successful": sum(1 for r in results.values() if r["status"] == "success"),
            "failed": sum(1 for r in results.values() if r["status"] == "error"),
            "results": results
        }
    
    def handle_financial(self, args) -> Dict[str, Any]:
        """Handle the financial command."""
        if not os.path.isfile(args.file):
            raise FileNotFoundError(f"File not found: {args.file}")
        
        print_info(f"Analyzing financial document: {args.file}")
        
        # Read the file
        with open(args.file, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Initialize analyzer
        analyzer = FinancialDocumentAnalyzer()
        
        # Extract financial data
        financial_data = analyzer.extract_financial_data(content)
        ratios = analyzer.calculate_financial_ratios(financial_data)
        
        return {
            "financial_data": financial_data,
            "financial_ratios": [ratio.to_dict() for ratio in ratios]
        }
    
    def handle_technical(self, args) -> Dict[str, Any]:
        """Handle the technical command."""
        if not os.path.isfile(args.file):
            raise FileNotFoundError(f"File not found: {args.file}")
        
        print_info(f"Analyzing technical document: {args.file}")
        
        # Read the file
        with open(args.file, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Initialize analyzer
        analyzer = TechnicalDocumentAnalyzer()
        
        # Analyze the document
        specs = analyzer.extract_technical_specs(content)
        requirements = analyzer.extract_requirements(content)
        complexity = analyzer.analyze_technical_complexity(content)
        
        return {
            "specifications": specs,
            "requirements": requirements,
            "complexity_analysis": complexity
        }
    
    def handle_legal(self, args) -> Dict[str, Any]:
        """Handle the legal command."""
        if not os.path.isfile(args.file):
            raise FileNotFoundError(f"File not found: {args.file}")
        
        print_info(f"Analyzing legal document: {args.file}")
        
        # Read the file
        with open(args.file, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Create a legal document
        legal_doc = LegalDocument(
            content,
            metadata=DocumentMetadata(
                title=os.path.basename(args.file),
                source_file=args.file
            )
        )
        
        # Analyze the document
        parties = legal_doc.extract_parties()
        risks = legal_doc.analyze_legal_risks()
        entities = legal_doc.extract_legal_entities()
        
        return {
            "parties": parties,
            "legal_risks": risks,
            "entities": entities
        }
    
    def handle_seo(self, args) -> Dict[str, Any]:
        """Handle the SEO command."""
        if not os.path.isfile(args.file):
            raise FileNotFoundError(f"File not found: {args.file}")
        
        print_info(f"Analyzing document for SEO: {args.file}")
        
        # Read the file
        with open(args.file, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Create an SEO document
        seo_doc = SEODocument(
            content,
            metadata=DocumentMetadata(
                title=os.path.basename(args.file),
                source_file=args.file
            )
        )
        
        # Analyze the document
        keywords = seo_doc.extract_keywords(top_n=10)
        readability = seo_doc.analyze_readability()
        meta_description = seo_doc.generate_meta_description()
        
        # Simple heading analysis
        import re
        headings = {}
        for i in range(1, 7):
            pattern = f'<h{i}.*?>(.*?)</h{i}>'
            matches = re.findall(pattern, content, re.IGNORECASE | re.DOTALL)
            if matches:
                headings[f'h{i}'] = [m.strip() for m in matches]
        
        return {
            "keywords": keywords,
            "readability": readability,
            "meta_description": meta_description,
            "headings": headings
        }

def main():
    """Main entry point for the CLI."""
    cli = DocumentAnalyzerCLI()
    sys.exit(cli.run())

if __name__ == "__main__":
    main()
