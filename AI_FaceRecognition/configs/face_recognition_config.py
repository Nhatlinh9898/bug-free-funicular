class FaceRecognitionConfig:
    # Face recognition settings
    RECOGNITION_THRESHOLD = 0.9  # 90% accuracy threshold
    FACE_DETECTION_MODEL = "hog"  # Use HOG model for face detection
    ENCODING_MODEL = "small"      # Use small model for face encoding
    
    # Database settings
    DATABASE_PATH = "user_profiles/"
    DATABASE_FILE = "face_encodings.pkl"
    
    # Image processing settings
    IMAGE_SIZE = (800, 600)
    SCALE_FACTOR = 0.25  # Scale down images for faster processing
    
    # Blockchain settings
    CONTRACT_ADDRESS = ""  # Will be set after deployment
    GAS_LIMIT = 4700000
    
    # Server settings
    PORT = 8000
    HOST = "0.0.0.0"
    
    # Redis cache settings
    REDIS_HOST = "localhost"
    REDIS_PORT = 6379
    CACHE_EXPIRE = 3600  # 1 hour cache expiration
    
    # Logging settings
    LOG_LEVEL = "INFO"
    LOG_FILE = "face_recognition.log"
