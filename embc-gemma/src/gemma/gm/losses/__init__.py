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

"""Loss functions for Gemma."""

from etils import epy as _epy

__all__ = []

with _epy.lazy_api_imports(globals()):
    # ****************************************************************************
    # Loss Functions
    # ****************************************************************************
    # Deep Preference Optimization (DPO)
    from gemma.gm.losses._dpo import DpoLoss
    __all__.extend(['DpoLoss'])

    # Add more loss functions here as needed
    # (Currently only DPO loss is implemented)

    # ****************************************************************************
    # Loss Utilities
    # ****************************************************************************
    # Add any additional utility functions here
    # (Currently no additional utilities to import)

def __getattr__(name: str):  # pylint: disable=invalid-name
  """Catches `import gemma as gm` errors."""
  del name
  raise AttributeError(
      'Please use "from gemma import gm", NOT "import gemma as gm".'
  )

# Initialize submodules
for module in __all__:
    try:
        __import__(f'gemma.gm.losses.{module}')
    except ImportError:
        pass
