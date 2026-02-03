"""
Enhanced Content Library with Advanced Features

This module extends the base content library with additional document types
and advanced analysis capabilities including:
- Legal document analysis
- SEO-optimized article generation
- Document summarization
- Sentiment analysis
- Keyword extraction
- Content recommendations
"""

from typing import List, Dict, Optional, Any, Tuple, Set
from dataclasses import dataclass, field
from datetime import datetime
from enum import Enum, auto
import re
import json
import yaml
import uuid
import hashlib
import statistics
from pathlib import Path
from collections import Counter
import networkx as nx
import numpy as np
from bs4 import BeautifulSoup

# Import base classes
from .content_library import (
    DocumentType,
    SEORules,
    DocumentMetadata,
    ContentDocument,
    ContractDocument,
    ReportDocument,
    ContentLibrary as BaseContentLibrary
)

# Try to import optional dependencies
try:
    import spacy
    from spacy.lang.vi import Vietnamese
    SPACY_AVAILABLE = True
except ImportError:
    SPACY_AVAILABLE = False

try:
    from keybert import KeyBERT
    KEYBERT_AVAILABLE = True
except ImportError:
    KEYBERT_AVAILABLE = False

# Default paths
DEFAULT_MODEL_DIR = os.path.join(str(Path.home()), ".cache", "embc_gemma", "models")
DEFAULT_NLP_MODEL = "vi_core_news_lg"

class LegalDocument(ContractDocument):
    """Enhanced legal document with advanced analysis capabilities."""
    
    def __init__(self, content: str, **kwargs):
        """Initialize a legal document with enhanced features."""
        super().__init__(content, **kwargs)
        self.metadata.doc_type = DocumentType.LEGAL
        self._nlp = None
    
    @property
    def nlp(self):
        """Lazy load the NLP model."""
        if self._nlp is None and SPACY_AVAILABLE:
            try:
                self._nlp = spacy.load(DEFAULT_NLP_MODEL)
            except OSError:
                # Fallback to Vietnamese tokenizer if model not found
                self._nlp = Vietnamese()
        return self._nlp
    
    def extract_legal_entities(self) -> Dict[str, List[Dict[str, Any]]]:
        """Extract legal entities using NLP."""
        if not SPACY_AVAILABLE or not self.nlp:
            return {}
        
        doc = self.nlp(self.content)
        entities = {}
        
        for ent in doc.ents:
            if ent.label_ not in entities:
                entities[ent.label_] = []
            entities[ent.label_].append({
                'text': ent.text,
                'start': ent.start_char,
                'end': ent.end_char,
                'label': ent.label_
            })
        
        return entities
    
    def find_similar_clauses(self, query: str, top_n: int = 5) -> List[Dict[str, Any]]:
        """Find similar clauses in the document using semantic similarity."""
        if not SPACY_AVAILABLE or not self.nlp:
            return []
        
        # Split document into clauses (simple implementation)
        clauses = re.split(r'[\n\r]+|[.!?]+\s+', self.content)
        clauses = [c.strip() for c in clauses if len(c.split()) > 5]  # Filter very short clauses
        
        # Calculate similarity
        query_doc = self.nlp(query)
        similarities = []
        
        for i, clause in enumerate(clauses):
            clause_doc = self.nlp(clause)
            similarity = query_doc.similarity(clause_doc)
            similarities.append((i, clause, similarity))
        
        # Sort by similarity and return top N
        similarities.sort(key=lambda x: x[2], reverse=True)
        return [
            {"clause": clause, "similarity": float(similarity), "position": i}
            for i, clause, similarity in similarities[:top_n]
        ]
    
    def analyze_legal_risks(self) -> Dict[str, Any]:
        """Analyze potential legal risks in the document."""
        # This is a simplified implementation
        risk_keywords = {
            'high': ['phạt', 'bồi thường', 'kiện', 'tranh chấp', 'vi phạm'],
            'medium': ['điều khoản', 'nghĩa vụ', 'quyền hạn', 'trách nhiệm'],
            'low': ['định nghĩa', 'phạm vi', 'hiệu lực']
        }
        
        content_lower = self.content.lower()
        risks = {level: [] for level in risk_keywords}
        
        for level, keywords in risk_keywords.items():
            for keyword in keywords:
                if keyword in content_lower:
                    risks[level].append(keyword)
        
        return {
            'risk_level': 'high' if risks['high'] else 'medium' if risks['medium'] else 'low',
            'risks_found': {k: list(set(v)) for k, v in risks.items()},
            'risk_score': len(risks['high']) * 0.5 + len(risks['medium']) * 0.3 + len(risks['low']) * 0.2
        }

