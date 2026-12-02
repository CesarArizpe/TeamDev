@echo off
setlocal
cd /d "%~dp0"

REM Update this path if JavaFX SDK 27 is installed elsewhere.
set "JAVAFX_LIB=C:\Users\Cesar\javafx-sdk-27\lib"
set "JAVAFX_BIN=C:\Users\Cesar\javafx-sdk-27\bin"

if not exist out mkdir out
dir /s /b src\*.java > sources.txt

javac --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.media -d out @sources.txt
if errorlevel 1 (
    echo Compilation failed. Check the JavaFX SDK path and source errors above.
    pause
    exit /b 1
)

java --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.media --enable-native-access=javafx.graphics -Djava.library.path="%JAVAFX_BIN%" -cp out ChessTester
pause
endlocal
