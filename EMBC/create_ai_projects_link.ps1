# Script to create symbolic link for AI_Projects
$source = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\AI_Projects"
$target = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\EMBC\ai-projects"

# Check if source exists
if (-not (Test-Path -Path $source)) {
    Write-Host "Source directory does not exist: $source" -ForegroundColor Red
    exit 1
}

# Remove existing target if it exists
if (Test-Path -Path $target) {
    try {
        Remove-Item -Path $target -Recurse -Force -ErrorAction Stop
        Write-Host "Removed existing: $target" -ForegroundColor Yellow
    } catch {
        Write-Host "Failed to remove existing target: $target" -ForegroundColor Red
        Write-Host "Error: $_" -ForegroundColor Red
        exit 1
    }
}

# Create parent directory if it doesn't exist
$parentDir = Split-Path -Path $target -Parent
if (-not (Test-Path -Path $parentDir)) {
    New-Item -ItemType Directory -Path $parentDir -Force | Out-Null
}

# Create symbolic link
try {
    $null = New-Item -ItemType SymbolicLink -Path $target -Target $source -ErrorAction Stop
    Write-Host "Successfully created link: $target -> $source" -ForegroundColor Green
} catch {
    Write-Host "Failed to create link: $target -> $source" -ForegroundColor Red
    Write-Host "Error: $_" -ForegroundColor Red
    exit 1
}
