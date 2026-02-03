from pydantic_settings import BaseSettings
from typing import Optional
import os

class Settings(BaseSettings):
    # Server configuration
    HOST: str = "0.0.0.0"
    PORT: int = 8000
    DEBUG: bool = True
    RELOAD: bool = True

    # Data directories
    UPLOAD_DIR: str = "data/uploads"
    FACE_ENCODINGS_DIR: str = "data/face_encodings"
    VOICE_SAMPLES_DIR: str = "data/voice_samples"

    # Blockchain configuration
    ETHEREUM_NODE_URL: str = "http://localhost:8545"
    CONTRACT_ADDRESS: str = ""
    PRIVATE_KEY: str = ""
    CHAIN_ID: int = 1337  # Default to local testnet

    # API configuration
    API_KEY: str = ""
    RATE_LIMIT: int = 100  # requests per hour
    MAX_FILE_SIZE: int = 10 * 1024 * 1024  # 10MB

    # Face recognition configuration
    FACE_THRESHOLD: float = 0.6
    FACE_MODEL: str = "small"  # small or large
    FACE_UPSAMPLE_TIMES: int = 1

    # Voice verification configuration
    VOICE_THRESHOLD: float = 0.7
    VOICE_SAMPLE_RATE: int = 16000
    VOICE_CHUNK_SIZE: int = 1024

    # Logging configuration
    LOG_LEVEL: str = "INFO"
    LOG_FILE: str = "logs/server.log"

    class Config:
        env_file = ".env"
        env_file_encoding = "utf-8"

settings = Settings()
