#!/bin/sh
set -eu

sdk_root="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [ -z "$sdk_root" ]; then
    echo "ANDROID_HOME or ANDROID_SDK_ROOT must point to the Android SDK." >&2
    exit 1
fi

sdk_manager="$(command -v sdkmanager || true)"
if [ -z "$sdk_manager" ]; then
    for candidate in "$sdk_root/cmdline-tools/latest/bin/sdkmanager" "$sdk_root/tools/bin/sdkmanager"; do
        if [ -x "$candidate" ]; then
            sdk_manager="$candidate"
            break
        fi
    done
fi
if [ -z "$sdk_manager" ]; then
    echo "Android SDK command-line tools (sdkmanager) are required." >&2
    exit 1
fi

yes | "$sdk_manager" --sdk_root="$sdk_root" --licenses >/dev/null
"$sdk_manager" --sdk_root="$sdk_root" "platforms;android-36" "build-tools;35.0.0"

if [ ! -f "$sdk_root/platforms/android-36/android.jar" ]; then
    echo "Android SDK Platform 36 was not installed." >&2
    exit 1
fi
if [ ! -f "$sdk_root/build-tools/35.0.0/source.properties" ]; then
    echo "Android SDK Build Tools 35.0.0 were not installed." >&2
    exit 1
fi
