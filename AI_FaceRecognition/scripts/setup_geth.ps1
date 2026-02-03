# Simple Geth Installer Script
# Save with UTF-8 encoding without BOM

# Check admin rights
$isAdmin = ([Security.Principal.WindowsPrincipal][Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
if (-not $isAdmin) {
    Write-Error "Please run as Administrator"
    exit 1
}

try {
    # Download
    Write-Host "Downloading Geth..."
    $url = "https://gethstore.blob.core.windows.net/builds/geth-windows-amd64-1.12.0-5a67da67.tar.gz"
    $tempFile = "$env:TEMP\geth.tar.gz"
    (New-Object System.Net.WebClient).DownloadFile($url, $tempFile)

    # Extract
    Write-Host "Extracting..."
    $extractPath = "$env:TEMP\geth_extract"
    if (Test-Path $extractPath) { Remove-Item $extractPath -Recurse -Force }
    New-Item -ItemType Directory -Path $extractPath -Force | Out-Null
    
    # Use 7zip or built-in commands
    if (Get-Command Expand-Archive -ErrorAction SilentlyContinue) {
        Expand-Archive -Path $tempFile -DestinationPath $extractPath -Force
    } else {
        # Fallback for older PowerShell
        $shell = New-Object -ComObject Shell.Application
        $zip = $shell.NameSpace($tempFile)
        $shell.NameSpace($extractPath).CopyHere($zip.Items())
    }

    # Find geth.exe
    $gethExe = Get-ChildItem -Path $extractPath -Filter "geth.exe" -Recurse -File | Select-Object -First 1
    if (-not $gethExe) { throw "geth.exe not found" }

    # Install
    $installPath = "$env:USERPROFILE\.geth"
    if (-not (Test-Path $installPath)) { New-Item -ItemType Directory -Path $installPath -Force | Out-Null }
    
    $destination = "$installPath\geth.exe"
    Copy-Item -Path $gethExe.FullName -Destination $destination -Force

    # Add to PATH
    $path = [Environment]::GetEnvironmentVariable("Path", "Machine")
    if ($path -notlike "*$installPath*") {
        [Environment]::SetEnvironmentVariable("Path", "$path;$installPath", "Machine")
        $env:Path += ";$installPath"
    }

    # Verify
    Write-Host "`nVerifying..."
    & "$destination" version
    Write-Host "`nInstallation complete!" -ForegroundColor Green
    Write-Host "Geth is installed at: $destination" -ForegroundColor Cyan
}
catch {
    Write-Host "Error: $_" -ForegroundColor Red
    exit 1
}
finally {
    # Cleanup
    if (Test-Path $extractPath) { Remove-Item $extractPath -Recurse -Force -ErrorAction SilentlyContinue }
    if (Test-Path $tempFile) { Remove-Item $tempFile -Force -ErrorAction SilentlyContinue }
}
;