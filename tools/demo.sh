#!/bin/sh
# Requires the JDK and ffmpeg. Regenerate the README from the actual LED renderer.
set -eu
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -r "$tmp"' EXIT
./tools/preview.sh "$tmp"
mkdir -p docs
cp "$tmp/clock.png" docs/clock.png
ffmpeg -v error -y -framerate 25/2 -i "$tmp/scene%d.png" \
    -filter_complex 'scale=320:320:flags=area,split[a][b];[a]palettegen[p];[b][p]paletteuse=dither=none' \
    -loop 0 -final_delay 90 docs/sueno.gif
