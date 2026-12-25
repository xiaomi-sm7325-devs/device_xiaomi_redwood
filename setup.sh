#!/bin/bash
#
# Set up redwood with the 7.3 kernel in an Android 17 ROM tree.
#
# Run it from the root of a synced ROM tree:
#   ~/redwood-pixelos-setup/setup.sh
#
# It adds the redwood local manifest, syncs the redwood repos and checks that
# the device tree, the 7.3 kernel prebuilt, the vendor blobs, Dolby and the
# MIUI camera are in place. A path the ROM's own manifest already has is left
# to the ROM, except Dolby and the sm8350 audio and display HALs: those are always ours. The
# release keys aren't touched: put them in vendor/lineage-priv/keys yourself.

set -euo pipefail

HERE=$(cd "$(dirname "$0")" && pwd)
LOCAL=.repo/local_manifests/redwood.xml
# Paths that replace the ROM's project instead of giving way to it
OURS="hardware/dolby hardware/qcom-caf/sm8350/audio hardware/qcom-caf/sm8350/display"

die() { echo "setup: $*" >&2; exit 1; }

[ -d .repo ] && [ -f build/envsetup.sh ] ||
    die "run this from the root of a synced ROM tree"

echo "==> Adding the redwood local manifest"
mkdir -p .repo/local_manifests
cp "$HERE/redwood.xml" "$LOCAL"

rom_name() {
    { grep -rhs "path=\"$1\"" .repo/manifests/ || true; } |
        grep -o 'name="[^"]*"' | head -n 1 | cut -d'"' -f2 || true
}

for path in $(grep -oE 'path="[^"]+"' "$LOCAL" | cut -d'"' -f2); do
    name=$(rom_name "$path")
    [ -n "$name" ] || continue
    if [[ " $OURS " == *" $path "* ]]; then
        # Before our projects and by path: repo reads the file in order, and
        # the ROM keeps the same repo at other platforms' paths
        sed -i "0,/^ *<remote /s||  <remove-project name=\"$name\" path=\"$path\" />\n&|" "$LOCAL"
        echo "    $path: replacing the ROM's $name with ours"
    else
        sed -i "\|path=\"$path\"|d" "$LOCAL"
        echo "    $path comes from the ROM's manifest"
    fi
done

echo "==> Syncing the redwood repos"
paths=$(grep -oE 'path="[^"]+"' "$LOCAL" | cut -d'"' -f2)
# shellcheck disable=SC2086
repo sync -c --no-tags --force-sync -j"$(nproc --all)" $paths

grep -q "redwood-kernel-7.3" device/xiaomi/redwood/BoardConfig.mk ||
    die "device/xiaomi/redwood isn't the 7.3 device tree; check $LOCAL"
[ -f device/xiaomi/redwood-kernel-7.3/Image ] ||
    die "no 7.3 kernel in device/xiaomi/redwood-kernel-7.3"
[ -f vendor/xiaomi/redwood/redwood-vendor.mk ] || die "no vendor blobs in vendor/xiaomi/redwood"
[ -f hardware/dolby/dolby.mk ] || die "no Dolby in hardware/dolby"
grep -q USECASE_AUDIO_PLAYBACK_SPATIALIZER hardware/qcom-caf/sm8350/audio/hal/audio_hw.h ||
    die "hardware/qcom-caf/sm8350/audio isn't the redwood audio HAL; check $LOCAL"
grep -q "vendor.qti.hardware.display.composer</name>" hardware/qcom-caf/sm8350/display/composer/vendor.qti.hardware.display.composer-service.xml &&
    grep -q "<version>3.1</version>" hardware/qcom-caf/sm8350/display/composer/vendor.qti.hardware.display.composer-service.xml ||
    die "hardware/qcom-caf/sm8350/display isn't the redwood display HAL; check $LOCAL"
[ -f hardware/redwood-compat/Android.bp ] || die "no redwood compat shims in hardware/redwood-compat"
[ -f vendor/xiaomi/redwood-miuicamera/device.mk ] ||
    echo "    note: no MIUI camera in vendor/xiaomi/redwood-miuicamera, building without it"

echo "    kernel $(sed -n 's/^release=//p' device/xiaomi/redwood-kernel-7.3/build-info.txt)"
echo
echo "Now build with: $HERE/build.sh"
