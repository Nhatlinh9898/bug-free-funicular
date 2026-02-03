from typing import Dict, Any
import os

# Model configurations
MODEL_CONFIGS: Dict[str, Dict[str, Any]] = {
    # Learning Analytics Models
    'learning_analytics': {
        'v1': {
            'model_type': 'linear_regression',
            'features': ['learning_speed', 'attention_span'],
            'target': 'engagement_score',
            'hyperparameters': {
                'fit_intercept': True,
                'normalize': False
            }
        },
        'v2': {
            'model_type': 'random_forest',
            'features': ['learning_speed', 'attention_span', 'retention_rate'],
            'target': 'completion_rate',
            'hyperparameters': {
                'n_estimators': 100,
                'max_depth': 10,
                'min_samples_split': 2
            }
        },
        'v3': {
            'model_type': 'neural_network',
            'features': ['learning_speed', 'attention_span', 'retention_rate', 'learning_style'],
            'target': 'learning_efficiency',
            'hyperparameters': {
                'layers': [64, 32, 16],
                'activation': 'relu',
                'optimizer': 'adam',
                'epochs': 100
            }
        },
        'v4': {
            'model_type': 'transformer',
            'features': ['learning_speed', 'attention_span', 'retention_rate', 'learning_style', 'learning_mode'],
            'target': 'mode_score',
            'hyperparameters': {
                'num_heads': 8,
                'num_layers': 4,
                'dropout': 0.1,
                'learning_rate': 0.001
            }
        }
    },

    # Content Generation Models
    'content_generation': {
        'v1': {
            'model_type': 'seq2seq',
            'features': ['topic', 'format', 'length'],
            'target': 'content_quality',
            'hyperparameters': {
                'embedding_dim': 256,
                'hidden_dim': 512,
                'num_layers': 2
            }
        },
        'v2': {
            'model_type': 'transformer',
            'features': ['topic', 'format', 'length', 'style'],
            'target': 'style_score',
            'hyperparameters': {
                'num_heads': 8,
                'num_layers': 6,
                'dropout': 0.1
            }
        },
        'v3': {
            'model_type': 'gpt',
            'features': ['topic', 'format', 'length', 'style', 'purpose'],
            'target': 'purpose_score',
            'hyperparameters': {
                'num_layers': 12,
                'num_heads': 12,
                'vocab_size': 50000
            }
        },
        'v4': {
            'model_type': 'bert',
            'features': ['topic', 'format', 'length', 'style', 'purpose', 'mode'],
            'target': 'mode_score',
            'hyperparameters': {
                'num_layers': 12,
                'hidden_size': 768,
                'num_heads': 12,
                'max_position_embeddings': 512
            }
        }
    }
}

# Model paths
MODEL_PATHS = {
    'learning_analytics': {
        'v1': os.path.join(os.getenv('MODELS_DIR', ''), 'learning_analytics_v1.pth'),
        'v2': os.path.join(os.getenv('MODELS_DIR', ''), 'learning_analytics_v2.pth'),
        'v3': os.path.join(os.getenv('MODELS_DIR', ''), 'learning_analytics_v3.pth'),
        'v4': os.path.join(os.getenv('MODELS_DIR', ''), 'learning_analytics_v4.pth')
    },
    'content_generation': {
        'v1': os.path.join(os.getenv('MODELS_DIR', ''), 'content_generation_v1.pth'),
        'v2': os.path.join(os.getenv('MODELS_DIR', ''), 'content_generation_v2.pth'),
        'v3': os.path.join(os.getenv('MODELS_DIR', ''), 'content_generation_v3.pth'),
        'v4': os.path.join(os.getenv('MODELS_DIR', ''), 'content_generation_v4.pth')
    }
}

# Model evaluation metrics
EVALUATION_METRICS = {
    'learning_analytics': {
        'primary': 'accuracy',
        'secondary': ['precision', 'recall', 'f1_score'],
        'thresholds': {
            'accuracy': 0.85,
            'f1_score': 0.80
        }
    },
    'content_generation': {
        'primary': 'bleu_score',
        'secondary': ['perplexity', 'rouge_score'],
        'thresholds': {
            'bleu_score': 0.4,
            'perplexity': 20.0
        }
    }
}
