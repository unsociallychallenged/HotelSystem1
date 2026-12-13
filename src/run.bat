@echo off
REM Compiles and runs the Hotel Reservation System (Windows)
cd /d "%~dp0src"
javac -cp ".;..\mysql-connector-j-26.10.0.jar" *.java
if errorlevel 1 (
  echo Compile failed. Check that the JDK is installed.
  pause
  exit /b 1
)
java -cp ".;..\mysql-connector-j-26.10.0.jar" Main
pause
