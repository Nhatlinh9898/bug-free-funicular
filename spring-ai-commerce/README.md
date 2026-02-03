# Spring AI Commerce

A modern e-commerce platform with AI integration for enhanced business intelligence and customer experience.

## Features

- User Management
- Product Management
- Shopping Cart
- Digital Wallet
- Inventory Management
- Learning Management System
- Business Analytics
- AI Integration:
  - Product Recommendations
  - Fraud Detection
  - Logistics Optimization
  - Chatbot Support
- Blockchain Integration
- Security & Authentication

## Prerequisites

- Java 17+
- Maven 3.6+
- MySQL 8.0+
- Redis
- Node.js (for blockchain)
- Docker
- Docker Compose

## Setup Instructions

1. **Clone the repository**:
```bash
git clone https://github.com/yourusername/spring-ai-commerce.git
cd spring-ai-commerce
```

2. **Setup Database**:
```bash
# Create database
mysql -u root -p
CREATE DATABASE ecommerce_db;
```

3. **Setup Security**:
```bash
chmod +x src/main/resources/scripts/setup_security.sh
./src/main/resources/scripts/setup_security.sh
```

4. **Setup Blockchain**:
```bash
chmod +x src/main/resources/scripts/setup_blockchain.sh
./src/main/resources/scripts/setup_blockchain.sh
```

5. **Build the project**:
```bash
mvn clean install
```

6. **Run with Docker**:
```bash
chmod +x src/main/resources/scripts/deploy_ecommerce.sh
./src/main/resources/scripts/deploy_ecommerce.sh
```

## Configuration

The main configuration files are:
- `application.properties`: Main application configuration
- `Dockerfile`: Container configuration
- `src/main/resources/scripts/*`: Deployment and setup scripts

## API Documentation

The API documentation is available at:
```
http://localhost:8080/api/swagger-ui.html
```

## Security

- JWT-based authentication
- Role-based access control
- HTTPS support
- Rate limiting
- SQL injection prevention

## AI Components

1. **Recommendation AI**:
   - Product recommendations
   - User behavior analysis
   - Personalized offers

2. **Fraud Detection AI**:
   - Transaction monitoring
   - Risk scoring
   - Suspicious activity detection

3. **Logistics AI**:
   - Route optimization
   - Delivery time prediction
   - Inventory management

4. **Chatbot AI**:
   - Customer support
   - Order tracking
   - Product information

## Contributing

1. Fork the repository
2. Create your feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.
