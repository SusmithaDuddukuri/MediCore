#!/usr/bin/env sh
set -e
cd "$(dirname "$0")"
[ -f out/main/com/medicore/App.class ] || java -Xmx2g tools/Build.java
exec java -cp out/main com.medicore.App
