#!/bin/bash

# Install blockchain dependencies
npm install -g truffle
npm install -g ganache-cli

# Initialize blockchain network
ganache-cli -p 3000 -m "your mnemonic phrase" > ganache.log &

# Deploy smart contracts
truffle migrate --network development

# Generate blockchain keys
openssl genrsa -out blockchain/private.key 2048
openssl rsa -in blockchain/private.key -pubout -out blockchain/public.key

# Setup blockchain configuration
cat > blockchain/config.json << EOF
{
    "network": {
        "host": "localhost",
        "port": 3000,
        "network_id": "1337"
    },
    "contracts": {
        "Wallet": "0x...",
        "Order": "0x...",
        "Product": "0x..."
    }
}
EOF

# Start blockchain monitoring service
node blockchain/monitor.js &
