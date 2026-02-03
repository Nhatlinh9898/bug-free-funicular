import os

# Base directory
BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

# Data directories
DATA_DIR = os.path.join(BASE_DIR, 'data')
MODELS_DIR = os.path.join(DATA_DIR, 'models')
DATASETS_DIR = os.path.join(DATA_DIR, 'datasets')
PROCESSING_DIR = os.path.join(DATA_DIR, 'processing')

# Model configurations
MODEL_CONFIG = {
    'learning_analytics': {
        'version': 'v4',
        'max_session_duration': 3600,  # seconds
        'min_engagement_score': 70,
        'max_learning_style': 100,
        'max_learning_mode': 100
    },
    'content_generation': {
        'version': 'v4',
        'min_quality_score': 80,
        'max_generation_time': 60,  # seconds
        'max_style_score': 100,
        'max_purpose_score': 100,
        'max_mode_score': 100
    }
}

# Dataset configurations
DATASET_CONFIG = {
    'learning_patterns': {
        'file_path': os.path.join(DATASETS_DIR, 'learning_patterns.csv'),
        'features': ['learning_speed', 'attention_span', 'retention_rate', 'preferred_time', 'learning_style', 'learning_mode']
    },
    'content_requests': {
        'file_path': os.path.join(DATASETS_DIR, 'content_requests.csv'),
        'features': ['topic', 'format', 'length', 'complexity', 'style', 'purpose', 'mode']
    }
}

# Processing configurations
PROCESSING_CONFIG = {
    'batch_size': 64,
    'max_workers': 4,
    'cache_size': 1000,
    'timeout': 300  # seconds
}

# API configurations
API_CONFIG = {
    'version': 'v1',
    'endpoints': {
        'learning_analytics': '/api/analytics',
        'content_generation': '/api/content',
        'assessment': '/api/assessment'
    },
    'rate_limit': {
        'requests_per_minute': 100,
        'burst_limit': 5
    }
}
