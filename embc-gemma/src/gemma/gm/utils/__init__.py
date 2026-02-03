# Copyright 2025 DeepMind Technologies Limited.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

"""Utility functions for Gemma."""

from etils import epy as _epy

__all__ = []

with _epy.lazy_api_imports(globals()):
    # ****************************************************************************
    # JAX Utilities
    # ****************************************************************************
    from gemma.gm.utils._jax_utils import *
    __all__.extend(['_jax_utils'])

    # ****************************************************************************
    # Attention Utilities
    # ****************************************************************************
    from gemma.gm.utils._attention_mask import *
    __all__.extend(['_attention_mask'])

    # ****************************************************************************
    # Type Utilities
    # ****************************************************************************
    from gemma.gm.utils._types import *
    __all__.extend(['_types'])

    # ****************************************************************************
    # Python Utilities
    # ****************************************************************************
    from gemma.gm.utils._py import *
    __all__.extend(['_py'])

    # ****************************************************************************
    # Parameter Utilities
    # ****************************************************************************
    from gemma.gm.utils._dtype_params import *
    __all__.extend(['_dtype_params'])

def __getattr__(name: str):  # pylint: disable=invalid-name
  """Catches `import gemma as gm` errors."""
  del name
  raise AttributeError(
      'Please use "from gemma import gm", NOT "import gemma as gm".'
  )

# Initialize submodules
for module in __all__:
    try:
        __import__(f'gemma.gm.utils.{module}')
    except ImportError:
        pass
