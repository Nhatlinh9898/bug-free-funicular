"""
Datasets module for EMBC Gemma project.

This module provides dataset loading and processing utilities for the EMBC Gemma project.
"""

import os
from typing import Dict, List, Optional, Union, Tuple
import jax
import jax.numpy as jnp
import numpy as np
from dataclasses import dataclass
from pathlib import Path
import json
import datasets as hf_datasets
from tqdm import tqdm


@dataclass
class DatasetConfig:
    """Configuration for loading and processing datasets."""
    name: str
    split: str = "train"
    max_length: int = 512
    batch_size: int = 32
    shuffle: bool = True
    seed: int = 42
    cache_dir: Optional[str] = None
    streaming: bool = False
    
    def __post_init__(self):
        if self.cache_dir is None:
            self.cache_dir = os.path.join(os.path.expanduser("~"), ".cache", "embc_gemma", "datasets")
        os.makedirs(self.cache_dir, exist_ok=True)


class BaseDataset:
    """Base class for all datasets in EMBC Gemma."""
    
    def __init__(self, config: DatasetConfig):
        self.config = config
        self.rng = jax.random.PRNGKey(config.seed)
        self._data = None
        
    def load(self):
        """Load the dataset."""
        raise NotImplementedError
    
    def preprocess(self, example):
        """Preprocess a single example."""
        return example
    
    def collate_fn(self, batch):
        """Convert a list of examples into a batch."""
        raise NotImplementedError
    
    def get_dataloader(self):
        """Create a dataloader for the dataset."""
        if self._data is None:
            self._data = self.load()
            
        if self.config.shuffle:
            self.rng, shuffle_rng = jax.random.split(self.rng)
            indices = jax.random.permutation(
                shuffle_rng, 
                jnp.arange(len(self._data))
            )
            self._data = [self._data[i] for i in indices]
            
        for i in range(0, len(self._data), self.config.batch_size):
            batch = self._data[i:i + self.config.batch_size]
            yield self.collate_fn(batch)


class TextDataset(BaseDataset):
    """Dataset for text data with optional tokenization."""
    
    def __init__(self, config: DatasetConfig, tokenizer=None):
        super().__init__(config)
        self.tokenizer = tokenizer
        
    def load(self):
        """Load and preprocess the dataset."""
        try:
            # Try to load from Hugging Face datasets
            dataset = hf_datasets.load_dataset(
                self.config.name, 
                split=self.config.split,
                cache_dir=self.config.cache_dir,
                streaming=self.config.streaming
            )
            
            if not self.config.streaming:
                dataset = [self.preprocess(example) for example in tqdm(dataset, desc="Processing dataset")]
                
            return dataset
            
        except Exception as e:
            raise ValueError(f"Failed to load dataset {self.config.name}: {str(e)}")
    
    def preprocess(self, example):
        """Preprocess a single text example."""
        if self.tokenizer is not None:
            # Tokenize the text if tokenizer is provided
            tokenized = self.tokenizer(
                example["text"],
                max_length=self.config.max_length,
                truncation=True,
                padding="max_length",
                return_tensors="np"
            )
            return {
                "input_ids": tokenized["input_ids"][0],
                "attention_mask": tokenized["attention_mask"][0],
                "labels": tokenized["input_ids"][0].copy()  # For language modeling
            }
        return example
    
    def collate_fn(self, batch):
        """Convert a list of examples into a batch."""
        if isinstance(batch[0], dict):
            return {
                key: jnp.stack([example[key] for example in batch])
                for key in batch[0].keys()
            }
        return jnp.stack(batch)


