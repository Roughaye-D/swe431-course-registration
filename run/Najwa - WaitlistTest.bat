@echo off
cd /d "%~dp0.."
echo Running WaitlistTest (Najwa)...
echo.
call mvn test -Dtest=WaitlistTest
echo.
pause
