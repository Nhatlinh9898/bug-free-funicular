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

"""Vision processing utilities for Gemma."""

from etils import epy as _epy

__all__ = []

with _epy.lazy_api_imports(globals()):
    # ****************************************************************************
    # Image Processing
    # ****************************************************************************
    from gemma.gm.vision._preprocess import pre_process_image
    from gemma.gm.vision._preprocess import patchify_images
    from gemma.gm.vision._preprocess import _normalize_images
    __all__.extend(['pre_process_image', 'patchify_images', '_normalize_images'])

    # ****************************************************************************
    # Token Processing
    # ****************************************************************************
    from gemma.gm.vision._token_utils import get_num_mm_tokens
    from gemma.gm.vision._token_utils import add_extra_tokens_for_images
    from gemma.gm.vision._token_utils import insert_sequence
    from gemma.gm.vision._token_utils import merge_embeddings
    from gemma.gm.vision._token_utils import remove_mm_logits
    __all__.extend(['get_num_mm_tokens', 'add_extra_tokens_for_images',
                    'insert_sequence', 'merge_embeddings', 'remove_mm_logits'])

    # ****************************************************************************
    # Token Constants
    # ****************************************************************************
    from gemma.gm.vision._token_utils import _DOUBLE_NEW_LINE_TOKEN
    from gemma.gm.vision._token_utils import SOFT_TOKEN_PLACEHOLDER
    __all__.extend(['_DOUBLE_NEW_LINE_TOKEN', 'SOFT_TOKEN_PLACEHOLDER'])

    # ****************************************************************************
    # Vision Utilities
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
        __import__(f'gemma.gm.vision.{module}')
    except ImportError:
        pass
