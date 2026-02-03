import pandas as pd
import numpy as np
import json
from typing import Dict, Any, List
from datetime import datetime
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from validation import DataValidator
from preprocessing import DataPreprocessor

class DataIntegration:
    def __init__(self, config: Dict[str, Any] = None):
        self.config = config or PROCESSING_CONFIG['integration']
        self.validator = DataValidator()
        self.preprocessor = DataPreprocessor()

    def merge_datasets(self, datasets: List[pd.DataFrame], 
                     how: str = 'inner', 
                     on: List[str] = None) -> pd.DataFrame:
        """Merge multiple datasets"""
        merged = datasets[0]
        
        for df in datasets[1:]:
            merged = pd.merge(merged, df, how=how, on=on)
        
        return merged

    def join_datasets(self, left: pd.DataFrame, right: pd.DataFrame, 
                     how: str = 'inner', 
                     on: str = None, 
                     left_on: str = None, 
                     right_on: str = None) -> pd.DataFrame:
        """Join two datasets"""
        return pd.merge(left, right, how=how, on=on, left_on=left_on, right_on=right_on)

    def concatenate_datasets(self, datasets: List[pd.DataFrame], 
                           axis: int = 0, 
                           ignore_index: bool = False) -> pd.DataFrame:
        """Concatenate datasets along specified axis"""
        return pd.concat(datasets, axis=axis, ignore_index=ignore_index)

    def transform_data(self, data: pd.DataFrame, 
                      transformations: List[Dict[str, Any]]) -> pd.DataFrame:
        """Apply multiple transformations to data"""
        transformed = data.copy()
        
        for transform in transformations:
            if transform['type'] == 'rename':
                transformed = transformed.rename(columns=transform['columns'])
            elif transform['type'] == 'select':
                transformed = transformed[transform['columns']]
            elif transform['type'] == 'filter':
                transformed = transformed.query(transform['query'])
            elif transform['type'] == 'aggregate':
                transformed = transformed.groupby(transform['by']).agg(transform['agg'])
            elif transform['type'] == 'pivot':
                transformed = transformed.pivot(**transform['params'])
            
        return transformed

    def integrate_external_data(self, data: pd.DataFrame, 
                              external_source: str, 
                              integration_config: Dict[str, Any]) -> pd.DataFrame:
        """Integrate external data source"""
        if external_source == 'api':
            external_data = self._get_api_data(integration_config['url'])
        elif external_source == 'database':
            external_data = self._get_database_data(integration_config['query'])
        elif external_source == 'file':
            external_data = self._get_file_data(integration_config['path'])
        
        return self.merge_datasets([data, external_data], 
                                 how=integration_config.get('how', 'inner'),
                                 on=integration_config.get('on'))

    def _get_api_data(self, url: str) -> pd.DataFrame:
        """Get data from API"""
        import requests
        response = requests.get(url)
        return pd.DataFrame(response.json())

    def _get_database_data(self, query: str) -> pd.DataFrame:
        """Get data from database"""
        import sqlalchemy
        engine = sqlalchemy.create_engine(self.config['database']['connection_string'])
        return pd.read_sql(query, engine)

    def _get_file_data(self, path: str) -> pd.DataFrame:
        """Get data from file"""
        if path.endswith('.csv'):
            return pd.read_csv(path)
        elif path.endswith('.json'):
            return pd.read_json(path)
        elif path.endswith('.parquet'):
            return pd.read_parquet(path)
        else:
            raise ValueError(f"Unsupported file format: {path}")

    def create_integration_pipeline(self, data: pd.DataFrame, 
                                  pipeline_config: List[Dict[str, Any]]) -> pd.DataFrame:
        """Create integration pipeline"""
        integrated = data.copy()
        
        for step in pipeline_config:
            if step['type'] == 'merge':
                integrated = self.merge_datasets(
                    [integrated] + [pd.read_csv(source) for source in step['sources']],
                    how=step.get('how', 'inner'),
                    on=step.get('on')
                )
            elif step['type'] == 'join':
                integrated = self.join_datasets(
                    integrated,
                    pd.read_csv(step['source']),
                    how=step.get('how', 'inner'),
                    on=step.get('on')
                )
            elif step['type'] == 'concat':
                integrated = self.concatenate_datasets(
                    [integrated] + [pd.read_csv(source) for source in step['sources']],
                    axis=step.get('axis', 0),
                    ignore_index=step.get('ignore_index', False)
                )
            elif step['type'] == 'transform':
                integrated = self.transform_data(integrated, step['transformations'])
            elif step['type'] == 'external':
                integrated = self.integrate_external_data(
                    integrated,
                    step['source_type'],
                    step['config']
                )
            
            # Validate data at each step
            if not self.validator.validate_data(integrated):
                raise ValueError("Data validation failed after integration step")
            
        return integrated

    def create_integration_report(self, integrated_data: pd.DataFrame, 
                                original_data: pd.DataFrame) -> Dict[str, Any]:
        """Create integration report"""
        return {
            'metadata': {
                'timestamp': datetime.now().isoformat(),
                'original_rows': len(original_data),
                'integrated_rows': len(integrated_data),
                'original_columns': len(original_data.columns),
                'integrated_columns': len(integrated_data.columns)
            },
            'quality_metrics': {
                'missing_values': integrated_data.isnull().sum().to_dict(),
                'duplicates': integrated_data.duplicated().sum(),
                'data_types': integrated_data.dtypes.to_dict()
            },
            'integration_summary': {
                'new_columns': list(set(integrated_data.columns) - set(original_data.columns)),
                'lost_columns': list(set(original_data.columns) - set(integrated_data.columns)),
                'row_count_change': len(integrated_data) - len(original_data)
            }
        }
