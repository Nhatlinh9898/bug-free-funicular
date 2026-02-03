"""
Tests for the command line interface.
"""

import os
import sys
import tempfile
from pathlib import Path
from unittest.mock import patch, MagicMock

import pytest

class TestCLI:
    """Test class for command line interface."""
    
    @pytest.fixture
    def runner(self):
        """Create a CLI runner for testing."""
        from click.testing import CliRunner
        return CliRunner()
    
    def test_train_command(self, runner, tmp_path):
        """Test the train command."""
        from embc_gemma.cli import train
        
        # Create dummy config file
        config_path = tmp_path / "config.yaml"
        config_path.write_text("""
        model:
          hidden_size: 128
          num_attention_heads: 2
          num_hidden_layers: 2
          intermediate_size: 512
          vocab_size: 5000
          max_position_embeddings: 1024
        training:
          batch_size: 2
          num_epochs: 1
          learning_rate: 1e-4
          output_dir: ./output
        data:
          train_file: ./data/train.txt
          val_file: ./data/val.txt
        """)
        
        # Create dummy data directory
        data_dir = tmp_path / "data"
        data_dir.mkdir()
        (data_dir / "train.txt").write_text("Sample training data\nAnother line")
        (data_dir / "val.txt").write_text("Validation data\nMore data")
        
        # Run the command
        with patch('embc_gemma.cli.train_model') as mock_train:
            result = runner.invoke(
                train,
                ["--config", str(config_path)]
            )
            
            # Check the command was called correctly
            assert result.exit_code == 0
            mock_train.assert_called_once()
    
    def test_generate_command(self, runner, tmp_path):
        """Test the generate command."""
        from embc_gemma.cli import generate
        
        # Create dummy model checkpoint
        checkpoint_dir = tmp_path / "checkpoint"
        checkpoint_dir.mkdir()
        (checkpoint_dir / "config.json").write_text("{}")
        
        # Mock the model loading
        with patch('embc_gemma.cli.GemmaForCausalLM') as mock_model:
            # Mock the tokenizer
            mock_tokenizer = MagicMock()
            mock_tokenizer.encode.return_value = [1, 2, 3]
            mock_tokenizer.decode.return_value = "Generated text"
            
            with patch('embc_gemma.cli.Tokenizer', return_value=mock_tokenizer):
                # Run the command
                result = runner.invoke(
                    generate,
                    [
                        "--model-dir", str(checkpoint_dir),
                        "--prompt", "Test prompt"
                    ]
                )
                
                # Check the output
                assert result.exit_code == 0
                assert "Generated text" in result.output
                mock_tokenizer.encode.assert_called_once_with("Test prompt")
    
    def test_convert_checkpoint_command(self, runner, tmp_path):
        """Test the convert-checkpoint command."""
        from embc_gemma.cli import convert_checkpoint
        
        # Create dummy input checkpoint
        input_dir = tmp_path / "input"
        input_dir.mkdir()
        (input_dir / "pytorch_model.bin").write_bytes(b"dummy")
        
        # Create output directory
        output_dir = tmp_path / "output"
        
        # Mock the conversion function
        with patch('embc_gemma.cli.convert_pytorch_checkpoint') as mock_convert:
            # Run the command
            result = runner.invoke(
                convert_checkpoint,
                [
                    "--input-dir", str(input_dir),
                    "--output-dir", str(output_dir),
                    "--config", "small"
                ]
            )
            
            # Check the command was called correctly
            assert result.exit_code == 0
            mock_convert.assert_called_once()
    
    def test_interactive_command(self, runner):
        """Test the interactive command."""
        from embc_gemma.cli import interactive
        
        # Mock the model and tokenizer
        with patch('embc_gemma.cli.GemmaForCausalLM') as mock_model, \
             patch('embc_gemma.cli.Tokenizer') as mock_tokenizer:
            
            # Set up mock tokenizer
            mock_tokenizer.return_value.encode.return_value = [1, 2, 3]
            mock_tokenizer.return_value.decode.return_value = "Generated response"
            
            # Run the command with input simulation
            with runner.isolated_filesystem():
                result = runner.invoke(
                    interactive,
                    input="Hello\nexit\n",
                    catch_exceptions=False
                )
                
                # Check the output
                assert result.exit_code == 0
                assert "Generated response" in result.output
    
    def test_serve_command(self, runner):
        """Test the serve command."""
        from embc_gemma.cli import serve
        
        # Mock the FastAPI app and uvicorn
        with patch('embc_gemma.api.app') as mock_app, \
             patch('uvicorn.run') as mock_run:
            
            # Run the command
            result = runner.invoke(
                serve,
                ["--host", "0.0.0.0", "--port", "8000"]
            )
            
            # Check the command was called correctly
            assert result.exit_code == 0
            mock_run.assert_called_once_with(
                mock_app,
                host="0.0.0.0",
                port=8000,
                log_level="info"
            )
