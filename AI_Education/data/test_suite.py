import unittest
import pandas as pd
import numpy as np
from typing import Dict, Any
from preprocess import DataPreprocessor
from feature_engineering import FeatureEngineer
from validation import DataValidator
from transformation import DataTransformer
from analysis import DataAnalyzer
from quality import DataQualityChecker
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class TestDataProcessing(unittest.TestCase):
    def setUp(self):
        self.data = pd.DataFrame({
            'numerical_1': np.random.randn(100),
            'numerical_2': np.random.randn(100),
            'categorical_1': np.random.choice(['A', 'B', 'C'], 100),
            'categorical_2': np.random.choice(['X', 'Y', 'Z'], 100),
            'datetime': pd.date_range('2023-01-01', periods=100),
            'text': ['sample text'] * 100
        })
        
        # Add some missing values for testing
        self.data.loc[0:5, 'numerical_1'] = np.nan
        self.data.loc[6:10, 'categorical_1'] = None
        
        self.dataset_type = 'learning_patterns'
        self.version = 'v4'
        self.config = DATASET_CONFIGS[self.dataset_type][self.version]

    def test_preprocessing(self):
        """Test data preprocessing"""
        preprocessor = DataPreprocessor(self.dataset_type, self.version)
        processed = preprocessor.preprocess(self.data.copy())
        
        # Check if missing values are handled
        self.assertFalse(processed.isnull().values.any())
        
        # Check if text is cleaned
        self.assertTrue(all(processed['text'].str.islower()))

    def test_feature_engineering(self):
        """Test feature engineering"""
        engineer = FeatureEngineer(self.dataset_type, self.version)
        features = engineer.engineer_features(self.data.copy())
        
        # Check if new features are created
        self.assertGreater(len(features.columns), len(self.data.columns))
        
        # Check if interaction features exist
        self.assertIn('numerical_1_x_numerical_2', features.columns)

    def test_validation(self):
        """Test data validation"""
        validator = DataValidator(self.dataset_type, self.version)
        
        # Test validation fails with invalid data
        with self.assertRaises(ValueError):
            validator.validate_data(self.data)
            
        # Test validation passes with valid data
        valid_data = self.data.dropna()
        self.assertTrue(validator.validate_data(valid_data))

    def test_transformation(self):
        """Test data transformation"""
        transformer = DataTransformer(self.dataset_type, self.version)
        transformed = transformer.transform(self.data.copy(), self.config['preprocessing'])
        
        # Check if numerical features are normalized
        self.assertTrue((transformed['numerical_1'] >= 0).all())
        self.assertTrue((transformed['numerical_1'] <= 1).all())
        
        # Check if categorical features are encoded
        self.assertTrue(all(isinstance(x, (int, float)) 
                         for x in transformed['categorical_1']))

    def test_analysis(self):
        """Test data analysis"""
        analyzer = DataAnalyzer(self.dataset_type, self.version)
        analysis = analyzer.create_analysis_report(self.data)
        
        # Check if analysis report contains required sections
        self.assertIn('exploratory_analysis', analysis)
        self.assertIn('dimensionality_reduction', analysis)
        self.assertIn('clustering', analysis)

    def test_quality(self):
        """Test data quality checking"""
        quality_checker = DataQualityChecker(self.dataset_type, self.version)
        report = quality_checker.generate_quality_report(self.data)
        
        # Check if quality report contains all sections
        self.assertIn('missing_values', report)
        self.assertIn('duplicates', report)
        self.assertIn('outliers', report)
        
        # Check if quality score is calculated
        self.assertTrue(0 <= quality_checker.get_quality_score(report) <= 100)

    def test_pipeline_integration(self):
        """Test complete pipeline integration"""
        # Create pipeline components
        preprocessor = DataPreprocessor(self.dataset_type, self.version)
        engineer = FeatureEngineer(self.dataset_type, self.version)
        transformer = DataTransformer(self.dataset_type, self.version)
        validator = DataValidator(self.dataset_type, self.version)
        quality_checker = DataQualityChecker(self.dataset_type, self.version)
        
        # Process data through pipeline
        processed = preprocessor.preprocess(self.data.copy())
        features = engineer.engineer_features(processed)
        transformed = transformer.transform(features, self.config['preprocessing'])
        
        # Validate and check quality
        self.assertTrue(validator.validate_data(transformed))
        quality_report = quality_checker.generate_quality_report(transformed)
        quality_score = quality_checker.get_quality_score(quality_report)
        
        # Check final quality score
        self.assertTrue(quality_score >= 80)  # Should be good quality after processing

if __name__ == '__main__':
    unittest.main()
