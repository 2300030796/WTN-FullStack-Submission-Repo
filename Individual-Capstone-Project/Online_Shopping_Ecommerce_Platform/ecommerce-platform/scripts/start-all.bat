@echo off
echo Launching NovaKart E-Commerce Platform...
start "NovaKart Backend" cmd /k "%~dp0start-backend.bat"
timeout /t 8 /nobreak >nul
start "NovaKart Frontend" cmd /k "%~dp0start-frontend.bat"
echo Both services are starting!
echo Frontend: http://localhost:5173
echo Backend API: http://localhost:8080
echo Swagger UI: http://localhost:8080/swagger-ui.html
