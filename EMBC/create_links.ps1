# Script to create symbolic links from ai-commerce to spring-ai-commerce
$sourceDir = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\spring-ai-commerce"
$targetDir = "C:\Users\user03\Desktop\linh20220211\javascript\java\EMBC\EMBC\ai-commerce"

# Create links for each subdirectory
$subdirs = Get-ChildItem -Path $sourceDir -Directory

foreach ($dir in $subdirs) {
    $linkPath = Join-Path -Path $targetDir -ChildPath $dir.Name
    
    # Remove existing link if it exists
    if (Test-Path -Path $linkPath) {
        Remove-Item -Path $linkPath -Recurse -Force
    }
    
    # Create symbolic link
    New-Item -ItemType SymbolicLink -Path $linkPath -Target $dir.FullName
    Write-Host "Created link: $linkPath -> $($dir.FullName)"
}

Write-Host "Symbolic links created successfully!"
