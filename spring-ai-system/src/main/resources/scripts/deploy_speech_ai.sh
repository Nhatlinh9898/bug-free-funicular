#!/bin/bash

# Create directories
mkdir -p models/speech
mkdir -p models/speech/transcription
mkdir -p models/speech/translation
mkdir -p models/speech/synthesis
mkdir -p models/speech/analysis
mkdir -p models/speech/generation

# Download Speech AI models

# Transcription model
echo "Downloading Speech AI models..."
MODEL_URL="https://huggingface.co/speech-ai"

# Transcription model
echo "Downloading Transcription model..."
wget -P models/speech/transcription ${MODEL_URL}/transcription/pytorch_model.bin
wget -P models/speech/transcription ${MODEL_URL}/transcription/config.json

# Translation model
echo "Downloading Translation model..."
wget -P models/speech/translation ${MODEL_URL}/translation/pytorch_model.bin
wget -P models/speech/translation ${MODEL_URL}/translation/config.json

# Synthesis model
echo "Downloading Synthesis model..."
wget -P models/speech/synthesis ${MODEL_URL}/synthesis/pytorch_model.bin
wget -P models/speech/synthesis ${MODEL_URL}/synthesis/config.json

# Analysis model
echo "Downloading Analysis model..."
wget -P models/speech/analysis ${MODEL_URL}/analysis/pytorch_model.bin
wget -P models/speech/analysis ${MODEL_URL}/analysis/config.json

# Generation model
echo "Downloading Generation model..."
wget -P models/speech/generation ${MODEL_URL}/generation/pytorch_model.bin
wget -P models/speech/generation ${MODEL_URL}/generation/config.json

# Set permissions
chmod -R 755 models/speech

# Create symbolic links
ln -sf models/speech/transcription models/speech/transcription_link
ln -sf models/speech/translation models/speech/translation_link
ln -sf models/speech/synthesis models/speech/synthesis_link
ln -sf models/speech/analysis models/speech/analysis_link
ln -sf models/speech/generation models/speech/generation_link

# Create model configuration
CONFIG_FILE="models/speech/config.yaml"
cat > $CONFIG_FILE << 'EOL'
models:
  transcription:
    path: models/speech/transcription
    type: whisper
    max_duration: 30
    sample_rate: 16000

  translation:
    path: models/speech/translation
    type: m2m100
    max_duration: 60
    sample_rate: 16000

  synthesis:
    path: models/speech/synthesis
    type: tacotron2
    sample_rate: 22050
    voice_models:
      - name: "en-US"
        path: models/speech/synthesis/en-US
      - name: "vi-VN"
        path: models/speech/synthesis/vi-VN

  analysis:
    path: models/speech/analysis
    type: wav2vec2
    emotions:
      - happy
      - sad
      - angry
      - neutral
    sample_rate: 16000

  generation:
    path: models/speech/generation
    type: stable_diffusion
    max_length: 100
    sample_rate: 22050

performance:
  batch_size: 4
  max_memory: 4096
  gpu_enabled: true
  quantization: true

logging:
  level: INFO
  file: logs/speech_ai.log
EOL

chmod 644 $CONFIG_FILE

echo "Speech AI setup completed successfully!"
