"""
Document Processing Example with CLI Integration

This script demonstrates the full document processing pipeline including:
1. Direct API usage examples
2. CLI tool usage examples
3. Batch processing examples
4. Integration with the enhanced content library

It covers various document types including financial reports, technical documents,
legal contracts, and SEO content.
"""

import os
import sys
import json
import subprocess
from pathlib import Path
from typing import Any, Dict, List, Optional, Union
import tempfile

# Add the parent directory to the Python path
sys.path.append(str(Path(__file__).parent.parent))
from pathlib import Path
from typing import Dict, Any, List

# Add the parent directory to the Python path
import sys
sys.path.append(str(Path(__file__).parent.parent))

from gemma.gm.lang.document_processor import DocumentProcessor, DocumentCategory
from gemma.gm.lang.document_analysis import FinancialDocumentAnalyzer, TechnicalDocumentAnalyzer
from gemma.gm.lang.enhanced_content_library import (
    LegalDocument, 
    SEODocument,
    ContentDocument,
    DocumentType,
    DocumentMetadata
)

# Create output directory for results
OUTPUT_DIR = Path(__file__).parent / "output"
OUTPUT_DIR.mkdir(exist_ok=True)

def save_results(data: Any, filename: str) -> str:
    """
    Save analysis results to a JSON file.
    
    Args:
        data: Data to save (must be JSON-serializable)
        filename: Output filename (will be saved in examples/output/)
        
    Returns:
        str: Path to the saved file
    """
    os.makedirs("examples/output", exist_ok=True)
    output_path = os.path.join("examples/output", filename)
    with open(output_path, 'w', encoding='utf-8') as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
    print(f"Results saved to: {output_path}")
    return output_path


def run_cli_command(command: str, args: List[str] = None, capture_output: bool = True) -> Dict:
    """
    Run a CLI command and return the results.
    
    Args:
        command: The CLI command to run (e.g., 'analyze', 'financial')
        args: Additional arguments for the command
        capture_output: Whether to capture and return the command output
        
    Returns:
        Dict containing command results or status
    """
    if args is None:
        args = []
        
    cmd = [sys.executable, "-m", "gemma.gm.cli.document_analyzer_cli", command] + args
    
    print(f"\nRunning command: {' '.join(cmd)}")
    
    try:
        if capture_output:
            result = subprocess.run(
                cmd,
                capture_output=True,
                text=True,
                check=True
            )
            
            # Try to parse JSON output if possible
            try:
                return {
                    'status': 'success',
                    'output': json.loads(result.stdout)
                }
            except json.JSONDecodeError:
                return {
                    'status': 'success',
                    'output': result.stdout
                }
        else:
            subprocess.run(cmd, check=True)
            return {'status': 'success'}
            
    except subprocess.CalledProcessError as e:
        return {
            'status': 'error',
            'error': str(e),
            'stdout': getattr(e, 'stdout', ''),
            'stderr': getattr(e, 'stderr', '')
        }

