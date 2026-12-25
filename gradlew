#!/bin/sh

##############################################################################
# Gradle start up script for POSIX generated wrapper bootstrap
##############################################################################

set -e

APP_HOME=$(cd -P -- "$(dirname -- "$0")" && pwd -P)
CLASSPATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

if [ -f "$CLASSPATH" ]; then
    exec java -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
fi

# Fallback when gradle-wrapper.jar has not been generated yet in a fresh repo
if command -v gradle >/dev/null 2>&1; then
    exec gradle "$@"
fi

echo "Error: gradle-wrapper.jar is missing and 'gradle' is not installed on PATH." >&2
echo "Run 'gradle wrapper --gradle-version 8.9' or use GitHub Actions (.github/workflows/android-build.yml)." >&2
exit 1
