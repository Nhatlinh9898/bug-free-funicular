import subprocess
import sys
import platform
from typing import List, Dict, Optional
import os

class DependencyInstaller:
    """
    Lớp quản lý việc cài đặt các thư viện phụ thuộc cho dự án EMBC Gemma.
    
    Lớp này tự động kiểm tra và cài đặt các thư viện cần thiết để chạy
    thư viện EMBC Gemma, bao gồm JAX, Flax và các phụ thuộc khác.
    """
    
    def __init__(self):
        """Khởi tạo danh sách các package cần thiết cho EMBC Gemma."""
        # Chỉ giữ lại các package cơ bản cần kiểm tra
        self.required_packages = {
            'python': '>=3.11.0'  # Yêu cầu Python 3.11 trở lên
        }
        
        # Đường dẫn đến file requirements.txt
        self.requirements_file = os.path.join(
            os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
            'requirements.txt'
        )
        
        # Kiểm tra xem có file requirements.txt không
        self.has_requirements = os.path.exists(self.requirements_file)
            
    def check_python_version(self) -> bool:
        """Kiểm tra phiên bản Python."""
        try:
            import sys
            version_info = sys.version_info
            if version_info < (3, 11):
                print(f"[LỖI] Yêu cầu Python 3.11 trở lên, hiện tại là {version_info.major}.{version_info.minor}.{version_info.micro}")
                return False
            return True
        except Exception as e:
            print(f"[LỖI] Không thể kiểm tra phiên bản Python: {e}")
            return False
    
    def is_package_installed(self, package_name: str) -> bool:
        """Kiểm tra xem package đã được cài đặt chưa."""
        try:
            __import__(package_name.split('>=')[0].split('==')[0].strip())
            return True
        except ImportError:
            return False
    
    def install_package(self, package_name: str, version: str = '') -> bool:
        """Cài đặt một package cụ thể."""
        if not package_name:
            return False
            
        package_spec = f"{package_name}{version}" if version else package_name
        
        print(f"Đang cài đặt {package_spec}...")
        try:
            subprocess.check_call([sys.executable, "-m", "pip", "install", package_spec])
            print(f"Đã cài đặt thành công: {package_spec}")
            return True
        except subprocess.CalledProcessError as e:
            print(f"[LỖI] Không thể cài đặt {package_spec}: {e}")
            return False
    
    def install_requirements(self, requirements_file: str = 'requirements.txt') -> bool:
        """Cài đặt các package từ file requirements.txt."""
        if not os.path.exists(requirements_file):
            print(f"[CẢNH BÁO] Không tìm thấy file {requirements_file}")
            return False
            
        print(f"Đang cài đặt các package từ {requirements_file}...")
        try:
            subprocess.check_call([sys.executable, "-m", "pip", "install", "-r", requirements_file])
            print("Đã cài đặt xong các package từ requirements.txt")
            return True
        except subprocess.CalledProcessError as e:
            print(f"[LỖI] Không thể cài đặt từ {requirements_file}: {e}")
            return False
    
    def setup_environment(self):
        """
        Thiết lập môi trường và cài đặt các phụ thuộc cần thiết cho EMBC Gemma.
        
        Quy trình:
        1. Kiểm tra phiên bản Python
        2. Cập nhật pip
        3. Cài đặt các package bắt buộc
        4. Cài đặt các package từ requirements.txt (nếu có)
        """
        print("=" * 60)
        print("THIẾT LẬP MÔI TRƯỜNG CHO EMBC GEMMA")
        print("=" * 60)
        print("Bắt đầu kiểm tra và cài đặt các phụ thuộc cần thiết...")
        
        # 1. Kiểm tra phiên bản Python
        print("\n1. Kiểm tra phiên bản Python...")
        if not self.check_python_version():
            print("❌ Lỗi: Yêu cầu Python 3.11 trở lên.")
            print("Vui lòng tải và cài đặt Python 3.11+ từ: https://www.python.org/downloads/")
            print("Nhớ chọn 'Add Python to PATH' khi cài đặt.")
            return False
            
        # 2. Cập nhật pip
        print("\n2. Cập nhật pip...")
        try:
            subprocess.check_call([sys.executable, "-m", "pip", "install", "--upgrade", "pip"])
            print("✅ Đã cập nhật pip thành công")
        except subprocess.CalledProcessError as e:
            print(f"⚠️  Cảnh báo: Không thể cập nhật pip: {e}")
            
        success = True
        
        # 3. Cài đặt từ requirements.txt
        print("\n3. Cài đặt các phụ thuộc từ requirements.txt...")
        
        if self.has_requirements:
            print(f"Đang cài đặt các phụ thuộc từ {self.requirements_file}...")
            try:
                # Đọc các yêu cầu từ file
                with open(self.requirements_file, 'r', encoding='utf-8') as f:
                    requirements = [
                        line.strip() 
                        for line in f 
                        if line.strip() and not line.startswith('#')
                    ]
                
                if requirements:
                    print(f"Tìm thấy {len(requirements)} phụ thuộc cần cài đặt")
                    
                    # Cài đặt tất cả các gói cùng một lúc để tránh xung đột phiên bản
                    print("\nĐang cài đặt tất cả các phụ thuộc...")
                    try:
                        subprocess.check_call([
                            sys.executable, 
                            "-m", 
                            "pip", 
                            "install", 
                            "--upgrade"
                        ] + requirements)
                        print("✅ Đã cài đặt tất cả các phụ thuộc thành công!")
                    except subprocess.CalledProcessError as e:
                        print(f"⚠️  Có lỗi khi cài đặt các phụ thuộc: {e}")
                        print("Thử cài đặt từng gói một...")
                        
                        # Nếu cài đặt hàng loạt thất bại, thử cài đặt từng gói một
                        for i, req in enumerate(requirements, 1):
                            print(f"\n[{i}/{len(requirements)}] Đang cài đặt {req}...")
                            try:
                                subprocess.check_call([sys.executable, "-m", "pip", "install", "--upgrade", req])
                                print(f"✅ Đã cài đặt: {req}")
                            except subprocess.CalledProcessError:
                                print(f"⚠️  Không thể cài đặt: {req}")
                                success = False
                else:
                    print("Không tìm thấy phụ thuộc nào trong file requirements.txt")
                    success = False
                    
            except Exception as e:
                print(f"⚠️  Lỗi khi đọc file requirements.txt: {e}")
                success = False
        else:
            print("Không tìm thấy file requirements.txt, vui lòng đảm bảo file tồn tại.")
            success = False
        
        # 5. Kiểm tra và cài đặt JAX cho GPU nếu có
        if success and platform.system() == 'Linux':
            print("\n5. Kiểm tra hỗ trợ GPU...")
            try:
                # Kiểm tra xem có GPU không
                gpu_info = subprocess.check_output(['nvidia-smi'], stderr=subprocess.STDOUT, text=True)
                if 'NVIDIA-SMI' in gpu_info:
                    print("Phát hiện card NVIDIA GPU, đang cài đặt JAX cho GPU...")
                    try:
                        subprocess.check_call([sys.executable, "-m", "pip", "install", "--upgrade", 
                                           "jax[cuda12_pip]" if 'cuda_12' in gpu_info.lower() 
                                           else "jax[cuda11_pip]"])
                        print("✅ Đã cài đặt JAX hỗ trợ GPU")
                    except subprocess.CalledProcessError as e:
                        print(f"⚠️  Không thể cài đặt JAX cho GPU: {e}")
                else:
                    print("Không phát hiện card NVIDIA GPU, sử dụng CPU")
            except (subprocess.CalledProcessError, FileNotFoundError):
                print("Không thể kiểm tra thông tin GPU, sử dụng CPU")
        
        # Kết thúc
        print("\n" + "=" * 60)
        if success:
            print("✅ THIẾT LẬP MÔI TRƯỜNG THÀNH CÔNG!")
            print("Bạn đã sẵn sàng sử dụng EMBC Gemma.")
        else:
            print("⚠️  CÓ MỘ SỐ LỖI XẢY RA TRONG QUÁ TRÌNH THIẾT LẬP.")
            print("Vui lòng kiểm tra các thông báo lỗi ở trên.")
        print("=" * 60)
        
        return success


