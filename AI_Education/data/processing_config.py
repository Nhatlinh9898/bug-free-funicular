from datetime import timedelta

# Processing configurations
PROCESSING_CONFIG = {
    # Data preprocessing
    'preprocessing': {
        'text_cleaning': {
            'remove_stopwords': True,
            'stemming': True,
            'lemmatization': True,
            'min_word_length': 3
        },
        'numerical': {
            'normalization': True,
            'scaling': True,
            'outlier_detection': True
        },
        'categorical': {
            'encoding': 'one_hot',
            'handle_unknown': 'ignore'
        }
    },

    # Feature engineering
    'features': {
        'learning_patterns': {
            'time_features': ['preferred_time'],
            'behavioral_features': ['learning_speed', 'attention_span', 'retention_rate'],
            'style_features': ['learning_style', 'learning_mode']
        },
        'content_generation': {
            'text_features': ['topic', 'format'],
            'numerical_features': ['length', 'complexity'],
            'style_features': ['style', 'purpose', 'mode']
        }
    },

    # Data validation
    'validation': {
        'rules': {
            'learning_speed': {'min': 0, 'max': 100},
            'attention_span': {'min': 0, 'max': 100},
            'retention_rate': {'min': 0, 'max': 100},
            'quality_score': {'min': 0, 'max': 100},
            'generation_time': {'min': 0, 'max': 3600}
        },
        'required_fields': {
            'learning_patterns': ['learning_speed', 'attention_span', 'retention_rate'],
            'content_generation': ['topic', 'format', 'length', 'complexity']
        }
    },

    # Batch processing
    'batch': {
        'size': 64,
        'timeout': timedelta(minutes=5),
        'retry_attempts': 3,
        'retry_delay': timedelta(seconds=30)
    },

    # Caching
    'cache': {
        'enabled': True,
        'max_size': 1000,
        'ttl': timedelta(hours=24),
        'cleanup_interval': timedelta(hours=1)
    }
}
