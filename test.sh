#!/usr/bin/env sh
set -e
cd "$(dirname "$0")"
java -Xmx2g tools/Build.java
java -cp out/main:out/test com.medicore.AllTests
