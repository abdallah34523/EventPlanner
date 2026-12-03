@echo off
setlocal
cd /d "%~dp0"
if not exist "out\eventplanner\client\ClientMain.class" (
  call compile.bat
  if errorlevel 1 (pause & exit /b 1)
)
echo Connecting Client to localhost:5555...
java -cp out eventplanner.client.ClientMain localhost 5555
if errorlevel 1 pause
