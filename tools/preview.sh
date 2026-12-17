#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
javac -d "$tmp" app/src/main/java/io/github/msiciliag/cruzdominica/DominicanCross.java tools/Preview.java
java -Djava.awt.headless=true -cp "$tmp" io.github.msiciliag.cruzdominica.Preview \
    app/src/main/res/drawable-nodpi
