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

"""Checkpoint utilities for Gemma."""

from etils import epy as _epy

__all__ = []

with _epy.lazy_api_imports(globals()):
    # ****************************************************************************
    # Checkpoint Operations
    # ****************************************************************************
    from gemma.gm.ckpts._checkpoint import load_params
    from gemma.gm.ckpts._checkpoint import LoadCheckpoint
    from gemma.gm.ckpts._checkpoint import save_params
    __all__.extend(['load_params', 'LoadCheckpoint', 'save_params'])

    # ****************************************************************************
    # Checkpoint Paths
    # ****************************************************************************
    from gemma.gm.ckpts._paths import CheckpointPath
    __all__.extend(['CheckpointPath'])

    # ****************************************************************************
    # Checkpoint Policies
    # ****************************************************************************
    from gemma.gm.ckpts._policy import AnchoredPolicyLoader
    __all__.extend(['AnchoredPolicyLoader'])

    # ****************************************************************************
    # Checkpoint Compatibility
    # ****************************************************************************
    from gemma.gm.ckpts._compat import *
    __all__.extend(['_compat'])

    # ****************************************************************************
    # Checkpoint Quantization
    # ****************************************************************************
    from gemma.gm.ckpts._quantization import *
    __all__.extend(['_quantization'])

    # ****************************************************************************
    # Checkpoint LoRA
    # ****************************************************************************
    from gemma.gm.ckpts._lora import SkipLoRA
    __all__.extend(['SkipLoRA'])

def __getattr__(name: str):  # pylint: disable=invalid-name
  """Catches `import gemma as gm` errors."""
  del name
  raise AttributeError(
      'Please use "from gemma import gm", NOT "import gemma as gm".'
  )

# Initialize submodules
for module in __all__:
    try:
        __import__(f'gemma.gm.ckpts.{module}')
    except ImportError:
        pass
