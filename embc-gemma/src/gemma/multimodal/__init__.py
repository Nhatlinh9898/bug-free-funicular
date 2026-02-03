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

"""Multimodal processing utilities for Gemma."""

from etils import epy as _epy

__all__ = []

with _epy.lazy_api_imports(globals()):
    # ****************************************************************************
    # Image Processing
    # ****************************************************************************
    from gemma.multimodal.image import normalize_images
    from gemma.multimodal.image import pre_process_image
    from gemma.multimodal.image import patchify_images
    from gemma.multimodal.image import load_image_files
    __all__.extend(['normalize_images', 'pre_process_image', 'patchify_images', 'load_image_files'])

    # ****************************************************************************
    # Vision Processing
    # ****************************************************************************
    from gemma.multimodal.vision import SigLiPFromPatches
    from gemma.multimodal.vision import VisionExit
    from gemma.multimodal.vision import VisionInitEmbeddings
    from gemma.multimodal.vision import initialize_vision_tokens
    from gemma.multimodal.vision import check_mask
    from gemma.multimodal.vision import check_special_vision_token
    __all__.extend(['SigLiPFromPatches', 'VisionExit', 'VisionInitEmbeddings',
                    'initialize_vision_tokens', 'check_mask', 'check_special_vision_token'])

    # ****************************************************************************
    # Vision Constants
    # ****************************************************************************
    from gemma.multimodal.vision import BEGIN_IMAGE_TOKEN
    from gemma.multimodal.vision import END_IMAGE_TOKEN
    from gemma.multimodal.vision import NEW_LINE_TOKEN
    from gemma.multimodal.vision import TOKEN_PLACEHOLDER
    from gemma.multimodal.vision import NUM_PLACEHOLDER_TOKENS_PER_IMAGE
    from gemma.multimodal.vision import NUM_TOKENS_PER_MEDIA
    __all__.extend(['BEGIN_IMAGE_TOKEN', 'END_IMAGE_TOKEN', 'NEW_LINE_TOKEN',
                    'TOKEN_PLACEHOLDER', 'NUM_PLACEHOLDER_TOKENS_PER_IMAGE',
                    'NUM_TOKENS_PER_MEDIA'])

def __getattr__(name: str):  # pylint: disable=invalid-name
  """Catches `import gemma as gm` errors."""
  del name
  raise AttributeError(
      'Please use "from gemma import gm", NOT "import gemma as gm".'
  )

# Initialize submodules
for module in __all__:
    try:
        __import__(f'gemma.multimodal.{module}')
    except ImportError:
        pass
