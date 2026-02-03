#!/bin/sh

# Set up Gemma model
if [ ! -d "/app/models/gemma" ]; then
    echo "Setting up Gemma model..."
    /app/scripts/setup_gemma.sh
fi

# Start the application
java $JAVA_OPTS -jar app.jar
