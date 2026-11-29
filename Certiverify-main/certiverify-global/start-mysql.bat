@echo off
docker compose up -d mysql
if errorlevel 1 echo Failed to start MySQL. Make sure Docker Desktop is running.
pause
