@rem Gradle startup script for Windows
@echo off
setlocal

set APP_HOME=%~dp0
set CLASSPATH=%APP_HOME%gradle\wrapper\gradle-wrapper.jar

if exist "%CLASSPATH%" (
    java -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
    exit /b %ERRORLEVEL%
)

where gradle >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    gradle %*
    exit /b %ERRORLEVEL%
)

echo Error: gradle-wrapper.jar is missing and gradle is not installed on PATH. 1>&2
echo Run "gradle wrapper --gradle-version 8.9" or use GitHub Actions (.github/workflows/android-build.yml). 1>&2
exit /b 1
