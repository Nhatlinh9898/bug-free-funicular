#!/bin/bash

# Create directories
mkdir -p models/gemma
mkdir -p models/gemma/tokenizer
mkdir -p models/gemma/model_weights
mkdir -p logs

# Download Gemma model
MODEL_VERSION="7B"
MODEL_URL="https://huggingface.co/gemma-ai/gemma-7b/resolve/main"

# Download tokenizer
TOKENIZER_URL="${MODEL_URL}/tokenizer.json"
curl -L ${TOKENIZER_URL} -o models/gemma/tokenizer/tokenizer.json

echo "Downloading Gemma ${MODEL_VERSION} model weights..."

# Download model weights
for FILE in "pytorch_model.bin" "config.json" "special_tokens_map.json" "tokenizer_config.json" "vocab.json"; do
    echo "Downloading ${FILE}..."
    curl -L "${MODEL_URL}/${FILE}" -o "models/gemma/model_weights/${FILE}"
done

echo "Setting permissions..."
chmod -R 755 models/gemma

# Create symbolic links
ln -sf models/gemma/tokenizer models/gemma/tokenizer_link
ln -sf models/gemma/model_weights models/gemma/model_weights_link

echo "Gemma setup completed successfully!"
