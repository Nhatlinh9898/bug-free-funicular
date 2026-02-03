#!/bin/bash

# Create build directory if it doesn't exist
mkdir -p build

# Compile the smart contract
echo "Compiling smart contract..."
solc --bin --abi contracts/Marketplace.sol -o build/ --overwrite

# Check if compilation was successful
if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo "ABI saved to build/Marketplace.abi"
    echo "Bytecode saved to build/Marketplace.bin"
else
    echo "Compilation failed!"
    exit 1
fi
