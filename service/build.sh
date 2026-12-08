#!/bin/sh
# ======================================================================
#  InterWebs service - build script for Mac/Linux (task B8)
#  Does exactly the same as build.bat - see that file for the details.
#
#  Run from the service folder:   sh build.sh
# ======================================================================

cd "$(dirname "$0")" || exit 1

echo "Cleaning old build..."
rm -rf out dist
mkdir out dist

echo "Compiling..."
find src -name "*.java" > sources.txt
if ! javac -d out @sources.txt; then
    rm -f sources.txt
    echo
    echo "BUILD FAILED - see the errors above."
    exit 1
fi
rm -f sources.txt

echo "Packing dist/interwebs-shared.jar..."
if ! jar --create --file dist/interwebs-shared.jar -C out interwebs/dto -C out interwebs/validation; then
    echo
    echo "BUILD FAILED - could not create the jar."
    exit 1
fi

echo
echo "Build OK"
echo "  Service classes: out/"
echo "  Shared jar:      dist/interwebs-shared.jar"
