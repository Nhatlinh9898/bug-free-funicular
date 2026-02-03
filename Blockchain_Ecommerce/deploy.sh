#!/bin/bash

# Build and start Hyperledger Fabric network
echo "Starting Hyperledger Fabric network..."
docker-compose -f docker-compose.yaml up -d

# Wait for Fabric network to start
sleep 10

# Build Ethereum node image
echo "Building Ethereum node..."
docker build -t blockchain-ecommerce-eth .

# Start Ethereum node
echo "Starting Ethereum node..."
docker run -d --name eth-node blockchain-ecommerce-eth

# Wait for Ethereum node to start
sleep 5

# Deploy smart contract
echo "Deploying smart contract..."
docker exec eth-node geth --exec 'loadScript("deploy.js")' attach

# Show network status
echo "Network status:"docker ps | grep -E "eth-node|ca0|peer0|orderer"
