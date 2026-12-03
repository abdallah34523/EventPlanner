@echo off
setlocal
cd /d "%~dp0"
if not exist "out\server\ServerMain.class" (
  call compile.bat
  if errorlevel 1 (pause & exit /b 1)
)
echo Starting EventPlannerServer on port 5555...
echo Keep this terminal open while testing.
java -cp "out;lib/*" server.ServerMain
pause