class SEODocument(ContentDocument):
    """Document optimized for SEO analysis and content generation."""
    
    def __init__(self, content: str, **kwargs):
        """Initialize an SEO-optimized document."""
        super().__init__(content, **kwargs)
        self.metadata.doc_type = DocumentType.SEO_ARTICLE
        self._keywords = None
        self._keybert_model = None
    
    @property
    def keybert_model(self):
        """Lazy load the KeyBERT model."""
        if self._keybert_model is None and KEYBERT_AVAILABLE:
            self._keybert_model = KeyBERT()
        return self._keybert_model
    
    def extract_keywords(self, top_n: int = 10, **kwargs) -> List[Tuple[str, float]]:
        """Extract key phrases from the document using KeyBERT."""
        if not KEYBERT_AVAILABLE or not self.keybert_model:
            # Fallback to simple TF-IDF based keyword extraction
            words = re.findall(r'\b\w+\b', self.content.lower())
            word_counts = Counter(words)
            return word_counts.most_common(top_n)
        
        keywords = self.keybert_model.extract_keywords(
            self.content,
            top_n=top_n,
            **kwargs
        )
        return keywords
    
    def generate_meta_description(self, max_length: int = 160) -> str:
        """Generate an SEO-friendly meta description."""
        # Simple implementation - first few sentences
        sentences = re.split(r'(?<=[.!?])\s+', self.content)
        description = ""
        
        for sentence in sentences:
            if len(description) + len(sentence) > max_length:
                break
            description += sentence + " "
        
        return description.strip()
    
    def analyze_readability(self) -> Dict[str, Any]:
        """Analyze the readability of the content."""
        # Simple readability metrics
        words = self.content.split()
        sentences = re.split(r'[.!?]+', self.content)
        
        avg_sentence_length = len(words) / len(sentences) if sentences else 0
        avg_word_length = sum(len(word) for word in words) / len(words) if words else 0
        
        return {
            'word_count': len(words),
            'sentence_count': len(sentences),
            'avg_sentence_length': avg_sentence_length,
            'avg_word_length': avg_word_length,
            'reading_time_minutes': len(words) / 200  # Average reading speed
        }