class DummyDataset(BaseDataset):
    """Dummy dataset for testing and development."""
    
    def __init__(self, config: DatasetConfig, num_examples: int = 1000):
        super().__init__(config)
        self.num_examples = num_examples
        self.vocab_size = 32000  # Default vocabulary size
        
    def load(self):
        """Generate dummy data."""
        dummy_data = []
        for _ in range(self.num_examples):
            # Generate random input sequence
            length = np.random.randint(10, self.config.max_length)
            input_ids = np.random.randint(0, self.vocab_size, size=length)
            attention_mask = np.ones_like(input_ids)
            
            # For language modeling, labels are shifted input_ids
            labels = np.roll(input_ids, -1)
            labels[-1] = -100  # Ignore last token for loss
            
            dummy_data.append({
                "input_ids": input_ids,
                "attention_mask": attention_mask,
                "labels": labels
            })
        return dummy_data
    
    def collate_fn(self, batch):
        """Pad sequences to max length in the batch."""
        max_len = max(len(example["input_ids"]) for example in batch)
        
        def pad(x, value=0):
            return np.pad(x, (0, max_len - len(x)), 
                        mode='constant', 
                        constant_values=value)
        
        batch_dict = {
            "input_ids": np.stack([pad(example["input_ids"]) for example in batch]),
            "attention_mask": np.stack([pad(example["attention_mask"]) for example in batch]),
            "labels": np.stack([pad(example["labels"], -100) for example in batch])
        }
        
        # Convert to JAX arrays
        return {k: jnp.array(v) for k, v in batch_dict.items()}


