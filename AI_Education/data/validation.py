import pandas as pd
from typing import Dict, Any, List
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class DataValidator:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.validation_config = PROCESSING_CONFIG['validation']

    def validate_required_fields(self, data: pd.DataFrame) -> bool:
        """Validate required fields are present"""
        required_fields = self.validation_config['required_fields']
        missing_fields = [field for field in required_fields if field not in data.columns]
        if missing_fields:
            raise ValueError(f"Missing required fields: {missing_fields}")
        return True

    def validate_numerical_ranges(self, data: pd.DataFrame) -> bool:
        """Validate numerical values are within allowed ranges"""
        for col, rule in self.validation_config['rules'].items():
            if col in data.columns:
                if 'min' in rule and data[col].min() < rule['min']:
                    raise ValueError(f"Column {col} has values below minimum allowed")
                if 'max' in rule and data[col].max() > rule['max']:
                    raise ValueError(f"Column {col} has values above maximum allowed")
        return True

    def validate_text_length(self, data: pd.DataFrame) -> bool:
        """Validate text field lengths"""
        text_fields = [col for col in data.columns if data[col].dtype == 'object']
        for field in text_fields:
            if data[field].str.len().max() > self.validation_config['max_text_length']:
                raise ValueError(f"Text field {field} exceeds maximum length")
        return True

    def validate_date_formats(self, data: pd.DataFrame) -> bool:
        """Validate date formats"""
        date_fields = [col for col in data.columns if 'date' in col.lower()]
        for field in date_fields:
            try:
                pd.to_datetime(data[field])
            except ValueError:
                raise ValueError(f"Invalid date format in column {field}")
        return True

    def validate_categorical_values(self, data: pd.DataFrame) -> bool:
        """Validate categorical values"""
        categorical_fields = [col for col in data.columns if data[col].dtype == 'object']
        for field in categorical_fields:
            unique_values = data[field].unique()
            if len(unique_values) > self.validation_config['max_categories']:
                raise ValueError(f"Too many unique values in categorical field {field}")
        return True

    def validate_data(self, data: pd.DataFrame) -> bool:
        """Complete validation pipeline"""
        # Validate required fields
        self.validate_required_fields(data)
        
        # Validate numerical ranges
        self.validate_numerical_ranges(data)
        
        # Validate text lengths
        self.validate_text_length(data)
        
        # Validate date formats
        self.validate_date_formats(data)
        
        # Validate categorical values
        self.validate_categorical_values(data)
        
        return True

    def get_validation_report(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate a validation report"""
        report = {
            'required_fields': self.validate_required_fields(data),
            'numerical_ranges': self.validate_numerical_ranges(data),
            'text_lengths': self.validate_text_length(data),
            'date_formats': self.validate_date_formats(data),
            'categorical_values': self.validate_categorical_values(data)
        }
        return report
