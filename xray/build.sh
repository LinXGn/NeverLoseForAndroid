#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
ndk="${ANDROID_HOME:?}/ndk/25.0.8775105"
export GOOS=android CGO_ENABLED=1
if [ "$#" -eq 0 ]; then set -- arm64-v8a armeabi-v7a x86_64; fi
for abi in "$@"; do
    case "$abi" in
        arm64-v8a) export GOARCH=arm64; triple=aarch64-linux-android ;;
        armeabi-v7a) export GOARCH=arm GOARM=7; triple=armv7a-linux-androideabi ;;
        x86_64) export GOARCH=amd64; triple=x86_64-linux-android ;;
        *) exit 2 ;;
    esac
    export CC="$ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/${triple}24-clang"
    out="../app/libs/xray/$abi"
    mkdir -p "$out"
    echo "Building Xray for $abi"
    go build -mod=readonly -buildmode=c-shared -trimpath -ldflags='-s -w -extldflags=-Wl,-z,max-page-size=16384' -o "$out/libnlxray.so" .
    rm -f "$out/libnlxray.h"
done
