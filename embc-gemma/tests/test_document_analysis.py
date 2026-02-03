"""
Tests for document analysis functionality.
"""

import unittest
import os
import json
from pathlib import Path
from unittest.mock import patch, MagicMock

# Add the parent directory to the Python path
import sys
sys.path.append(str(Path(__file__).parent.parent))

from gemma.gm.lang.document_analysis import (
    FinancialDocumentAnalyzer,
    TechnicalDocumentAnalyzer,
    FinancialRatioType,
    FinancialMetric
)


class TestFinancialDocumentAnalyzer(unittest.TestCase):
    """Tests for FinancialDocumentAnalyzer class."""
    
    def setUp(self):
        """Set up test fixtures."""
        self.analyzer = FinancialDocumentAnalyzer()
        
        # Sample financial document text
        self.financial_text = """
        BÁO CÁO TÀI CHÍNH QUÝ 1/2023
        
        Tổng doanh thu: 1.234.567.890 VNĐ
        Lợi nhuận sau thuế: 234.567.890 VNĐ
        Tổng tài sản: 5.678.901.234 VNĐ
        Nợ phải trả: 2.345.678.901 VNĐ
        Vốn chủ sở hữu: 3.333.222.333 VNĐ
        """
    
    def test_extract_financial_data(self):
        """Test extraction of financial data from text."""
        data = self.analyzer.extract_financial_data(self.financial_text)
        
        # Check that expected keys are present
        self.assertIn('revenue', data)
        self.assertIn('profit', data)
        self.assertIn('assets', data)
        self.assertIn('liabilities', data)
        self.assertIn('equity', data)
        
        # Check that values are positive numbers
        for value in data.values():
            self.assertIsInstance(value, float)
            self.assertGreaterEqual(value, 0)
    
    def test_calculate_financial_ratios(self):
        """Test calculation of financial ratios."""
        # Test with sample data
        financial_data = {
            'revenue': 1000000,
            'profit': 200000,
            'assets': 5000000,
            'liabilities': 3000000,
            'equity': 2000000
        }
        
        ratios = self.analyzer.calculate_financial_ratios(financial_data)
        
        # Should return a list of FinancialMetric objects
        self.assertIsInstance(ratios, list)
        self.assertGreater(len(ratios), 0)
        self.assertIsInstance(ratios[0], FinancialMetric)
        
        # Check ratio calculations
        for ratio in ratios:
            if ratio.name == "Profit Margin":
                self.assertAlmostEqual(ratio.value, 20.0)  # 200,000 / 1,000,000 * 100
            elif ratio.name == "Current Ratio":
                self.assertAlmostEqual(ratio.value, 1.67, places=2)  # 5,000,000 / 3,000,000
            elif ratio.name == "Debt to Equity":
                self.assertAlmostEqual(ratio.value, 1.5)  # 3,000,000 / 2,000,000
    
    def test_analyze_financial_trends(self):
        """Test analysis of financial trends over time."""
        # Sample historical data
        historical_data = [
            {'revenue': 900000, 'profit': 150000},
            {'revenue': 950000, 'profit': 180000},
            {'revenue': 1000000, 'profit': 200000}
        ]
        
        trends = self.analyzer.analyze_financial_trends(historical_data)
        
        # Check that trends were calculated for each metric
        self.assertIn('revenue', trends)
        self.assertIn('profit', trends)
        
        # Check trend calculations
        revenue_trend = trends['revenue']
        self.assertAlmostEqual(revenue_trend['start_value'], 900000)
        self.assertAlmostEqual(revenue_trend['end_value'], 1000000)
        self.assertGreater(revenue_trend['pct_change'], 0)  # Should be increasing
        self.assertEqual(revenue_trend['periods'], 3)


class TestTechnicalDocumentAnalyzer(unittest.TestCase):
    """Tests for TechnicalDocumentAnalyzer class."""
    
    def setUp(self):
        """Set up test fixtures."""
        self.analyzer = TechnicalDocumentAnalyzer()
        
        # Sample technical document text
        self.technical_text = """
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
    
    def test_extract_technical_specs(self):
        """Test extraction of technical specifications."""
        specs = self.analyzer.extract_technical_specs(self.technical_text)
        
        # Check that expected specs are extracted
        self.assertIn('dimensions', specs)
        self.assertIn('weight', specs)
        self.assertIn('voltage', specs)
        self.assertIn('frequency', specs)
        self.assertIn('power', specs)
        
        # Check some values
        self.assertIn('1920 x 1080 x 24 mm', specs['dimensions'])
        self.assertEqual(specs['weight'], '2.5 kg')
        self.assertEqual(specs['power'], '65W')
    
    def test_extract_requirements(self):
        """Test extraction of system requirements."""
        requirements = self.analyzer.extract_requirements(self.technical_text)
        
        # Check that both minimum and recommended requirements are extracted
        self.assertIn('minimum', requirements)
        self.assertIn('recommended', requirements)
        
        # Check that requirements are correctly categorized
        self.assertIn('CPU: Intel Core i3 hoặc tương đương', requirements['minimum'])
        self.assertIn('RAM: 8GB trở lên', requirements['recommended'])
    
    @patch('gemma.gm.lang.document_analysis.SPACY_AVAILABLE', False)
    def test_analyze_technical_complexity_without_spacy(self):
        """Test technical complexity analysis when spaCy is not available."""
        result = self.analyzer.analyze_technical_complexity(self.technical_text)
        self.assertEqual(result, {})
    
    @patch('gemma.gm.lang.document_analysis.SPACY_AVAILABLE', True)
    @patch('gemma.gm.lang.document_analysis.spacy.load')
    def test_analyze_technical_complexity_with_spacy(self, mock_spacy_load):
        """Test technical complexity analysis with spaCy."""
        # Mock spaCy model
        mock_nlp = MagicMock()
        mock_doc = MagicMock()
        mock_nlp.return_value = mock_doc
        mock_spacy_load.return_value = mock_nlp
        
        # Configure mock document
        mock_doc.__len__.return_value = 100
        
        # Run the analysis
        result = self.analyzer.analyze_technical_complexity("Technical document with API and database")
        
        # Check the result structure
        self.assertIn('total_technical_terms', result)
        self.assertIn('unique_technical_terms', result)
        self.assertIn('average_term_frequency', result)
        self.assertIn('complexity_level', result)
        self.assertIn('top_terms', result)


class TestFinancialMetric(unittest.TestCase):
    """Tests for FinancialMetric class."""
    
    def test_to_dict(self):
        """Test conversion of FinancialMetric to dictionary."""
        metric = FinancialMetric(
            name="Profit Margin",
            value=15.5,
            unit="%",
            description="Net profit as a percentage of revenue",
            category=FinancialRatioType.PROFITABILITY,
            period="Q1 2023"
        )
        
        result = metric.to_dict()
        
        self.assertEqual(result['name'], "Profit Margin")
        self.assertEqual(result['value'], 15.5)
        self.assertEqual(result['unit'], "%")
        self.assertEqual(result['description'], "Net profit as a percentage of revenue")
        self.assertEqual(result['category'], "profitability")
        self.assertEqual(result['period'], "Q1 2023")


if __name__ == "__main__":
    unittest.main()
