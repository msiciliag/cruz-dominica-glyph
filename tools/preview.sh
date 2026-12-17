#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -r "$tmp"' EXIT
src=app/src/main/java/io/github/msiciliag/cruzdominica
javac -d "$tmp" "$src/DominicanCross.java" "$src/Matrix.java" "$src/CrossClock.java" \
    "$src/Dream.java" "$src/PixelFire.java" "$src/Embers.java" tools/Preview.java
java -Djava.awt.headless=true -cp "$tmp" io.github.msiciliag.cruzdominica.Preview \
    app/src/main/res/drawable-nodpi "$@"
