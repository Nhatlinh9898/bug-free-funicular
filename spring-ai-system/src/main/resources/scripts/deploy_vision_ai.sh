#!/bin/bash

# Create directories
mkdir -p models/vision
mkdir -p models/vision/object_detection
mkdir -p models/vision/segmentation
mkdir -p models/vision/classification
mkdir -p models/vision/generation
mkdir -p models/vision/video_analysis

# Download Vision AI models

# Object Detection
echo "Downloading Vision AI models..."
MODEL_URL="https://huggingface.co/vision-ai"

# Object Detection model
echo "Downloading Object Detection model..."
wget -P models/vision/object_detection ${MODEL_URL}/object_detection/pytorch_model.bin
wget -P models/vision/object_detection ${MODEL_URL}/object_detection/config.json

# Segmentation model
echo "Downloading Segmentation model..."
wget -P models/vision/segmentation ${MODEL_URL}/segmentation/pytorch_model.bin
wget -P models/vision/segmentation ${MODEL_URL}/segmentation/config.json

# Classification model
echo "Downloading Classification model..."
wget -P models/vision/classification ${MODEL_URL}/classification/pytorch_model.bin
wget -P models/vision/classification ${MODEL_URL}/classification/config.json

# Image Generation model
echo "Downloading Image Generation model..."
wget -P models/vision/generation ${MODEL_URL}/generation/pytorch_model.bin
wget -P models/vision/generation ${MODEL_URL}/generation/config.json

# Video Analysis model
echo "Downloading Video Analysis model..."
wget -P models/vision/video_analysis ${MODEL_URL}/video_analysis/pytorch_model.bin
wget -P models/vision/video_analysis ${MODEL_URL}/video_analysis/config.json

# Set permissions
chmod -R 755 models/vision

# Create symbolic links
ln -sf models/vision/object_detection models/vision/object_detection_link
ln -sf models/vision/segmentation models/vision/segmentation_link
ln -sf models/vision/classification models/vision/classification_link
ln -sf models/vision/generation models/vision/generation_link
ln -sf models/vision/video_analysis models/vision/video_analysis_link

# Create model configuration
CONFIG_FILE="models/vision/config.yaml"
cat > $CONFIG_FILE << 'EOL'
models:
  object_detection:
    path: models/vision/object_detection
    type: yolov5
    confidence_threshold: 0.5
    max_detections: 100

  segmentation:
    path: models/vision/segmentation
    type: mask_rcnn
    num_classes: 21
    input_size: [512, 512]

  classification:
    path: models/vision/classification
    type: resnet50
    num_classes: 1000
    input_size: [224, 224]

  generation:
    path: models/vision/generation
    type: stable_diffusion
    max_length: 77
    num_inference_steps: 50

  video_analysis:
    path: models/vision/video_analysis
    type: slowfast
    frame_rate: 30
    max_frames: 100

performance:
  batch_size: 8
  max_memory: 8192
  gpu_enabled: true
  quantization: true

logging:
  level: INFO
  file: logs/vision_ai.log
EOL

chmod 644 $CONFIG_FILE

echo "Vision AI setup completed successfully!"
