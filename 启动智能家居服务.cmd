@echo off
setlocal
cd /d "%~dp0"
set "JAVA=java"
if exist "%JAVA_HOME%\bin\java.exe" set "JAVA=%JAVA_HOME%\bin\java.exe"
"%JAVA%" -version || goto missing
"%JAVA%" -Dfile.encoding=UTF-8 -jar "target\smarthome-ws-0.0.1-SNAPSHOT.jar" --server.address=127.0.0.1
pause
exit /b
:missing
echo Please install JDK 17 or 21 and set JAVA_HOME or PATH.
pause