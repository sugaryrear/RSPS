@echo off
setlocal
pushd "%~dp0" || exit /b 1
set "JAVA_HOME=C:\Program Files\Java\OpenJDK17\jdk-17.0.18+8"

powershell.exe -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 43594 -State Listen -ErrorAction SilentlyContinue) { exit 1 }"
if errorlevel 1 (
    echo Port 43594 is already in use. Stop the running server first.
    popd
    pause
    exit /b 1
)

echo Compiling changed server files and starting the configured world...
call gradlew.bat run --no-daemon --max-workers=2 "-Dorg.gradle.jvmargs=-Xms128m -Xmx1024m -Dfile.encoding=UTF-8 --add-opens=java.base/jdk.internal.misc=ALL-UNNAMED -Dio.netty.tryReflectionSetAccessible=true"
set "RESULT=%ERRORLEVEL%"
popd
if not "%RESULT%"=="0" pause
exit /b %RESULT%
