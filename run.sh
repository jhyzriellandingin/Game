#!/bin/bash
# Compiles and starts Dungeon & Dice. Run it from anywhere; it always works from the project folder.
cd "$(dirname "$0")"
mkdir -p out
javac -d out -sourcepath src $(find src -name '*.java') || exit 1
java -cp out Main
