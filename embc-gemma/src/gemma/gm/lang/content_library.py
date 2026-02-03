"""
Content Library for Documents and SEO Analysis

This module provides tools for managing and analyzing various document types including:
- Contracts
- Reports
- Articles
- SEO standards and content analysis
- Document graph analysis
"""

import os
import re
import json
import uuid
import hashlib
from dataclasses import dataclass, field, asdict
from datetime import datetime
from enum import Enum, auto
from typing import Dict, List, Optional, Any, Tuple, Set, Union
from pathlib import Path
import networkx as nx
import numpy as np
from bs4 import BeautifulSoup
import yaml

# Try to import optional dependencies
try:
    import spacy
    SPACY_AVAILABLE = True
except ImportError:
    SPACY_AVAILABLE = False

try:
    from sklearn.feature_extraction.text import TfidfVectorizer
    from sklearn.metrics.pairwise import cosine_similarity
    SKLEARN_AVAILABLE = True
except ImportError:
    SKLEARN_AVAILABLE = False

# Default paths
DEFAULT_CACHE_DIR = os.path.join(str(Path.home()), ".cache", "embc_gemma", "content_library")
DEFAULT_SEO_RULES_FILE = os.path.join(os.path.dirname(__file__), "data", "seo_rules.yaml")

class DocumentType(Enum):
    """Supported document types."""
    CONTRACT = "contract"
    REPORT = "report"
    ARTICLE = "article"
    SEO_ARTICLE = "seo_article"
    STANDARD = "standard"
    OTHER = "other"

@dataclass
class SEORules:
    """SEO rules and configurations."""
    min_title_length: int = 30
    max_title_length: int = 60
    min_content_length: int = 300
    max_keyword_density: float = 0.03
    max_heading_length: int = 70
    max_meta_description_length: int = 160
    recommended_image_alt: bool = True
    internal_link_count: int = 2
    external_link_count: int = 1
    heading_structure: List[str] = field(
        default_factory=lambda: ["h1", "h2", "h3", "h4", "h5", "h6"]
    )
    stopwords: List[str] = field(
        default_factory=lambda: [
            "và", "hoặc", "nhưng", "mà", "thì", "là", "của", "cho", "với", "từ", "về",
            "có", "được", "các", "những", "này", "khi", "cũng", "đã", "sẽ", "đang"
        ]
    )

    @classmethod
    def from_yaml(cls, filepath: str) -> 'SEORules':
        """Load SEO rules from a YAML file."""
        try:
            with open(filepath, 'r', encoding='utf-8') as f:
                data = yaml.safe_load(f)
                return cls(**data)
        except Exception as e:
            print(f"Error loading SEO rules: {e}")
            return cls()

@dataclass
class DocumentMetadata:
    """Metadata for documents in the library."""
    doc_id: str = field(default_factory=lambda: str(uuid.uuid4()))
    title: str = ""
    doc_type: DocumentType = DocumentType.OTHER
    author: str = ""
    created_at: str = field(default_factory=lambda: datetime.utcnow().isoformat())
    updated_at: str = field(default_factory=lambda: datetime.utcnow().isoformat())
    tags: List[str] = field(default_factory=list)
    language: str = "vi"
    word_count: int = 0
    character_count: int = 0
    seo_score: Optional[float] = None
    custom_fields: Dict[str, Any] = field(default_factory=dict)

    def to_dict(self) -> Dict[str, Any]:
        """Convert metadata to dictionary."""
        data = asdict(self)
        data['doc_type'] = self.doc_type.value
        return data

    @classmethod
    def from_dict(cls, data: Dict[str, Any]) -> 'DocumentMetadata':
        """Create metadata from dictionary."""
        if 'doc_type' in data and isinstance(data['doc_type'], str):
            data['doc_type'] = DocumentType(data['doc_type'])
        return cls(**data)

