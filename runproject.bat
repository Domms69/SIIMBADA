@echo off
title SIMBADA PANGAN - Running...
color 0A

echo.
echo ========================================
echo    SIMBADA PANGAN - Local Runner
echo ========================================
echo.

cd /d "%~dp0"

REM Set Maven path
set "MAVEN_HOME=C:\Users\Mas Ajid\Downloads\apache-maven-3.9.15-bin\apache-maven-3.9.15"
set "PATH=%MAVEN_HOME%\bin;%PATH%"

echo [1/3] Checking Maven installation...
call mvn --version >nul 2>&1
if %errorlevel% neq 0 (
    color 0C
    echo.
    echo ERROR: Maven tidak ditemukan!
    echo Pastikan Maven terinstall di:
    echo   %MAVEN_HOME%
    echo.
    pause
    exit /b 1
)
echo [OK] Maven ditemukan.
echo.

echo [2/3] Starting Spring Boot application...
echo.
echo ========================================
echo  Aplikasi akan tersedia di:
echo    Frontend:   http://localhost:8081
echo    API:        http://localhost:8081/api/v1
echo    H2 Console: http://localhost:8081/h2-console
echo.
echo  Default Login:
echo    admin   / admin123
echo    petugas / petugas123
echo.
echo  Buka browser otomatis setelah server siap.
echo  Tekan Ctrl+C untuk menghentikan.
echo ========================================
echo.

REM Start Spring Boot di background
start "SIMBADA-PANGAN-SERVER" cmd /c "mvn spring-boot:run "-Dspring-boot.run.profiles=default""

REM Tunggu server siap dengan mengecek port 8081 via PowerShell
echo [3/3] Menunggu server siap di http://localhost:8081 ...
:WAIT_LOOP
timeout /t 4 /nobreak >nul
powershell -Command "try { $r = Invoke-WebRequest -Uri 'http://localhost:8081/login.html' -UseBasicParsing -TimeoutSec 3; exit 0 } catch { exit 1 }" >nul 2>&1
if errorlevel 1 (
    echo Server belum siap, menunggu 4 detik...
    goto WAIT_LOOP
)

echo.
echo [OK] Server siap! Membuka browser...
start http://localhost:8081/

echo.
echo ========================================
echo  Server sedang berjalan.
echo  Jendela ini bisa diminimalkan.
echo  Tekan SEMBARANG TOMBOL untuk
echo  menghentikan server secara aman.
echo ========================================
pause >nul

echo.
echo Menghentikan server...
taskkill /fi "WINDOWTITLE eq SIMBADA-PANGAN-SERVER*" /f >nul 2>&1
echo.
echo ========================================
echo  Aplikasi telah berhenti.
echo ========================================
echo.
pause
