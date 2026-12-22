@echo off
cd /d "%~dp0" || exit /b 1
java -jar TechStore.jar
if errorlevel 1 pause
