#!/bin/zsh
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -d out $(find src/main/java -name '*.java')
java -cp out br.com.pratiqueanhembi.Main
