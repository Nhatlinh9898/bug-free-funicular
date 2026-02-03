#!/usr/bin/env python3
# -*- coding: utf-8 -*-


"""
Setup configuration for the EMBC Gemma project.
"""

from setuptools import setup, find_packages
import os

# Read the contents of README.md
with open('README.md', 'r', encoding='utf-8') as f:
    long_description = f.read()

# Get version
version = {}
with open(os.path.join('src', 'gemma', '__init__.py'), 'r', encoding='utf-8') as f:
    exec(f.read(), version)

setup(
    name="embc-gemma",
    version=version.get('__version__', '0.1.0'),
    description="EMBC Gemma - Vietnamese NLP and Document Processing Library",
    long_description=long_description,
    long_description_content_type='text/markdown',
    author="EMBC Team",
    author_email="info@embc.vn",
    url="https://github.com/yourusername/embc-gemma",
    package_dir={"": "src"},
    packages=find_packages(where="src"),
    package_data={
        "gemma.gm.lang": ["*.yaml", "*.json"],
    },
    install_requires=[
        'numpy>=1.21.0',
        'pandas>=1.3.0',
        'spacy>=3.0.0',
        'transformers>=4.0.0',
        'torch>=1.9.0',
        'scikit-learn>=1.0.0',
        'networkx>=2.6.0',
        'beautifulsoup4>=4.10.0',
        'pyyaml>=6.0',
        'tqdm>=4.62.0',
    ],
    extras_require={
        'dev': [
            'pytest>=6.0.0',
            'pytest-cov>=2.0.0',
            'black>=21.0',
            'isort>=5.0.0',
            'mypy>=0.910',
            'flake8>=3.9.0',
            'pre-commit>=2.15.0',
        ],
        'cli': [
            'click>=8.0.0',
            'rich>=10.0.0',
            'pygments>=2.10.0',
        ],
    },
    entry_points={
        'console_scripts': [
            'docanalyze=gemma.gm.cli.document_analyzer_cli:main',
        ],
    },
    python_requires='>=3.8',
    classifiers=[
        'Development Status :: 3 - Alpha',
        'Intended Audience :: Developers',
        'Intended Audience :: Science/Research',
        'License :: OSI Approved :: MIT License',
        'Programming Language :: Python :: 3',
        'Programming Language :: Python :: 3.8',
        'Programming Language :: Python :: 3.9',
        'Programming Language :: Python :: 3.10',
        'Topic :: Scientific/Engineering',
        'Topic :: Scientific/Engineering :: Artificial Intelligence',
        'Topic :: Text Processing',
        'Topic :: Text Processing :: Linguistic',
        'Topic :: Utilities',
    ],
    keywords='nlp vietnamese document-processing machine-learning',
) script for EMBC Gemma - Integration of Google's Gemma language model into EMBC ecosystem.
"""

import os
import sys
from setuptools import setup, find_packages

# Đọc nội dung README
here = os.path.abspath(os.path.dirname(__file__))
try:
    with open(os.path.join(here, 'README.md'), encoding='utf-8') as f:
        long_description = f.read()
except Exception:
    long_description = 'EMBC Gemma - Integration of Google\'s Gemma language model into EMBC ecosystem.'

# Đọc yêu cầu từ requirements.txt
def read_requirements():
    requirements_path = os.path.join(here, 'requirements.txt')
    if os.path.exists(requirements_path):
        with open(requirements_path, encoding='utf-8') as f:
            return [line.strip() for line in f if line.strip() and not line.startswith('#')]
    return []

# Phiên bản phần mềm
version = {}
with open(os.path.join(here, 'src/embc_gemma/__init__.py'), encoding='utf-8') as f:
    exec(f.read(), version)

setup(
    name="embc-gemma",
    version=version.get('__version__', '0.1.0'),
    description="EMBC Gemma - Integration of Google's Gemma language model into EMBC ecosystem",
    long_description=long_description,
    long_description_content_type='text/markdown',
    author="EMBC Team",
    author_email="support@embc.vn",
    url="https://embc.vn",
    package_dir={"": "src"},
    packages=find_packages(where="src"),
    python_requires=">=3.11",
    install_requires=read_requirements(),
    extras_require={
        'dev': [
            'pytest>=7.0.0',
            'pytest-cov>=4.0.0',
            'pytest-xdist>=3.0.0',
            'black>=23.0.0',
            'isort>=5.12.0',
            'flake8>=6.0.0',
            'mypy>=1.0.0',
            'pre-commit>=3.0.0',
        ],
        'docs': [
            'sphinx>=6.0.0',
            'sphinx-rtd-theme>=1.2.0',
            'myst-parser>=1.0.0',
        ],
    },
    classifiers=[
        'Development Status :: 3 - Alpha',
        'Intended Audience :: Developers',
        'Intended Audience :: Science/Research',
        'License :: OSI Approved :: Apache Software License',
        'Programming Language :: Python :: 3.11',
        'Programming Language :: Python :: 3.12',
        'Topic :: Scientific/Engineering',
        'Topic :: Scientific/Engineering :: Artificial Intelligence',
        'Topic :: Software Development',
        'Topic :: Software Development :: Libraries',
        'Topic :: Software Development :: Libraries :: Python Modules',
    ],
    keywords='embc gemma language-model nlp machine-learning',
    project_urls={
        'Documentation': 'https://embc-gemma.readthedocs.io',
        'Source': 'https://github.com/embc-vn/embc-gemma',
        'Tracker': 'https://github.com/embc-vn/embc-gemma/issues',
    },
    license='Apache 2.0',
)
