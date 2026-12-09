#!/bin/sh
# ======================================================================
#  InterWebs service - run the JUnit tests (task B10) - Mac/Linux
#  Does exactly the same as test.bat.
#
#  Run from the service folder:   sh test.sh
#
#  First run: downloads the JUnit console jar (about 2 MB) into lib/.
#  No internet? Download it by hand - see "Unit tests" in README.md.
# ======================================================================

cd "$(dirname "$0")" || exit 1

JUNIT_VERSION=1.10.2
JAR="lib/junit-platform-console-standalone-$JUNIT_VERSION.jar"
URL="https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/$JUNIT_VERSION/junit-platform-console-standalone-$JUNIT_VERSION.jar"

if [ ! -f "$JAR" ]; then
    echo "Downloading JUnit $JUNIT_VERSION..."
    mkdir -p lib
    if command -v curl >/dev/null 2>&1; then
        curl -fL -o "$JAR" "$URL" || rm -f "$JAR"
    elif command -v wget >/dev/null 2>&1; then
        wget -O "$JAR" "$URL" || rm -f "$JAR"
    fi
    if [ ! -f "$JAR" ]; then
        echo
        echo "Could not download JUnit. Download this file by hand:"
        echo "  $URL"
        echo "and save it as $JAR"
        exit 1
    fi
fi

echo "Compiling source and tests..."
rm -rf out-test
mkdir out-test
find src test -name "*.java" > sources-test.txt
if ! javac -encoding UTF-8 -cp "$JAR" -d out-test @sources-test.txt; then
    rm -f sources-test.txt
    echo
    echo "COMPILE FAILED - see the errors above."
    exit 1
fi
rm -f sources-test.txt

echo "Running tests..."
java -jar "$JAR" execute --class-path out-test --scan-class-path \
     --disable-banner --details=tree
