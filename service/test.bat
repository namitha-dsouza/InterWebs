@echo off
REM ======================================================================
REM  InterWebs service - run the JUnit tests (task B10) - Windows
REM  Does exactly the same as test.sh.
REM
REM  Run from the service folder:   test.bat
REM
REM  First run: downloads the JUnit console jar (about 2 MB) into lib\.
REM  No internet? Download it by hand - see "Unit tests" in README.md.
REM ======================================================================

cd /d "%~dp0"

set JUNIT_VERSION=1.10.2
set JAR=lib\junit-platform-console-standalone-%JUNIT_VERSION%.jar
set URL=https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/%JUNIT_VERSION%/junit-platform-console-standalone-%JUNIT_VERSION%.jar

if not exist "%JAR%" (
    echo Downloading JUnit %JUNIT_VERSION%...
    if not exist lib mkdir lib
    curl -fL -o "%JAR%" "%URL%"
    if errorlevel 1 (
        if exist "%JAR%" del "%JAR%"
        echo.
        echo Could not download JUnit. Download this file by hand:
        echo   %URL%
        echo and save it as %JAR%
        exit /b 1
    )
)

echo Compiling source and tests...
if exist out-test rmdir /s /q out-test
mkdir out-test
dir /s /b src\*.java test\*.java > sources-test.txt
javac -encoding UTF-8 -cp "%JAR%" -d out-test @sources-test.txt
if errorlevel 1 (
    del sources-test.txt
    echo.
    echo COMPILE FAILED - see the errors above.
    exit /b 1
)
del sources-test.txt

echo Running tests...
java -jar "%JAR%" execute --class-path out-test --scan-class-path --disable-banner --details=tree --disable-ansi-colors
exit /b %errorlevel%
