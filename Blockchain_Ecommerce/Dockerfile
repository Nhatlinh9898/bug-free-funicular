FROM ethereum/client-go:latest

# Copy smart contracts
COPY contracts /contracts

# Set working directory
WORKDIR /contracts

# Install solc
RUN apt-get update && apt-get install -y solc

# Compile smart contracts
RUN solc --bin --abi Marketplace.sol -o build/
