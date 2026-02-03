#!/bin/bash

# Create directories
mkdir -p models/ai
mkdir -p models/ai/gemma
mkdir -p models/ai/vision
mkdir -p models/ai/speech
mkdir -p models/ai/video
mkdir -p models/ai/model3d
mkdir -p models/ai/dataprocessing

# Download AI models
echo "Downloading AI models..."
MODEL_URL="https://huggingface.co/ai-system"

# Gemma model
echo "Downloading Gemma model..."
wget -P models/ai/gemma ${MODEL_URL}/gemma/pytorch_model.bin
wget -P models/ai/gemma ${MODEL_URL}/gemma/config.json

# Vision models
echo "Downloading Vision models..."
wget -P models/ai/vision ${MODEL_URL}/vision/yolo/pytorch_model.bin
wget -P models/ai/vision ${MODEL_URL}/vision/resnet/pytorch_model.bin
wget -P models/ai/vision ${MODEL_URL}/vision/config.json

# Speech models
echo "Downloading Speech models..."
wget -P models/ai/speech ${MODEL_URL}/speech/whisper/pytorch_model.bin
wget -P models/ai/speech ${MODEL_URL}/speech/deepspeech/pytorch_model.bin
wget -P models/ai/speech ${MODEL_URL}/speech/config.json

# Video models
echo "Downloading Video models..."
wget -P models/ai/video ${MODEL_URL}/video/slowfast/pytorch_model.bin
wget -P models/ai/video ${MODEL_URL}/video/config.json

# 3D Model
echo "Downloading 3D model..."
wget -P models/ai/model3d ${MODEL_URL}/model3d/generator/pytorch_model.bin
wget -P models/ai/model3d ${MODEL_URL}/model3d/config.json

# Data Processing models
echo "Downloading Data Processing models..."
wget -P models/ai/dataprocessing ${MODEL_URL}/dataprocessing/transformer/pytorch_model.bin
wget -P models/ai/dataprocessing ${MODEL_URL}/dataprocessing/config.json

# Set permissions
chmod -R 755 models/ai

# Create symbolic links
ln -sf models/ai/gemma models/ai/gemma_link
ln -sf models/ai/vision models/ai/vision_link
ln -sf models/ai/speech models/ai/speech_link
ln -sf models/ai/video models/ai/video_link
ln -sf models/ai/model3d models/ai/model3d_link
ln -sf models/ai/dataprocessing models/ai/dataprocessing_link

# Create model configuration
CONFIG_FILE="models/ai/config.yaml"
cat > $CONFIG_FILE << 'EOL'
models:
  gemma:
    path: models/ai/gemma
    max_tokens: 2048
    temperature: 0.7
    top_p: 0.9

  vision:
    path: models/ai/vision
    models:
      yolo:
        path: models/ai/vision/yolo
        confidence_threshold: 0.5
        max_detections: 100
      resnet:
        path: models/ai/vision/resnet
        num_classes: 1000
        input_size: [224, 224]

  speech:
    path: models/ai/speech
    models:
      whisper:
        path: models/ai/speech/whisper
        max_duration: 30
        sample_rate: 16000
      deepspeech:
        path: models/ai/speech/deepspeech
        sample_rate: 16000

  video:
    path: models/ai/video
    type: slowfast
    frame_rate: 30
    max_duration: 300

  model3d:
    path: models/ai/model3d
    generator:
      path: models/ai/model3d/generator
      max_polygons: 100000
      supported_formats: ["glb", "fbx", "obj"]

  dataprocessing:
    path: models/ai/dataprocessing
    transformer:
      path: models/ai/dataprocessing/transformer
      max_sequence_length: 512
      supported_types: ["financial", "marketing", "sales"]

performance:
  batch_size: 8
  max_memory: 16384
  gpu_enabled: true
  quantization: true

logging:
  level: INFO
  file: logs/ai_system.log
EOL

chmod 644 $CONFIG_FILE

echo "AI System setup completed successfully!"
