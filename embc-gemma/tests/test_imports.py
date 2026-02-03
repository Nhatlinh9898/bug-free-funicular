"""
Test module for verifying package imports and basic functionality.
"""

import importlib
import sys
import pytest

# Danh sách các module cần kiểm tra import
REQUIRED_MODULES = [
    "jax",
    "flax",
    "numpy",
    "sentencepiece",
    "embc_gemma",
]

@pytest.mark.parametrize("module_name", REQUIRED_MODULES)
def test_import_module(module_name):
    """Kiểm tra import các module cần thiết."""
    try:
        importlib.import_module(module_name)
    except ImportError as e:
        pytest.fail(f"Không thể import {module_name}: {e}")

def test_embc_gemma_version():
    """Kiểm tra phiên bản của embc_gemma."""
    try:
        import embc_gemma
        assert hasattr(embc_gemma, "__version__"), "Thiếu __version__ trong embc_gemma"
        assert isinstance(embc_gemma.__version__, str), "__version__ phải là chuỗi"
        assert len(embc_gemma.__version__) > 0, "__version__ không được để trống"
    except ImportError as e:
        pytest.fail(f"Không thể import embc_gemma: {e}")
