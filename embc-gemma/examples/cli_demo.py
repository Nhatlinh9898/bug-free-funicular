#!/usr/bin/env python3
"""
CLI Demo Script

This script demonstrates how to use the EMBC Gemma Document Analyzer CLI tool
to process and analyze various types of documents programmatically.

Usage:
    python cli_demo.py [--output-dir OUTPUT_DIR]

Example:
    python cli_demo.py --output-dir ./analysis_results
"""

import os
import sys
import json
import time
import subprocess
import argparse
from pathlib import Path
from typing import List, Dict, Any, Optional

# Add the parent directory to the Python path
sys.path.append(str(Path(__file__).parent.parent))

# Sample documents
SAMPLE_DOCUMENTS = {
    "financial": """
    BÁO CÁO TÀI CHÍNH QUÝ 2/2023
    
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
    """,
    
    "technical": """
    THÔNG SỐ KỸ THUẬT HỆ THỐNG QUẢN LÝ DOANH NGHIỆP
    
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
    """,
    
    "legal": """
    HỢP ĐỒNG MUA BÁN HÀNG HÓA
    Số: 123/2023/HĐMB
    
    Căn cứ Bộ luật Dân sự số 91/2015/QH13 ngày 24 tháng 11 năm 2015;
    Căn cứ Luật Thương mại số 36/2005/QH11 ngày 14 tháng 6 năm 2005;
    
    Hôm nay, ngày 15 tháng 6 năm 2023, chúng tôi gồm:
    
    BÊN BÁN: Công ty TNHH Công nghệ ABC
    Mã số thuế: 0101234567
    Địa chỉ: Số 123, đường Lê Lợi, Quận 1, TP.HCM
    Đại diện: Ông Nguyễn Văn A - Chức vụ: Giám đốc
    
    BÊN MUA: Công ty CP Thương mại XYZ
    Mã số thuế: 0107654321
    Địa chỉ: Số 456, đường Nguyễn Huệ, Quận 1, TP.HCM
    Đại diện: Bà Trần Thị B - Chức vụ: Tổng Giám đốc
    
    Sau đây gọi tắt là Hai Bên, cùng thỏa thuận ký kết Hợp đồng mua bán hàng hóa với các điều khoản sau:
    
    ĐIỀU 1: HÀNG HÓA VÀ GIÁ CẢ
    1. Hàng hóa: Máy tính xách tay Dell XPS 15 (100 bộ)
    2. Đơn giá: 20,000,000 VNĐ/bộ
    3. Thành tiền: 2,000,000,000 VNĐ (Hai tỷ đồng chẵn)
    
    ĐIỀU 2: PHƯƠNG THỨC THANH TOÁN
    1. Đợt 1: 50% khi ký hợp đồng
    2. Đợt 2: 50% trong vòng 30 ngày kể từ ngày giao hàng
    
    ĐIỀU 3: THỜI HẠN GIAO HÀNG
    - Thời gian giao hàng: Trong vòng 15 ngày làm việc kể từ ngày ký hợp đồng
    - Địa điểm giao hàng: Kho của Bên Mua tại 456 Nguyễn Huệ, Quận 1, TP.HCM
    
    ĐIỀU 4: BẢO HÀNH
    - Thời hạn bảo hành: 12 tháng kể từ ngày giao hàng
    - Phạm vi bảo hành: Theo quy định của nhà sản xuất
    
    ĐIỀU 5: PHẠT VI PHẠM HỢP ĐỒNG VÀ BỒI THƯỜNG
    - Bên nào vi phạm nghĩa vụ theo hợp đồng phải chịu phạt 0.1% giá trị hợp đồng/ngày chậm trễ
    
    ĐIỀU 6: GIẢI QUYẾT TRANH CHẤP
    Mọi tranh chấp phát sinh sẽ được giải quyết thông qua thương lượng. Nếu không thỏa thuận được, vụ việc sẽ được đưa ra Tòa án nhân dân TP.HCM giải quyết.
    
    ĐIỀU 7: HIỆU LỰC HỢP ĐỒNG
    Hợp đồng có hiệu lực kể từ ngày ký và được lập thành 04 bản có giá trị pháp lý như nhau, mỗi bên giữ 02 bản.
    
    ĐẠI DIỆN BÊN BÁN                  ĐẠI DIỆN BÊN MUA
    (Ký và ghi rõ họ tên)            (Ký và ghi rõ họ tên)
    """,
    
    "seo": """
    <!DOCTYPE html>
    <html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Hướng dẫn SEO Website từ A đến Z cho người mới bắt đầu</title>
        <meta name="description" content="Hướng dẫn chi tiết cách tối ưu hóa website cho công cụ tìm kiếm (SEO) từ cơ bản đến nâng cao, giúp website của bạn lên top Google nhanh chóng.">
        <meta name="keywords" content="hướng dẫn seo, seo website, tối ưu seo, seo từ khóa, lên top google">
    </head>
    <body>
        <header>
            <h1>Hướng dẫn SEO Website từ A đến Z cho người mới bắt đầu</h1>
            <p><em>Cập nhật: 15/06/2023 | Đọc: 15 phút</em></p>
        </header>
        
        <nav>
            <h2>Mục lục</h2>
            <ul>
                <li><a href="#seo-la-gi">SEO là gì? Tại sao cần SEO?</a></li>
                <li><a href="#nghien-cuu-tu-khoa">Nghiên cứu từ khóa</a></li>
                <li><a href="#toi-uu-onpage">Tối ưu On-page</a></li>
                <li><a href="#xay-dung-lien-ket">Xây dựng liên kết (Backlinks)</a></li>
                <li><a href="#do-luong-va-danh-gia">Đo lường và đánh giá</a></li>
            </ul>
        </nav>
        
        <article>
            <section id="seo-la-gi">
                <h2>1. SEO là gì? Tại sao cần SEO?</h2>
                <p>SEO (Search Engine Optimization) là tập hợp các phương pháp tối ưu để nâng cao thứ hạng của một website trên các trang kết quả tìm kiếm (SERP).</p>
                
                <h3>Lợi ích của SEO:</h3>
                <ul>
                    <li>Tăng lưu lượng truy cập tự nhiên (organic traffic)</li>
                    <li>Tiếp cận khách hàng mục tiêu chính xác</li>
                    <li>Xây dựng thương hiệu và uy tín</li>
                    <li>Chi phí hiệu quả hơn so với quảng cáo trả phí</li>
                </ul>
            </section>
            
            <section id="nghien-cuu-tu-khoa">
                <h2>2. Nghiên cứu từ khóa</h2>
                <p>Nghiên cứu từ khóa là bước quan trọng đầu tiên trong quy trình SEO.</p>
                
                <h3>Công cụ nghiên cứu từ khóa:</h3>
                <ul>
                    <li>Google Keyword Planner</li>
                    <li>Ahrefs</li>
                    <li>SEMrush</li>
                    <li>KWFinder</li>
                </ul>
                
                <h3>Các loại từ khóa cần nhắm mục tiêu:</h3>
                <ul>
                    <li><strong>Từ khóa ngắn (Head terms):</strong> 1-2 từ, lượng tìm kiếm cao, độ cạnh tranh cao</li>
                    <li><strong>Từ khóa dài (Long-tail keywords):</strong> 3-5 từ, ít cạnh tranh hơn, tỷ lệ chuyển đổi cao hơn</li>
                    <li><strong>Từ khóa địa phương:</strong> Chứa tên địa danh, phù hợp với doanh nghiệp địa phương</li>
                </ul>
            </section>
            
            <!-- Các phần khác của bài viết -->
            
            <section id="ket-luan">
                <h2>Kết luận</h2>
                <p>SEO là quá trình dài hạn đòi hỏi sự kiên nhẫn và chiến lược phù hợp. Áp dụng các kỹ thuật được đề cập trong bài viết này sẽ giúp bạn cải thiện thứ hạng website và thu hút nhiều khách hàng tiềm năng hơn.</p>
            </section>
        </article>
        
        <footer>
            <p>Bài viết được cập nhật lần cuối: 15/06/2023</p>
            <div class="related-posts">
                <h3>Bài viết liên quan:</h3>
                <ul>
                    <li><a href="/cach-viet-content-chuan-seo">Cách viết content chuẩn SEO thu hút người đọc</a></li>
                    <li><a href="/ky-thuat-xay-dung-backlink-hieu-qua">Kỹ thuật xây dựng backlink hiệu quả 2023</a></li>
                    <li><a href="/toi-uu-toc-do-tai-trang">Hướng dẫn tối ưu tốc độ tải trang web</a></li>
                </ul>
            </div>
        </footer>
    </body>
    </html>
    """
}