def example_financial_analysis() -> Dict[str, Any]:
    """
    Example of financial document analysis using both direct API and CLI.
    
    Returns:
        Dict containing analysis results
    """
    print("\n=== Financial Document Analysis ===\n")
    
    # Sample financial data
    financial_text = """
    BÁO CÁO TÀI CHÍNH NĂM 2023
    
    I. BẢNG CÂN ĐỐI KẾ TOÁN
    TÀI SẢN
    A. Tài sản ngắn hạn: 1,234,567,890 VNĐ
    B. Tài sản dài hạn: 5,678,901,234 VNĐ
    
    NGUỒN VỐN
    A. Nợ phải trả: 2,345,678,901 VNĐ
    B. Vốn chủ sở hữu: 3,333,222,333 VNĐ
    
    II. KẾT QUẢ KINH DOANH
    Doanh thu thuần: 1,234,567,890 VNĐ
    Giá vốn hàng bán: 800,000,000 VNĐ
    Lợi nhuận gộp: 434,567,890 VNĐ
    
    Chi phí bán hàng: 100,000,000 VNĐ
    Chi phí quản lý doanh nghiệp: 100,000,000 VNĐ
    
    Lợi nhuận trước thuế: 234,567,890 VNĐ
    Thuế thu nhập doanh nghiệp: 46,913,578 VNĐ
    Lợi nhuận sau thuế: 187,654,312 VNĐ
    """
    
    # Save sample data to a temporary file
    with tempfile.NamedTemporaryFile(mode='w', suffix='.txt', delete=False) as f:
        f.write(financial_text)
        temp_file_path = f.name
    
    try:
        print("1. Analyzing financial document using CLI...")
        cli_result = run_cli_command("financial", [temp_file_path, "--format", "json"])
        
        if cli_result['status'] == 'success':
            print("\nCLI Analysis Results:")
            print(json.dumps(cli_result['output'], indent=2, ensure_ascii=False))
            
            # Save the results
            output_path = save_results(
                cli_result['output'],
                f"financial_analysis_{os.path.basename(temp_file_path)}.json"
            )
            
            print(f"\n2. Results saved to: {output_path}")
            
            # Example of direct API usage
            print("\n3. Example of direct API usage:")
            from gemma.gm.lang.document_analysis import FinancialDocumentAnalyzer
            
            analyzer = FinancialDocumentAnalyzer()
            financial_data = analyzer.extract_financial_data(financial_text)
            ratios = analyzer.calculate_financial_ratios(financial_data)
            
            print("\nExtracted Financial Data:")
            for key, value in financial_data.items():
                print(f"- {key}: {value}")
                
            print("\nCalculated Ratios:")
            for ratio in ratios:
                print(f"- {ratio.name}: {ratio.value:.2f} {ratio.unit}")
            
            return {
                'cli_result': cli_result['output'],
                'direct_api_result': {
                    'financial_data': financial_data,
                    'ratios': [r.to_dict() for r in ratios]
                }
            }
        else:
            print(f"Error running CLI command: {cli_result.get('error', 'Unknown error')}")
            if 'stderr' in cli_result:
                print(f"Error details: {cli_result['stderr']}")
            return {'error': 'CLI command failed'}
                
    finally:
        # Clean up temporary file
        try:
            os.unlink(temp_file_path)
        except Exception as e:
            print(f"Warning: Could not delete temporary file {temp_file_path}: {e}")
    
    # Sample financial document
    financial_text = """
    BÁO CÁO TÀI CHÍNH QUÝ 1/2023
    
    Tổng doanh thu: 1.234.567.890 VNĐ
    Lợi nhuận sau thuế: 234.567.890 VNĐ
    Tổng tài sản: 5.678.901.234 VNĐ
    Nợ phải trả: 2.345.678.901 VNĐ
    Vốn chủ sở hữu: 3.333.222.333 VNĐ
    """
    
    # Initialize analyzer
    analyzer = FinancialDocumentAnalyzer()
    
    # Extract financial data
    financial_data = analyzer.extract_financial_data(financial_text)
    print("\nExtracted Financial Data:")
    for key, value in financial_data.items():
        print(f"- {key}: {value:,.0f} VNĐ")
    
    # Calculate financial ratios
    ratios = analyzer.calculate_financial_ratios(financial_data)
    print("\nFinancial Ratios:")
    for ratio in ratios:
        print(f"- {ratio.name}: {ratio.value:.2f} {ratio.unit}")
    
    # Analyze trends
    historical_data = [
        {'revenue': 900000000, 'profit': 150000000},
        {'revenue': 1100000000, 'profit': 200000000},
        financial_data  # Current period
    ]
    trends = analyzer.analyze_financial_trends(historical_data)
    
    # Prepare results
    results = {
        'financial_data': financial_data,
        'financial_ratios': [ratio.to_dict() for ratio in ratios],
        'trends': trends
    }
    
    return results

