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

"""Text processing utilities for Gemma."""

from etils import epy as _epy

__all__ = []

with _epy.lazy_api_imports(globals()):
    # ****************************************************************************
    # Tokenizers
    # ****************************************************************************
    from gemma.gm.text._tokenizer import Gemma2Tokenizer
    from gemma.gm.text._tokenizer import Gemma3Tokenizer
    from gemma.gm.text._tokenizer import Tokenizer
    from gemma.gm.text._tokenizer import SpecialTokens
    __all__.extend(['Gemma2Tokenizer', 'Gemma3Tokenizer', 'Tokenizer', 'SpecialTokens'])

    # ****************************************************************************
    # Text Samplers
    # ****************************************************************************
    from gemma.gm.text._sampler import Sampler
    from gemma.gm.text._chat_sampler import ChatSampler
    __all__.extend(['Sampler', 'ChatSampler'])

    # ****************************************************************************
    # Sampling Methods
    # ****************************************************************************
    from gemma.gm.text._sampling import SamplingMethod
    from gemma.gm.text._sampling import Greedy
    from gemma.gm.text._sampling import RandomSampling
    from gemma.gm.text._sampling import TopkSampling
    __all__.extend(['SamplingMethod', 'Greedy', 'RandomSampling', 'TopkSampling'])

    # ****************************************************************************
    # Text Utilities
    # ****************************************************************************
    # from gemma.gm.text import _template as template
    # Add any additional utility functions here
    # (Currently no additional utilities to import)

    # ****************************************************************************
    # Template Processing
    # ****************************************************************************
    from gemma.gm.text._template import *
    __all__.extend(['_template'])

def __getattr__(name: str):  # pylint: disable=invalid-name
  """Catches `import gemma as gm` errors."""
  del name
  raise AttributeError(
      'Please use "from gemma import gm", NOT "import gemma as gm".'
  )

# Initialize submodules
for module in __all__:
    try:
        __import__(f'gemma.gm.text.{module}')
    except ImportError:
        pass