def create_sample_documents(output_dir: Path) -> Dict[str, Path]:
    """Create sample document files for demonstration."""
    output_dir.mkdir(parents=True, exist_ok=True)
    
    document_paths = {}
    
    for doc_type, content in SAMPLE_DOCUMENTS.items():
        file_path = output_dir / f"sample_{doc_type}.txt"
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(content.strip())
        document_paths[doc_type] = file_path
        print(f"Created sample {doc_type} document: {file_path}")
    
    return document_paths

def run_cli_command(command: str, args: List[str] = None, capture_output: bool = True) -> Dict[str, Any]:
    """Run a CLI command and return the results."""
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

def analyze_single_document(doc_path: Path, output_dir: Path, doc_type: str = None) -> Dict[str, Any]:
    """Analyze a single document using the CLI tool."""
    print(f"\n{'='*80}")
    print(f"Analyzing {doc_path.name}...")
    print(f"Document type: {doc_type or 'auto-detect'}")
    
    # Build command arguments
    args = [str(doc_path), "--format", "json"]
    if doc_type:
        args.extend(["--type", doc_type])
    
    # Run the analysis
    result = run_cli_command("analyze", args)
    
    if result['status'] == 'success':
        # Save the results
        output_file = output_dir / f"{doc_path.stem}_analysis.json"
        with open(output_file, 'w', encoding='utf-8') as f:
            json.dump(result['output'], f, ensure_ascii=False, indent=2)
        print(f"Analysis results saved to: {output_file}")
        return {"status": "success", "output_file": str(output_file)}
    else:
        print(f"Error analyzing {doc_path.name}: {result.get('error', 'Unknown error')}")
        if 'stderr' in result:
            print(f"Error details: {result['stderr']}")
        return {"status": "error", "error": result.get('error', 'Unknown error')}

