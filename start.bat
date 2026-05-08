@echo off
title Sistema Biometrico POC
color 0A
cls

echo ================================================
echo   SISTEMA DE VOTACION BIOMETRICA - POC
echo ================================================
echo.

:: Verificar si se ejecuta como administrador
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo [ERROR] Ejecuta este script como ADMINISTRADOR
    echo Clic derecho sobre el archivo ^> Ejecutar como administrador
    pause
    exit /b
)

:: PASO 1 - Servicio DpHost
echo [1/4] Iniciando servicio DpHost...
net start DpHost >nul 2>&1
if %errorLevel% == 0 (
    echo       OK - DpHost iniciado
) else (
    echo       OK - DpHost ya estaba corriendo
)

:: PASO 2 - NativeService
echo [2/4] Iniciando NativeService en puerto 8765...
start "NativeService - Puerto 8765" /min "C:\biometric-poc\native-service\NativeService\bin\Debug\net48\NativeService.exe"
timeout /t 3 /nobreak >nul
echo       OK - NativeService corriendo

:: PASO 3 - FastAPI
echo [3/4] Iniciando FastAPI en puerto 8000...
start "FastAPI - Puerto 8000" /min cmd /k "cd /d C:\biometric-poc\fastapi-service && venv\Scripts\activate && uvicorn main:app --port 8000"
timeout /t 4 /nobreak >nul
echo       OK - FastAPI corriendo

:: PASO 4 - Javalin
echo [4/5] Iniciando Javalin en puerto 7000...
start "Javalin - Puerto 7000" /min cmd /k "cd /d C:\biometric-poc\backend-java && mvn -q exec:java -Dexec.mainClass=com.biometricpoc.Main"
timeout /t 5 /nobreak >nul
echo       OK - Javalin corriendo

:: PASO 5 - Frontend
echo [5/5] Abriendo Dashboard en el navegador...
timeout /t 2 /nobreak >nul
start "" "C:\biometric-poc\frontend\index.html"

echo.
echo ================================================
echo   TODOS LOS SERVICIOS INICIADOS
echo ================================================
echo.
echo   NativeService : http://localhost:8765
echo   FastAPI       : http://localhost:8000
echo   Javalin       : http://localhost:7000
echo   Frontend      : C:\biometric-poc\frontend\
echo.
echo   Puedes cerrar esta ventana.
echo ================================================
pause