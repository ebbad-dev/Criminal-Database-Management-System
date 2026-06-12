@echo off
title CDMS Criminal Database
cd /d "%~dp0"
echo Starting Criminal Database Management System...
echo.
powershell.exe -ExecutionPolicy Bypass -File "%~dp0run.ps1"
set EXITCODE=%ERRORLEVEL%
if not "%EXITCODE%"=="0" (
    echo.
    echo CDMS did not start successfully. Error code: %EXITCODE%
    echo Keep this window open and read the error above.
    pause
)
