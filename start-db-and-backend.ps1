# Starts MariaDB (if not already listening) and then starts the Rocher backend.
$mysqlExe = "C:\Program Files\MariaDB 12.2\bin\mysqld.exe"
$backendDir = "C:\Users\DELL\Desktop\entrega_rocher\rocher-auscultacion-backend-main\rocher-auscultacion-backend-main"

function Test-DbListening {
    try {
        return (Get-NetTCPConnection -LocalPort 3306 -State Listen -ErrorAction Stop | Measure-Object).Count -gt 0
    } catch {
        return [bool](netstat -ano | Select-String ":3306\s+.*LISTENING")
    }
}

$dbListening = Test-DbListening

if (-not $dbListening) {
    if (Test-Path $mysqlExe) {
        Start-Process -FilePath $mysqlExe -ArgumentList "--console" -WindowStyle Normal | Out-Null
        $maxWaitSeconds = 30
        $elapsed = 0
        while ($elapsed -lt $maxWaitSeconds) {
            Start-Sleep -Seconds 1
            $elapsed++
            if (Test-DbListening) {
                $dbListening = $true
                break
            }
        }
    } else {
        Write-Host "MariaDB executable not found at: $mysqlExe"
        Write-Host "Cannot continue because backend requires MariaDB on port 3306."
        exit 1
    }
}

if (-not $dbListening) {
    Write-Host "MariaDB did not become ready on port 3306 within 30 seconds."
    Write-Host "Please start MariaDB manually, then run this shortcut again."
    exit 1
}

if (-not (Test-Path (Join-Path $backendDir "gradlew.bat"))) {
    Write-Host "gradlew.bat not found in: $backendDir"
    exit 1
}

Set-Location $backendDir
.\gradlew.bat bootRun --args="--spring.profiles.active=dev"
