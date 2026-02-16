@echo off
echo Starting AlperenBooks Application...
echo.

REM Set JAVA_HOME
set JAVA_HOME=C:\Program Files\Java\jdk-24

REM Start the application
call mvnw.cmd spring-boot:run

echo.
echo Application started! Opening browser...
timeout /t 3 /nobreak >nul
start http://localhost:8086

pause
