"""
Text Preprocessing Module for Vietnamese

This module provides various text preprocessing utilities for Vietnamese text,
including normalization, cleaning, and feature extraction.
"""

import re
import unicodedata
from typing import List, Dict, Any, Optional, Callable, Union
from dataclasses import dataclass, field
import emoji

@dataclass
class TextPreprocessorConfig:
    """Configuration for text preprocessing."""
    lowercase: bool = True
    normalize_unicode: bool = True
    remove_emojis: bool = True
    remove_punctuation: bool = False
    remove_numbers: bool = False
    remove_extra_whitespace: bool = True
    remove_urls: bool = True
    remove_emails: bool = True
    remove_html_tags: bool = True
    remove_stopwords: bool = False
    custom_stopwords: List[str] = field(default_factory=list)
    expand_contractions: bool = True
    custom_contractions: Dict[str, str] = field(default_factory=dict)
    normalize_repetitions: bool = True
    max_repetition: int = 2
    
    # Vietnamese specific settings
    normalize_vietnamese_tone: bool = True
    normalize_vietnamese_typos: bool = True
    remove_vietnamese_stopwords: bool = True
    
    # Common Vietnamese stopwords (truncated for brevity)
    vietnamese_stopwords: List[str] = field(default_factory=lambda: [
        'và', 'của', 'các', 'những', 'cho', 'với', 'được', 'từ', 'này', 'khi', 
        'về', 'sau', 'cũng', 'như', 'một', 'có', 'trong', 'đã', 'là', 'có', 
        'để', 'tôi', 'chúng tôi', 'bạn', 'họ', 'nó', 'nào', 'đây', 'đó', 'kìa',
        'thì', 'mà', 'vẫn', 'vào', 'ra', 'lên', 'xuống', 'qua', 'lại', 'nữa',
        'đang', 'sẽ', 'đã', 'rồi', 'chưa', 'chẳng', 'chả', 'không', 'không có',
        'vì', 'tại', 'do', 'bởi', 'nên', 'cho nên', 'tuy', 'dù', 'mặc dù', 'nếu',
        'thì', 'là', 'như', 'bằng', 'với', 'về', 'của', 'ở', 'tại', 'từ', 'đến',
        'theo', 'cùng', 'và', 'hay', 'hoặc', 'nhưng', 'mà', 'nên', 'cho', 'để',
        'với', 'về', 'của', 'ở', 'tại', 'từ', 'đến', 'theo', 'cùng', 'và', 'hay',
        'hoặc', 'nhưng', 'mà', 'nên', 'cho', 'để', 'này', 'kia', 'đó', 'kìa',
        'nọ', 'ấy', 'nào', 'sao', 'đâu', 'đây', 'đó', 'kìa', 'nọ', 'nào', 'sao',
        'đâu', 'nhiều', 'ít', 'mấy', 'mọi', 'mỗi', 'một', 'hai', 'ba', 'bốn',
        'năm', 'sáu', 'bảy', 'tám', 'chín', 'mười', 'trăm', 'nghìn', 'triệu', 'tỷ'
    ])

