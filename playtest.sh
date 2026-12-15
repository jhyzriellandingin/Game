#!/bin/bash
# Plays the real game engine with an automatic player and prints clear rates per role.
# Usage: ./playtest.sh [runsPerRole]
cd "$(dirname "$0")"
mkdir -p out
javac -d out -sourcepath src $(find src -name '*.java') || exit 1
java -cp out tools.Playtest "${1:-1000}"