class ContentDocument:
    """Base class for all document types in the library."""
    
    def __init__(
        self,
        content: str,
        metadata: Optional[DocumentMetadata] = None,
        doc_type: DocumentType = DocumentType.OTHER,
        **kwargs
    ):
        """Initialize a document with content and metadata."""
        self.content = content
        self.metadata = metadata or DocumentMetadata()
        self.metadata.doc_type = doc_type
        self.metadata.word_count = len(content.split())
        self.metadata.character_count = len(content)
        
        # Update metadata with any additional fields
        for key, value in kwargs.items():
            if hasattr(self.metadata, key):
                setattr(self.metadata, key, value)
            else:
                self.metadata.custom_fields[key] = value
    
    def analyze_seo(self, seo_rules: Optional[SEORules] = None) -> Dict[str, Any]:
        """Analyze the document for SEO compliance."""
        if seo_rules is None:
            seo_rules = SEORules()
        
        soup = BeautifulSoup(self.content, 'html.parser')
        text_content = soup.get_text()
        
        # Basic metrics
        word_count = len(text_content.split())
        char_count = len(text_content)
        
        # Extract title and meta description
        title = soup.title.string if soup.title else ""
        meta_desc = soup.find('meta', attrs={'name': 'description'})
        meta_desc = meta_desc['content'] if meta_desc else ""
        
        # Check headings
        headings = {}
        for i in range(1, 7):
            h_tags = soup.find_all(f'h{i}')
            headings[f'h{i}'] = [h.get_text().strip() for h in h_tags]
        
        # Check images
        images = soup.find_all('img')
        images_with_alt = [img for img in images if img.get('alt')]
        
        # Check links
        links = soup.find_all('a')
        internal_links = [link for link in links if self._is_internal_link(link.get('href', ''))]
        external_links = [link for link in links if not self._is_internal_link(link.get('href', ''))]
        
        # Calculate SEO score (simplified)
        score = 0
        max_score = 100
        
        # Title check
        title_len = len(title)
        if seo_rules.min_title_length <= title_len <= seo_rules.max_title_length:
            score += 20
        
        # Meta description check
        if len(meta_desc) <= seo_rules.max_meta_description_length:
            score += 10
        
        # Content length check
        if word_count >= seo_rules.min_content_length:
            score += 10
        
        # Image alt text check
        if images:
            alt_ratio = len(images_with_alt) / len(images)
            score += min(10, int(alt_ratio * 10))
        
        # Headings structure check
        if 'h1' in headings and len(headings['h1']) == 1:
            score += 10
        
        # Internal links check
        if len(internal_links) >= seo_rules.internal_link_count:
            score += 10
        
        # External links check
        if len(external_links) >= seo_rules.external_link_count:
            score += 10
        
        # Update metadata
        self.metadata.seo_score = (score / max_score) * 100
        
        return {
            'seo_score': self.metadata.seo_score,
            'word_count': word_count,
            'character_count': char_count,
            'title_length': title_len,
            'meta_description_length': len(meta_desc),
            'heading_counts': {k: len(v) for k, v in headings.items()},
            'images': len(images),
            'images_with_alt': len(images_with_alt),
            'internal_links': len(internal_links),
            'external_links': len(external_links)
        }
    
    def _is_internal_link(self, url: str) -> bool:
        """Check if a URL is internal."""
        if not url:
            return False
        return url.startswith(('/', './', '../')) or '://' not in url
    
    def to_dict(self) -> Dict[str, Any]:
        """Convert document to dictionary."""
        return {
            'content': self.content,
            'metadata': self.metadata.to_dict()
        }
    
    @classmethod
    def from_dict(cls, data: Dict[str, Any]) -> 'ContentDocument':
        """Create document from dictionary."""
        metadata = DocumentMetadata.from_dict(data.get('metadata', {}))
        return cls(
            content=data['content'],
            metadata=metadata
        )

class ContractDocument(ContentDocument):
    """Class for contract documents."""
    
    def __init__(self, content: str, **kwargs):
        """Initialize a contract document."""
        metadata = kwargs.pop('metadata', None)
        super().__init__(content, metadata, DocumentType.CONTRACT, **kwargs)
    
    def extract_parties(self) -> Dict[str, List[str]]:
        """Extract parties from contract."""
        # Simple pattern matching for Vietnamese contract parties
        patterns = [
            r'BÊN (?:A|THỨ NHẤT)[:.]?\s*([^\n\r]+)',
            r'BÊN (?:B|THỨ HAI)[:.]?\s*([^\n\r]+)',
            r'BÊN (?:C|THỨ BA)[:.]?\s*([^\n\r]+)'
        ]
        
        parties = {'A': [], 'B': [], 'C': []}
        for i, pattern in enumerate(patterns):
            matches = re.findall(pattern, self.content, re.IGNORECASE | re.MULTILINE)
            party_key = chr(65 + i)  # A, B, C
            parties[party_key] = [m.strip() for m in matches if m.strip()]
        
        return parties

class ReportDocument(ContentDocument):
    """Class for report documents."""
    
    def __init__(self, content: str, **kwargs):
        """Initialize a report document."""
        metadata = kwargs.pop('metadata', None)
        super().__init__(content, metadata, DocumentType.REPORT, **kwargs)
    
    def extract_sections(self) -> Dict[str, str]:
        """Extract sections from report."""
        # This is a simple implementation; can be enhanced with more sophisticated parsing
        sections = {}
        current_section = "introduction"
        sections[current_section] = ""
        
        # Simple section detection
        lines = self.content.split('\n')
        for line in lines:
            line = line.strip()
            if not line:
                continue
                
            # Check for section headers
            if line.startswith('# '):
                current_section = line[1:].strip().lower().replace(' ', '_')
                sections[current_section] = ""
            else:
                sections[current_section] += line + "\n"
        
        return sections

