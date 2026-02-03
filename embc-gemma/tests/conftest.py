"""
Cấu hình pytest và các fixture dùng chung cho các test case.
"""

import os
import sys
import tempfile
from pathlib import Path

import pytest

# Thêm thư mục gốc vào PYTHONPATH
ROOT_DIR = Path(__file__).parent.parent
sys.path.insert(0, str(ROOT_DIR))

# Các fixture dùng chung

@pytest.fixture(scope="session")
def temp_dir():
    """Tạo thư mục tạm cho các test."""
    with tempfile.TemporaryDirectory(prefix="embc_gemma_test_") as temp_dir:
        yield Path(temp_dir)

@pytest.fixture(scope="session")
def test_data_dir():
    """Đường dẫn đến thư mục chứa dữ liệu test."""
    test_data = Path(__file__).parent / "test_data"
    test_data.mkdir(exist_ok=True)
    return test_data

# Cấu hình logging
@pytest.fixture(autouse=True)
def setup_logging():
    """Cấu hình logging cho các test."""
    import logging
    logging.basicConfig(
        level=logging.INFO,
        format="%(asctime)s - %(name)s - %(levelname)s - %(message)s",
    )
    # Giảm mức log cho một số thư viện ồn ào
    logging.getLogger("jax").setLevel(logging.WARNING)
    logging.getLogger("flax").setLevel(logging.WARNING)

# Skip các test yêu cầu GPU nếu không có GPU
try:
    import jax
    jax.devices()  # Kiểm tra xem JAX có hoạt động không
    HAS_GPU = any(dev.platform == 'gpu' for dev in jax.devices())
except Exception:
    HAS_GPU = False

requires_gpu = pytest.mark.skipif(
    not HAS_GPU,
    reason="Yêu cầu GPU để chạy test này"
)