class ContentAnalyzer:
    """Advanced content analysis and processing."""
    
    def __init__(self, nlp_model: Optional[str] = None):
        """Initialize the content analyzer."""
        self.nlp_model = nlp_model or DEFAULT_NLP_MODEL
        self._nlp = None
    
    @property
    def nlp(self):
        """Lazy load the NLP model."""
        if self._nlp is None and SPACY_AVAILABLE:
            try:
                self._nlp = spacy.load(self.nlp_model)
            except OSError:
                self._nlp = Vietnamese()
        return self._nlp
    
    def analyze_sentiment(self, text: str) -> Dict[str, float]:
        """Analyze sentiment of the given text."""
        # This is a simplified implementation
        # In production, you'd want to use a pre-trained sentiment analysis model
        positive_words = ['tốt', 'tuyệt vời', 'xuất sắc', 'hoàn hảo', 'hài lòng']
        negative_words = ['xấu', 'tệ', 'kém', 'không hài lòng', 'thất vọng']
        
        text_lower = text.lower()
        pos_count = sum(1 for word in positive_words if word in text_lower)
        neg_count = sum(1 for word in negative_words if word in text_lower)
        
        total = pos_count + neg_count
        if total == 0:
            return {'positive': 0.5, 'negative': 0.5, 'neutral': 1.0}
            
        return {
            'positive': pos_count / total,
            'negative': neg_count / total,
            'neutral': 1.0 - (pos_count + neg_count) / total
        }
    
    def extract_key_phrases(self, text: str, top_n: int = 10) -> List[Tuple[str, float]]:
        """Extract key phrases from text."""
        if not SPACY_AVAILABLE or not self.nlp:
            return []
        
        doc = self.nlp(text)
        # Simple noun phrase extraction
        noun_phrases = [chunk.text for chunk in doc.noun_chunks]
        phrase_counts = Counter(noun_phrases)
        return phrase_counts.most_common(top_n)
    
    def generate_summary(self, text: str, ratio: float = 0.2) -> str:
        """Generate a summary of the text."""
        if not text:
            return ""
            
        # Simple implementation - first n sentences
        sentences = re.split(r'(?<=[.!?])\s+', text)
        num_sentences = max(1, int(len(sentences) * ratio))
        return " ".join(sentences[:num_sentences])

class EnhancedContentLibrary(BaseContentLibrary):
    """Enhanced content library with advanced features."""
    
    def __init__(self, cache_dir: str = None, nlp_model: str = None):
        """Initialize the enhanced content library."""
        super().__init__(cache_dir or os.path.join(str(Path.home()), ".cache", "embc_gemma", "enhanced_library"))
        self.analyzer = ContentAnalyzer(nlp_model)
        self._init_models()
    
    def _init_models(self):
        """Initialize required models."""
        # This can be extended to load other models
        pass
    
    def add_document(self, document: ContentDocument, analyze: bool = True) -> str:
        """Add a document to the library with optional analysis."""
        doc_id = super().add_document(document)
        
        if analyze and hasattr(document, 'analyze'):
            document.analyze()
            
        return doc_id
    
    def batch_analyze(self, doc_ids: List[str] = None, force: bool = False) -> Dict[str, Dict[str, Any]]:
        """Batch analyze multiple documents."""
        if doc_ids is None:
            doc_ids = list(self.documents.keys())
        
        results = {}
        for doc_id in doc_ids:
            doc = self.get_document(doc_id)
            if doc:
                analysis = {
                    'sentiment': self.analyzer.analyze_sentiment(doc.content),
                    'key_phrases': self.analyzer.extract_key_phrases(doc.content),
                    'summary': self.analyzer.generate_summary(doc.content)
                }
                
                # Add document-specific analysis
                if isinstance(doc, LegalDocument):
                    analysis.update({
                        'legal_entities': doc.extract_legal_entities(),
                        'risk_analysis': doc.analyze_legal_risks()
                    })
                elif isinstance(doc, SEODocument):
                    analysis.update({
                        'keywords': doc.extract_keywords(),
                        'readability': doc.analyze_readability()
                    })
                
                results[doc_id] = analysis
        
        return results
    
    def find_related_documents(self, query: str, top_n: int = 5) -> List[Dict[str, Any]]:
        """Find documents related to the query using semantic search."""
        if not SPACY_AVAILABLE or not self.analyzer.nlp:
            return []
        
        query_doc = self.analyzer.nlp(query)
        similarities = []
        
        for doc_id, document in self.documents.items():
            doc_text = document.content
            doc_doc = self.analyzer.nlp(doc_text[:1000000])  # Limit to first 1M chars
            similarity = query_doc.similarity(doc_doc)
            similarities.append((doc_id, document, similarity))
        
        # Sort by similarity and return top N
        similarities.sort(key=lambda x: x[2], reverse=True)
        return [
            {
                'doc_id': doc_id,
                'title': doc.metadata.title,
                'doc_type': doc.metadata.doc_type.value,
                'similarity': float(similarity),
                'snippet': doc.content[:200] + '...' if len(doc.content) > 200 else doc.content
            }
            for doc_id, doc, similarity in similarities[:top_n]
        ]

