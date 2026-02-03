# AI Identity Verification API Documentation

## Overview

This API provides endpoints for face and voice recognition, as well as blockchain-based identity verification. It combines AI technologies with blockchain to provide a secure and reliable identity verification system.

## Base URL

```
http://localhost:8000
```

## Authentication

All endpoints require API key authentication. The API key should be included in the request headers:

```http
Authorization: Bearer <your_api_key>
```

## API Endpoints

### 1. Face Recognition

#### 1.1 Register Face

```http
POST /api/face/register
```

**Request Body:**
```json
{
    "user_id": "string",
    "image_path": "string"
}
```

**Response:**
```json
{
    "success": true,
    "message": "Face registered successfully",
    "user_id": "string"
}
```

#### 1.2 Verify Face

```http
POST /api/face/verify
```

**Request Body:**
```json
{
    "image_path": "string",
    "user_id": "string"
}
```

**Response:**
```json
{
    "success": true,
    "matched": true,
    "confidence": 0.95,
    "user_id": "string"
}
```

### 2. Voice Recognition

#### 2.1 Register Voice

```http
POST /api/voice/register
```

**Request Body:**
```json
{
    "user_id": "string",
    "audio_path": "string"
}
```

**Response:**
```json
{
    "success": true,
    "message": "Voice registered successfully",
    "user_id": "string"
}
```

#### 2.2 Verify Voice

```http
POST /api/voice/verify
```

**Request Body:**
```json
{
    "audio_path": "string",
    "user_id": "string"
}
```

**Response:**
```json
{
    "success": true,
    "matched": true,
    "confidence": 0.95,
    "user_id": "string"
}
```

### 3. Identity Verification

#### 3.1 Register User

```http
POST /api/identity/register
```

**Request Body:**
```json
{
    "user_id": "string",
    "face_image": "string",
    "voice_audio": "string"
}
```

**Response:**
```json
{
    "success": true,
    "transaction_hash": "0x...",
    "user_id": "string"
}
```

#### 3.2 Verify Identity

```http
POST /api/identity/verify
```

**Request Body:**
```json
{
    "user_id": "string",
    "face_image": "string",
    "voice_audio": "string"
}
```

**Response:**
```json
{
    "success": true,
    "verified": true,
    "confidence": {
        "face": 0.95,
        "voice": 0.95
    },
    "user_id": "string"
}
```

### 4. User Management

#### 4.1 Get User Profile

```http
GET /api/user/profile/{user_id}
```

**Response:**
```json
{
    "success": true,
    "profile": {
        "user_id": "string",
        "verification_timestamp": "timestamp",
        "last_update": "timestamp",
        "is_suspended": false,
        "face_hash": "string",
        "voice_hash": "string"
    }
}
```

#### 4.2 Update User Profile

```http
PUT /api/user/profile
```

**Request Body:**
```json
{
    "user_id": "string",
    "face_image": "string",
    "voice_audio": "string"
}
```

**Response:**
```json
{
    "success": true,
    "transaction_hash": "0x...",
    "user_id": "string"
}
```

### 5. Error Responses

All endpoints may return error responses in the following format:

```json
{
    "success": false,
    "error": "Error message",
    "code": "error_code"
}
```

## Error Codes

- `INVALID_REQUEST`: Invalid request parameters
- `USER_NOT_FOUND`: User not found
- `VERIFICATION_FAILED`: Verification failed
- `BLOCKCHAIN_ERROR`: Blockchain operation failed
- `INTERNAL_ERROR`: Internal server error

## Security

- All endpoints are rate limited to prevent abuse
- API keys are required for authentication
- All sensitive data is encrypted
- Blockchain transactions are signed and verified

## Rate Limits

- 100 requests per minute per API key
- 1000 requests per hour per API key
- 10000 requests per day per API key

## Example Usage

```python
import requests

# Register a new user
response = requests.post(
    "http://localhost:8000/api/identity/register",
    json={
        "user_id": "user123",
        "face_image": "path/to/face.jpg",
        "voice_audio": "path/to/voice.wav"
    },
    headers={
        "Authorization": "Bearer your_api_key"
    }
)

# Verify user identity
response = requests.post(
    "http://localhost:8000/api/identity/verify",
    json={
        "user_id": "user123",
        "face_image": "path/to/face.jpg",
        "voice_audio": "path/to/voice.wav"
    },
    headers={
        "Authorization": "Bearer your_api_key"
    }
)
```

## Best Practices

1. Always validate user input
2. Use secure API keys
3. Implement proper error handling
4. Monitor API usage
5. Regularly update security measures

## Support

For support, please contact:
- Email: support@identityverification.com
- Phone: +1-555-0123
- Website: https://www.identityverification.com
