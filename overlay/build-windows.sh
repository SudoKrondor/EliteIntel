#!/usr/bin/env bash
# Cross-builds the Windows HUD overlay on a Linux box and drops it, with the
# DLLs it needs, into distribution/overlays/ so the installer picks it up the
# same way it picks up the TTS/STT models.
#
#   ./overlay/build-windows.sh
#
# OVERLAY_OUT_DIR sends the output to another folder instead. CI uses it, so
# that what it packages is only what this build made (.github/workflows/overlay.yml).
#
# Requires podman (or docker) and network access the first time, to build the
# Fedora/mingw image. Podman needs no root; docker needs its group or sudo.
# Debian and Ubuntu ship no mingw cairo/pango, which is why this goes through a
# container rather than plain apt packages.
set -euo pipefail

cd "$(dirname "$0")/.."
ROOT="$PWD"
OUT="${OVERLAY_OUT_DIR:-$ROOT/distribution/overlays}"
IMAGE="elite-intel-overlay-mingw"

RUNNER=""
if command -v podman >/dev/null 2>&1; then
  RUNNER=podman
elif command -v docker >/dev/null 2>&1; then
  RUNNER=docker
else
  echo "error: neither podman nor docker found" >&2
  exit 1
fi

# A docker install where the user is not in the docker group fails with a
# permission error on the socket rather than anything descriptive.
if ! $RUNNER info >/dev/null 2>&1; then
  echo "error: cannot talk to the $RUNNER daemon." >&2
  echo "  try:  sudo usermod -aG docker \$USER   (then log out and back in)" >&2
  echo "  or:   sudo $RUNNER ..." >&2
  exit 1
fi

echo "==> building image ($RUNNER)"
$RUNNER build -q -t "$IMAGE" -f overlay/Dockerfile.mingw overlay/

echo "==> cross-compiling"
mkdir -p "$OUT"
OUT="$(cd "$OUT" && pwd)"
# Under sudo, id -u is 0 and the build output would land root-owned in the
# working tree. Fall back to the invoking user's ids so the files stay yours.
BUILD_UID="${SUDO_UID:-$(id -u)}"
BUILD_GID="${SUDO_GID:-$(id -g)}"
# Rootless podman maps the ids inside the container to subordinate ids, which
# may not write to this tree, so the build used to need sudo. keep-id makes the
# user inside the container the one who ran the script.
USERNS=()
if [ "$RUNNER" = podman ] && [ "$(podman info --format '{{.Host.Security.Rootless}}')" = true ]; then
  USERNS=(--userns=keep-id)
fi
$RUNNER run --rm ${USERNS[@]+"${USERNS[@]}"} \
  -v "$ROOT:/src:z" \
  -v "$OUT:/out:z" \
  -u "$BUILD_UID:$BUILD_GID" \
  "$IMAGE" \
  bash -c '
    # NO APOSTROPHES anywhere below, not even in a comment: this whole block is
    # one single-quoted argument, so the first one ends it and the rest of the
    # script runs on the host instead of in the container.
    set -euo pipefail
    cd /src/overlay
    PKG=/usr/bin/x86_64-w64-mingw32-pkg-config
    CC=x86_64-w64-mingw32-gcc
    DEPS="cairo pangocairo"

    $CC -O2 -Wall -Wextra -std=c11 -isystem third_party/openvr $($PKG --cflags $DEPS) \
        -o /out/elite-intel-overlay.exe \
        src/main.c src/hud_model.c src/hud_render.c src/hud_tilt.c src/hud_place.c src/stdin_pump.c \
        src/platform_openvr.c src/platform_win32.c \
        $($PKG --libs $DEPS) -lgdi32 -luser32 -lm -mwindows

    # Copy the mingw DLLs the binary actually imports, following transitive
    # imports, so the folder is self-contained on a machine with no MSYS2.
    SYSROOT=/usr/x86_64-w64-mingw32/sys-root/mingw/bin
    copied=""
    queue=$(objdump -p /out/elite-intel-overlay.exe \
            | awk "/DLL Name:/ {print \$3}")
    while [ -n "$queue" ]; do
      next=""
      for dll in $queue; do
        case " $copied " in *" $dll "*) continue;; esac
        if [ -f "$SYSROOT/$dll" ]; then
          # Always replaced, never cp -u: the DLLs in the image carry the date
          # Fedora built them, older than any copy already here, so -u kept the
          # old DLL beside an .exe built against a newer one.
          cp -f "$SYSROOT/$dll" /out/
          copied="$copied $dll"
          next="$next $(objdump -p "$SYSROOT/$dll" | awk "/DLL Name:/ {print \$3}")"
        fi
      done
      queue="$next"
    done
    echo "bundled DLLs:$copied"

    # Fedora ships these DLLs unstripped - libstdc++ alone is ~26 MB of debug
    # symbols. They are shipped to every user, in the installer and in every
    # auto-update ZIP, so strip them. Nothing debuggable is lost: this is a
    # third-party runtime we do not step through.
    #
    # Only the DLLs copied above, never *.dll: openvr_api.dll is an MSVC-built
    # binary from Valve, checked in rather than produced here, and running the
    # mingw stripper over it risks breaking a file this build did not make.
    cd /out
    x86_64-w64-mingw32-strip --strip-unneeded $copied elite-intel-overlay.exe 2>/dev/null || true
    echo "stripped; overlay payload now $(du -sh . | cut -f1)"
  '

echo "==> done"
ls -la "$OUT"