def example_technical_analysis() -> Dict[str, Any]:
    """
    Example of technical document analysis using both direct API and CLI.
    
    Returns:
        Dict containing analysis results
    """
    print("\n=== Technical Document Analysis ===\n")
    
    # Sample technical document
    technical_text = """
    THÔNG SỐ KỸ THUẬT HỆ THỐNG
    
    1. YÊU CẦU PHẦN CỨNG
    - CPU: Intel Xeon E5-2680 v4 (2.4GHz, 14 cores)
    - RAM: 128GB DDR4 ECC
    - Ổ cứng: 2TB SSD NVMe
    - Hệ điều hành: Ubuntu Server 20.04 LTS
    
    2. YÊU CẦU PHẦN MỀM
    - Python 3.8+
    - PostgreSQL 13+
    - Redis 6.0+
    - Docker 20.10+
    
    3. MÔ HÌNH HỆ THỐNG
    - Kiến trúc microservices
    - API Gateway: Kong
    - Message Queue: RabbitMQ
    - Caching: Redis
    - Monitoring: Prometheus + Grafana
    
    4. BẢO MẬT
    - Xác thực JWT
    - Mã hóa dữ liệu nhạy cảm
    - Rate limiting
    - WAF (Web Application Firewall)
    """
    
    # Save sample data to a temporary file
    with tempfile.NamedTemporaryFile(mode='w', suffix='.txt', delete=False) as f:
        f.write(technical_text)
        temp_file_path = f.name
    
    try:
        print("1. Analyzing technical document using CLI...")
        cli_result = run_cli_command("technical", [temp_file_path, "--format", "json"])
        
        if cli_result['status'] == 'success':
            print("\nCLI Analysis Results:")
            print(json.dumps(cli_result['output'], indent=2, ensure_ascii=False))
            
            # Save the results
            output_path = save_results(
                cli_result['output'],
                f"technical_analysis_{os.path.basename(temp_file_path)}.json"
            )
            
            print(f"\n2. Results saved to: {output_path}")
            
            # Example of direct API usage
            print("\n3. Example of direct API usage:")
            from gemma.gm.lang.document_analysis import TechnicalDocumentAnalyzer
            
            analyzer = TechnicalDocumentAnalyzer()
            specs = analyzer.extract_technical_specs(technical_text)
            requirements = analyzer.extract_requirements(technical_text)
            complexity = analyzer.analyze_technical_complexity(technical_text)
            
            print("\nExtracted Technical Specifications:")
            for category, items in specs.items():
                print(f"\n{category}:")
                for item in items:
                    print(f"- {item}")
            
            print("\nExtracted Requirements:")
            for req in requirements:
                print(f"- {req}")
                
            print("\nTechnical Complexity Analysis:")
            for key, value in complexity.items():
                print(f"- {key}: {value}")
            
            return {
                'cli_result': cli_result['output'],
                'direct_api_result': {
                    'specifications': specs,
                    'requirements': requirements,
                    'complexity_analysis': complexity
                }
            }
        else:
            print(f"Error running CLI command: {cli_result.get('error', 'Unknown error')}")
            if 'stderr' in cli_result:
                print(f"Error details: {cli_result['stderr']}")
            return {'error': 'CLI command failed'}
                
    finally:
        # Clean up temporary file
        try:
            os.unlink(temp_file_path)
        except Exception as e:
            print(f"Warning: Could not delete temporary file {temp_file_path}: {e}")
    
    # Sample technical document
    technical_text = """
    THÔNG SỐ KỸ THUẬT - MÁY TÍNH XÁCH TAY
    
    Kích thước: 357.5 x 248 x 18.9 mm
    Trọng lượng: 1.8 kg
    Màn hình: 15.6 inch, Full HD (1920 x 1080)
    CPU: Intel Core i7-1165G7 (2.8GHz up to 4.7GHz)
    RAM: 16GB DDR4 3200MHz
    Ổ cứng: 512GB SSD NVMe
    Đồ họa: NVIDIA GeForce MX450 2GB GDDR6
    Hệ điều hành: Windows 11 Home SL
    Pin: 3-cell, 45Wh
    Cổng kết nối: 
      - 2x USB 3.2 Gen 1 Type-A
      - 1x USB 3.2 Gen 2 Type-C
      - 1x HDMI 1.4b
      - 1x Jack tai nghe 3.5 mm
      - 1x Đầu đọc thẻ nhớ SD
    Kết nối: WiFi 6 (802.11ax), Bluetooth 5.1
    
    YÊU CẦU PHẦN MỀM TỐI THIỂU:
    - Hệ điều hành: Windows 10 64-bit
    - Bộ nhớ: 8GB RAM
    - Dung lượng đĩa: 20GB trống
    - Đồ họa: Card đồ họa tương thích DirectX 11
    
    YÊU CẦU ĐỂ CHẠY TỐI ƯU:
    - Hệ điều hành: Windows 11 64-bit
    - Bộ nhớ: 16GB RAM trở lên
    - Dung lượng đĩa: SSD 512GB trở lên
    - Đồ họa: NVIDIA GeForce RTX 3060 trở lên
    """
    
    # Initialize analyzer
    analyzer = TechnicalDocumentAnalyzer()
    
    # Extract technical specifications
    specs = analyzer.extract_technical_specs(technical_text)
    print("\nExtracted Technical Specifications:")
    for key, value in specs.items():
        print(f"- {key}: {value}")
    
    # Extract system requirements
    requirements = analyzer.extract_requirements(technical_text)
    print("\nSystem Requirements:")
    for req_type, reqs in requirements.items():
        if reqs:
            print(f"\n{req_type.upper()}:")
            for req in reqs:
                print(f"  - {req}")
    
    # Analyze technical complexity
    complexity = analyzer.analyze_technical_complexity(technical_text)
    
    # Prepare results
    results = {
        'specifications': specs,
        'requirements': requirements,
        'complexity_analysis': complexity
    }
    
    return results

