@echo off
setlocal

:: Fixed JavaFX SDK lib path provided by user
set "JAVAFX_SDK=C:\javagame\openjfx-17.0.17_windows-x64_bin-sdk\javafx-sdk-17.0.17\lib"

if not exist "%JAVAFX_SDK%" (
    echo JavaFX SDK lib folder not found at %JAVAFX_SDK%
    echo Update JAVAFX_SDK in this script if you moved the SDK.
    exit /b 1
)

:: Compile
javac --module-path "%JAVAFX_SDK%" --add-modules javafx.controls Main.java
if errorlevel 1 (
    echo Compile failed.
    exit /b 1
)

:: Run
java --module-path "%JAVAFX_SDK%" --add-modules javafx.controls Main
