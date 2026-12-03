@echo off
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"
if not exist "out" mkdir "out"

rem javac @argfiles treat backslash as an escape, so normalize Windows paths.
set "SOURCE_LIST=%TEMP%\eventplanner_sources_%RANDOM%_%RANDOM%.txt"
>"%SOURCE_LIST%" (
    for /r "%CD%\src\main\java" %%F in (*.java) do (
        set "SOURCE=%%~fF"
        set "SOURCE=!SOURCE:\=/!"
        echo "!SOURCE!"
    )
)

javac -encoding UTF-8 -d "out" @"%SOURCE_LIST%"
set "RESULT=%ERRORLEVEL%"
del "%SOURCE_LIST%" 2>nul
if not "%RESULT%"=="0" (
    echo Compilation failed. See Java errors above.
    exit /b %RESULT%
)
echo Compiled successfully.
