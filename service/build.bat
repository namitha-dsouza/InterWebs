@echo off
REM ======================================================================
REM  InterWebs service - build script for Windows (task B8)
REM
REM  1. Compiles every .java file in src into out\
REM  2. Packs the shared code into dist\interwebs-shared.jar
REM
REM  The shared jar holds only the packages the mobile and web apps need:
REM    interwebs.dto         - UserDto, PostDto, FeedDto
REM    interwebs.validation  - PostValidator (same 250-character rule everywhere)
REM  Both packages use only java.* classes, so the jar needs nothing else.
REM
REM  Run from the service folder:   build.bat
REM ======================================================================

cd /d "%~dp0"

echo Cleaning old build...
if exist out rmdir /s /q out
if exist dist rmdir /s /q dist
mkdir out
mkdir dist

echo Compiling...
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 (
    del sources.txt
    echo.
    echo BUILD FAILED - see the errors above.
    exit /b 1
)
del sources.txt

echo Packing dist\interwebs-shared.jar...
jar --create --file dist\interwebs-shared.jar -C out interwebs\dto -C out interwebs\validation
if errorlevel 1 (
    echo.
    echo BUILD FAILED - could not create the jar.
    exit /b 1
)

echo.
echo Build OK
echo   Service classes: out\
echo   Shared jar:      dist\interwebs-shared.jar
