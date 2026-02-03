import os
import re
from pathlib import Path

def update_imports_in_file(file_path):
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Cập nhật import statements
        updated_content = re.sub(
            r'from\s+gemma(\.|\s+import)', 
            'from embc_gemma\\1', 
            content
        )
        
        # Cập nhật các tham chiếu khác
        updated_content = re.sub(
            r'import\s+gemma(\s+as|,|$)', 
            'import embc_gemma\\1', 
            updated_content
        )
        
        # Nếu nội dung thay đổi, ghi lại file
        if updated_content != content:
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(updated_content)
            print(f"Updated: {file_path}")
            return True
        return False
    except Exception as e:
        print(f"Error processing {file_path}: {e}")
        return False

def main():
    project_root = Path(__file__).parent / 'src'
    updated_files = 0
    
    # Duyệt qua tất cả các file .py
    for root, _, files in os.walk(project_root):
        for file in files:
            if file.endswith('.py'):
                file_path = os.path.join(root, file)
                if update_imports_in_file(file_path):
                    updated_files += 1
    
    print(f"\nĐã cập nhật {updated_files} file.")
    print("Hoàn tất cập nhật import statements!")

if __name__ == "__main__":
    main()
