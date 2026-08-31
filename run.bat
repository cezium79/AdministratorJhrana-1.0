@echo off
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.12
set PATH=%JAVA_HOME%\bin;%PATH%

echo Starting application...
start javaw -jar target\jhrana-0.0.1-SNAPSHOT.jar

echo Waiting for server to start...
timeout /t 10 /nobreak >nul

echo Opening browser...
start msedge http://localhost:8080

exit