@echo off
title NEXUS Launcher
echo ===================================================
echo Starting NEXUS Platform (Frontend + Backend)
echo ===================================================

echo [1/2] Starting Backend in new window...
start "NEXUS Backend (:8081)" cmd /k "cd /d "%~dp0backend" && set SPRING_PROFILES_ACTIVE=dev && mvnw.cmd spring-boot:run"

echo [2/2] Starting Frontend in new window...
start "NEXUS Frontend (:3001)" cmd /k "cd /d "%~dp0frontend" && npm run dev"

echo.
echo ===================================================
echo NEXUS services are launching!
echo Frontend: http://localhost:3001
echo Backend API / Swagger: http://localhost:8081/swagger-ui/index.html
echo ===================================================
timeout /t 5
