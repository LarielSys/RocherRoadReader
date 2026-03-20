# Starts the Rocher frontend (Angular dev server).
$frontendDir = "C:\Users\DELL\Desktop\entrega_rocher\rocher-auscultacion-frontend-main\rocher-auscultacion-frontend-main"

if (-not (Test-Path (Join-Path $frontendDir "package.json"))) {
    Write-Host "package.json not found in: $frontendDir"
    exit 1
}

Set-Location $frontendDir
npm start
