@echo off
echo Stopping application on port 8080...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080 ^| findstr LISTENING') do (
    taskkill /PID %%a /F 2>nul
)
echo Done.
echo Application stopped.
echo You can close the browser tab manually.
pause