@echo off
cd /d "%~dp0.."
echo Running EligibilityTest (Elif)...
echo.
call mvn test -Dtest=EligibilityTest
echo.
pause
