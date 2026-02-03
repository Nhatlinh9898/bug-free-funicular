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

"""Testing utilities for Gemma."""

from etils import epy as _epy

__all__ = []

with _epy.lazy_api_imports(globals()):
    # ****************************************************************************
    # Dummy Models
    # ****************************************************************************
    from gemma.gm.testing._dummy_model import DummyGemma
    __all__.extend(['DummyGemma'])

    # ****************************************************************************
    # Dummy Tokenizers
    # ****************************************************************************
    from gemma.gm.testing._dummy_tokenizer import DummyTokenizer
    __all__.extend(['DummyTokenizer'])

    # ****************************************************************************
    # Test Fixtures
    # ****************************************************************************
    from gemma.gm.testing._fixtures import use_hermetic_tokenizer
    __all__.extend(['use_hermetic_tokenizer'])

    # ****************************************************************************
    # Test Utilities
    # ****************************************************************************
    # Add any additional test utilities here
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
        __import__(f'gemma.gm.testing.{module}')
    except ImportError:
        pass
