@echo off
title ClimatePet Application Runner
echo ====================================================
echo Forcefully stopping any existing server instances...
C:\Windows\System32\taskkill.exe /F /IM java.exe
echo ====================================================
echo Starting ClimatePet Spring Boot Application...
echo Setting JAVA_HOME to JDK 19...
echo ====================================================
set JAVA_HOME=C:\Program Files\Java\jdk-19
call gradlew.bat --stop
call gradlew.bat bootRun
pause
