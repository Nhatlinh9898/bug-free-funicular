@echo off
setlocal enabledelayedexpansion

echo ===================================================
echo   THIẾT LẬP MÔI TRƯỜNG PHÁT TRIỂN EMBC GEMMA
echo ===================================================
echo.

:: Kiểm tra xem Python 3.11+ đã được cài đặt chưa
python --version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [LỖI] Không tìm thấy Python. Vui lòng cài đặt Python 3.11+ trước.
    echo Tải Python từ: https://www.python.org/downloads/
    echo Nhớ chọn 'Add Python to PATH' khi cài đặt.
    pause
    exit /b 1
)

:: Kiểm tra phiên bản Python
for /f "tokens=2 del==. " %%A in ('python -c "import sys; print('.'.join(map(str, sys.version_info[:2])))"') do set PYTHON_VERSION=%%A
if !PYTHON_VERSION! LSS 311 (
    echo [LỖI] Yêu cầu Python 3.11 trở lên. Phiên bản hiện tại: Python !PYTHON_VERSION!
    echo Vui lòng nâng cấp Python lên phiên bản mới hơn.
    pause
    exit /b 1
)

echo [✓] Đã phát hiện Python !PYTHON_VERSION!
echo.

echo Đang tạo môi trường ảo...
python -m venv .venv
if %ERRORLEVEL% NEQ 0 (
    echo [LỖI] Không thể tạo môi trường ảo.
    pause
    exit /b 1
)

echo [✓] Đã tạo môi trường ảo thành công
echo.

echo Đang kích hoạt môi trường ảo...
call .venv\Scripts\activate.bat
if %ERRORLEVEL% NEQ 0 (
    echo [LỖI] Không thể kích hoạt môi trường ảo.
    pause
    exit /b 1
)

echo [✓] Đã kích hoạt môi trường ảo
echo.

echo Đang cài đặt các phụ thuộc...
python -m pip install --upgrade pip
python setup_dependencies.py

if %ERRORLEVEL% NEQ 0 (
    echo [LỖI] Có lỗi xảy ra khi cài đặt các phụ thuộc.
    pause
    exit /b 1
)

echo.
echo ===================================================
echo   THIẾT LẬP HOÀN TẤT!
echo ===================================================
echo.
echo Để kích hoạt môi trường ảo sau này, hãy chạy:
echo    .\.venv\Scripts\activate
echo.
echo Để chạy thử EMBC Gemma, hãy thực hiện:
echo    python -m embc_gemma
echo.
pause
