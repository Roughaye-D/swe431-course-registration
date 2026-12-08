@echo off
cd /d "%~dp0.."
echo Running WithdrawalTest (Tabarak)...
echo.
call mvn test -Dtest=WithdrawalTest
echo.
pause
