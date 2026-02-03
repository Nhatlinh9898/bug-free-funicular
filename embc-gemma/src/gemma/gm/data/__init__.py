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

"""Data processing utilities for Gemma."""

from etils import epy as _epy

def __getattr__(name: str):  # pylint: disable=invalid-name
  """Catches `import gemma as gm` errors."""
  del name
  raise AttributeError(
      'Please use "from gemma import gm", NOT "import gemma as gm".'
  )

# Initialize submodules
__all__ = []

with _epy.lazy_api_imports(globals()):
    # ****************************************************************************
    # Data Sources
    # ****************************************************************************
    from gemma.gm.data._parquet import Parquet
    __all__.extend(['Parquet'])

    # ****************************************************************************
    # Data Processing Tasks
    # ****************************************************************************
    from gemma.gm.data._tasks import ContrastiveTask
    from gemma.gm.data._tasks import Seq2SeqTask
    __all__.extend(['ContrastiveTask', 'Seq2SeqTask'])

    # ****************************************************************************
    # Data Transforms
    # ****************************************************************************
    # Text processing
    from gemma.gm.data._transforms import FormatText
    from gemma.gm.data._transforms import Tokenize
    from gemma.gm.data._transforms import DecodeBytes
    __all__.extend(['FormatText', 'Tokenize', 'DecodeBytes'])

    # Data manipulation
    from gemma.gm.data._transforms import AddSeq2SeqFields
    from gemma.gm.data._transforms import MapInts
    from gemma.gm.data._transforms import Pad
    __all__.extend(['AddSeq2SeqFields', 'MapInts', 'Pad'])

    # ****************************************************************************
    # Functional API
    # ****************************************************************************
    from gemma.gm.data._functional import make_seq2seq_fields
    from gemma.gm.data._functional import pad
    __all__.extend(['make_seq2seq_fields', 'pad'])

    # ****************************************************************************
    # Data Utilities
    # ****************************************************************************
    # Add any additional utility functions here
    # (Currently no additional utilities to import)
