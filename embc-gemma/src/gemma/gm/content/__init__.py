"""
EMBC Gemma Content Management System

This module provides a flexible content management system for handling various types
of creative content including blog posts, articles, and detailed information pages.
"""

from typing import List, Dict, Optional, Type, Union
from dataclasses import dataclass, field
from datetime import datetime
from enum import Enum
import json

class ContentType(str, Enum):
    """Supported content types in the CMS."""
    BLOG_POST = "blog_post"
    ARTICLE = "article"
    DETAIL_PAGE = "detail_page"
    TUTORIAL = "tutorial"
    NEWS = "news"
    PORTFOLIO = "portfolio"
    TESTIMONIAL = "testimonial"
    CASE_STUDY = "case_study"
    FAQ = "faq"
    GLOSSARY = "glossary"
    
    @classmethod
    def get_display_name(cls, content_type: 'ContentType') -> str:
        """Get the display name for a content type."""
        names = {
            cls.BLOG_POST: "Bài viết Blog",
            cls.ARTICLE: "Bài báo",
            cls.DETAIL_PAGE: "Trang chi tiết",
            cls.TUTORIAL: "Hướng dẫn",
            cls.NEWS: "Tin tức",
            cls.PORTFOLIO: "Dự án",
            cls.TESTIMONIAL: "Đánh giá",
            cls.CASE_STUDY: "Nghiên cứu điển hình",
            cls.FAQ: "Câu hỏi thường gặp",
            cls.GLOSSARY: "Từ điển thuật ngữ"
        }
        return names.get(content_type, content_type.value.replace('_', ' ').title())
