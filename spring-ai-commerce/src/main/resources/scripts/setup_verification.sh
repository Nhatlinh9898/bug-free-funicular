#!/bin/bash

# Create verification directories
mkdir -p verification/data
mkdir -p verification/models
mkdir -p verification/logs

# Install dependencies
pip install opencv-python
pip install tensorflow
pip install numpy
pip install scikit-learn
pip install web3

# Download pre-trained models
wget https://example.com/models/face_verification_model.h5 -O verification/models/face_verification_model.h5
wget https://example.com/models/document_verification_model.h5 -O verification/models/document_verification_model.h5
wget https://example.com/models/product_verification_model.h5 -O verification/models/product_verification_model.h5

# Configure blockchain
mkdir -p blockchain
openssl genrsa -out blockchain/private.key 2048
openssl rsa -in blockchain/private.key -pubout -out blockchain/public.key

# Generate verification keys
openssl genrsa -out verification/private.key 2048
openssl rsa -in verification/private.key -pubout -out verification/public.key

# Create configuration files
cat > verification/config.yaml << EOF
verification:
  models:
    face: verification/models/face_verification_model.h5
    document: verification/models/document_verification_model.h5
    product: verification/models/product_verification_model.h5
  thresholds:
    face: 0.95
    document: 0.90
    product: 0.92
  blockchain:
    node_url: http://localhost:3000
    network_id: 1337
EOF

# Setup blockchain network
ganache-cli -p 3000 -m "your mnemonic phrase" > ganache.log &

# Deploy smart contracts
truffle migrate --network development

# Create database tables
mysql -u root -p << EOF
CREATE DATABASE IF NOT EXISTS verification_db;
USE verification_db;

CREATE TABLE IF NOT EXISTS verification_records (
    id VARCHAR(255) PRIMARY KEY,
    type VARCHAR(50),
    status BOOLEAN,
    timestamp TIMESTAMP,
    metadata JSON
);

CREATE TABLE IF NOT EXISTS fraud_records (
    id VARCHAR(255) PRIMARY KEY,
    type VARCHAR(50),
    risk_score DECIMAL(5,4),
    is_fraud BOOLEAN,
    timestamp TIMESTAMP,
    metadata JSON
);
EOF

# Start verification service
java -jar target/spring-ai-commerce.jar &

# Start monitoring service
node verification/monitor.js &

# Start blockchain monitoring
node blockchain/monitor.js &

# Print status
echo "Verification system setup complete!"
echo "Services running in background..."