def example_legal_document_analysis() -> Dict[str, Any]:
    """
    Example of legal document analysis.
    
    Returns:
        Dict containing analysis results
    """
    print("\n=== Legal Document Analysis ===")
    
    # Sample legal document
    contract_text = """
    HỢP ĐỒNG LAO ĐỘNG
    Số: 123/2023/HĐLĐ
    
    Căn cứ Bộ luật Lao động số 45/2019/QH14 ngày 20/11/2019;
    Căn cứ vào nhu cầu và khả năng của hai bên;
    
    Hôm nay, ngày 01 tháng 01 năm 2023, tại Hà Nội, chúng tôi gồm:
    
    BÊN A: CÔNG TY CỔ PHẦN CÔNG NGHỆ ABC
    Địa chỉ: Tầng 10, Tòa nhà Hà Nội Center Point, 27 Lê Văn Lương, Hà Nội
    Mã số thuế: 0101234567
    Đại diện: Ông Nguyễn Văn A - Giám đốc
    
    BÊN B: ÔNG TRẦN VĂN B
    Ngày sinh: 15/05/1990
    Số CMND/CCCD: 001123456789
    Nơi cấp: Cục Cảnh sát QLHC về TTXH
    Ngày cấp: 20/10/2015
    Địa chỉ thường trú: Số 123, đường Láng Hạ, Đống Đa, Hà Nội
    
    Hai bên thỏa thuận ký kết Hợp đồng lao động với các điều khoản sau:
    
    ĐIỀU 1. NỘI DUNG CÔNG VIỆC
    1. Bên B sẽ làm việc cho Bên A với vị trí Kỹ sư phần mềm cao cấp.
    2. Mô tả công việc chi tiết được quy định tại Phụ lục 1 đính kèm.
    
    ĐIỀU 2. THỜI HẠN HỢP ĐỒNG
    1. Hợp đồng có thời hạn 36 tháng, từ ngày 01/01/2023 đến hết ngày 31/12/2025.
    2. Thời gian thử việc: 02 tháng kể từ ngày bắt đầu làm việc.
    
    ĐIỀU 3. CHẾ ĐỘ LƯƠNG, THƯỞNG
    1. Mức lương cơ bản: 50.000.000 VNĐ/tháng (bằng chữ: Năm mươi triệu đồng).
    2. Chế độ thưởng: Theo quy định của công ty và hiệu quả công việc.
    
    ĐIỀU 4. QUYỀN LỢI VÀ NGHĨA VỤ
    Bên B được hưởng đầy đủ các chế độ theo quy định của pháp luật lao động.
    
    ĐIỀU 5. ĐIỀU KHOẢN CHUNG
    Hợp đồng này có hiệu lực từ ngày ký và được lập thành 02 bản, mỗi bên giữ 01 bản.
    
    ĐẠI DIỆN BÊN A                      NGƯỜI LAO ĐỘNG
    (Ký, ghi rõ họ tên và đóng dấu)     (Ký, ghi rõ họ tên)
    """
    
    # Create a legal document
    legal_doc = LegalDocument(
        contract_text,
        metadata=DocumentMetadata(
            title="Hợp đồng lao động số 123/2023/HĐLĐ",
            author="Phòng Nhân sự Công ty ABC",
            tags=["hợp đồng", "lao động", "pháp lý"]
        )
    )
    
    # Analyze the document
    print("\nExtracted Parties:")
    parties = legal_doc.extract_parties()
    for party_type, party_info in parties.items():
        print(f"\n{party_type.upper()}:")
        for key, value in party_info.items():
            print(f"  - {key}: {value}")
    
    print("\nLegal Risks:")
    risks = legal_doc.analyze_legal_risks()
    print(f"Risk Level: {risks['risk_level']}")
    print(f"Risk Score: {risks['risk_score']:.1f}")
    
    # Prepare results
    results = {
        'parties': parties,
        'legal_risks': risks,
        'entities': legal_doc.extract_legal_entities()
    }
    
    return results