def analyze_batch_documents(doc_dir: Path, output_dir: Path, pattern: str = "*.txt") -> Dict[str, Any]:
    """Analyze multiple documents in a directory using the CLI tool."""
    print(f"\n{'='*80}")
    print(f"Analyzing batch documents in {doc_dir} with pattern '{pattern}'...")
    
    # Create a timestamped output directory for batch results
    timestamp = time.strftime("%Y%m%d_%H%M%S")
    batch_output_dir = output_dir / f"batch_analysis_{timestamp}"
    batch_output_dir.mkdir(parents=True, exist_ok=True)
    
    # Build command arguments
    args = [str(doc_dir), "--pattern", pattern, "--format", "json", "-o", str(batch_output_dir / "results.json")]
    
    # Run the batch analysis
    result = run_cli_command("batch", args)
    
    if result['status'] == 'success':
        print(f"Batch analysis completed. Results saved to: {batch_output_dir}")
        return {"status": "success", "output_dir": str(batch_output_dir)}
    else:
        print(f"Error in batch analysis: {result.get('error', 'Unknown error')}")
        if 'stderr' in result:
            print(f"Error details: {result['stderr']}")
        return {"status": "error", "error": result.get('error', 'Unknown error')}

def analyze_specific_document_type(doc_path: Path, output_dir: Path, doc_type: str) -> Dict[str, Any]:
    """Analyze a document using a specific document type analyzer."""
    print(f"\n{'='*80}")
    print(f"Analyzing {doc_path.name} as {doc_type.upper()} document...")
    
    # Run the specific analysis command
    result = run_cli_command(doc_type, [str(doc_path), "--format", "json"])
    
    if result['status'] == 'success':
        # Save the results
        output_file = output_dir / f"{doc_path.stem}_{doc_type}_analysis.json"
        with open(output_file, 'w', encoding='utf-8') as f:
            json.dump(result['output'], f, ensure_ascii=False, indent=2)
        print(f"{doc_type.capitalize()} analysis results saved to: {output_file}")
        return {"status": "success", "output_file": str(output_file)}
    else:
        print(f"Error in {doc_type} analysis: {result.get('error', 'Unknown error')}")
        if 'stderr' in result:
            print(f"Error details: {result['stderr']}")
        return {"status": "error", "error": result.get('error', 'Unknown error')}

def main():
    # Parse command line arguments
    parser = argparse.ArgumentParser(description="EMBC Gemma Document Analyzer CLI Demo")
    parser.add_argument(
        "--output-dir", 
        type=str, 
        default="./demo_output",
        help="Output directory for analysis results"
    )
    args = parser.parse_args()
    
    # Set up directories
    output_dir = Path(args.output_dir).resolve()
    sample_docs_dir = output_dir / "sample_documents"
    analysis_results_dir = output_dir / "analysis_results"
    
    # Create output directories
    for directory in [output_dir, sample_docs_dir, analysis_results_dir]:
        directory.mkdir(parents=True, exist_ok=True)
    
    print(f"EMBC Gemma Document Analyzer CLI Demo")
    print(f"Output directory: {output_dir}")
    
    # Step 1: Create sample documents
    print("\n" + "="*80)
    print("STEP 1: Creating sample documents...")
    document_paths = create_sample_documents(sample_docs_dir)
    
    # Step 2: Analyze each document with auto-detection
    print("\n" + "="*80)
    print("STEP 2: Analyzing documents with auto-detection...")
    for doc_type, doc_path in document_paths.items():
        analyze_single_document(doc_path, analysis_results_dir)
    
    # Step 3: Analyze with specific document types
    print("\n" + "="*80)
    print("STEP 3: Analyzing with specific document types...")
    for doc_type, doc_path in document_paths.items():
        analyze_specific_document_type(doc_path, analysis_results_dir, doc_type)
    
    # Step 4: Run batch analysis
    print("\n" + "="*80)
    print("STEP 4: Running batch analysis...")
    analyze_batch_documents(sample_docs_dir, analysis_results_dir)
    
    print("\n" + "="*80)
    print("DEMO COMPLETED SUCCESSFULLY!")
    print(f"Sample documents: {sample_docs_dir}")
    print(f"Analysis results: {analysis_results_dir}")
    print("\nYou can now use the CLI tool to analyze your own documents:")
    print("  python -m gemma.gm.cli.document_analyzer_cli analyze <document_path>")
    print("  python -m gemma.gm.cli.document_analyzer_cli batch <directory_path>")

if __name__ == "__main__":
    main()