class TextPreprocessor:
    """
    Text preprocessor for Vietnamese text.
    
    This class provides various text preprocessing utilities for Vietnamese text,
    including normalization, cleaning, and feature extraction.
    """
    
    def __init__(self, config: Optional[TextPreprocessorConfig] = None):
        """Initialize the text preprocessor with optional configuration."""
        self.config = config or TextPreprocessorConfig()
        self._compile_patterns()
    
    def _compile_patterns(self):
        """Compile regex patterns for text processing."""
        # URL pattern
        self.url_pattern = re.compile(
            r'https?:\/\/(?:www\.|(?!www))[a-zA-Z0-9][a-zA-Z0-9-]+[a-zA-Z0-9]\.[^\s]{2,}|'
            r'www\.[a-zA-Z0-9][a-zA-Z0-9-]+[a-zA-Z0-9]\.[^\s]{2,}|'
            r'https?:\/\/(?:www\.|(?!www))[a-zA-Z0-9]+\.[^\s]{2,}|'
            r'www\.[a-zA-Z0-9]+\.[^\s]{2,}'
        )
        
        # Email pattern
        self.email_pattern = re.compile(
            r'[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}'
        )
        
        # HTML tags pattern
        self.html_pattern = re.compile(r'<[^>]+>')
        
        # Repeated characters pattern (e.g., "helloooo" -> "helloo")
        self.repeat_pattern = re.compile(r'(.)\1{2,}')
        
        # Vietnamese diacritics patterns
        self.vietnamese_diacritics = [
            ('[àáạảãâầấậẩẫăằắặẳẵ]', 'a'),
            ('[èéẹẻẽêềếệểễ]', 'e'),
            ('[ìíịỉĩ]', 'i'),
            ('[òóọỏõôồốộổỗơờớợởỡ]', 'o'),
            ('[ùúụủũưừứựửữ]', 'u'),
            ('[ỳýỵỷỹ]', 'y'),
            ('đ', 'd'),
        ]
        
        # Common Vietnamese typos
        self.vietnamese_typos = {
            'f': 'ph',
            'j': 'gi',
            'w': 'qu',
            'z': 'd',
            'dz': 'd',
            'giấu': 'dấu',
            'giầu': 'dầu',
            'giấm': 'dấm',
            'giận': 'giận',
            'giữ': 'giữ',
            'giãn': 'giãn',
            'giục': 'giục',
            'giặc': 'giặc',
            'giết': 'giết',
            'giòi': 'giòi',
            'giỗ': 'giỗ',
            'giúp': 'giúp',
            'giả': 'giả',
            'giã': 'giã',
            'giác': 'giác',
            'giấc': 'giấc',
            'giận': 'giận',
        }
    
    def preprocess(self, text: str) -> str:
        """
        Preprocess the input text according to the configuration.
        
        Args:
            text: Input text to preprocess
            
        Returns:
            Preprocessed text
        """
        if not text or not isinstance(text, str):
            return ""
        
        # Apply preprocessing steps based on configuration
        if self.config.remove_html_tags:
            text = self._remove_html_tags(text)
            
        if self.config.remove_urls:
            text = self._remove_urls(text)
            
        if self.config.remove_emails:
            text = self._remove_emails(text)
            
        if self.config.normalize_unicode:
            text = self._normalize_unicode(text)
            
        if self.config.normalize_vietnamese_tone:
            text = self._normalize_vietnamese_tone(text)
            
        if self.config.normalize_vietnamese_typos:
            text = self._normalize_vietnamese_typos(text)
            
        if self.config.expand_contractions:
            text = self._expand_contractions(text)
            
        if self.config.normalize_repetitions:
            text = self._normalize_repetitions(text)
            
        if self.config.lowercase:
            text = text.lower()
            
        if self.config.remove_punctuation:
            text = self._remove_punctuation(text)
            
        if self.config.remove_numbers:
            text = self._remove_numbers(text)
            
        if self.config.remove_emojis:
            text = self._remove_emojis(text)
            
        if self.config.remove_extra_whitespace:
            text = self._remove_extra_whitespace(text)
            
        if self.config.remove_stopwords or self.config.remove_vietnamese_stopwords:
            text = self._remove_stopwords(text)
            
        return text
    
    def _remove_html_tags(self, text: str) -> str:
        """Remove HTML tags from text."""
        return self.html_pattern.sub('', text)
    
    def _remove_urls(self, text: str) -> str:
        """Remove URLs from text."""
        return self.url_pattern.sub('', text)
    
    def _remove_emails(self, text: str) -> str:
        """Remove email addresses from text."""
        return self.email_pattern.sub('', text)
    
    def _normalize_unicode(self, text: str) -> str:
        """Normalize unicode characters to their base form."""
        return unicodedata.normalize('NFC', text)
    
    def _normalize_vietnamese_tone(self, text: str) -> str:
        """Normalize Vietnamese tone marks."""
        for pattern, repl in self.vietnamese_diacritics:
            text = re.sub(pattern, repl, text)
            text = re.sub(pattern.upper(), repl.upper(), text)
        return text
    
    def _normalize_vietnamese_typos(self, text: str) -> str:
        """Normalize common Vietnamese typos."""
        words = text.split()
        normalized_words = []
        
        for word in words:
            # Check for common typos
            if word in self.vietnamese_typos:
                normalized_words.append(self.vietnamese_typos[word])
            else:
                # Replace individual characters that are commonly mistyped
                normalized_word = word
                for typo, correction in self.vietnamese_typos.items():
                    if len(typo) == 1:  # Single character replacements
                        normalized_word = normalized_word.replace(typo, correction)
                normalized_words.append(normalized_word)
        
        return ' '.join(normalized_words)
    
    def _expand_contractions(self, text: str) -> str:
        """Expand common contractions in Vietnamese text."""
        # Common Vietnamese contractions
        contractions = {
            'chẳng': 'chả',
            'chả': 'chẳng',
            'chưa': 'chưa có',
            'chớ': 'chớ có',
            'đừng': 'đừng có',
            'khỏi': 'không cần',
            'mất': 'mất đi',
            'nữa': 'nữa không',
            'rồi': 'xong rồi',
            'thôi': 'thôi đi',
            'vào': 'vào trong',
        }
        
        # Add custom contractions from config
        contractions.update(self.config.custom_contractions)
        
        # Replace contractions
        for contraction, expansion in contractions.items():
            text = text.replace(contraction, expansion)
            
        return text
    
    def _normalize_repetitions(self, text: str) -> str:
        """Normalize repeated characters in text."""
        # Replace any character repeated more than max_repetition times
        return self.repeat_pattern.sub(r'\1' * self.config.max_repetition, text)
    
    def _remove_punctuation(self, text: str) -> str:
        """Remove punctuation from text."""
        # Keep Vietnamese punctuation by default
        return re.sub(r'[^\w\sÀ-ỹ]', '', text)
    
    def _remove_numbers(self, text: str) -> str:
        """Remove numbers from text."""
        return re.sub(r'\d+', '', text)
    
    def _remove_emojis(self, text: str) -> str:
        """Remove emojis from text."""
        return emoji.replace_emoji(text, '')
    
    def _remove_extra_whitespace(self, text: str) -> str:
        """Remove extra whitespace from text."""
        return ' '.join(text.split())
    
    def _remove_stopwords(self, text: str) -> str:
        """Remove stopwords from text."""
        words = text.split()
        
        # Get stopwords based on configuration
        stopwords = set()
        if self.config.remove_stopwords and self.config.custom_stopwords:
            stopwords.update(self.config.custom_stopwords)
            
        if self.config.remove_vietnamese_stopwords:
            stopwords.update(self.config.vietnamese_stopwords)
        
        # Filter out stopwords
        filtered_words = [word for word in words if word.lower() not in stopwords]
        
        return ' '.join(filtered_words)

# Default preprocessor instance for convenience
default_preprocessor = TextPreprocessor()

def preprocess(text: str, **kwargs) -> str:
    """
    Convenience function to preprocess text using the default preprocessor.
    
    Args:
        text: Text to preprocess
        **kwargs: Additional arguments to pass to the preprocessor
        
    Returns:
        Preprocessed text
    """
    if 'config' in kwargs:
        return TextPreprocessor(config=kwargs['config']).preprocess(text)
    return default_preprocessor.preprocess(text)