def example_seo_analysis() -> Dict[str, Any]:
    """
    Example of SEO content analysis.
    
    Returns:
        Dict containing analysis results
    """
    print("\n=== SEO Content Analysis ===")
    
    # Sample SEO content
    seo_content = """
    <!DOCTYPE html>
    <html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <meta name="description" content="Hướng dẫn chi tiết cách tối ưu SEO Onpage cho website bán hàng giúp tăng tỷ lệ chuyển đổi và thứ hạng tìm kiếm.">
        <title>Cách tối ưu SEO Onpage cho website bán hàng hiệu quả 2023</title>
    </head>
    <body>
        <article>
            <h1>Cách tối ưu SEO Onpage cho website bán hàng hiệu quả 2023</h1>
            
            <p>Trong thời đại số hiện nay, việc tối ưu hóa công cụ tìm kiếm (SEO) đóng vai trò vô cùng quan trọng đối với mọi website, đặc biệt là các website bán hàng. Bài viết này sẽ hướng dẫn bạn các bước chi tiết để tối ưu SEO Onpage hiệu quả nhất.</p>
            
            <h2>1. Nghiên cứu từ khóa</h2>
            <p>Việc đầu tiên và quan trọng nhất trong SEO chính là nghiên cứu từ khóa. Bạn cần xác định được những từ khóa mà khách hàng tiềm năng đang tìm kiếm liên quan đến sản phẩm/dịch vụ của bạn.</p>
            
            <h3>Công cụ nghiên cứu từ khóa:</h3>
            <ul>
                <li>Google Keyword Planner</li>
                <li>Ahrefs</li>
                <li>SEMrush</li>
                <li>Google Trends</li>
            </ul>
            
            <h2>2. Tối ưu thẻ tiêu đề (Title Tag)</h2>
            <p>Thẻ tiêu đề là yếu tố quan trọng nhất trong SEO Onpage. Một tiêu đề tốt cần:</p>
            <ul>
                <li>Chứa từ khóa chính ở đầu tiêu đề</li>
                <li>Độ dài từ 50-60 ký tự</li>
                <li>Hấp dẫn, kích thích người dùng nhấp chuột</li>
            </ul>
            
            <h2>3. Tối ưu thẻ mô tả (Meta Description)</h2>
            <p>Mặc dù không phải là yếu tố xếp hạng trực tiếp, nhưng thẻ mô tả ảnh hưởng đến tỷ lệ nhấp (CTR) từ kết quả tìm kiếm.</p>
            
            <h2>4. Tối ưu URL</h2>
            <p>URL nên ngắn gọn, dễ đọc và chứa từ khóa chính.</p>
            
            <h2>5. Tối ưu hình ảnh</h2>
            <p>Hình ảnh cần được tối ưu để tăng tốc độ tải trang:</p>
            <ul>
                <li>Nén ảnh trước khi tải lên</li>
                <li>Đặt tên file mô tả nội dung ảnh</li>
                <li>Thêm thẻ alt mô tả nội dung ảnh</li>
            </ul>
            
            <h2>6. Tạo nội dung chất lượng</h2>
            <p>Nội dung là vua trong SEO. Hãy tạo ra những nội dung:</p>
            <ul>
                <li>Hữu ích, giải quyết vấn đề của người đọc</li>
                <li>Độc đáo, không sao chép</li>
                <li>Được định dạng rõ ràng, dễ đọc</li>
                <li>Có chứa từ khóa một cách tự nhiên</li>
            </ul>
            
            <h2>Kết luận</h2>
            <p>Việc tối ưu SEO Onpage là quá trình liên tục và cần được thực hiện thường xuyên. Áp dụng các kỹ thuật trên sẽ giúp website của bạn cải thiện thứ hạng và thu hút nhiều khách hàng tiềm năng hơn.</p>
        </article>
    </body>
    </html>
    """
    
    # Create an SEO document
    seo_doc = SEODocument(
        seo_content,
        metadata=DocumentMetadata(
            title="Cách tối ưu SEO Onpage cho website bán hàng hiệu quả 2023",
            author="SEO Expert",
            tags=["seo", "tối ưu website", "digital marketing", "bán hàng online"]
        )
    )
    
    # Analyze the document
    print("\nExtracted Keywords:")
    keywords = seo_doc.extract_keywords(top_n=10)
    for keyword, score in keywords:
        print(f"- {keyword} (score: {score:.2f})")
    
    print("\nReadability Analysis:")
    readability = seo_doc.analyze_readability()
    for key, value in readability.items():
        print(f"- {key}: {value}")
    
    print("\nGenerated Meta Description:")
    print(seo_doc.generate_meta_description())
    
    # Prepare results
    results = {
        'keywords': keywords,
        'readability': readability,
        'meta_description': seo_doc.generate_meta_description(),
        'headings': [f"h{i+1}" for i in range(6) if f"<h{i+1}>" in seo_content.lower()]
    }
    
    return results

