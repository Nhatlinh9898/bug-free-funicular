"""
Document Processing Module

This module provides a unified interface for processing and analyzing
different types of documents including financial reports, technical documents,
legal contracts, and more.
"""

from typing import Dict, List, Optional, Any, Union, Type, TypeVar
from enum import Enum
import json
import re
from dataclasses import asdict
from pathlib import Path

# Import analyzers
from .document_analysis import (
    FinancialDocumentAnalyzer,
    TechnicalDocumentAnalyzer,
    FinancialRatioType,
    FinancialMetric
)
from .enhanced_content_library import (
    LegalDocument,
    SEODocument,
    ContentDocument,
    DocumentType,
    DocumentMetadata
)

class DocumentCategory(Enum):
    """Categories of documents we can process."""
    FINANCIAL = "financial"
    TECHNICAL = "technical"
    LEGAL = "legal"
    SEO = "seo"
    GENERAL = "general"

class DocumentProcessor:
    """Main class for processing and analyzing documents."""
    
    def __init__(self, nlp_model: Optional[str] = None):
        """Initialize the document processor."""
        self.financial_analyzer = FinancialDocumentAnalyzer(nlp_model)
        self.technical_analyzer = TechnicalDocumentAnalyzer(nlp_model)
        self.nlp_model = nlp_model
    
    def detect_document_type(self, content: str) -> DocumentCategory:
        """Automatically detect the type of document."""
        content_lower = content.lower()
        
        # Check for financial indicators
        financial_terms = [
            'doanh thu', 'lợi nhuận', 'tài sản', 'nợ phải trả', 'vốn chủ sở hữu',
            'báo cáo tài chính', 'kết quả kinh doanh', 'lưu chuyển tiền tệ'
        ]
        
        # Check for technical indicators
        technical_terms = [
            'thông số kỹ thuật', 'yêu cầu hệ thống', 'cấu hình', 'phần cứng',
            'phần mềm', 'tương thích', 'hướng dẫn cài đặt', 'hướng dẫn sử dụng'
        ]
        
        # Check for legal indicators
        legal_terms = [
            'hợp đồng', 'điều khoản', 'điều kiện', 'phụ lục', 'bên a', 'bên b',
            'các bên thỏa thuận', 'có hiệu lực từ ngày', 'thời hạn hợp đồng'
        ]
        
        # Check for SEO indicators
        seo_terms = [
            'meta description', 'title tag', 'heading', 'alt text', 'internal link',
            'external link', 'từ khóa', 'mật độ từ khóa', 'backlink'
        ]
        
        # Score each category
        scores = {
            DocumentCategory.FINANCIAL: sum(1 for term in financial_terms if term in content_lower),
            DocumentCategory.TECHNICAL: sum(1 for term in technical_terms if term in content_lower),
            DocumentCategory.LEGAL: sum(1 for term in legal_terms if term in content_lower),
            DocumentCategory.SEO: sum(1 for term in seo_terms if term in content_lower)
        }
        
        # Get the highest scoring category
        max_score = max(scores.values())
        if max_score == 0:
            return DocumentCategory.GENERAL
        
        return next(cat for cat, score in scores.items() if score == max_score)
    
    def create_document(self, content: str, doc_type: Optional[Union[str, DocumentType]] = None, **metadata) -> ContentDocument:
        """Create an appropriate document type based on content or specified type."""
        # Convert string doc_type to enum if needed
        if isinstance(doc_type, str):
            try:
                doc_type = DocumentType(doc_type.lower())
            except ValueError:
                doc_type = None
        
        # Auto-detect document type if not specified
        if doc_type is None:
            category = self.detect_document_type(content)
            doc_type = {
                DocumentCategory.FINANCIAL: DocumentType.REPORT,
                DocumentCategory.TECHNICAL: DocumentType.OTHER,
                DocumentCategory.LEGAL: DocumentType.CONTRACT,
                DocumentCategory.SEO: DocumentType.SEO_ARTICLE,
                DocumentCategory.GENERAL: DocumentType.OTHER
            }[category]
        
        # Create appropriate document type
        metadata_obj = DocumentMetadata(**metadata) if metadata else None
        
        if doc_type == DocumentType.CONTRACT:
            return LegalDocument(content, metadata=metadata_obj)
        elif doc_type == DocumentType.SEO_ARTICLE:
            return SEODocument(content, metadata=metadata_obj)
        elif doc_type == DocumentType.REPORT:
            return ReportDocument(content, metadata=metadata_obj)
        else:
            return ContentDocument(content, doc_type=doc_type, metadata=metadata_obj)
    
    def analyze_document(self, document: ContentDocument) -> Dict[str, Any]:
        """Analyze a document based on its type."""
        if not isinstance(document, ContentDocument):
            raise ValueError("Input must be a ContentDocument or its subclass")
        
        result = {
            'document_type': document.metadata.doc_type.value,
            'metadata': asdict(document.metadata),
            'analysis': {}
        }
        
        # Document type specific analysis
        if isinstance(document, LegalDocument):
            result['analysis'].update({
                'parties': document.extract_parties(),
                'legal_risks': document.analyze_legal_risks(),
                'entities': document.extract_legal_entities()
            })
        
        elif isinstance(document, SEODocument):
            result['analysis'].update({
                'keywords': document.extract_keywords(),
                'readability': document.analyze_readability(),
                'meta_description': document.generate_meta_description()
            })
        
        # Content-based analysis
        if document.metadata.doc_type == DocumentType.REPORT:
            financial_data = self.financial_analyzer.extract_financial_data(document.content)
            result['analysis'].update({
                'financial_data': financial_data,
                'financial_ratios': [
                    ratio.to_dict() for ratio in 
                    self.financial_analyzer.calculate_financial_ratios(financial_data)
                ]
            })
        
        # Technical document analysis
        if any(term in document.content.lower() for term in [
            'thông số kỹ thuật', 'yêu cầu hệ thống', 'cấu hình'
        ]):
            result['analysis'].update({
                'technical_specs': self.technical_analyzer.extract_technical_specs(document.content),
                'system_requirements': self.technical_analyzer.extract_requirements(document.content),
                'technical_complexity': self.technical_analyzer.analyze_technical_complexity(document.content)
            })
        
        return result
    
    def process_file(self, file_path: str, doc_type: Optional[str] = None) -> Dict[str, Any]:
        """Process a document from a file."""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()
            
            # Get file metadata
            file_info = {
                'file_name': Path(file_path).name,
                'file_size': Path(file_path).stat().st_size,
                'file_modified': Path(file_path).stat().st_mtime
            }
            
            # Create and analyze document
            document = self.create_document(content, doc_type, **file_info)
            analysis = self.analyze_document(document)
            
            return {
                'success': True,
                'file_info': file_info,
                'analysis': analysis
            }
            
        except Exception as e:
            return {
                'success': False,
                'error': str(e),
                'file_path': file_path
            }

