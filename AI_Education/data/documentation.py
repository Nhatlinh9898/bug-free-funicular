import os
import json
from typing import Dict, Any, List
from datetime import datetime
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from quality import DataQualityChecker
from analysis import DataAnalyzer

class DataDocumentationGenerator:
    def __init__(self, dataset_type: str, version: str, output_dir: str = None):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.output_dir = output_dir or PROCESSING_CONFIG['documentation']['output_dir']
        if not os.path.exists(self.output_dir):
            os.makedirs(self.output_dir)

    def generate_schema_documentation(self) -> Dict[str, Any]:
        """Generate documentation for dataset schema"""
        schema = {
            'dataset_type': self.dataset_type,
            'version': self.version,
            'description': self.config.get('description', ''),
            'features': []
        }
        
        for feature in self.config['features']:
            feature_doc = {
                'name': feature,
                'type': self.config['preprocessing']['expected_types'].get(feature, 'unknown'),
                'description': self.config['preprocessing']['descriptions'].get(feature, ''),
                'allowed_values': self.config['preprocessing']['allowed_categories'].get(feature),
                'constraints': {
                    'min': self.config['validation']['rules'].get(feature, {}).get('min'),
                    'max': self.config['validation']['rules'].get(feature, {}).get('max')
                }
            }
            schema['features'].append(feature_doc)
        
        return schema

    def generate_processing_documentation(self) -> Dict[str, Any]:
        """Generate documentation for data processing pipeline"""
        processing = {
            'preprocessing': {
                'text_cleaning': PROCESSING_CONFIG['preprocessing']['text_cleaning'],
                'normalization': PROCESSING_CONFIG['preprocessing']['normalization'],
                'encoding': PROCESSING_CONFIG['preprocessing']['encoding']
            },
            'feature_engineering': {
                'time_features': PROCESSING_CONFIG['features']['time_features'],
                'interaction_features': PROCESSING_CONFIG['features']['interaction_features'],
                'polynomial_features': PROCESSING_CONFIG['features']['polynomial_features']
            },
            'validation': {
                'rules': PROCESSING_CONFIG['validation']['rules'],
                'thresholds': PROCESSING_CONFIG['validation']['thresholds']
            }
        }
        return processing

    def generate_quality_documentation(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate documentation for data quality metrics"""
        quality_checker = DataQualityChecker(self.dataset_type, self.version)
        quality_report = quality_checker.generate_quality_report(data)
        
        quality_doc = {
            'quality_score': quality_checker.get_quality_score(quality_report),
            'missing_values': quality_report['missing_values'],
            'duplicates': quality_report['duplicates'],
            'outliers': quality_report['outliers'],
            'type_mismatches': quality_report['type_mismatches'],
            'range_violations': quality_report['range_violations'],
            'unexpected_categories': quality_report['unexpected_categories']
        }
        return quality_doc

    def generate_analysis_documentation(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate documentation for data analysis"""
        analyzer = DataAnalyzer(self.dataset_type, self.version)
        analysis_report = analyzer.create_analysis_report(data)
        
        analysis_doc = {
            'exploratory_analysis': analysis_report['exploratory_analysis'],
            'dimensionality_reduction': analysis_report['dimensionality_reduction'],
            'clustering': analysis_report['clustering'],
            'relationships': analysis_report['relationships'],
            'insights': analyzer.get_insights(analysis_report)
        }
        return analysis_doc

    def generate_performance_documentation(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate documentation for data processing performance"""
        import time
        
        performance = {}
        
        # Measure preprocessing time
        start = time.time()
        preprocessor = DataPreprocessor(self.dataset_type, self.version)
        preprocessor.preprocess(data.copy())
        performance['preprocessing_time'] = time.time() - start
        
        # Measure feature engineering time
        start = time.time()
        engineer = FeatureEngineer(self.dataset_type, self.version)
        engineer.engineer_features(data.copy())
        performance['feature_engineering_time'] = time.time() - start
        
        # Measure transformation time
        start = time.time()
        transformer = DataTransformer(self.dataset_type, self.version)
        transformer.transform(data.copy(), self.config['preprocessing'])
        performance['transformation_time'] = time.time() - start
        
        return performance

    def save_documentation(self, documentation: Dict[str, Any], filename: str) -> None:
        """Save documentation to file"""
        output_path = os.path.join(self.output_dir, filename)
        with open(output_path, 'w') as f:
            json.dump(documentation, f, indent=4, default=str)

    def generate_comprehensive_documentation(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate comprehensive documentation"""
        documentation = {
            'metadata': {
                'dataset_type': self.dataset_type,
                'version': self.version,
                'timestamp': datetime.now().isoformat(),
                'generated_by': 'DataDocumentationGenerator'
            },
            'schema': self.generate_schema_documentation(),
            'processing': self.generate_processing_documentation(),
            'quality': self.generate_quality_documentation(data),
            'analysis': self.generate_analysis_documentation(data),
            'performance': self.generate_performance_documentation(data)
        }
        
        # Save documentation
        self.save_documentation(documentation, f'documentation_{self.dataset_type}_v{self.version}.json')
        
        return documentation
