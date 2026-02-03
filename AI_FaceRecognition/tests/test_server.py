import pytest
from fastapi.testclient import TestClient
from src.server.main import app
from src.server.config import settings
import os
import json

def test_server_setup():
    """Test server configuration"""
    assert settings.HOST == "0.0.0.0"
    assert settings.PORT == 8000
    assert settings.DEBUG is True
    assert settings.RELOAD is True

def test_face_verification(client: TestClient):
    """Test face verification endpoint"""
    # Test with valid image
    with open("tests/fixtures/test_face.jpg", "rb") as f:
        response = client.post(
            "/verify-face",
            files={"image": f}
        )
    assert response.status_code == 200
    data = response.json()
    assert "success" in data
    assert "result" in data

def test_voice_verification(client: TestClient):
    """Test voice verification endpoint"""
    # Test with valid audio
    with open("tests/fixtures/test_voice.wav", "rb") as f:
        response = client.post(
            "/verify-voice",
            files={"audio": f}
        )
    assert response.status_code == 200
    data = response.json()
    assert "success" in data
    assert "result" in data

def test_identity_verification(client: TestClient):
    """Test identity verification endpoint"""
    # Test with valid face and voice
    with open("tests/fixtures/test_face.jpg", "rb") as img:
        with open("tests/fixtures/test_voice.wav", "rb") as audio:
            response = client.post(
                "/verify-identity",
                files={
                    "image": img,
                    "audio": audio
                }
            )
    assert response.status_code == 200
    data = response.json()
    assert "success" in data
    assert "verified" in data

def test_user_registration(client: TestClient):
    """Test user registration endpoint"""
    # Test with valid data
    with open("tests/fixtures/test_face.jpg", "rb") as img:
        with open("tests/fixtures/test_voice.wav", "rb") as audio:
            response = client.post(
                "/register-user",
                data={"name": "test_user"},
                files={
                    "image": img,
                    "audio": audio
                }
            )
    assert response.status_code == 200
    data = response.json()
    assert "success" in data
    assert "message" in data

def test_profile_update(client: TestClient):
    """Test profile update endpoint"""
    # Test updating face
    with open("tests/fixtures/test_face.jpg", "rb") as img:
        response = client.post(
            "/update-profile",
            data={"user_id": "test_user"},
            files={"image": img}
        )
    assert response.status_code == 200
    
    # Test updating voice
    with open("tests/fixtures/test_voice.wav", "rb") as audio:
        response = client.post(
            "/update-profile",
            data={"user_id": "test_user"},
            files={"audio": audio}
        )
    assert response.status_code == 200

def test_get_profile(client: TestClient):
    """Test get user profile endpoint"""
    response = client.get("/user-profile/test_user")
    assert response.status_code == 200
    data = response.json()
    assert "success" in data
    assert "profile" in data

def test_error_handling(client: TestClient):
    """Test error handling"""
    # Test missing image
    response = client.post("/verify-face")
    assert response.status_code == 422
    
    # Test invalid image format
    with open("tests/fixtures/test_invalid.jpg", "rb") as f:
        response = client.post(
            "/verify-face",
            files={"image": f}
        )
    assert response.status_code == 400
    
    # Test missing audio
    response = client.post("/verify-voice")
    assert response.status_code == 422

@pytest.fixture
def client():
    """Create test client for FastAPI"""
    return TestClient(app)

@pytest.fixture(autouse=True)
def setup_test_data():
    """Setup test data"""
    # Create test directories
    os.makedirs("tests/fixtures", exist_ok=True)
    
    # Create test files
    with open("tests/fixtures/test_face.jpg", "wb") as f:
        f.write(b"test image data")
    
    with open("tests/fixtures/test_voice.wav", "wb") as f:
        f.write(b"test audio data")
    
    # Cleanup after tests
    yield
    os.remove("tests/fixtures/test_face.jpg")
    os.remove("tests/fixtures/test_voice.wav")
