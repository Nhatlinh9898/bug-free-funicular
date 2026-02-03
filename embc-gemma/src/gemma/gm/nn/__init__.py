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

"""Gemma neural network models and components."""

# pylint: disable=g-importing-member,g-import-not-at-top

from etils import epy as _epy

__all__ = []

with _epy.lazy_api_imports(globals()):
    # ****************************************************************************
    # Gemma Models
    # ****************************************************************************
    # Gemma 2 series
    from gemma.gm.nn._gemma import Gemma2_2B
    from gemma.gm.nn._gemma import Gemma2_9B
    from gemma.gm.nn._gemma import Gemma2_27B
    __all__.extend(['Gemma2_2B', 'Gemma2_9B', 'Gemma2_27B'])
    
    # Gemma 3 series
    from gemma.gm.nn._gemma import Gemma3_1B
    from gemma.gm.nn._gemma import Gemma3_4B
    from gemma.gm.nn._gemma import Gemma3_12B
    from gemma.gm.nn._gemma import Gemma3_27B
    __all__.extend(['Gemma3_1B', 'Gemma3_4B', 'Gemma3_12B', 'Gemma3_27B'])

    # ****************************************************************************
    # Model Wrappers
    # ****************************************************************************
    from gemma.gm.nn._lora import LoRA
    from gemma.gm.nn._quantization import QuantizationAwareWrapper
    from gemma.gm.nn._quantization import IntWrapper
    from gemma.gm.nn._policy import AnchoredPolicy
    from gemma.gm.nn._transformer import Transformer
    __all__.extend(['LoRA', 'QuantizationAwareWrapper', 'IntWrapper', 'AnchoredPolicy', 'Transformer'])

    # ****************************************************************************
    # Transformer Components
    # ****************************************************************************
    # Core layers
    from gemma.gm.nn._layers import Einsum
    from gemma.gm.nn._layers import RMSNorm
    __all__.extend(['Einsum', 'RMSNorm'])
    
    # Transformer modules
    from gemma.gm.nn._modules import Embedder
    from gemma.gm.nn._modules import Attention
    from gemma.gm.nn._modules import Block
    from gemma.gm.nn._modules import FeedForward
    from gemma.gm.nn._modules import AttentionType
    __all__.extend(['Embedder', 'Attention', 'Block', 'FeedForward', 'AttentionType'])

    # ****************************************************************************
    # Model Configuration
    # ****************************************************************************
    # Input/Output types
    from gemma.gm.nn._config import Cache
    from gemma.gm.nn._transformer import Output
    from gemma.gm.nn._policy import AnchoredPolicyOutput
    __all__.extend(['Cache', 'Output', 'AnchoredPolicyOutput'])

    # Configuration utilities
    from gemma.gm.nn import config
    __all__.append('config')

    # ****************************************************************************
    # Experimental Features
    # ****************************************************************************
    from gemma.gm.nn._experimental import *
    __all__.extend(['_experimental'])
