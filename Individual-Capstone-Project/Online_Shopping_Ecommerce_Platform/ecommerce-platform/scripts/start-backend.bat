@echo off
title NovaKart Backend Server (Port 8080)
echo Starting NovaKart Spring Boot Backend...
echo Make sure MySQL is running on localhost:3306 (root/root).
cd /d "%~dp0..\backend"
mvn -pl ecommerce-api-app spring-boot:run
pause
