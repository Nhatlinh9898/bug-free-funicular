"""
Advanced Document Analysis Module

This module provides advanced analysis capabilities for various document types,
including financial reports, technical documents, and legal contracts.
"""

from typing import Dict, List, Optional, Any, Tuple, Set
import re
import json
from dataclasses import dataclass, field
from datetime import datetime
from enum import Enum
import statistics
from collections import Counter

# Try to import optional dependencies
try:
    import spacy
    from spacy.lang.vi import Vietnamese
    SPACY_AVAILABLE = True
except ImportError:
    SPACY_AVAILABLE = False

class FinancialRatioType(Enum):
    """Types of financial ratios."""
    PROFITABILITY = "profitability"
    LIQUIDITY = "liquidity"
    LEVERAGE = "leverage"
    EFFICIENCY = "efficiency"
    VALUATION = "valuation"

@dataclass
class FinancialMetric:
    """Financial metric with name, value, and unit."""
    name: str
    value: float
    unit: str
    description: str = ""
    category: Optional[FinancialRatioType] = None
    period: Optional[str] = None
    
    def to_dict(self) -> Dict[str, Any]:
        """Convert to dictionary."""
        return {
            'name': self.name,
            'value': self.value,
            'unit': self.unit,
            'description': self.description,
            'category': self.category.value if self.category else None,
            'period': self.period
        }

