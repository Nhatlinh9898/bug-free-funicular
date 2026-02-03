# EMBC AI Models

This module provides AI capabilities for the EMBC project, including text generation and embedding models.

## Features

- **Text Generation**: Generate human-like text based on prompts
- **Text Embeddings**: Convert text into dense vector representations
- **Easy Integration**: Simple API for integrating AI capabilities into your applications
- **Customizable**: Configure models to suit your needs

## Installation

1. Make sure you have Python 3.8+ installed
2. Install PyTorch following the [official instructions](https://pytorch.org/get-started/locally/)
3. Install the package in development mode:

```bash
cd ai
pip install -e .
```

## Quick Start

### Text Generation

```python
from ai_models import TextGenerator, GenerationConfig

# Initialize the generator
generator = TextGenerator()

# Generate text
prompt = "Once upon a time"
generated_text = generator.generate(
    prompt,
    max_length=100,
    temperature=0.7,
    do_sample=True
)

print(generated_text)
```

### Text Embeddings

```python
from ai_models import EmbeddingModel

# Initialize the embedding model
embedder = EmbeddingModel()

# Get embeddings for texts
texts = ["Hello, world!", "This is a test"]
embeddings = embedder.embed(texts)

print(f"Embedding shape: {embeddings.shape}")
```

## Configuration

You can customize the model behavior using configuration classes:

```python
from ai_models import ModelConfig, GenerationConfig

# Custom model configuration
model_config = ModelConfig(
    model_name="custom-model",
    hidden_size=2048,
    num_heads=16,
    device="cuda"  # or "cpu"
)

# Custom generation configuration
gen_config = GenerationConfig(
    max_length=200,
    temperature=0.8,
    top_p=0.95
)

# Use custom configurations
generator = TextGenerator(model_config=model_config)
generated_text = generator.generate("The future of AI is", generation_config=gen_config)
```

## Development

### Setup Development Environment

```bash
# Install development dependencies
pip install -e ".[dev]"

# Run tests
pytest

# Run linter
flake8 src

# Run type checker
mypy src
```

### Adding New Models

1. Create a new Python file in `src/ai_models/`
2. Define your model class (inherit from `torch.nn.Module`)
3. Add configuration classes if needed
4. Update `__init__.py` to expose your new classes
5. Add tests in the `tests/` directory

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
