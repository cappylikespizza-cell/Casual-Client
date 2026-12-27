@echo off
call gradlew.bat build --no-daemon
if errorlevel 1 exit /b %errorlevel%
echo.
echo Built jars:
dir /b build\libs\*.jar
pause
