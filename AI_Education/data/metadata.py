import json
import pandas as pd
from typing import Dict, Any, List
from datetime import datetime
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from lineage import DataLineage

class DataMetadata:
    def __init__(self, config: Dict[str, Any] = None):
        self.config = config or PROCESSING_CONFIG['metadata']
        self.lineage = DataLineage()
        self.metadata_store = {}

    def create_metadata(self, data: pd.DataFrame, 
                       source_id: str, 
                       metadata: Dict[str, Any]) -> Dict[str, Any]:
        """Create metadata for a dataset"""
        data_metadata = {
            'source_id': source_id,
            'created_at': datetime.now().isoformat(),
            'schema': self._get_schema_metadata(data),
            'statistics': self._get_statistics(data),
            'quality': self._get_quality_metrics(data),
            'lineage': self.lineage.get_lineage_graph(),
            'custom': metadata
        }
        
        self.metadata_store[source_id] = data_metadata
        return data_metadata

    def _get_schema_metadata(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Get schema metadata"""
        return {
            'columns': {
                col: {
                    'type': str(data[col].dtype),
                    'description': self.config['schema'].get(col, {}).get('description', ''),
                    'constraints': self.config['schema'].get(col, {}).get('constraints', {})
                } for col in data.columns
            },
            'primary_key': self.config['schema'].get('primary_key', []),
            'foreign_keys': self.config['schema'].get('foreign_keys', {})
        }

    def _get_statistics(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Get statistical metadata"""
        stats = {}
        
        # Basic statistics
        stats['basic'] = {
            'rows': len(data),
            'columns': len(data.columns),
            'size_mb': round(data.memory_usage(deep=True).sum() / 1e6, 2)
        }
        
        # Numerical statistics
        numerical_cols = data.select_dtypes(include=['number']).columns
        if len(numerical_cols) > 0:
            stats['numerical'] = data[numerical_cols].describe().to_dict()
        
        # Categorical statistics
        categorical_cols = data.select_dtypes(include=['object']).columns
        if len(categorical_cols) > 0:
            stats['categorical'] = {
                col: {
                    'unique_values': data[col].nunique(),
                    'value_counts': data[col].value_counts().to_dict()
                } for col in categorical_cols
            }
        
        return stats

    def _get_quality_metrics(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Get data quality metrics"""
        return {
            'missing_values': data.isnull().sum().to_dict(),
            'duplicates': data.duplicated().sum(),
            'data_types': data.dtypes.to_dict(),
            'value_ranges': {
                col: {
                    'min': data[col].min(),
                    'max': data[col].max(),
                    'mean': data[col].mean()
                } for col in data.select_dtypes(include=['number']).columns
            }
        }

    def update_metadata(self, source_id: str, 
                       updates: Dict[str, Any]) -> Dict[str, Any]:
        """Update existing metadata"""
        if source_id not in self.metadata_store:
            raise ValueError(f"Metadata for source {source_id} not found")
        
        self.metadata_store[source_id].update(updates)
        return self.metadata_store[source_id]

    def get_metadata(self, source_id: str) -> Dict[str, Any]:
        """Get metadata for a source"""
        return self.metadata_store.get(source_id, {})

    def validate_metadata(self, source_id: str, 
                         data: pd.DataFrame) -> Dict[str, Any]:
        """Validate data against metadata"""
        metadata = self.get_metadata(source_id)
        violations = {}
        
        # Validate schema
        schema_violations = self._validate_schema(data, metadata['schema'])
        if schema_violations:
            violations['schema'] = schema_violations
        
        # Validate quality
        quality_violations = self._validate_quality(data, metadata['quality'])
        if quality_violations:
            violations['quality'] = quality_violations
        
        return violations

    def _validate_schema(self, data: pd.DataFrame, 
                        schema: Dict[str, Any]) -> Dict[str, Any]:
        """Validate data against schema"""
        violations = {}
        
        # Check column existence
        missing_columns = set(schema['columns'].keys()) - set(data.columns)
        if missing_columns:
            violations['missing_columns'] = list(missing_columns)
        
        # Check data types
        type_violations = {
            col: str(data[col].dtype)
            for col in data.columns
            if str(data[col].dtype) != schema['columns'][col]['type']
        }
        if type_violations:
            violations['type_mismatches'] = type_violations
        
        return violations

    def _validate_quality(self, data: pd.DataFrame, 
                        quality: Dict[str, Any]) -> Dict[str, Any]:
        """Validate data quality"""
        violations = {}
        
        # Check missing values
        current_missing = data.isnull().sum().to_dict()
        for col, count in current_missing.items():
            if count > quality['missing_values'][col]:
                violations[f"missing_{col}"] = count
        
        # Check duplicates
        if data.duplicated().sum() > quality['duplicates']:
            violations['duplicates'] = data.duplicated().sum()
        
        return violations

    def create_metadata_report(self, source_id: str) -> Dict[str, Any]:
        """Create comprehensive metadata report"""
        metadata = self.get_metadata(source_id)
        
        return {
            'source_id': source_id,
            'timestamp': datetime.now().isoformat(),
            'schema': metadata['schema'],
            'statistics': metadata['statistics'],
            'quality': metadata['quality'],
            'lineage': metadata['lineage'],
            'custom': metadata['custom']
        }

    def create_metadata_dashboard(self, source_id: str) -> Dict[str, Any]:
        """Create metadata dashboard"""
        metadata = self.get_metadata(source_id)
        
        return {
            'overview': {
                'rows': metadata['statistics']['basic']['rows'],
                'columns': metadata['statistics']['basic']['columns'],
                'size': f"{metadata['statistics']['basic']['size_mb']} MB"
            },
            'quality_metrics': {
                'missing_values': sum(metadata['quality']['missing_values'].values()),
                'duplicates': metadata['quality']['duplicates']
            },
            'schema': {
                'columns': len(metadata['schema']['columns']),
                'primary_key': len(metadata['schema']['primary_key']),
                'foreign_keys': len(metadata['schema']['foreign_keys'])
            },
            'lineage': {
                'nodes': len(metadata['lineage']['nodes']),
                'edges': len(metadata['lineage']['edges'])
            }
        }

    def track_metadata_changes(self, source_id: str, 
                             changes: Dict[str, Any]) -> Dict[str, Any]:
        """Track metadata changes"""
        change_log = {
            'timestamp': datetime.now().isoformat(),
            'changes': changes,
            'source_id': source_id
        }
        
        if 'change_log' not in self.metadata_store[source_id]:
            self.metadata_store[source_id]['change_log'] = []
        
        self.metadata_store[source_id]['change_log'].append(change_log)
        return change_log

    def get_change_history(self, source_id: str) -> List[Dict[str, Any]]:
        """Get change history for a source"""
        return self.metadata_store.get(source_id, {}).get('change_log', [])

    def create_version(self, source_id: str, 
                     version: str, 
                     changes: Dict[str, Any]) -> Dict[str, Any]:
        """Create a new version of metadata"""
        version_info = {
            'version': version,
            'timestamp': datetime.now().isoformat(),
            'changes': changes,
            'metadata': self.get_metadata(source_id)
        }
        
        if 'versions' not in self.metadata_store[source_id]:
            self.metadata_store[source_id]['versions'] = []
        
        self.metadata_store[source_id]['versions'].append(version_info)
        return version_info

    def get_version_history(self, source_id: str) -> List[Dict[str, Any]]:
        """Get version history for a source"""
        return self.metadata_store.get(source_id, {}).get('versions', [])
