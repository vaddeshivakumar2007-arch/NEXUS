@echo off
title NEXUS - Spring Boot Defense Backend
echo ===================================================
echo Starting NEXUS Backend (Dev Profile - H2 In-Memory)
echo ===================================================
cd /d "%~dp0backend"
set SPRING_PROFILES_ACTIVE=dev
call mvnw.cmd spring-boot:run
pause
