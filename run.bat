@echo off
cd /d "%~dp0"
if not exist out\main\com\medicore\App.class java -Xmx2g tools\Build.java || exit /b 1
java -cp out\main com.medicore.App
