# AI Face Recognition System

A comprehensive AI-based face recognition system integrated with blockchain technology for secure identity verification.

## Features

- Face Recognition with confidence scoring
- Voice Verification using deep learning
- Blockchain Integration with Ethereum
- Secure User Authentication
- Multi-factor Verification
- Real-time Verification
- Suspicious Activity Detection
- Profile Management

## Project Structure

```
src/
├── ai/              # AI components
│   ├── face_recognition.py
│   └── voice_verification.py
├── blockchain/      # Blockchain components
│   ├── blockchain_manager.py
│   └── contracts/
├── server/          # API server
│   ├── main.py
│   └── config.py
└── utils/           # Utility functions

config/             # Configuration files
data/               # Data storage
├── uploads/         # Temporary file uploads
├── face_encodings/  # Face encodings
└── voice_samples/   # Voice samples

logs/              # Log files
tests/             # Test files
docs/              # Documentation
```

## Setup

1. Install dependencies:
```bash
pip install -r requirements.txt
```

2. Configure environment variables:
```bash
cp .env.example .env
# Edit .env with your configuration
```

3. Run the server:
```bash
uvicorn src.server.main:app --reload
```

## API Endpoints

### Face Recognition

- POST `/verify-face`: Verify face identity
- POST `/register-face`: Register new face
- POST `/update-face`: Update face sample
- GET `/face-encodings`: Get face encodings

### Voice Verification

- POST `/verify-voice`: Verify voice identity
- POST `/register-voice`: Register new voice
- POST `/update-voice`: Update voice sample
- GET `/voice-samples`: Get voice samples

### Identity Verification

- POST `/verify-identity`: Verify both face and voice
- POST `/register-user`: Register new user
- GET `/user-profile/{user_id}`: Get user profile
- POST `/update-profile`: Update user profile

### Blockchain Management

- POST `/blockchain/register`: Register user on blockchain
- POST `/blockchain/verify`: Verify user on blockchain
- GET `/blockchain/profile/{user_id}`: Get blockchain profile
- POST `/blockchain/update`: Update blockchain profile

## Blockchain Integration

The system uses Ethereum blockchain for secure identity verification:
- User profiles stored on blockchain
- Verification status tracked
- Tamper-proof identity records
- Smart contract for identity management
- Decentralized verification
- Immutable records

## Testing

Run tests:
```bash
pytest tests/
```

## Security

- All API endpoints are protected
- Secure file handling
- Blockchain-based verification
- Rate limiting
- Input validation
- Suspicious activity detection
- Data encryption
- Secure storage

## Contributing

1. Fork the repository
2. Create your feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

MIT License

## Documentation

Full API documentation available at:
```
http://localhost:8000/docs
```

## Contact

For support or questions:
- Email: support@embc.com
- GitHub: @EMBC
