"""
Vietnamese Tokenizer Module

Provides tokenization utilities for Vietnamese text, including word and sentence
segmentation, with support for different tokenization strategies.
"""

import re
from typing import List, Optional, Union, Dict, Any
from dataclasses import dataclass, field
import os

# Try to import VnCoreNLP if available
try:
    from vncorenlp import VnCoreNLP
    VNCORENLP_AVAILABLE = True
except ImportError:
    VNCORENLP_AVAILABLE = False

@dataclass
class TokenizerConfig:
    """Configuration for the Vietnamese tokenizer."""
    use_vncorenlp: bool = True
    vncorenlp_path: Optional[str] = None
    max_length: int = 512
    lowercase: bool = True
    remove_punctuation: bool = False
    remove_numbers: bool = False
    remove_emojis: bool = True
    normalize_unicode: bool = True
    keep_whitespace: bool = False

class VietnameseTokenizer:
    """
    Vietnamese tokenizer with multiple tokenization strategies.
    
    Supports:
    - Word segmentation using VnCoreNLP (recommended)
    - Rule-based tokenization (fallback)
    - Sentence segmentation
    - Text normalization
    """
    
    def __init__(self, config: Optional[TokenizerConfig] = None):
        """Initialize the tokenizer with optional configuration."""
        self.config = config or TokenizerConfig()
        self.vncorenlp = None
        self._initialize_tokenizer()
    
    def _initialize_tokenizer(self):
        """Initialize the underlying tokenizer based on configuration."""
        if self.config.use_vncorenlp and VNCORENLP_AVAILABLE:
            try:
                vncorenlp_path = self.config.vncorenlp_path or os.getenv('VNCORENLP_PATH')
                if vncorenlp_path and os.path.exists(vncorenlp_path):
                    self.vncorenlp = VnCoreNLP(vncorenlp_path, annotators="wseg")
                    return
            except Exception as e:
                print(f"Warning: Failed to initialize VnCoreNLP: {e}. Falling back to rule-based tokenization.")
        
        # Fall back to rule-based tokenization
        self.vncorenlp = None
    
    def tokenize(self, text: str) -> List[str]:
        """
        Tokenize Vietnamese text into words.
        
        Args:
            text: Input text to tokenize
            
        Returns:
            List of tokens
        """
        if not text.strip():
            return []
            
        # Normalize text
        text = self._normalize_text(text)
        
        # Tokenize using VnCoreNLP if available
        if self.vncorenlp is not None:
            try:
                # VnCoreNLP expects a list of sentences
                sentences = self.sent_tokenize(text)
                tokens = []
                for sent in sentences:
                    # VnCoreNLP's word_segment returns a list of strings (sentences with words separated by spaces)
                    word_segments = self.vncorenlp.word_segment([sent])[0].split()
                    tokens.extend(word_segments)
                return tokens
            except Exception as e:
                print(f"Warning: VnCoreNLP tokenization failed: {e}. Falling back to rule-based.")
        
        # Fallback rule-based tokenization
        return self._rule_based_tokenize(text)
    
    def sent_tokenize(self, text: str) -> List[str]:
        """
        Split text into sentences.
        
        Args:
            text: Input text
            
        Returns:
            List of sentences
        """
        if not text.strip():
            return []
            
        # Simple sentence splitting on common Vietnamese sentence terminators
        # This is a basic implementation and can be enhanced
        text = re.sub(r'([.!?]+[\s\n]*)', '\1\n', text)
        sentences = [s.strip() for s in text.split('\n') if s.strip()]
        return sentences
    
    def _rule_based_tokenize(self, text: str) -> List[str]:
        """
        Rule-based tokenization for Vietnamese text.
        This is a fallback when VnCoreNLP is not available.
        """
        # Basic Vietnamese tokenization rules
        # This is a simplified version and may not handle all cases perfectly
        
        # Split on whitespace first
        tokens = text.split()
        
        # Further split punctuation and special characters
        result = []
        for token in tokens:
            # Handle common Vietnamese contractions and particles
            if token in ['đâu', 'đấy', 'đó', 'đây', 'đi', 'nhé', 'nhỉ', 'nhất', 'nào', 'sao']:
                result.append(token)
                continue
                
            # Handle common prefixes and suffixes
            if token.startswith(('bị', 'bởi', 'các', 'cái', 'có', 'của', 'đang', 'được', 'để', 'khi', 'lại', 
                              'một', 'những', 'nơi', 'này', 'phải', 'qua', 'rất', 'sẽ', 'và', 'với', 'về', 'ở', 
                              'người', 'nào', 'này', 'nọ', 'đó', 'đây', 'đấy', 'đâu', 'tôi', 'tớ', 'tao', 'ta', 
                              'chúng_tôi', 'chúng_ta', 'chúng_mình', 'bạn', 'mày', 'hắn', 'họ', 'chúng', 'chúng_nó',
                              'ông_ấy', 'bà_ấy', 'cô_ấy', 'anh_ấy', 'chị_ấy', 'nó', 'bọn_họ')):
                result.append(token)
                continue
                
            # Handle common suffixes
            if token.endswith(('chăng', 'chứ', 'hả', 'nhé', 'nhỉ', 'nha', 'nữa', 'vậy', 'đi', 'thôi', 'đâu',
                            'đấy', 'đó', 'đây', 'thế', 'nào', 'sao', 'vào', 'ra', 'lên', 'xuống', 'qua', 'lại',
                            'vào', 'ra', 'lên', 'xuống', 'qua', 'lại', 'đi', 'về', 'tới', 'tới_nơi', 'tới_chỗ',
                            'tới_lúc', 'tới_khi', 'tới_hồi', 'tới_bữa', 'tới_ngày')):
                result.append(token)
                continue
            
            # Handle common compound words
            if token in ['không_phải', 'chưa_chắc', 'có_lẽ', 'có_thể', 'có_thể_là', 'có_lẽ_là', 'có_thể_nào',
                        'có_phải', 'có_phải_là', 'có_phải_không', 'có_phải_không_nhỉ', 'có_phải_không_nhé',
                        'có_phải_không_nhớ', 'có_phải_không_nhở', 'có_phải_không_ấy', 'có_phải_không_đâu',
                        'có_phải_không_đấy', 'có_phải_không_đó', 'có_phải_không_đây']:
                result.append(token)
                continue
            
            # Default: split on word boundaries (keep punctuation as separate tokens)
            words = re.findall(r'\w+|[^\w\s]', token, re.UNICODE)
            result.extend(words)
        
        return result
    
    def _normalize_text(self, text: str) -> str:
        """
        Normalize Vietnamese text before tokenization.
        
        Args:
            text: Input text
            
        Returns:
            Normalized text
        """
        if not text:
            return ""
            
        # Normalize unicode
        if self.config.normalize_unicode:
            text = self._normalize_unicode(text)
            
        # Convert to lowercase if needed
        if self.config.lowercase:
            text = text.lower()
            
        # Remove emojis if needed
        if self.config.remove_emojis:
            text = self._remove_emojis(text)
            
        # Remove numbers if needed
        if self.config.remove_numbers:
            text = re.sub(r'\d+', '', text)
            
        # Remove punctuation if needed
        if self.config.remove_punctuation:
            text = re.sub(r'[^\w\s]', '', text)
            
        # Normalize whitespace
        text = re.sub(r'\s+', ' ', text).strip()
        
        return text
    
    @staticmethod
    def _normalize_unicode(text: str) -> str:
        """Normalize unicode characters to their base form."""
        # This is a simplified version. For production, consider using a library like unicodedata
        # or a more comprehensive Vietnamese text normalization solution
        
        # Common Vietnamese character replacements
        replacements = {
            'đ': 'd', 'Đ': 'D',
            'á': 'a', 'à': 'a', 'ả': 'a', 'ã': 'a', 'ạ': 'a',
            'ă': 'a', 'ắ': 'a', 'ằ': 'a', 'ẳ': 'a', 'ẵ': 'a', 'ặ': 'a',
            'â': 'a', 'ấ': 'a', 'ầ': 'a', 'ẩ': 'a', 'ẫ': 'a', 'ậ': 'a',
            'é': 'e', 'è': 'e', 'ẻ': 'e', 'ẽ': 'e', 'ẹ': 'e',
            'ê': 'e', 'ế': 'e', 'ề': 'e', 'ể': 'e', 'ễ': 'e', 'ệ': 'e',
            'í': 'i', 'ì': 'i', 'ỉ': 'i', 'ĩ': 'i', 'ị': 'i',
            'ó': 'o', 'ò': 'o', 'ỏ': 'o', 'õ': 'o', 'ọ': 'o',
            'ô': 'o', 'ố': 'o', 'ồ': 'o', 'ổ': 'o', 'ỗ': 'o', 'ộ': 'o',
            'ơ': 'o', 'ớ': 'o', 'ờ': 'o', 'ở': 'o', 'ỡ': 'o', 'ợ': 'o',
            'ú': 'u', 'ù': 'u', 'ủ': 'u', 'ũ': 'u', 'ụ': 'u',
            'ư': 'u', 'ứ': 'u', 'ừ': 'u', 'ử': 'u', 'ữ': 'u', 'ự': 'u',
            'ý': 'y', 'ỳ': 'y', 'ỷ': 'y', 'ỹ': 'y', 'ỵ': 'y',
        }
        
        # Apply replacements
        for src, tgt in replacements.items():
            text = text.replace(src, tgt)
            
        return text
    
    @staticmethod
    def _remove_emojis(text: str) -> str:
        """Remove emojis from text."""
        # This regex pattern matches most common emojis
        emoji_pattern = re.compile(
            "["
            "\U0001F600-\U0001F64F"  # emoticons
            "\U0001F300-\U0001F5FF"  # symbols & pictographs
            "\U0001F680-\U0001F6FF"  # transport & map symbols
            "\U0001F1E0-\U0001F1FF"  # flags (iOS)
            "\U00002500-\U00002BEF"  # chinese char
            "\U00002702-\U000027B0"
            "\U00002702-\U000027B0"
            "\U000024C2-\U0001F251"
            "\U0001f926-\U0001f937"
            "\U00010000-\U0010ffff"
            "\u2640-\u2642"
            "\u2600-\u2B55"
            "\u200d"
            "\u23cf"
            "\u23e9"
            "\u231a"
            "\ufe0f"  # dingbats
            "\u3030"
            "]+",
            flags=re.UNICODE,
        )
        
        return emoji_pattern.sub(r'', text)

# Default tokenizer instance for convenience
default_tokenizer = VietnameseTokenizer()

def tokenize(text: str, **kwargs) -> List[str]:
    """
    Convenience function to tokenize text using the default tokenizer.
    
    Args:
        text: Text to tokenize
        **kwargs: Additional arguments to pass to the tokenizer
        
    Returns:
        List of tokens
    """
    if 'config' in kwargs:
        return VietnameseTokenizer(config=kwargs['config']).tokenize(text)
    return default_tokenizer.tokenize(text)

def sent_tokenize(text: str, **kwargs) -> List[str]:
    """
    Convenience function to split text into sentences using the default tokenizer.
    
    Args:
        text: Text to split into sentences
        **kwargs: Additional arguments to pass to the tokenizer
        
    Returns:
        List of sentences
    """
    if 'config' in kwargs:
        return VietnameseTokenizer(config=kwargs['config']).sent_tokenize(text)
    return default_tokenizer.sent_tokenize(text)
