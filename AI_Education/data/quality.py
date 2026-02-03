import pandas as pd
import numpy as np
from typing import Dict, Any, List
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class DataQualityChecker:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.validation_rules = PROCESSING_CONFIG['validation']['rules']

    def check_missing_values(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Check for missing values"""
        missing_stats = {}
        for col in data.columns:
            missing_count = data[col].isnull().sum()
            missing_percent = (missing_count / len(data)) * 100
            missing_stats[col] = {
                'count': missing_count,
                'percentage': missing_percent,
                'status': missing_percent > 5  # More than 5% missing is considered problematic
            }
        return missing_stats

    def check_duplicates(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Check for duplicate rows"""
        duplicates = data.duplicated().sum()
        return {
            'count': duplicates,
            'percentage': (duplicates / len(data)) * 100,
            'status': duplicates > 0
        }

    def check_outliers(self, data: pd.DataFrame, method: str = 'iqr', threshold: float = 1.5) -> Dict[str, Any]:
        """Check for outliers in numerical columns"""
        outliers = {}
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        
        for col in numerical_cols:
            if method == 'iqr':
                q1 = data[col].quantile(0.25)
                q3 = data[col].quantile(0.75)
                iqr = q3 - q1
                lower_bound = q1 - threshold * iqr
                upper_bound = q3 + threshold * iqr
                
                col_outliers = data[(data[col] < lower_bound) | (data[col] > upper_bound)]
                outliers[col] = {
                    'count': len(col_outliers),
                    'percentage': (len(col_outliers) / len(data)) * 100,
                    'status': len(col_outliers) > 0,
                    'bounds': {'lower': lower_bound, 'upper': upper_bound}
                }
        return outliers

    def check_data_types(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Check if columns match expected data types"""
        type_mismatches = {}
        for col in data.columns:
            current_type = data[col].dtype
            expected_type = self.config['preprocessing']['expected_types'].get(col)
            
            if expected_type and str(current_type) != str(expected_type):
                type_mismatches[col] = {
                    'current_type': str(current_type),
                    'expected_type': str(expected_type),
                    'status': True
                }
        return type_mismatches

    def check_value_ranges(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Check if numerical values fall within expected ranges"""
        range_violations = {}
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        
        for col in numerical_cols:
            min_val = data[col].min()
            max_val = data[col].max()
            
            if col in self.validation_rules:
                rule = self.validation_rules[col]
                if 'min' in rule and min_val < rule['min']:
                    range_violations[col] = {
                        'min_violation': True,
                        'actual_min': min_val,
                        'expected_min': rule['min']
                    }
                if 'max' in rule and max_val > rule['max']:
                    if col not in range_violations:
                        range_violations[col] = {}
                    range_violations[col]['max_violation'] = True
                    range_violations[col]['actual_max'] = max_val
                    range_violations[col]['expected_max'] = rule['max']
        return range_violations

    def check_categorical_values(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Check categorical values for unexpected categories"""
        unexpected_categories = {}
        categorical_cols = [col for col in data.columns if data[col].dtype == 'object']
        
        for col in categorical_cols:
            unique_values = data[col].unique()
            if col in self.config['preprocessing']['allowed_categories']:
                allowed = self.config['preprocessing']['allowed_categories'][col]
                unexpected = set(unique_values) - set(allowed)
                if unexpected:
                    unexpected_categories[col] = {
                        'unexpected_values': list(unexpected),
                        'count': len(unexpected),
                        'status': True
                    }
        return unexpected_categories

    def generate_quality_report(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate comprehensive data quality report"""
        report = {
            'missing_values': self.check_missing_values(data),
            'duplicates': self.check_duplicates(data),
            'outliers': self.check_outliers(data),
            'type_mismatches': self.check_data_types(data),
            'range_violations': self.check_value_ranges(data),
            'unexpected_categories': self.check_categorical_values(data),
            'timestamp': pd.Timestamp.now().isoformat(),
            'dataset_type': self.dataset_type,
            'version': self.version
        }
        return report

    def get_quality_score(self, report: Dict[str, Any]) -> float:
        """Calculate overall data quality score"""
        issues = 0
        total_checks = 0
        
        # Count issues in missing values
        for col in report['missing_values']:
            if report['missing_values'][col]['status']:
                issues += 1
            total_checks += 1
        
        # Count duplicates issue
        if report['duplicates']['status']:
            issues += 1
        total_checks += 1
        
        # Count outlier issues
        for col in report['outliers']:
            if report['outliers'][col]['status']:
                issues += 1
            total_checks += 1
        
        # Count type mismatch issues
        for col in report['type_mismatches']:
            if report['type_mismatches'][col]['status']:
                issues += 1
            total_checks += 1
        
        # Count range violation issues
        for col in report['range_violations']:
            if 'min_violation' in report['range_violations'][col] or \
               'max_violation' in report['range_violations'][col]:
                issues += 1
            total_checks += 1
        
        # Count unexpected category issues
        for col in report['unexpected_categories']:
            if report['unexpected_categories'][col]['status']:
                issues += 1
            total_checks += 1
        
        # Calculate quality score (100% is perfect)
        if total_checks == 0:
            return 100.0
        return round((1 - (issues / total_checks)) * 100, 2)