# Example usage
if __name__ == "__main__":
    # Create an enhanced library
    library = EnhancedContentLibrary()
    
    # Add a legal document
    legal_doc = LegalDocument(
        """
        HỢP ĐỒNG LAO ĐỘNG
        
        BÊN A: CÔNG TY TNHH ABC
        Địa chỉ: 123 Đường ABC, Quận 1, TP.HCM
        Mã số thuế: 123456789
        
        BÊN B: ÔNG NGUYỄN VĂN A
        Số CMND: 123456789
        Địa chỉ: 456 Đường XYZ, Quận 2, TP.HCM
        
        Điều 1: Phạm vi công việc
        Bên B đồng ý làm việc cho Bên A với vị trí Kỹ sư phần mềm.
        
        Điều 2: Thời hạn hợp đồng
        Hợp đồng có thời hạn 24 tháng, bắt đầu từ ngày 01/01/2023.
        
        Điều 3: Quyền lợi và nghĩa vụ
        Bên B được hưởng lương tháng 50,000,000 VNĐ và các chế độ theo quy định của pháp luật.
        """,
        metadata=DocumentMetadata(
            title="Hợp đồng lao động số 123/2023",
            author="Phòng Nhân sự",
            tags=["hợp đồng", "lao động", "pháp lý"]
        )
    )
    
    # Add an SEO article
    seo_article = SEODocument(
        """
        <h1>Cách tối ưu SEO cho website bán hàng hiệu quả 2023</h1>
        <meta name="description" content="Hướng dẫn chi tiết cách tối ưu SEO cho website bán hàng giúp tăng traffic và tỷ lệ chuyển đổi.">
        
        <p>Trong thời đại số hiện nay, việc tối ưu hóa công cụ tìm kiếm (SEO) đóng vai trò vô cùng quan trọng đối với mọi website, đặc biệt là các website bán hàng.</p>
        
        <h2>1. Nghiên cứu từ khóa</h2>
        <p>Việc đầu tiên và quan trọng nhất trong SEO chính là nghiên cứu từ khóa. Bạn cần xác định được những từ khóa mà khách hàng tiềm năng đang tìm kiếm.</p>
        
        <h2>2. Tối ưu nội dung</h2>
        <p>Nội dung là vua trong SEO. Hãy tạo ra những nội dung chất lượng, hữu ích và có giá trị với người dùng.</p>
        
        <h2>3. Tối ưu hình ảnh</h2>
        <p>Hình ảnh cần được tối ưu kích thước và có thẻ alt mô tả chính xác nội dung hình ảnh.</p>
        
        <h2>4. Xây dựng liên kết</h2>
        <p>Xây dựng hệ thống backlink chất lượng từ các website uy tín sẽ giúp cải thiện thứ hạng đáng kể.</p>
        """,
        metadata=DocumentMetadata(
            title="Cách tối ưu SEO cho website bán hàng hiệu quả 2023",
            author="SEO Expert",
            tags=["seo", "marketing", "bán hàng", "tối ưu"]
        )
    )
    
    # Add documents to library
    legal_id = library.add_document(legal_doc)
    seo_id = library.add_document(seo_article)
    
    # Analyze documents
    analysis = library.batch_analyze()
    
    print("Legal Document Analysis:")
    print(json.dumps(analysis[legal_id], indent=2, ensure_ascii=False))
    
    print("\nSEO Article Analysis:")
    print(json.dumps(analysis[seo_id], indent=2, ensure_ascii=False))
    
    # Find related documents
    related = library.find_related_documents("cách tăng traffic website", top_n=2)
    print("\nRelated Documents:")
    print(json.dumps(related, indent=2, ensure_ascii=False))
