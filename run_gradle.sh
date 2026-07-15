#!/bin/bash

set -euo pipefail

if [[ -z "${JAVA_HOME:-}" ]]; then
    if command -v brew >/dev/null 2>&1 && brew_prefix="$(brew --prefix openjdk@17 2>/dev/null)"; then
        JAVA_HOME="$brew_prefix/libexec/openjdk.jdk/Contents/Home"
    elif [[ "$(uname -s)" == "Darwin" ]] && [[ -x /usr/libexec/java_home ]] &&
        detected_java_home="$(/usr/libexec/java_home -v 17 2>/dev/null)"; then
        JAVA_HOME="$detected_java_home"
    else
        java_path="$(command -v java || true)"
        [[ -n "$java_path" ]] || { echo "JDK 17 is required" >&2; exit 1; }
        JAVA_HOME="$(cd "$(dirname "$java_path")/.." && pwd)"
    fi
fi

if [[ -z "${ANDROID_HOME:-}" ]]; then
    if [[ "$(uname -s)" == "Darwin" ]]; then
        ANDROID_HOME="$HOME/Library/Android/sdk"
    else
        ANDROID_HOME="$HOME/Android/Sdk"
    fi
fi

export JAVA_HOME ANDROID_HOME
export GRADLE_USER_HOME="${GRADLE_USER_HOME:-$PWD/.gradle}"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"

exec ./gradlew "$@"
