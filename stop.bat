@echo off
title Detener Sistema Biometrico
color 0C
cls

echo Deteniendo todos los servicios...
echo.

taskkill /FI "WINDOWTITLE eq NativeService*" /F >nul 2>&1
echo [OK] NativeService detenido

taskkill /FI "WINDOWTITLE eq FastAPI*" /F >nul 2>&1
echo [OK] FastAPI detenido

taskkill /FI "WINDOWTITLE eq Javalin*" /F >nul 2>&1
echo [OK] Javalin detenido

echo.
echo Todos los servicios detenidos.
pause