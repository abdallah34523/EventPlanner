@echo off
setlocal
cd /d "%~dp0"
if not exist "out\eventplanner\client\DemoClientMain.class" (
  call compile.bat
  if errorlevel 1 (pause & exit /b 1)
)
java -cp out eventplanner.client.DemoClientMain
if errorlevel 1 pause
