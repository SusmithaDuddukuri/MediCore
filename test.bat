@echo off
cd /d "%~dp0"
java -Xmx2g tools\Build.java || exit /b 1
java -cp out\main;out\test com.medicore.AllTests
