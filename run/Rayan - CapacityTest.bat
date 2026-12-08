@echo off
cd /d "%~dp0.."
echo Running CapacityTest (Rayan)...
echo.
call mvn test -Dtest=CapacityTest
echo.
pause
