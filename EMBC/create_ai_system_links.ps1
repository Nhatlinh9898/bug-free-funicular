# Script to create symbolic links from ai-system to spring-ai-system
$sourceDir = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\spring-ai-system"
$targetDir = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\EMBC\ai-system"

# Create links for each subdirectory
$subdirs = Get-ChildItem -Path $sourceDir -Directory -ErrorAction SilentlyContinue

if ($subdirs) {
    foreach ($dir in $subdirs) {
        $linkPath = Join-Path -Path $targetDir -ChildPath $dir.Name
        
        # Remove existing link if it exists
        if (Test-Path -Path $linkPath) {
            Remove-Item -Path $linkPath -Recurse -Force -ErrorAction SilentlyContinue
        }
        
        # Create symbolic link
        try {
            $null = New-Item -ItemType SymbolicLink -Path $linkPath -Target $dir.FullName -ErrorAction Stop
            Write-Host "Created link: $linkPath -> $($dir.FullName)" -ForegroundColor Green
        } catch {
            Write-Host "Failed to create link for $($dir.Name): $_" -ForegroundColor Red
        }
    }
} else {
    # If no subdirectories, link the directory itself
    $linkPath = $targetDir
    if (Test-Path -Path $linkPath) {
        Remove-Item -Path $linkPath -Recurse -Force -ErrorAction SilentlyContinue
    }
    try {
        $null = New-Item -ItemType SymbolicLink -Path $linkPath -Target $sourceDir -ErrorAction Stop
        Write-Host "Created link: $linkPath -> $sourceDir" -ForegroundColor Green
    } catch {
        Write-Host "Failed to create link: $_" -ForegroundColor Red
    }
}

Write-Host "Symbolic links creation completed!" -ForegroundColor Cyan