def check_environment() -> bool:
    """Kiểm tra xem tất cả các thư viện cần thiết đã được cài đặt đúng chưa."""
    required_libs = [
        'jax',
        'flax',
        'numpy',
        'sentencepiece',
        'einops',
        'absl',
        'etils',
        'jaxtyping',
        'kauldron',
        'orbax',
        'treescope'
    ]
    
    missing_libs = []
    for lib in required_libs:
        try:
            __import__(lib)
        except ImportError:
            missing_libs.append(lib)
    
    if missing_libs:
        print("\n⚠️  Các thư viện sau chưa được cài đặt đúng cách:")
        for lib in missing_libs:
            print(f"  - {lib}")
        return False
    
    print("\n✅ Tất cả các thư viện đã được cài đặt thành công!")
    return True

def main():
    """Hàm chính để chạy script."""
    print("=" * 60)
    print("KIỂM TRA VÀ CÀI ĐẶT MÔI TRƯỜNG EMBC GEMMA")
    print("=" * 60)
    
    # Khởi tạo và chạy trình cài đặt
    installer = DependencyInstaller()
    
    # Chạy quá trình thiết lập
    setup_success = installer.setup_environment()
    
    # Kiểm tra môi trường sau khi cài đặt
    if setup_success:
        print("\nĐang kiểm tra môi trường...")
        env_ok = check_environment()
        
        if env_ok:
            print("\n✨ Môi trường đã sẵn sàng để sử dụng EMBC Gemma!")
            print("Bạn có thể bắt đầu nhập khẩu và sử dụng thư viện embc_gemma.")
        else:
            print("\n❌ Có vấn đề với môi trường cài đặt.")
            print("Vui lòng kiểm tra lại các thông báo lỗi ở trên.")
    else:
        print("\n❌ Quá trình thiết lập gặp lỗi.")
        print("Vui lòng kiểm tra các thông báo lỗi và thử lại.")
    
    print("\n" + "=" * 60)


if __name__ == "__main__":
    main()
