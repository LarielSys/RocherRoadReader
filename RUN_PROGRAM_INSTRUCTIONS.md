# Run Instructions (Exact Steps Used)

This guide documents the same steps used to get the full program running on this machine (Windows).

## 1) Start MariaDB manually

MariaDB was installed, but no Windows service was registered/running, so it was started directly with `mysqld.exe`.

```powershell
Start-Process -FilePath "C:\Program Files\MariaDB 12.2\bin\mysqld.exe" -ArgumentList "--console" -WindowStyle Normal -PassThru
```

Verify port `3306` is listening:

```powershell
Start-Sleep -Seconds 3; netstat -ano | Select-String ":3306"
```

Expected output includes `LISTENING` on `0.0.0.0:3306` (or `[::]:3306`).

## 2) Ensure database and user exist

Backend `application-dev.properties` expects:
- DB: `rocher`
- User: `rocher`
- Password: `admin123`

Run:

```powershell
$sql = @"
CREATE DATABASE IF NOT EXISTS rocher;
CREATE USER IF NOT EXISTS 'rocher'@'localhost' IDENTIFIED BY 'admin123';
GRANT ALL PRIVILEGES ON rocher.* TO 'rocher'@'localhost';
FLUSH PRIVILEGES;
"@;
$sql | & "C:\Program Files\MariaDB 12.2\bin\mysql.exe" -u root
```

Optional connectivity check:

```powershell
& "C:\Program Files\MariaDB 12.2\bin\mysql.exe" -u rocher -padmin123 -e "SELECT 'Connected successfully!' AS Status;"
```

## 3) Start backend (Spring Boot)

Project path:
`c:\Users\DELL\Desktop\entrega_rocher\rocher-auscultacion-backend-main\rocher-auscultacion-backend-main`

Important: run from backend directory (or use `Push-Location`) so `gradlew.bat` is found.

```powershell
Push-Location "c:\Users\DELL\Desktop\entrega_rocher\rocher-auscultacion-backend-main\rocher-auscultacion-backend-main"
.\gradlew.bat --stop
.\gradlew.bat bootRun --args="--spring.profiles.active=dev"
```

Expected backend signals in logs:
- `Tomcat initialized with port 8080`
- `HikariPool-1 - Start completed`
- MariaDB version detected (12.2.2)

Quick check:

```powershell
curl http://localhost:8080/swagger-ui/index.html -UseBasicParsing -TimeoutSec 3
```

Expected: HTTP `200`.

## 4) Start frontend (Angular)

Project path:
`c:\Users\DELL\Desktop\entrega_rocher\rocher-auscultacion-frontend-main\rocher-auscultacion-frontend-main`

```powershell
cd "c:\Users\DELL\Desktop\entrega_rocher\rocher-auscultacion-frontend-main\rocher-auscultacion-frontend-main"
npm start
```

Expected output includes:
- `Application bundle generation complete`
- `Local: http://localhost:4200/`

## 5) Open the app

- Frontend: `http://localhost:4200/`
- Backend API/Swagger: `http://localhost:8080/swagger-ui/index.html`

## 6) Known working login

- Email: `rocher.auscultacion@rocher.cloud`
- Password: `SuperUser@123`

## 7) Notes from this run

- OCI Object Storage is optional locally; backend falls back to `local-storage/` when OCI env vars are not set.
- If backend fails with Hibernate dialect/JDBC metadata errors, MariaDB is usually not running/reachable.
- If `gradlew.bat` is "not recognized", you are in the wrong directory.