def example_document_processing_pipeline() -> Dict[str, Any]:
    """
    Example of the full document processing pipeline.
    
    Returns:
        Dict containing analysis results
    """
    print("\n=== Document Processing Pipeline ===")
    
    # Initialize the document processor
    processor = DocumentProcessor()
    
    # Example document (could be loaded from a file)
    document_text = """
    BÁO CÁO TÀI CHÍNH QUÝ 1/2023
    
    CÔNG TY CỔ PHẦN CÔNG NGHỆ ABC
    Mã số thuế: 0101234567
    Địa chỉ: Tầng 10, Tòa nhà Hà Nội Center Point, 27 Lê Văn Lương, Hà Nội
    
    CHỈ TIÊU                          QUÝ 1/2023 (VNĐ)   KỲ TRƯỚC (VNĐ)
    A. DOANH THU BÁN HÀNG VÀ CUNG CẤP DỊCH VỤ   1.234.567.890        1.100.000.000
    B. CÁC KHOẢN GIẢM TRỪ DOANH THU                  0                    0
    C. DOANH THU THUẦN (A - B)             1.234.567.890        1.100.000.000
    D. GIÁ VỐN HÀNG BÁN                         800.000.000          750.000.000
    E. LỢI NHUẬN GỘP (C - D)                    434.567.890          350.000.000
    F. CHI PHÍ TÀI CHÍNH                        50.000.000           45.000.000
    G. CHI PHÍ BÁN HÀNG                         100.000.000           90.000.000
    H. CHI PHÍ QUẢN LÝ DOANH NGHIỆP             80.000.000           75.000.000
    I. LỢI NHUẬN THUẦN (E - F - G - H)          204.567.890          140.000.000
    
    Tổng tài sản: 5.678.901.234 VNĐ
    Nợ phải trả: 2.345.678.901 VNĐ
    Vốn chủ sở hữu: 3.333.222.333 VNĐ
    """
    
    # Detect document type
    doc_type = processor.detect_document_type(document_text)
    print(f"\nDetected document type: {doc_type.value}")
    
    # Create appropriate document
    document = processor.create_document(
        document_text,
        title="Báo cáo tài chính Quý 1/2023 - Công ty ABC",
        author="Phòng Kế toán",
        tags=["báo cáo tài chính", "quý 1", "2023"]
    )
    
    # Analyze the document
    analysis = processor.analyze_document(document)
    
    # Print analysis summary
    print("\nAnalysis Summary:")
    if 'financial_data' in analysis['analysis']:
        print("\nFinancial Data:")
        for key, value in analysis['analysis']['financial_data'].items():
            print(f"- {key}: {value:,.0f} VNĐ")
    
    if 'financial_ratios' in analysis['analysis']:
        print("\nFinancial Ratios:")
        for ratio in analysis['analysis']['financial_ratios']:
            print(f"- {ratio['name']}: {ratio['value']:.2f} {ratio['unit']}")
    
    return analysis

