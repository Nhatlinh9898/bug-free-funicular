@echo off

:: Check if Go is installed
where go >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo Go is not installed or not in PATH. Please install Go first.
    exit /b 1
)

:: Build the setup tool
echo Building setup tool...
cd setup
go build -o setup.exe

:: Run the setup tool
setup.exe

:: Clean up
del setup.exe
cd ..

echo Setup completed!
pause
