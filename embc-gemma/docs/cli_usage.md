# Document Analyzer CLI

A command-line interface for analyzing various types of documents including financial reports, technical documents, legal contracts, and SEO content.

## Installation

1. Install the package with CLI extras:

```bash
pip install -e ".[cli]"
```

2. Install required language models:

```bash
python -m spacy download vi_core_news_lg
```

## Usage

### Basic Commands

```bash
# Analyze a document (auto-detect type)
docanalyze analyze document.txt

# Specify document type
docanalyze analyze --type financial financial_report.txt

# Analyze multiple documents in a directory
docanalyze batch documents/

# Get help
docanalyze --help
```

### Document Types

The CLI supports the following document types:

- `financial` - Financial reports and statements
- `technical` - Technical specifications and documentation
- `legal` - Legal contracts and agreements
- `seo` - Web content for SEO analysis

### Output Formats

Output can be formatted in different ways:

```bash
# JSON output
docanalyze analyze document.txt --format json

# Table output
docanalyze analyze document.txt --format table

# Text output (default)
docanalyze analyze document.txt --format text
```

### Save Output to File

```bash
docanalyze analyze document.txt -o results.json
```

## Examples

### Analyze a Financial Document

```bash
docanalyze financial financial_report.txt
```

### Analyze a Legal Document

```bash
docanalyze legal contract.docx
```

### Batch Process Multiple Files

```bash
# Process all .txt files in the current directory
docanalyze batch . --pattern "*.txt"

# Process files recursively
# docanalyze batch . --recursive --pattern "*.{txt,pdf,docx}"
```

## Advanced Usage

### Verbose Output

```bash
docanalyze --verbose analyze document.txt
```

### Custom Configuration

Create a `config.yaml` file in your home directory (`~/.config/embc_gemma/config.yaml`) to customize the behavior:

```yaml
# Example configuration
models:
  default: "vi_core_news_lg"
  
analysis:
  financial:
    currency: "VND"
    
  seo:
    max_keywords: 10
    
output:
  default_format: "json"
  indent: 2
```

## Troubleshooting

### Common Issues

1. **Missing Dependencies**:
   ```bash
   pip install -r requirements.txt
   pip install -e ".[cli]"
   ```

2. **Language Model Not Found**:
   ```bash
   python -m spacy download vi_core_news_lg
   ```

3. **Permission Denied**:
   ```bash
   # On Linux/macOS
   chmod +x /path/to/your/venv/bin/docanalyze
   
   # On Windows
   # Make sure Python is in your PATH
   ```

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
