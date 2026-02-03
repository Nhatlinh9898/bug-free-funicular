import pandas as pd
from typing import Dict, Any
from config import PROCESSING_CONFIG
from preprocess import DataPreprocessor
from feature_engineering import FeatureEngineer
from validation import DataValidator

class DataPipeline:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.preprocessor = DataPreprocessor(dataset_type, version)
        self.engineer = FeatureEngineer(dataset_type, version)
        self.validator = DataValidator(dataset_type, version)

    def load_data(self, file_path: str) -> pd.DataFrame:
        """Load data from file"""
        if file_path.endswith('.csv'):
            return pd.read_csv(file_path)
        elif file_path.endswith('.json'):
            return pd.read_json(file_path)
        elif file_path.endswith('.parquet'):
            return pd.read_parquet(file_path)
        else:
            raise ValueError(f"Unsupported file format: {file_path}")

    def save_data(self, data: pd.DataFrame, file_path: str) -> None:
        """Save data to file"""
        if file_path.endswith('.csv'):
            data.to_csv(file_path, index=False)
        elif file_path.endswith('.json'):
            data.to_json(file_path, orient='records')
        elif file_path.endswith('.parquet'):
            data.to_parquet(file_path)
        else:
            raise ValueError(f"Unsupported file format: {file_path}")

    def run_pipeline(self, input_path: str, output_path: str) -> pd.DataFrame:
        """Run complete data processing pipeline"""
        # Load data
        data = self.load_data(input_path)
        
        # Validate data
        self.validator.validate_data(data)
        
        # Preprocess data
        data = self.preprocessor.preprocess(data)
        
        # Engineer features
        data = self.engineer.engineer_features(data)
        
        # Save processed data
        self.save_data(data, output_path)
        
        return data

    def run_batch_pipeline(self, input_paths: List[str], output_path: str) -> List[pd.DataFrame]:
        """Run pipeline on batch of files"""
        processed_data = []
        for input_path in input_paths:
            try:
                processed = self.run_pipeline(input_path, output_path)
                processed_data.append(processed)
            except Exception as e:
                print(f"Error processing {input_path}: {str(e)}")
        return processed_data

    def get_pipeline_report(self, input_path: str) -> Dict[str, Any]:
        """Generate a report of the pipeline process"""
        data = self.load_data(input_path)
        report = {
            'input_shape': data.shape,
            'validation_report': self.validator.get_validation_report(data),
            'processed_shape': self.run_pipeline(input_path, input_path.replace('.csv', '_processed.csv')).shape,
            'feature_count': len(self.engineer.features_config[self.dataset_type]['features'])
        }
        return report
