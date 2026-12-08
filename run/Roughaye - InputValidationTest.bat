@echo off
cd /d "%~dp0.."
echo Running InputValidationTest (Roughaye)...
echo.
call mvn test -Dtest=InputValidationTest
echo.
pause
