# Script to create symbolic links for all projects in EMBC root to EMBC/EMBC
$rootDir = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC"
$targetBaseDir = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\EMBC"

# List of directories to exclude (add any directories you want to skip)
$excludeDirs = @(".codeium", ".vscode", ".windsurf", "EMBC")

# Get all directories in the root EMBC folder
$projects = Get-ChildItem -Path $rootDir -Directory | Where-Object { $_.Name -notin $excludeDirs }

foreach ($project in $projects) {
    $source = $project.FullName
    $target = Join-Path -Path $targetBaseDir -ChildPath $project.Name
    
    Write-Host "\nProcessing: $($project.Name)" -ForegroundColor Cyan
    
    # Check if source exists
    if (-not (Test-Path -Path $source)) {
        Write-Host "  Source directory does not exist: $source" -ForegroundColor Red
        continue
    }
    
    # Remove existing target if it exists
    if (Test-Path -Path $target) {
        try {
            # Check if it's a symbolic link
            $item = Get-Item $target -Force
            if ($item.LinkType -eq "SymbolicLink") {
                Write-Host "  Removing existing symbolic link: $target" -ForegroundColor Yellow
                Remove-Item -Path $target -Force -ErrorAction Stop
            } else {
                Write-Host "  Target exists and is not a symbolic link. Skipping: $target" -ForegroundColor Yellow
                continue
            }
        } catch {
            Write-Host "  Failed to remove existing target: $target" -ForegroundColor Red
            Write-Host "  Error: $_" -ForegroundColor Red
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
        Write-Host "  Successfully created link: $target -> $source" -ForegroundColor Green
    } catch {
        Write-Host "  Failed to create link: $target -> $source" -ForegroundColor Red
        Write-Host "  Error: $_" -ForegroundColor Red
    }
}

Write-Host "\nAll done!" -ForegroundColor Green