class ContentLibrary:
    """Main class for managing a library of documents."""
    
    def __init__(self, cache_dir: str = DEFAULT_CACHE_DIR):
        """Initialize the content library."""
        self.cache_dir = cache_dir
        self.documents: Dict[str, ContentDocument] = {}
        self.graph = nx.Graph()
        self.seo_rules = SEORules()
        
        # Create cache directory if it doesn't exist
        os.makedirs(cache_dir, exist_ok=True)
        
        # Try to load default SEO rules
        try:
            self.seo_rules = SEORules.from_yaml(DEFAULT_SEO_RULES_FILE)
        except Exception as e:
            print(f"Could not load default SEO rules: {e}")
    
    def add_document(self, document: ContentDocument) -> str:
        """Add a document to the library."""
        doc_id = document.metadata.doc_id
        self.documents[doc_id] = document
        
        # Add to graph
        self.graph.add_node(doc_id, **document.metadata.to_dict())
        
        return doc_id
    
    def remove_document(self, doc_id: str) -> bool:
        """Remove a document from the library."""
        if doc_id in self.documents:
            del self.documents[doc_id]
            self.graph.remove_node(doc_id)
            return True
        return False
    
    def get_document(self, doc_id: str) -> Optional[ContentDocument]:
        """Get a document by ID."""
        return self.documents.get(doc_id)
    
    def search(self, query: str, top_n: int = 10) -> List[Dict[str, Any]]:
        """Search for documents matching a query."""
        if not SKLEARN_AVAILABLE:
            raise ImportError("scikit-learn is required for search functionality")
        
        # Simple TF-IDF based search
        docs = list(self.documents.values())
        if not docs:
            return []
        
        # Extract text content
        texts = [doc.content for doc in docs]
        texts.append(query)
        
        # Create TF-IDF vectors
        vectorizer = TfidfVectorizer(stop_words=self.seo_rules.stopwords)
        try:
            tfidf_matrix = vectorizer.fit_transform(texts)
            
            # Calculate similarity
            query_vector = tfidf_matrix[-1]
            doc_vectors = tfidf_matrix[:-1]
            
            similarities = cosine_similarity(query_vector, doc_vectors).flatten()
            
            # Get top N results
            top_indices = similarities.argsort()[-top_n:][::-1]
            
            results = []
            for idx in top_indices:
                if similarities[idx] > 0:
                    doc = docs[idx]
                    results.append({
                        'doc_id': doc.metadata.doc_id,
                        'title': doc.metadata.title,
                        'doc_type': doc.metadata.doc_type.value,
                        'similarity': float(similarities[idx]),
                        'snippet': doc.content[:200] + '...' if len(doc.content) > 200 else doc.content
                    })
            
            return results
            
        except Exception as e:
            print(f"Error during search: {e}")
            return []
    
    def analyze_seo(self, doc_id: Optional[str] = None) -> Dict[str, Any]:
        """Analyze SEO for a document or all documents."""
        if doc_id:
            doc = self.get_document(doc_id)
            if doc:
                return doc.analyze_seo(self.seo_rules)
            return {}
        
        results = {}
        for doc_id, doc in self.documents.items():
            results[doc_id] = doc.analyze_seo(self.seo_rules)
        
        return results
    
    def build_document_graph(self, similarity_threshold: float = 0.3) -> nx.Graph:
        """Build a graph of document similarities."""
        if not SKLEARN_AVAILABLE:
            raise ImportError("scikit-learn is required for document graph functionality")
        
        docs = list(self.documents.values())
        if not docs:
            return self.graph
        
        # Clear existing edges
        self.graph.clear_edges()
        
        # Extract text content
        texts = [doc.content for doc in docs]
        doc_ids = [doc.metadata.doc_id for doc in docs]
        
        # Create TF-IDF vectors
        vectorizer = TfidfVectorizer(stop_words=self.seo_rules.stopwords)
        try:
            tfidf_matrix = vectorizer.fit_transform(texts)
            
            # Calculate similarity matrix
            similarity_matrix = cosine_similarity(tfidf_matrix)
            
            # Add edges based on similarity
            for i in range(len(docs)):
                for j in range(i + 1, len(docs)):
                    similarity = similarity_matrix[i, j]
                    if similarity >= similarity_threshold:
                        self.graph.add_edge(
                            doc_ids[i],
                            doc_ids[j],
                            weight=float(similarity)
                        )
            
            return self.graph
            
        except Exception as e:
            print(f"Error building document graph: {e}")
            return self.graph
    
    def find_similar_documents(self, doc_id: str, top_n: int = 5) -> List[Dict[str, Any]]:
        """Find documents similar to the given document."""
        if doc_id not in self.documents:
            return []
        
        # Build or update graph
        self.build_document_graph()
        
        # Get similar documents using networkx
        similar = []
        for neighbor, data in self.graph[doc_id].items():
            similar.append({
                'doc_id': neighbor,
                'similarity': data.get('weight', 0),
                'title': self.documents[neighbor].metadata.title,
                'doc_type': self.documents[neighbor].metadata.doc_type.value
            })
        
        # Sort by similarity and return top N
        similar.sort(key=lambda x: x['similarity'], reverse=True)
        return similar[:top_n]
    
    def save_library(self, filepath: str) -> bool:
        """Save the library to a file."""
        try:
            data = {
                'documents': {
                    doc_id: doc.to_dict()
                    for doc_id, doc in self.documents.items()
                },
                'seo_rules': asdict(self.seo_rules)
            }
            
            with open(filepath, 'w', encoding='utf-8') as f:
                json.dump(data, f, ensure_ascii=False, indent=2)
            
            return True
            
        except Exception as e:
            print(f"Error saving library: {e}")
            return False
    
    @classmethod
    def load_library(cls, filepath: str) -> 'ContentLibrary':
        """Load a library from a file."""
        try:
            with open(filepath, 'r', encoding='utf-8') as f:
                data = json.load(f)
            
            # Create new library
            library = cls()
            
            # Load documents
            for doc_id, doc_data in data.get('documents', {}).items():
                doc_type = doc_data.get('metadata', {}).get('doc_type')
                
                # Create appropriate document type
                if doc_type == DocumentType.CONTRACT.value:
                    doc = ContractDocument.from_dict(doc_data)
                elif doc_type == DocumentType.REPORT.value:
                    doc = ReportDocument.from_dict(doc_data)
                else:
                    doc = ContentDocument.from_dict(doc_data)
                
                library.documents[doc_id] = doc
            
            # Load SEO rules if available
            if 'seo_rules' in data:
                library.seo_rules = SEORules(**data['seo_rules'])
            
            # Rebuild graph
            library.build_document_graph()
            
            return library
            
        except Exception as e:
            print(f"Error loading library: {e}")
            return cls()

