# Spring AI System

A comprehensive Spring Boot-based AI system that integrates various AI capabilities including:
- Text Processing (NLP)
- Image Analysis
- Speech Recognition
- Video Processing
- 3D Modeling
- Data Analysis

## Features

### Text Processing
- Text generation using Gemma model
- Translation
- Summarization
- Sentiment analysis
- Question answering

### Image Processing
- Object detection (YOLO)
- Image segmentation
- Image classification (ResNet)
- Image generation
- Video frame analysis

### Speech Processing
- Speech-to-text (Whisper)
- Text-to-speech (DeepSpeech)
- Speech translation
- Speech analysis
- Voice synthesis

### Video Processing
- Video analysis
- Scene detection
- Action recognition
- Video generation
- Video editing
- Video summarization

### 3D Modeling
- 3D model generation
- Model optimization
- Rigging
- Animation
- Format conversion

### Data Processing
- Financial analysis
- Marketing insights
- Sales trend analysis
- Report generation
- Data visualization

## Architecture

The system follows a microservices architecture with:
- Central AI Controller
- Modular AI Services
- Configurable model loading
- Load balancing and failover
- Comprehensive testing
- Docker deployment

## Setup

### Prerequisites
- Java 17+
- Maven
- Docker (optional)
- GPU (recommended for AI models)
- Docker (for deployment)
- Nginx (for load balancing)

## Project Structure

```
spring-ai-system/
├── src/
│   ├── main/
│   │   ├── java/ra/demoecomser_jwt/
│   │   │   ├── controller/           # API controllers
│   │   │   ├── service/              # Business logic
│   │   │   ├── config/               # Configuration classes
│   │   │   ├── repository/           # Database repositories
│   │   │   ├── model/                # Data models
│   │   │   ├── utils/                # Utility classes
│   │   │   └── gemma/                # Gemma AI model integration
│   │   ├── resources/
│   │   │   ├── application.properties # Application configuration
│   │   │   ├── logback.xml           # Logging configuration
│   │   │   └── scripts/              # Setup scripts
│   │   └── Dockerfile                # Docker configuration
└── pom.xml                           # Maven configuration
```

## Setup Instructions

1. Clone the repository
2. Build the project:
   ```bash
   mvn clean install
   ```

3. Set up Gemma model:
   ```bash
   ./src/main/resources/scripts/setup_gemma.sh
   ```

4. Start the application:
   ```bash
   java -jar target/spring-ai-system.jar
   ```

## Deployment

### Docker

1. Build Docker image:
   ```bash
   docker build -t spring-ai-system .
   ```

2. Run the container:
   ```bash
   docker run -d -p 8080:8080 spring-ai-system
   ```

### Load Balancer Setup

1. Set up Nginx load balancer:
   ```bash
   ./src/main/resources/scripts/setup_load_balancer.sh
   ```

2. Monitor failover:
   ```bash
   ./src/main/resources/scripts/monitor_failover.sh
   ```

## API Endpoints

- `/api/ai/gemma/process` - Process AI requests
- `/api/ai/gemma/health` - Check AI service health
- `/api/client/register` - Register new client
- `/api/client/status` - Get client status

## Configuration

Edit `application.properties` to configure:
- Server settings
- Database connection
- AI model parameters
- Load balancing configuration
- Federated learning parameters

## License

MIT License