class SampleDataGenerator:
    """Utility class for generating sample data for testing and development."""
    
    @staticmethod
    def generate_text_samples(num_samples: int = 10) -> List[Dict[str, str]]:
        """Generate sample text data.
        
        Args:
            num_samples: Number of samples to generate
            
        Returns:
            List of dictionaries containing sample text data
        """
        samples = []
        
        # Sample Vietnamese text data
        vietnamese_samples = [
            {
                "text": "Việt Nam là một quốc gia xinh đẹp với bề dày văn hóa và lịch sử lâu đời.",
                "label": "vietnam",
                "language": "vi"
            },
            {
                "text": "Hà Nội là thủ đô của Việt Nam, nổi tiếng với 36 phố phường cổ kính.",
                "label": "hanoi",
                "language": "vi"
            },
            {
                "text": "Ẩm thực Việt Nam rất đa dạng với các món như phở, bánh mì, bún chả.",
                "label": "food",
                "language": "vi"
            }
        ]
        
        # Sample English text data
        english_samples = [
            {
                "text": "Machine learning is a subset of artificial intelligence that provides systems the ability to automatically learn and improve from experience.",
                "label": "ai",
                "language": "en"
            },
            {
                "text": "Python is a high-level programming language known for its readability and versatility.",
                "label": "programming",
                "language": "en"
            },
            {
                "text": "The quick brown fox jumps over the lazy dog.",
                "label": "example",
                "language": "en"
            }
        ]
        
        # Sample code data
        code_samples = [
            {
                "text": "def hello_world():\n    print('Hello, World!')",
                "label": "python",
                "language": "code"
            },
            {
                "text": "function add(a, b) {\n  return a + b;\n}",
                "label": "javascript",
                "language": "code"
            }
        ]
        
        # Combine all samples
        all_samples = vietnamese_samples + english_samples + code_samples
        
        # Ensure we don't exceed available samples
        num_samples = min(num_samples, len(all_samples))
        return all_samples[:num_samples]
    
    @staticmethod
    def generate_news_samples(num_samples: int = 5) -> List[Dict[str, Any]]:
        """Generate sample news articles.
        
        Args:
            num_samples: Number of news samples to generate
            
        Returns:
            List of dictionaries containing sample news data
        """
        news_samples = [
            {
                "title": "Công nghệ AI đang thay đổi ngành tài chính",
                "content": "Trí tuệ nhân tạo đang được ứng dụng rộng rãi trong lĩnh vực tài chính ngân hàng...",
                "category": "technology",
                "publish_date": "2025-06-12",
                "author": "Nguyễn Văn A",
                "tags": ["AI", "tài chính", "công nghệ"]
            },
            {
                "title": "Xu hướng phát triển bền vững tại Việt Nam",
                "content": "Các doanh nghiệp Việt đang dần chuyển đổi sang mô hình phát triển bền vững...",
                "category": "business",
                "publish_date": "2025-06-10",
                "author": "Trần Thị B",
                "tags": ["phát triển bền vững", "doanh nghiệp"]
            },
            {
                "title": "Hướng dẫn lập trình Python cơ bản cho người mới bắt đầu",
                "content": "Bài viết này sẽ hướng dẫn bạn những kiến thức cơ bản nhất về lập trình Python...",
                "category": "education",
                "publish_date": "2025-06-08",
                "author": "Lê Văn C",
                "tags": ["python", "lập trình", "hướng dẫn"]
            }
        ]
        
        num_samples = min(num_samples, len(news_samples))
        return news_samples[:num_samples]
    
    @staticmethod
    def generate_ecommerce_samples(num_samples: int = 5) -> List[Dict[str, Any]]:
        """Generate sample e-commerce product data.
        
        Args:
            num_samples: Number of product samples to generate
            
        Returns:
            List of dictionaries containing sample product data
        """
        products = [
            {
                "product_id": "P001",
                "name": "Điện thoại Samsung Galaxy S23",
                "description": "Điện thoại thông minh cao cấp với camera 108MP",
                "price": 24990000,
                "category": "Điện thoại",
                "brand": "Samsung",
                "stock": 50,
                "rating": 4.8,
                "reviews": 124,
                "specs": {
                    "ram": "8GB",
                    "storage": "256GB",
                    "screen_size": "6.8 inch",
                    "battery": "5000mAh"
                }
            },
            {
                "product_id": "P002",
                "name": "Laptop Dell XPS 15",
                "description": "Laptop cao cấp phù hợp cho công việc và giải trí",
                "price": 45990000,
                "category": "Laptop",
                "brand": "Dell",
                "stock": 25,
                "rating": 4.9,
                "reviews": 87,
                "specs": {
                    "processor": "Intel Core i9",
                    "ram": "32GB",
                    "storage": "1TB SSD",
                    "screen_size": "15.6 inch 4K"
                }
            },
            {
                "product_id": "P003",
                "name": "Tai nghe không dây Sony WH-1000XM5",
                "description": "Tai nghe chống ồn chủ động hàng đầu thế giới",
                "price": 8990000,
                "category": "Phụ kiện",
                "brand": "Sony",
                "stock": 100,
                "rating": 4.7,
                "reviews": 215,
                "specs": {
                    "battery_life": "30 giờ",
                    "noise_canceling": "Có",
                    "bluetooth": "5.2",
                    "weight": "250g"
                }
            }
        ]
        
        num_samples = min(num_samples, len(products))
        return products[:num_samples]
        
    @staticmethod
    def generate_qa_samples(num_samples: int = 5) -> List[Dict[str, Any]]:
        """Generate sample question-answer pairs.
        
        Args:
            num_samples: Number of QA pairs to generate
            
        Returns:
            List of dictionaries containing QA pairs
        """
        qa_pairs = [
            {
                "question": "AI là gì?",
                "answer": "Trí tuệ nhân tạo (AI) là lĩnh vực khoa học máy tính tập trung vào việc tạo ra các hệ thống có khả năng thực hiện các nhiệm vụ đòi hỏi trí thông minh của con người.",
                "category": "Công nghệ",
                "language": "vi"
            },
            {
                "question": "Làm thế nào để học lập trình Python hiệu quả?",
                "answer": "Để học lập trình Python hiệu quả, bạn nên bắt đầu với các khái niệm cơ bản, thực hành thường xuyên, xây dựng dự án nhỏ, tham gia cộng đồng và đọc tài liệu chính thức.",
                "category": "Giáo dục",
                "language": "vi"
            },
            {
                "question": "What is the capital of Vietnam?",
                "answer": "The capital of Vietnam is Hanoi.",
                "category": "Geography",
                "language": "en"
            },
            {
                "question": "Cách nấu phở ngon?",
                "answer": "Để nấu phở ngon cần nước dùng đậm đà từ xương bò, thịt tươi, gia vị đầy đủ như quế, hồi, gừng, hành khô. Nước dùng cần ninh nhừ ít nhất 6-8 tiếng.",
                "category": "Ẩm thực",
                "language": "vi"
            },
            {
                "question": "What are the benefits of exercise?",
                "answer": "Regular exercise provides numerous benefits including improved cardiovascular health, stronger muscles, better mood, weight management, reduced risk of chronic diseases, and increased energy levels.",
                "category": "Health",
                "language": "en"
            }
        ]
        
        num_samples = min(num_samples, len(qa_pairs))
        return qa_pairs[:num_samples]
    
    @staticmethod
    def generate_summarization_samples(num_samples: int = 3) -> List[Dict[str, str]]:
        """Generate sample text and summary pairs for summarization tasks.
        
        Args:
            num_samples: Number of text-summary pairs to generate
            
        Returns:
            List of dictionaries containing text and summary pairs
        """
        samples = [
            {
                "text": "Công ty công nghệ EMBC vừa công bố kết quả kinh doanh quý 2/2025 với doanh thu đạt 1.200 tỷ đồng, tăng trưởng 25% so với cùng kỳ năm trước. Lợi nhuận sau thuế đạt 300 tỷ đồng, tăng 15%. Công ty cho biết sự tăng trưởng đến từ việc mở rộng thị trường nội địa và xuất khẩu sang các nước Đông Nam Á. Trong quý tới, EMBC dự kiến ra mắt dòng sản phẩm mới nhằm tăng cường vị thế cạnh tranh.",
                "summary": "EMBC công bố lợi nhuận quý 2/2025 đạt 300 tỷ đồng, tăng 15% so với cùng kỳ. Công ty dự kiến ra mắt sản phẩm mới trong thời gian tới.",
                "language": "vi"
            },
            {
                "text": "The latest smartphone from TechGiant features a revolutionary camera system with 200MP main sensor, 8K video recording, and advanced night mode. It's powered by the new X3 processor, which is 30% faster than its predecessor. The device also includes a 6.8-inch AMOLED display with 144Hz refresh rate and a 5000mAh battery with 120W fast charging. The phone runs on the latest version of Android with guaranteed 5 years of software updates.",
                "summary": "TechGiant's new smartphone features a 200MP camera, X3 processor, 6.8-inch AMOLED display, and 5000mAh battery with 120W charging.",
                "language": "en"
            },
            {
                "text": "The study published in Nature reveals that regular meditation can significantly reduce stress levels and improve cognitive function. Researchers followed 500 participants over two years, with half practicing daily meditation and the other half serving as a control group. Results showed a 40% reduction in stress hormones and a 25% improvement in memory tests among meditators. The study suggests that just 15 minutes of daily meditation can yield measurable benefits for mental health.",
                "summary": "Research shows daily meditation reduces stress by 40% and improves memory by 25%, with benefits seen from just 15 minutes per day.",
                "language": "en"
            }
        ]
        
        num_samples = min(num_samples, len(samples))
        return samples[:num_samples]
    
    @staticmethod
    def generate_tabular_data(num_samples: int = 10) -> Dict[str, List[Any]]:
        """Generate sample tabular data for classification/regression tasks.
        
        Args:
            num_samples: Number of samples to generate
            
        Returns:
            Dictionary containing feature columns and target variable
        """
        import random
        from datetime import datetime, timedelta
        
        # Generate sample data
        data = {
            'age': [random.randint(18, 80) for _ in range(num_samples)],
            'income': [random.randint(20000, 200000) for _ in range(num_samples)],
            'education_years': [random.randint(8, 20) for _ in range(num_samples)],
            'work_experience': [random.randint(0, 40) for _ in range(num_samples)],
            'has_loan': [random.choice([True, False]) for _ in range(num_samples)],
            'credit_score': [random.randint(300, 850) for _ in range(num_samples)],
            'purchase_date': [(datetime.now() - timedelta(days=random.randint(1, 365))).strftime('%Y-%m-%d') 
                            for _ in range(num_samples)],
            'product_category': [random.choice(['Electronics', 'Clothing', 'Groceries', 'Entertainment', 'Other']) 
                              for _ in range(num_samples)],
            'purchase_amount': [round(random.uniform(10.0, 1000.0), 2) for _ in range(num_samples)],
            'is_approved': [random.choice([True, False]) for _ in range(num_samples)]
        }
        
        # Add some correlation for realism
        for i in range(num_samples):
            if data['credit_score'][i] > 700 and data['income'][i] > 100000:
                data['is_approved'][i] = True
                
        return data
    
    @staticmethod
    def generate_dialogue_samples(num_samples: int = 3) -> List[Dict[str, List[Dict[str, str]]]]:
        """Generate sample dialogue/conversation data.
        
        Args:
            num_samples: Number of dialogue samples to generate
            
        Returns:
            List of dialogue samples, each containing multiple turns
        """
        dialogues = [
            {
                "id": "dlg_001",
                "turns": [
                    {"speaker": "user", "text": "Xin chào, tôi muốn đặt lịch hẹn khám bệnh."},
                    {"speaker": "assistant", "text": "Chào anh/chị! Vui lòng cho biết anh/chị muốn đặt lịch khám vào thời gian nào?"},
                    {"speaker": "user", "text": "Tôi muốn đặt lịch vào sáng thứ 4 tuần sau."},
                    {"speaker": "assistant", "text": "Để tôi kiểm tra lịch trống cho sáng thứ 4 tuần sau. Anh/chị có thể cho biết tên và số điện thoại liên hệ được không ạ?"},
                    {"speaker": "user", "text": "Tôi tên Nguyễn Văn A, số điện thoại 0912345678."},
                    {"speaker": "assistant", "text": "Cảm ơn anh Nguyễn Văn A. Tôi đã đặt lịch khám cho anh vào 9:00 sáng thứ 4 tuần sau. Anh vui lòng đến trước 15 phút để làm thủ tục nhé."}
                ],
                "language": "vi"
            },
            {
                "id": "dlg_002",
                "turns": [
                    {"speaker": "user", "text": "What's the weather like today?"},
                    {"speaker": "assistant", "text": "I can check the weather for you. Could you please tell me your location?"},
                    {"speaker": "user", "text": "I'm in Hanoi, Vietnam."},
                    {"speaker": "assistant", "text": "In Hanoi today, it's currently 28°C with partly cloudy skies. There's a 20% chance of rain later this afternoon. Would you like a more detailed forecast?"}
                ],
                "language": "en"
            }
        ]
        
        num_samples = min(num_samples, len(dialogues))
        return dialogues[:num_samples]
    
    @staticmethod
    def generate_sentiment_samples(num_samples: int = 10) -> List[Dict[str, Any]]:
        """Generate sample sentiment analysis data.
        
        Args:
            num_samples: Number of sentiment samples to generate
            
        Returns:
            List of text samples with sentiment labels
        """
        samples = [
            {"text": "Sản phẩm rất tốt, tôi rất hài lòng với chất lượng", "sentiment": "positive", "language": "vi"},
            {"text": "Dịch vụ tồi tệ, nhân viên phục vụ rất kém", "sentiment": "negative", "language": "vi"},
            {"text": "Sản phẩm tạm ổn nhưng giá hơi cao so với chất lượng", "sentiment": "neutral", "language": "vi"},
            {"text": "This is the best purchase I've made this year!", "sentiment": "positive", "language": "en"},
            {"text": "I'm extremely disappointed with the customer service.", "sentiment": "negative", "language": "en"},
            {"text": "The product is okay, nothing special but gets the job done.", "sentiment": "neutral", "language": "en"},
            {"text": "Giao hàng nhanh, đóng gói cẩn thận, sẽ ủng hộ shop dài dài", "sentiment": "positive", "language": "vi"},
            {"text": "Hàng về bị trầy xước, không như hình quảng cáo", "sentiment": "negative", "language": "vi"},
            {"text": "The battery life is amazing, lasts all day with heavy use.", "sentiment": "positive", "language": "en"},
            {"text": "The app keeps crashing and losing my data.", "sentiment": "negative", "language": "en"}
        ]
        
        num_samples = min(num_samples, len(samples))
        return samples[:num_samples]


def get_dataset(config: DatasetConfig, **kwargs) -> BaseDataset:
    """Factory function to get a dataset by name."""
    dataset_map = {
        "text": TextDataset,
        "dummy": DummyDataset,
    }
    
    dataset_class = dataset_map.get(config.name.lower())
    if dataset_class is None:
        raise ValueError(f"Unknown dataset: {config.name}. Available datasets: {list(dataset_map.keys())}")
        
    return dataset_class(config, **kwargs)
