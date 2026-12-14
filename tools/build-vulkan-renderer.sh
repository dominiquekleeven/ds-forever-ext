#!/usr/bin/env bash
# Build app/src/modern/jniLibs/arm64-v8a/libvulkan_renderer.so from the native source.
# Keep LF line endings.
#
# The repo does not track two native dependencies that app/src/main/cpp/CMakeLists.txt
# needs. This script fetches them at pinned commits into the ignored .deps/ tree.
#
# Use: tools/build-vulkan-renderer.sh
# Install the result into the modern jniLibs with: --install
set -euo pipefail

REPO_DIR="$(cd "$(dirname "$0")/.." && pwd)"
CPP_DIR="$REPO_DIR/app/src/main/cpp"
DEPS_DIR="$REPO_DIR/.deps/native"
STAGE_DIR="$DEPS_DIR/build/vulkan-renderer"
SRC_DIR="$STAGE_DIR/src"
NDK_VERSION="27.2.12479018"
SDK_DIR="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/.local/android-sdk}}"
NDK_DIR="${ANDROID_NDK_HOME:-$SDK_DIR/ndk/$NDK_VERSION}"
OUT_SO="$REPO_DIR/app/src/modern/jniLibs/arm64-v8a/libvulkan_renderer.so"

ADRENOTOOLS_REPO="https://github.com/bylaws/libadrenotools"
ADRENOTOOLS_SHA="8fae8ce254dfc1344527e05301e43f37dea2df80"
LINKERNSBYPASS_REPO="https://github.com/bylaws/liblinkernsbypass"
LINKERNSBYPASS_SHA="aa3975893d83ef1bc84c321ec60c65fbf1287887"
DXBC_REPO="https://github.com/GameNative/dxbc"
DXBC_SHA="78ab59a8aaeb43cd1b0a5e91ba86722433a10b78"
GLSLANG_URL="https://github.com/KhronosGroup/glslang/releases/download/16.7.0/glslang-16.7.0-linux-x86_64-release.tar.gz"
GLSLANG_SHA256="d0b5b4e5c49555481787cbe609dc1852e5b3c2c077d2ff2c1c1286f2d8697b9c"

if [ ! -f "$NDK_DIR/build/cmake/android.toolchain.cmake" ]; then
    echo "error: NDK $NDK_VERSION not found at $NDK_DIR" >&2
    echo "set ANDROID_NDK_HOME to an installed NDK" >&2
    exit 1
fi

fetch_git() {
    local url="$1" sha="$2" dest="$3"
    if [ ! -d "$dest/.git" ]; then
        if [ -e "$dest" ]; then
            echo "error: dependency path exists without Git metadata: $dest" >&2
            exit 1
        fi
        git clone --quiet "$url" "$dest"
        git -C "$dest" checkout --quiet --detach "$sha"
    fi
    if [ "$(git -C "$dest" rev-parse HEAD)" != "$sha" ]; then
        echo "error: dependency revision does not match the pin: $dest" >&2
        exit 1
    fi
}

mkdir -p "$DEPS_DIR"
fetch_git "$ADRENOTOOLS_REPO" "$ADRENOTOOLS_SHA" "$DEPS_DIR/libadrenotools"
fetch_git "$LINKERNSBYPASS_REPO" "$LINKERNSBYPASS_SHA" "$DEPS_DIR/liblinkernsbypass"
fetch_git "$DXBC_REPO" "$DXBC_SHA" "$DEPS_DIR/dxbc"

# adrenotools keeps linkernsbypass as a submodule. Point it at the pinned clone.
rm -rf "$DEPS_DIR/libadrenotools/lib/linkernsbypass"
ln -s ../../liblinkernsbypass "$DEPS_DIR/libadrenotools/lib/linkernsbypass"

if [ ! -x "$DEPS_DIR/glslang/bin/glslangValidator" ]; then
    rm -rf "$DEPS_DIR/glslang"
    mkdir -p "$DEPS_DIR/glslang"
    curl -fsSL --retry 3 -o "$DEPS_DIR/glslang/glslang.tar.gz" "$GLSLANG_URL"
    echo "$GLSLANG_SHA256  $DEPS_DIR/glslang/glslang.tar.gz" | sha256sum -c -
    tar -xzf "$DEPS_DIR/glslang/glslang.tar.gz" -C "$DEPS_DIR/glslang"
    rm -f "$DEPS_DIR/glslang/glslang.tar.gz"
fi

# Build out of tree. Copy the source so no tracked file changes.
rm -rf "$SRC_DIR"
mkdir -p "$SRC_DIR"
cp -a "$CPP_DIR/." "$SRC_DIR/"
mkdir -p "$SRC_DIR/extras" "$SRC_DIR/lsfg-vk-android/thirdparty"
rm -rf "$SRC_DIR/extras/adrenotools"
ln -s "$DEPS_DIR/libadrenotools" "$SRC_DIR/extras/adrenotools"
ln -s "$DEPS_DIR/dxbc" "$SRC_DIR/lsfg-vk-android/thirdparty/dxbc"

# The tracked CMakeLists.txt also declares a "winlator" target that uses sources
# this repo does not have. Remove that block for the renderer-only build.
python3 - "$SRC_DIR/CMakeLists.txt" <<'PY'
import sys
path = sys.argv[1]
text = open(path).read()
start = text.index("add_library(winlator SHARED")
end = text.index("target_link_options(winlator PRIVATE -Wl,-z,max-page-size=16384)")
end = text.index("\n", end) + 1
open(path, "w").write(text[:start] + text[end:])
PY

export PATH="$DEPS_DIR/glslang/bin:$PATH"
cmake -G Ninja -S "$SRC_DIR" -B "$STAGE_DIR/out" \
    -DCMAKE_TOOLCHAIN_FILE="$NDK_DIR/build/cmake/android.toolchain.cmake" \
    -DANDROID_ABI=arm64-v8a \
    -DANDROID_PLATFORM=android-33 \
    -DCMAKE_BUILD_TYPE=Release
cmake --build "$STAGE_DIR/out" --target vulkan_renderer

BUILT="$STAGE_DIR/out/libvulkan_renderer.so"
if [ "${1:-}" = "--install" ]; then
    cp "$BUILT" "$OUT_SO"
    echo "installed $OUT_SO"
else
    echo "built $BUILT"
    echo "run again with --install to copy it into app/src/modern/jniLibs/arm64-v8a/"
fi
sha256sum "$BUILT"
