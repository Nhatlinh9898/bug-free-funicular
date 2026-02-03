#!/bin/bash

# Check if Go is installed
if ! command -v go &> /dev/null; then
    echo "Go is not installed. Please install Go first."
    exit 1
fi

# Build the setup tool
echo "Building setup tool..."
cd setup
go build -o setup

# Run the setup tool
./setup

# Clean up
rm setup
cd ..

echo "Setup completed!"
