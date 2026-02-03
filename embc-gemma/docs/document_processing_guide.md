# Hướng dẫn Xử lý Tài liệu EMBC Gemma

## Mục lục
- [Giới thiệu](#giới-thiệu)
- [Các tính năng chính](#các-tính-năng-chính)
- [Cài đặt](#cài-đặt)
- [Hướng dẫn sử dụng](#hướng-dẫn-sử-dụng)
  - [Phân tích tài liệu tài chính](#phân-tích-tài-liệu-tài-chính)
  - [Phân tích tài liệu kỹ thuật](#phân-tích-tài-liệu-kỹ-thuật)
  - [Phân tích hợp đồng pháp lý](#phân-tích-hợp-đồng-pháp-lý)
  - [Phân tích nội dung SEO](#phân-tích-nội-dung-seo)
- [Công cụ dòng lệnh (CLI)](#công-cụ-dòng-lệnh-cli)
- [Tích hợp API](#tích-hợp-api)
- [Xử lý hàng loạt](#xử-lý-hàng-loạt)
- [Tùy chỉnh và mở rộng](#tùy-chỉnh-và-mở-rộng)
- [Xử lý lỗi](#xử-lý-lỗi)
- [Đóng góp](#đóng-góp)
- [Giấy phép](#giấy-phép)

## Giới thiệu

Thư viện xử lý tài liệu EMBC Gemma cung cấp bộ công cụ mạnh mẽ để phân tích và xử lý tự động các loại tài liệu khác nhau, bao gồm:

- Báo cáo tài chính
- Tài liệu kỹ thuật
- Hợp đồng pháp lý
- Nội dung SEO

## Các tính năng chính

- **Phân tích tài liệu tự động**: Tự động nhận dạng và phân tích các loại tài liệu
- **Trích xuất thông tin**: Trích xuất dữ liệu có cấu trúc từ tài liệu phi cấu trúc
- **Phân tích tài chính**: Tính toán các chỉ số tài chính và xu hướng
- **Phân tích kỹ thuật**: Trích xuất thông số kỹ thuật và yêu cầu hệ thống
- **Phân tích pháp lý**: Nhận dạng các bên liên quan và rủi ro pháp lý
- **Phân tích SEO**: Đánh giá và tối ưu nội dung cho công cụ tìm kiếm
- **Xử lý hàng loạt**: Xử lý nhiều tài liệu cùng lúc
- **Giao diện dòng lệnh (CLI)**: Công cụ dòng lệnh mạnh mẽ để tự động hóa

## Cài đặt

### Yêu cầu hệ thống

- Python 3.8+
- pip (trình quản lý gói Python)
- Thư viện spaCy và mô hình ngôn ngữ tiếng Việt

### Cài đặt từ mã nguồn

```bash
# Sao chép kho lưu trữ
git clone https://github.com/yourusername/embc-gemma.git
cd embc-gemma

# Tạo và kích hoạt môi trường ảo (khuyến nghị)
python -m venv venv
source venv/bin/activate  # Trên Linux/macOS
.\venv\Scripts\activate  # Trên Windows

# Cài đặt các phụ thuộc
pip install -e ".[cli]"

# Tải mô hình ngôn ngữ spaCy
python -m spacy download vi_core_news_lg
```

## Hướng dẫn sử dụng

### Phân tích tài liệu tài chính

```python
from gemma.gm.lang.document_analysis import FinancialDocumentAnalyzer

# Khởi tạo bộ phân tích
alyzer = FinancialDocumentAnalyzer()

# Văn bản tài liệu tài chính mẫu
financial_text = """
BÁO CÁO TÀI CHÍNH NĂM 2023

I. BẢNG CÂN ĐỐI KẾ TOÁN
TÀI SẢN
A. Tài sản ngắn hạn: 1,234,567,890 VNĐ
B. Tài sản dài hạn: 5,678,901,234 VNĐ

NGUỒN VỐN
A. Nợ phải trả: 2,345,678,901 VNĐ
B. Vốn chủ sở hữu: 3,333,222,333 VNĐ
"""

# Trích xuất dữ liệu tài chính
financial_data = analyzer.extract_financial_data(financial_text)

# Tính toán các tỷ số tài chính
ratios = analyzer.calculate_financial_ratios(financial_data)

# In kết quả
print("Dữ liệu tài chính đã trích xuất:")
for key, value in financial_data.items():
    print(f"- {key}: {value}")

print("\nTỷ số tài chính:")
for ratio in ratios:
    print(f"- {ratio.name}: {ratio.value:.2f} {ratio.unit}")
```

### Phân tích tài liệu kỹ thuật

```python
from gemma.gm.lang.document_analysis import TechnicalDocumentAnalyzer

# Khởi tạo bộ phân tích
alyzer = TechnicalDocumentAnalyzer()

# Văn bản tài liệu kỹ thuật mẫu
technical_text = """
THÔNG SỐ KỸ THUẬT HỆ THỐNG

1. YÊU CẦU PHẦN CỨNG
- CPU: Intel Xeon E5-2680 v4 (2.4GHz, 14 cores)
- RAM: 128GB DDR4 ECC
- Ổ cứng: 2TB SSD NVMe

2. YÊU CẦU PHẦN MỀM
- Python 3.8+
- PostgreSQL 13+
- Redis 6.0+
"""

# Trích xuất thông số kỹ thuật
specs = analyzer.extract_technical_specs(technical_text)

# Trích xuất yêu cầu phần mềm
requirements = analyzer.extract_requirements(technical_text)

# Phân tích độ phức tạp kỹ thuật
complexity = analyzer.analyze_technical_complexity(technical_text)

# In kết quả
print("Thông số kỹ thuật đã trích xuất:")
for category, items in specs.items():
    print(f"\n{category}:")
    for item in items:
        print(f"- {item}")

print("\nYêu cầu phần mềm:")
for req in requirements:
    print(f"- {req}")

print("\nPhân tích độ phức tạp kỹ thuật:")
for key, value in complexity.items():
    print(f"- {key}: {value}")
```

### Phân tích hợp đồng pháp lý

```python
from gemma.gm.lang.enhanced_content_library import LegalDocument

# Tạo đối tượng tài liệu pháp lý
legal_doc = LegalDocument(
    content="""
    HỢP ĐỒNG MUA BÁN HÀNG HÓA
    
    Bên bán: Công ty TNHH ABC, đại diện là ông Nguyễn Văn A, chức vụ Giám đốc
    Bên mua: Công ty CP XYZ, đại diện là bà Trần Thị B, chức vụ Tổng Giám đốc
    
    Điều 1: Đối tượng hợp đồng
    Bên bán đồng ý bán và bên mua đồng ý mua 100 bộ máy tính xách tay với giá 20,000,000 VNĐ/bộ.
    
    Điều 2: Thời hạn thanh toán
    Bên mua thanh toán 50% giá trị hợp đồng khi ký kết, số còn lại thanh toán trong vòng 30 ngày kể từ ngày giao hàng.
    
    Điều 3: Bảo hành
    Bên bán chịu trách nhiệm bảo hành sản phẩm trong vòng 12 tháng.
    """,
    metadata={
        'title': 'Hợp đồng mua bán hàng hóa',
        'source_file': 'hop_dong_mua_ban_001.docx'
    }
)

# Trích xuất các bên liên quan
parties = legal_doc.extract_parties()

# Phân tích rủi ro pháp lý
risks = legal_doc.analyze_legal_risks()

# Trích xuất các điều khoản chính
clauses = legal_doc.extract_key_clauses()

# In kết quả
print("Các bên liên quan:")
for party in parties:
    print(f"- {party['name']} ({party['role']}): {party.get('representative', 'Không có')}")

print("\nPhân tích rủi ro pháp lý:")
for risk in risks:
    print(f"- {risk['risk']} (Mức độ: {risk['severity']}): {risk['description']}")

print("\nCác điều khoản chính:")
for clause in clauses:
    print(f"- {clause['title']}: {clause['summary']}")
```

### Phân tích nội dung SEO

```python
from gemma.gm.lang.enhanced_content_library import SEODocument

# Tạo đối tượng tài liệu SEO
seo_doc = SEODocument(
    content="""
    <h1>Cách tối ưu hóa SEO cho website của bạn</h1>
    
    <p>Trong thời đại kỹ thuật số ngày nay, việc tối ưu hóa công cụ tìm kiếm (SEO) là yếu tố không thể thiếu để thu hút khách hàng tiềm năng đến với website của bạn. Dưới đây là những bước cơ bản để cải thiện thứ hạng tìm kiếm của bạn.</p>
    
    <h2>1. Nghiên cứu từ khóa</h2>
    <p>Việc đầu tiên cần làm là xác định các từ khóa mà khách hàng mục tiêu của bạn đang tìm kiếm.</p>
    
    <h2>2. Tối ưu nội dung</h2>
    <p>Sáng tạo nội dung chất lượng cao, hữu ích và có giá trị cho người đọc.</p>
    
    <h3>2.1. Sử dụng từ khóa một cách tự nhiên</h3>
    <p>Tránh nhồi nhét từ khóa, hãy sử dụng chúng một cách tự nhiên trong nội dung.</p>
    """,
    metadata={
        'title': 'Hướng dẫn SEO cơ bản',
        'url': 'https://example.com/huong-dan-seo',
        'target_keywords': ['tối ưu hóa seo', 'cách làm seo', 'hướng dẫn seo cơ bản']
    }
)

# Trích xuất từ khóa
keywords = seo_doc.extract_keywords(top_n=10)

# Phân tích khả năng đọc
readability = seo_doc.analyze_readability()

# Tạo mô tả meta
description = seo_doc.generate_meta_description()

# Phân tích cấu trúc tiêu đề
heading_structure = seo_doc.analyze_heading_structure()

# In kết quả
print("Từ khóa chính:")
for kw, score in keywords:
    print(f"- {kw} (Điểm: {score:.2f})")

print("\nPhân tích khả năng đọc:")
for key, value in readability.items():
    print(f"- {key}: {value}")

print(f"\nMô tả meta đề xuất:\n{description}")

print("\nCấu trúc tiêu đề:")
for level, count in heading_structure.items():
    print(f"- {level}: {count} tiêu đề")
```

## Công cụ dòng lệnh (CLI)

EMBC Gemma cung cấp công cụ dòng lệnh `docanalyze` để phân tích tài liệu một cách nhanh chóng và dễ dàng.

### Cài đặt

```bash
pip install -e ".[cli]"
```

### Cách sử dụng cơ bản

```bash
# Phân tích tài liệu (tự động phát hiện loại)
docanalyze analyze tài_liệu.txt

# Chỉ định loại tài liệu
docanalyze analyze --type financial báo_cáo_tài_chính.txt

# Phân tích nhiều tài liệu trong thư mục
docanalyze batch thư_mục_tài_liệu/

# Hiển thị trợ giúp
docanalyze --help
```

### Các lệnh chính

- `analyze`: Phân tích một tài liệu
- `batch`: Phân tích hàng loạt tài liệu trong thư mục
- `financial`: Phân tích tài liệu tài chính
- `technical`: Phân tích tài liệu kỹ thuật
- `legal`: Phân tích hợp đồng pháp lý
- `seo`: Phân tích nội dung SEO

### Tùy chọn đầu ra

```bash
# Định dạng đầu ra JSON
docanalyze analyze tài_liệu.txt --format json

# Đầu ra dạng bảng
docanalyze analyze tài_liệu.txt --format table

# Lưu kết quả vào file
docanalyze analyze tài_liệu.txt -o kết_quả_phân_tích.json
```

## Tích hợp API

Bạn có thể dễ dàng tích hợp thư viện xử lý tài liệu vào ứng dụng Python của mình:

```python
from gemma.gm.lang.document_processor import DocumentProcessor
from gemma.gm.lang.document_analysis import (
    FinancialDocumentAnalyzer,
    TechnicalDocumentAnalyzer
)
from gemma.gm.lang.enhanced_content_library import (
    LegalDocument,
    SEODocument
)

# Xử lý tài liệu tự động
processor = DocumentProcessor()
document = processor.process_document("tài_liệu.txt")

# Hoặc sử dụng trực tiếp các bộ phân tích chuyên biệt
financial_analyzer = FinancialDocumentAnalyzer()
financial_data = financial_analyzer.extract_financial_data("...")

technical_analyzer = TechnicalDocumentAnalyzer()
specs = technical_analyzer.extract_technical_specs("...")

# Làm việc với tài liệu pháp lý
legal_doc = LegalDocument(content="...")
parties = legal_doc.extract_parties()

# Phân tích nội dung SEO
seo_doc = SEODocument(content="...")
keywords = seo_doc.extract_keywords()
```

## Xử lý hàng loạt

Để xử lý nhiều tài liệu cùng lúc, bạn có thể sử dụng chức năng xử lý hàng loạt:

```python
from pathlib import Path
from gemma.gm.lang.document_processor import DocumentProcessor

# Khởi tạo bộ xử lý
processor = DocumentProcessor()

# Thư mục chứa các tài liệu cần xử lý
input_dir = Path("thu_muc_tai_lieu")
output_dir = Path("ket_qua_phan_tich")
output_dir.mkdir(exist_ok=True)

# Xử lý tất cả các file .txt trong thư mục
for file_path in input_dir.glob("*.txt"):
    try:
        print(f"Đang xử lý: {file_path.name}")
        
        # Xử lý tài liệu
        document = processor.process_document(file_path)
        
        # Lưu kết quả
        output_file = output_dir / f"{file_path.stem}_analysis.json"
        with open(output_file, 'w', encoding='utf-8') as f:
            json.dump(document.to_dict(), f, ensure_ascii=False, indent=2)
            
        print(f"Đã lưu kết quả vào: {output_file}")
        
    except Exception as e:
        print(f"Lỗi khi xử lý {file_path.name}: {str(e)}")
```

Hoặc sử dụng CLI để xử lý hàng loạt:

```bash
# Xử lý tất cả các file .txt trong thư mục
docanalyze batch thu_muc_tai_lieu/ --pattern "*.txt"

# Xử lý đệ quy các thư mục con
docanalyze batch thu_muc_tai_lieu/ --recursive

# Chỉ định loại tài liệu cụ thể
docanalyze batch thu_muc_tai_lieu/ --type financial

# Lưu kết quả vào thư mục chỉ định
docanalyze batch thu_muc_tai_lieu/ -o thu_muc_ket_qua/
```

## Tùy chỉnh và mở rộng

### Thêm loại tài liệu tùy chỉnh

Bạn có thể dễ dàng thêm các loại tài liệu tùy chỉnh bằng cách mở rộng lớp `ContentDocument`:

```python
from gemma.gm.lang.content_library import ContentDocument
from typing import Dict, Any

class CustomDocument(ContentDocument):
    """Tài liệu tùy chỉnh cho nhu cầu cụ thể."""
    
    def __init__(self, content: str, metadata: Dict[str, Any] = None, **kwargs):
        super().__init__(content, metadata, **kwargs)
        self.document_type = "custom"
    
    def analyze(self) -> Dict[str, Any]:
        """Thực hiện phân tích tùy chỉnh."""
        analysis = super().analyze()
        
        # Thêm phân tích tùy chỉnh
        custom_analysis = {
            "custom_metric_1": self._calculate_metric_1(),
            "custom_metric_2": self._calculate_metric_2()
        }
        
        analysis.update({"custom_analysis": custom_analysis})
        return analysis
    
    def _calculate_metric_1(self):
        """Tính toán chỉ số tùy chỉnh 1."""
        # Triển khai tính toán ở đây
        return 42
    
    def _calculate_metric_2(self):
        """Tính toán chỉ số tùy chỉnh 2."""
        # Triển khai tính toán ở đây
        return {"result": "success"}
```

### Tích hợp với DocumentProcessor

Để sử dụng loại tài liệu tùy chỉnh với `DocumentProcessor`:

```python
from gemma.gm.lang.document_processor import DocumentProcessor

# Đăng ký loại tài liệu tùy chỉnh
DocumentProcessor.register_document_type("custom", CustomDocument)

# Sử dụng bộ xử lý với loại tài liệu tùy chỉnh
processor = DocumentProcessor()
document = processor.create_document("Nội dung tùy chỉnh...", doc_type="custom")
analysis = processor.analyze_document(document)
```

## Xử lý lỗi

Thư viện cung cấp các ngoại lệ tùy chỉnh để xử lý lỗi một cách hiệu quả:

```python
from gemma.gm.lang.exceptions import (
    DocumentProcessingError,
    UnsupportedDocumentTypeError,
    AnalysisError
)

try:
    # Mã xử lý tài liệu
    processor = DocumentProcessor()
    document = processor.process_document("tai_lieu_khong_ton_tai.txt")
    
except FileNotFoundError as e:
    print(f"Lỗi: Không tìm thấy tệp - {e}")
    
except UnsupportedDocumentTypeError as e:
    print(f"Lỗi: Loại tài liệu không được hỗ trợ - {e}")
    
except AnalysisError as e:
    print(f"Lỗi trong quá trình phân tích - {e}")
    
except DocumentProcessingError as e:
    print(f"Lỗi xử lý tài liệu - {e}")
    
except Exception as e:
    print(f"Lỗi không xác định: {e}")
```

## Đóng góp

Đóng góp của bạn luôn được chào đón! Vui lòng đọc [hướng dẫn đóng góp](CONTRIBUTING.md) để biết thêm chi tiết.

## Giấy phép

Dự án này được cấp phép theo giấy phép Apache 2.0 - xem tệp [LICENSE](LICENSE) để biết chi tiết.