# Example usage
if __name__ == "__main__":
    # Initialize processor
    processor = DocumentProcessor()
    
    # Example financial document
    financial_doc = """
    BÁO CÁO TÀI CHÍNH QUÝ 1/2023
    
    Tổng doanh thu: 1.234.567.890 VNĐ
    Lợi nhuận sau thuế: 234.567.890 VNĐ
    Tổng tài sản: 5.678.901.234 VNĐ
    Nợ phải trả: 2.345.678.901 VNĐ
    Vốn chủ sở hữu: 3.333.222.333 VNĐ
    """
    
    # Process document
    doc = processor.create_document(financial_doc)
    analysis = processor.analyze_document(doc)
    
    print("Document Analysis:")
    print(json.dumps(analysis, indent=2, ensure_ascii=False))
    
    # Example processing a file
    try:
        # Create a test file
        with open("test_contract.txt", "w", encoding="utf-8") as f:
            f.write("""
            HỢP ĐỒNG DỊCH VỤ
            
            BÊN A: CÔNG TY TNHH ABC
            Địa chỉ: 123 Đường ABC, Quận 1, TP.HCM
            
            BÊN B: CÁ NHÂN NGUYỄN VĂN A
            Địa chỉ: 456 Đường XYZ, Quận 2, TP.HCM
            
            Điều 1: Phạm vi công việc
            Bên B đồng ý cung cấp dịch vụ thiết kế website cho Bên A.
            
            Điều 2: Thời hạn hợp đồng
            Hợp đồng có hiệu lực từ ngày ký đến hết ngày 31/12/2023.
            """)
        
        # Process the file
        result = processor.process_file("test_contract.txt")
        print("\nFile Processing Result:")
        print(json.dumps(result, indent=2, ensure_ascii=False))
        
    finally:
        # Clean up test file
        if Path("test_contract.txt").exists():
            Path("test_contract.txt").unlink()
