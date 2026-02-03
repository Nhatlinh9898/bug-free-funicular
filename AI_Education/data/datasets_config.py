from typing import Dict, Any
import os

# Dataset configurations
DATASET_CONFIGS: Dict[str, Dict[str, Any]] = {
    # Learning Analytics Datasets
    'learning_patterns': {
        'v1': {
            'file_path': os.path.join(os.getenv('DATASETS_DIR', ''), 'learning_patterns_v1.csv'),
            'features': [
                'learning_speed',
                'attention_span',
                'engagement_score'
            ],
            'preprocessing': {
                'normalization': True,
                'scaling': False,
                'encoding': 'one_hot'
            }
        },
        'v2': {
            'file_path': os.path.join(os.getenv('DATASETS_DIR', ''), 'learning_patterns_v2.csv'),
            'features': [
                'learning_speed',
                'attention_span',
                'retention_rate',
                'completion_rate'
            ],
            'preprocessing': {
                'normalization': True,
                'scaling': True,
                'encoding': 'label'
            }
        },
        'v3': {
            'file_path': os.path.join(os.getenv('DATASETS_DIR', ''), 'learning_patterns_v3.csv'),
            'features': [
                'learning_speed',
                'attention_span',
                'retention_rate',
                'learning_style',
                'learning_efficiency'
            ],
            'preprocessing': {
                'normalization': True,
                'scaling': True,
                'encoding': 'one_hot'
            }
        },
        'v4': {
            'file_path': os.path.join(os.getenv('DATASETS_DIR', ''), 'learning_patterns_v4.csv'),
            'features': [
                'learning_speed',
                'attention_span',
                'retention_rate',
                'learning_style',
                'learning_mode',
                'mode_score'
            ],
            'preprocessing': {
                'normalization': True,
                'scaling': True,
                'encoding': 'one_hot'
            }
        }
    },

    # Content Generation Datasets
    'content_requests': {
        'v1': {
            'file_path': os.path.join(os.getenv('DATASETS_DIR', ''), 'content_requests_v1.csv'),
            'features': [
                'topic',
                'format',
                'length',
                'content_quality'
            ],
            'preprocessing': {
                'text_cleaning': True,
                'normalization': True,
                'encoding': 'one_hot'
            }
        },
        'v2': {
            'file_path': os.path.join(os.getenv('DATASETS_DIR', ''), 'content_requests_v2.csv'),
            'features': [
                'topic',
                'format',
                'length',
                'style',
                'style_score'
            ],
            'preprocessing': {
                'text_cleaning': True,
                'normalization': True,
                'encoding': 'one_hot'
            }
        },
        'v3': {
            'file_path': os.path.join(os.getenv('DATASETS_DIR', ''), 'content_requests_v3.csv'),
            'features': [
                'topic',
                'format',
                'length',
                'style',
                'purpose',
                'purpose_score'
            ],
            'preprocessing': {
                'text_cleaning': True,
                'normalization': True,
                'encoding': 'one_hot'
            }
        },
        'v4': {
            'file_path': os.path.join(os.getenv('DATASETS_DIR', ''), 'content_requests_v4.csv'),
            'features': [
                'topic',
                'format',
                'length',
                'style',
                'purpose',
                'mode',
                'mode_score'
            ],
            'preprocessing': {
                'text_cleaning': True,
                'normalization': True,
                'encoding': 'one_hot'
            }
        }
    }
}

# Dataset splitting
SPLIT_CONFIG = {
    'train_test_split': {
        'test_size': 0.2,
        'random_state': 42,
        'stratify': True
    },
    'cross_validation': {
        'folds': 5,
        'shuffle': True,
        'random_state': 42
    }
}

# Data validation
VALIDATION_CONFIG = {
    'rules': {
        'learning_speed': {'min': 0, 'max': 100},
        'attention_span': {'min': 0, 'max': 100},
        'retention_rate': {'min': 0, 'max': 100},
        'quality_score': {'min': 0, 'max': 100},
        'generation_time': {'min': 0, 'max': 3600},
        'required_fields': ['topic', 'format', 'length']
    },
    'missing_values': {
        'strategy': 'impute',
        'impute_method': 'mean',
        'allow_na': False
    }
}
