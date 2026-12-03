#!/bin/sh
set -eu
cd "$(dirname "$0")/.."

VER=${FRIDA_VERSION:-16.7.19}
DEST=app/src/main/jniLibs/arm64-v8a

mkdir -p "$DEST"
curl -fsSL -o /tmp/frida-gadget.so.xz \
  "https://github.com/frida/frida/releases/download/${VER}/frida-gadget-${VER}-android-arm64.so.xz"
xz -dc /tmp/frida-gadget.so.xz > "$DEST/libgadget.so"
cp agent/agent.js "$DEST/libagent.so"

echo "staged:"
ls -l "$DEST"
