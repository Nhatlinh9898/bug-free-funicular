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

"""Sharding utilities for Gemma."""

from etils import epy as _epy

__all__ = []

with _epy.lazy_api_imports(globals()):
    # ****************************************************************************
    # Sharding Utilities
    # ****************************************************************************
    # Add sharding utilities here
    # (Currently no utilities to import)

    # ****************************************************************************
    # Sharding Strategies
    # ****************************************************************************
    # Add sharding strategies here
    # (Currently no strategies to import)

    # ****************************************************************************
    # Sharding Configurations
    # ****************************************************************************
    # Add sharding configurations here
    # (Currently no configurations to import)

def __getattr__(name: str):  # pylint: disable=invalid-name
  """Catches `import gemma as gm` errors."""
  del name
  raise AttributeError(
      'Please use "from gemma import gm", NOT "import gemma as gm".'
  )

# Initialize submodules
for module in __all__:
    try:
        __import__(f'gemma.gm.sharding.{module}')
    except ImportError:
        pass