def main() -> None:
    """
    Run all example analyses and save results.
    
    This function demonstrates:
    1. Individual document type analysis (financial, technical, legal, SEO)
    2. CLI tool usage
    3. Direct API usage
    4. Document processing pipeline
    """
    print("Starting Document Processing Examples")
    print("=" * 50 + "\n")
    
    # Create output directory
    os.makedirs("examples/output", exist_ok=True)
    
    # Run all examples and collect results
    results = {}
    examples = [
        ("FINANCIAL ANALYSIS", example_financial_analysis),
        ("TECHNICAL ANALYSIS", example_technical_analysis),
        ("LEGAL ANALYSIS", example_legal_document_analysis),
        ("SEO ANALYSIS", example_seo_analysis),
        ("DOCUMENT PIPELINE", example_document_processing_pipeline)
    ]
    
    try:
        for name, func in examples:
            print("\n" + "=" * 30 + f" {name} " + "=" * 30)
            try:
                result = func()
                results[name.lower().replace(" ", "_")] = result
                print(f"\n✓ {name} completed successfully")
            except Exception as e:
                print(f"\n✗ {name} failed: {str(e)}")
                results[name.lower().replace(" ", "_")] = {"error": str(e)}
                if "--continue-on-error" not in sys.argv:
                    raise
        
        # Save combined results
        results_path = save_results(results, "all_analysis_results.json")
        print(f"\nAll results saved to: {results_path}")
        
        print("\n" + "=" * 50)
        print("All examples completed successfully!")
        print("You can find the detailed results in the 'examples/output' directory.")
        print("\nTo analyze your own documents, use the CLI tool:")
        print("  docanalyze analyze <document_path>")
        print("\nFor more options, run:")
        print("  docanalyze --help")
        
        return 0
        
    except Exception as e:
        print(f"\nAn error occurred: {str(e)}")
        import traceback
        traceback.print_exc()
        return 1

if __name__ == "__main__":
    main()
