@echo off
title NovaKart Frontend Server (Port 5173)
echo Starting NovaKart React Frontend...
cd /d "%~dp0..\frontend"
if not exist node_modules (
    echo Installing npm dependencies...
    call npm install
)
call npm run dev
pause
