# Script to create symbolic links for multiple AI directories
$links = @(
    @{
        Source = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\AI_Education"
        Target = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\EMBC\ai-education"
    },
    @{
        Source = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\AI_FaceRecognition"
        Target = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\EMBC\ai-facerecognition"
    },
    @{
        Source = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\AI_Projects"
        Target = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\EMBC\ai-projects"
    }
)

# Create each link
foreach ($link in $links) {
    $source = $link.Source
    $target = $link.Target
    
    # Check if source exists
    if (-not (Test-Path -Path $source)) {
        Write-Host "Source directory does not exist: $source" -ForegroundColor Yellow
        continue
    }
    
    # Remove existing target if it exists
    if (Test-Path -Path $target) {
        try {
            Remove-Item -Path $target -Recurse -Force -ErrorAction Stop
            Write-Host "Removed existing: $target" -ForegroundColor Yellow
        } catch {
            Write-Host "Failed to remove existing target: $target" -ForegroundColor Red
            Write-Host "Error: $_" -ForegroundColor Red
            continue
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
        Write-Host "Created link: $target -> $source" -ForegroundColor Green
    } catch {
        Write-Host "Failed to create link: $target -> $source" -ForegroundColor Red
        Write-Host "Error: $_" -ForegroundColor Red
    }
}

Write-Host "\nSymbolic links creation completed!" -ForegroundColor Cyan
