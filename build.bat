@echo off
REM Build and Run Script for Cab Booking System

REM Create bin directory if it doesn't exist
if not exist "bin" mkdir bin

REM Clean previous build
del /Q bin\*.*

REM Set classpath (use PostgreSQL JDBC driver in lib folder)
set CLASSPATH=.;lib\postgresql-42.7.8.jar;bin

REM Compile all Java files
echo Compiling Java files...
javac -d bin src\models\*.java src\dao\*.java src\utils\*.java src\gui\*.java

IF %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!

REM Run the application
echo Starting the application...
java -cp %CLASSPATH% gui.LoginFrame

pause