# Example usage
if __name__ == "__main__":
    # Create a new library
    library = ContentLibrary()
    
    # Add some documents
    contract = ContractDocument(
        """
        HỢP ĐỒNG DỊCH VỤ
        
        BÊN A: CÔNG TY TNHH ABC
        Địa chỉ: 123 Đường ABC, Quận 1, TP.HCM
        
        BÊN B: CÁ NHÂN NGUYỄN VĂN A
        Địa chỉ: 456 Đường XYZ, Quận 2, TP.HCM
        
        NỘI DUNG HỢP ĐỒNG:
        Bên A đồng ý cung cấp dịch vụ thiết kế website cho Bên B với giá 50,000,000 VNĐ.
        """,
        metadata=DocumentMetadata(
            title="Hợp đồng thiết kế website",
            author="Hệ thống",
            tags=["hợp đồng", "dịch vụ", "thiết kế"]
        )
    )
    
    report = ReportDocument(
        """
        # BÁO CÁO DOANH THU QUÝ 1/2023
        
        ## Tổng quan
        Doanh thu quý 1 đạt 5 tỷ đồng, tăng 20% so với cùng kỳ năm ngoái.
        
        ## Chi tiết doanh thu
        - Tháng 1: 1.5 tỷ đồng
        - Tháng 2: 1.8 tỷ đồng
        - Tháng 3: 1.7 tỷ đồng
        
        ## Kết luận
        Tăng trưởng ổn định, cần đẩy mạnh bán hàng trong quý tới.
        """,
        metadata=DocumentMetadata(
            title="Báo cáo doanh thu Q1/2023",
            author="Phòng Kế toán",
            tags=["báo cáo", "tài chính", "doanh thu"]
        )
    )
    
    # Add documents to library
    library.add_document(contract)
    library.add_document(report)
    
    # Analyze SEO
    seo_analysis = library.analyze_seo()
    print("SEO Analysis:", json.dumps(seo_analysis, indent=2, ensure_ascii=False))
    
    # Search for documents
    search_results = library.search("thiết kế website")
    print("\nSearch Results:", json.dumps(search_results, indent=2, ensure_ascii=False))
    
    # Save library
    library.save_library("content_library.json")