class FinancialDocumentAnalyzer:
    """Analyzer for financial documents and reports."""
    
    def __init__(self, nlp_model: Optional[str] = None):
        """Initialize the financial document analyzer."""
        self.nlp_model = nlp_model
        self._nlp = None
    
    @property
    def nlp(self):
        """Lazy load the NLP model."""
        if self._nlp is None and SPACY_AVAILABLE:
            try:
                self._nlp = spacy.load(self.nlp_model) if self.nlp_model else Vietnamese()
            except OSError:
                self._nlp = Vietnamese()
        return self._nlp
    
    def extract_financial_data(self, text: str) -> Dict[str, Any]:
        """Extract financial data from text."""
        # This is a simplified implementation
        # In production, you'd want to use more sophisticated parsing
        
        # Common financial terms and their patterns
        patterns = {
            'revenue': r'(doanh thu|tổng doanh thu|revenue|sales)[\s:]+([\d,.]+)',
            'profit': r'(lợi nhuận|profit)[\s:]+([\d,.]+)',
            'assets': r'(tổng tài sản|total assets?)[\s:]+([\d,.]+)',
            'liabilities': r'(nợ phải trả|liabilities)[\s:]+([\d,.]+)',
            'equity': r'(vốn chủ sở hữu|equity)[\s:]+([\d,.]+)'
        }
        
        results = {}
        text = text.replace(',', '')  # Remove thousands separators
        
        for key, pattern in patterns.items():
            match = re.search(pattern, text, re.IGNORECASE)
            if match:
                try:
                    # Try to extract the number after the label
                    value = float(re.sub(r'[^\d.]', '', match.group(2)))
                    results[key] = value
                except (IndexError, ValueError):
                    continue
        
        return results
    
    def calculate_financial_ratios(self, financial_data: Dict[str, float]) -> List[FinancialMetric]:
        """Calculate financial ratios from extracted data."""
        metrics = []
        
        # Profitability Ratios
        if 'revenue' in financial_data and 'profit' in financial_data and financial_data['revenue'] > 0:
            profit_margin = (financial_data['profit'] / financial_data['revenue']) * 100
            metrics.append(FinancialMetric(
                name="Profit Margin",
                value=round(profit_margin, 2),
                unit="%",
                category=FinancialRatioType.PROFITABILITY,
                description="Net profit as a percentage of revenue"
            ))
        
        # Liquidity Ratios
        if 'assets' in financial_data and 'liabilities' in financial_data and financial_data['liabilities'] > 0:
            current_ratio = financial_data['assets'] / financial_data['liabilities']
            metrics.append(FinancialMetric(
                name="Current Ratio",
                value=round(current_ratio, 2),
                unit="x",
                category=FinancialRatioType.LIQUIDITY,
                description="Ability to cover short-term liabilities with short-term assets"
            ))
        
        # Leverage Ratios
        if 'liabilities' in financial_data and 'equity' in financial_data and financial_data['equity'] > 0:
            debt_to_equity = financial_data['liabilities'] / financial_data['equity']
            metrics.append(FinancialMetric(
                name="Debt to Equity",
                value=round(debt_to_equity, 2),
                unit="x",
                category=FinancialRatioType.LEVERAGE,
                description="Relative proportion of shareholders' equity and debt"
            ))
        
        return metrics
    
    def analyze_financial_trends(self, historical_data: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Analyze trends in financial data over time."""
        if not historical_data or len(historical_data) < 2:
            return {}
        
        # Extract values for each metric
        metrics = {}
        for data in historical_data:
            for key, value in data.items():
                if key not in metrics:
                    metrics[key] = []
                metrics[key].append(value)
        
        # Calculate trends
        trends = {}
        for metric, values in metrics.items():
            if len(values) < 2:
                continue
                
            # Simple trend calculation (percentage change)
            start_value = values[0]
            end_value = values[-1]
            if start_value != 0:
                pct_change = ((end_value - start_value) / abs(start_value)) * 100
            else:
                pct_change = float('inf')
            
            # Calculate average
            avg = statistics.mean(values)
            
            # Determine trend direction
            if pct_change > 5:
                direction = "increasing"
            elif pct_change < -5:
                direction = "decreasing"
            else:
                direction = "stable"
            
            trends[metric] = {
                'start_value': start_value,
                'end_value': end_value,
                'pct_change': round(pct_change, 2),
                'average': round(avg, 2),
                'direction': direction,
                'periods': len(values)
            }
        
        return trends

class TechnicalDocumentAnalyzer:
    """Analyzer for technical documents and specifications."""
    
    def __init__(self, nlp_model: Optional[str] = None):
        """Initialize the technical document analyzer."""
        self.nlp_model = nlp_model
        self._nlp = None
    
    @property
    def nlp(self):
        """Lazy load the NLP model."""
        if self._nlp is None and SPACY_AVAILABLE:
            try:
                self._nlp = spacy.load(self.nlp_model) if self.nlp_model else Vietnamese()
            except OSError:
                self._nlp = Vietnamese()
        return self._nlp
    
    def extract_technical_specs(self, text: str) -> Dict[str, Any]:
        """Extract technical specifications from text."""
        # Common technical specification patterns
        patterns = {
            'dimensions': r'(kích thước|dimensions?)[\s:]+([\d\.\sx×]+(?:\s*[mc]?m\b|\s*mm\b|\s*cm\b|\s*inch\b|\s*"))',
            'weight': r'(trọng lượng|weight)[\s:]+([\d\.]+)\s*(g|kg|lb|lbs|kg\.?|g\.?)',
            'power': r'(công suất|power)[\s:]+([\d\.]+)\s*(W|kW|HP|watt)',
            'voltage': r'(điện áp|voltage)[\s:]+([\d\.\-–]+)\s*(V|mV|kV|volt)',
            'current': r'(dòng điện|current)[\s:]+([\d\.\-–]+)\s*(A|mA|μA|amp)',
            'frequency': r'(tần số|frequency)[\s:]+([\d\.\-–]+)\s*(Hz|kHz|MHz|GHz)'
        }
        
        results = {}
        
        for key, pattern in patterns.items():
            matches = re.finditer(pattern, text, re.IGNORECASE)
            values = []
            for match in matches:
                try:
                    value = match.group(2).strip()
                    unit = match.group(3) if len(match.groups()) > 2 else ''
                    values.append(f"{value} {unit}".strip())
                except (IndexError, AttributeError):
                    continue
            
            if values:
                results[key] = values[0] if len(values) == 1 else values
        
        return results
    
    def extract_requirements(self, text: str) -> Dict[str, List[str]]:
        """Extract system requirements or specifications."""
        # Simple pattern matching for requirements
        requirements = {
            'minimum': [],
            'recommended': []
        }
        
        # Look for requirement sections
        min_pattern = r'(?:yêu cầu tối thiểu|minimum requirements?)[:;]\s*([^\n]+)'
        rec_pattern = r'(?:yêu cầu khuyến nghị|recommended requirements?)[:;]\s*([^\n]+)'
        
        # Extract minimum requirements
        min_matches = re.finditer(min_pattern, text, re.IGNORECASE | re.MULTILINE)
        for match in min_matches:
            requirements['minimum'].append(match.group(1).strip())
        
        # Extract recommended requirements
        rec_matches = re.finditer(rec_pattern, text, re.IGNORECASE | re.MULTILINE)
        for match in rec_matches:
            requirements['recommended'].append(match.group(1).strip())
        
        return requirements
    
    def analyze_technical_complexity(self, text: str) -> Dict[str, Any]:
        """Analyze the technical complexity of a document."""
        if not SPACY_AVAILABLE or not self.nlp:
            return {}
        
        doc = self.nlp(text)
        
        # Count technical terms (simplified)
        technical_terms = [
            'API', 'algorithm', 'bandwidth', 'cache', 'database', 'encryption',
            'framework', 'gigabyte', 'hardware', 'interface', 'javascript',
            'kernel', 'latency', 'machine learning', 'network', 'optimization',
            'protocol', 'query', 'runtime', 'scalability', 'throughput',
            'virtualization', 'workflow', 'XML', 'yottabyte', 'zero-day'
        ]
        
        # Count technical terms in the document
        term_counts = Counter()
        for term in technical_terms:
            term_counts[term] = text.lower().count(term.lower())
        
        # Calculate complexity score (simplified)
        total_terms = sum(term_counts.values())
        unique_terms = sum(1 for count in term_counts.values() if count > 0)
        avg_term_freq = total_terms / len(term_counts) if term_counts else 0
        
        # Determine complexity level
        if unique_terms > 15 and avg_term_freq > 3:
            complexity = "high"
        elif unique_terms > 5 or avg_term_freq > 1:
            complexity = "medium"
        else:
            complexity = "low"
        
        return {
            'total_technical_terms': total_terms,
            'unique_technical_terms': unique_terms,
            'average_term_frequency': round(avg_term_freq, 2),
            'complexity_level': complexity,
            'top_terms': dict(term_counts.most_common(5))
        }

# Example usage
if __name__ == "__main__":
    # Example financial analysis
    financial_text = """
    BÁO CÁO TÀI CHÍNH QUÝ 1/2023
    
    Tổng doanh thu: 1.234.567.890 VNĐ
    Lợi nhuận sau thuế: 234.567.890 VNĐ
    Tổng tài sản: 5.678.901.234 VNĐ
    Nợ phải trả: 2.345.678.901 VNĐ
    Vốn chủ sở hữu: 3.333.222.333 VNĐ
    """
    
    financial_analyzer = FinancialDocumentAnalyzer()
    financial_data = financial_analyzer.extract_financial_data(financial_text)
    ratios = financial_analyzer.calculate_financial_ratios(financial_data)
    
    print("Financial Analysis:")
    for ratio in ratios:
        print(f"- {ratio.name}: {ratio.value} {ratio.unit}")
    
    # Example technical analysis
    technical_text = """
    THÔNG SỐ KỸ THUẬT
    
    Kích thước: 1920 x 1080 x 24 mm
    Trọng lượng: 2.5 kg
    Điện áp: 220V - 240V
    Tần số: 50/60 Hz
    Công suất: 65W
    
    Yêu cầu hệ thống tối thiểu:
    - CPU: Intel Core i3 hoặc tương đương
    - RAM: 4GB
    - Ổ cứng: 256GB SSD
    
    Yêu cầu hệ thống khuyến nghị:
    - CPU: Intel Core i5 hoặc cao hơn
    - RAM: 8GB trở lên
    - Ổ cứng: 512GB SSD trở lên
    """
    
    technical_analyzer = TechnicalDocumentAnalyzer()
    specs = technical_analyzer.extract_technical_specs(technical_text)
    requirements = technical_analyzer.extract_requirements(technical_text)
    complexity = technical_analyzer.analyze_technical_complexity(technical_text)
    
    print("\nTechnical Specifications:")
    for key, value in specs.items():
        print(f"- {key}: {value}")
    
    print("\nSystem Requirements:")
    for req_type, reqs in requirements.items():
        if reqs:
            print(f"{req_type.capitalize()}: {', '.join(reqs)}")
