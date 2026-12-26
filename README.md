# redwood PixelOS setup (7.3 kernel)

Scripts to build PixelOS 17.2 (`seventeen-qpr2`, Android 17 QPR2) for the POCO X5 Pro 5G (redwood)
with the 7.3 kernel prebuilt.

| Path | Repo |
| --- | --- |
| device/xiaomi/redwood | [xiaomi-sm7325-devs/device_xiaomi_redwood](https://github.com/xiaomi-sm7325-devs/device_xiaomi_redwood) `seventeen-qpr2` |
| device/xiaomi/redwood-kernel-7.3 | [xiaomi-sm7325-devs/device_xiaomi_redwood-kernel-7.3](https://github.com/xiaomi-sm7325-devs/device_xiaomi_redwood-kernel-7.3) `main` |
| vendor/xiaomi/redwood | [suvojeet-sengupta/vendor_xiaomi_redwood_pixelos](https://github.com/suvojeet-sengupta/vendor_xiaomi_redwood_pixelos) `seventeen-qpr2` |
| vendor/xiaomi/redwood-miuicamera | [suvojeet-sengupta/redwood_miuicamera](https://github.com/suvojeet-sengupta/redwood_miuicamera) `seventeen-qpr2` |
| hardware/dolby | [xiaomi-sm7325-devs/hardware_dolby](https://github.com/xiaomi-sm7325-devs/hardware_dolby) `moto/dolby-dolbyvision` |
| hardware/qcom-caf/sm8350/audio | [xiaomi-sm7325-devs/android_hardware_qcom_audio](https://github.com/xiaomi-sm7325-devs/android_hardware_qcom_audio) `seventeen-qpr2-caf-sm8350` |
| hardware/qcom-caf/sm8350/display | [xiaomi-sm7325-devs/android_hardware_qcom_display](https://github.com/xiaomi-sm7325-devs/android_hardware_qcom_display) `seventeen-qpr2-caf-sm8450` |
| device/xiaomi/redwood-patches | [xiaomi-sm7325-devs/device_xiaomi_redwood-patches](https://github.com/xiaomi-sm7325-devs/device_xiaomi_redwood-patches) `pixelos-qpr2` |
| hardware/redwood-compat | [suvojeet-sengupta/android_hardware_redwood_compat](https://github.com/suvojeet-sengupta/android_hardware_redwood_compat) `seventeen` |
| hardware/xiaomi | [xiaomi-sm7325-devs/android_hardware_xiaomi](https://github.com/xiaomi-sm7325-devs/android_hardware_xiaomi) `seventeen-qpr2` |

## Build

```bash
mkdir pixelos && cd pixelos
repo init -u https://github.com/PixelOS-AOSP/android_manifest.git -b seventeen-qpr2 --git-lfs
repo sync -c -j8 --force-sync --no-tags
git clone -b seventeen-qpr2-setup https://github.com/xiaomi-sm7325-devs/device_xiaomi_redwood ~/redwood-pixelos-setup
~/redwood-pixelos-setup/setup.sh
~/redwood-pixelos-setup/build.sh -i
```

`build.sh` takes `user`, `userdebug` (default) or `eng`, and `RELEASE` picks
another release config (default `cp4a`). Use `-i` for every build you
publish: an incremental build keeps the old build date.

`build.sh` sets `BUILD_NUMBER` to the build time (Unix seconds) unless you
export a number yourself, so the fingerprint, the description and
`ro.build.version.incremental` read like an official build's instead of
`eng.<user>`.

## Signing

The build signs itself with the release keys in `vendor/lineage-priv/keys`.
`setup.sh` doesn't fetch them, so put them there yourself, with a `keys.mk`
that makes `releasekey` the default certificate. Every APK and APEX, the OTA
package and the images come out signed and tagged `release-keys`, with no
re-signing afterwards. `build.sh`
stops if the keys are missing or the build would sign with anything else,
checks that the finished zip carries `releasekey`, and lists any APEX that
has no key in the repo and kept its test key. Recovery only installs a zip
signed with the key of the build it runs, so don't mix release-key and
test-key builds.

The tree root then holds `PixelOS_<version>.zip` for recovery,
`PixelOS_<version>-fastboot.zip` for `fastboot update`, a `.sha256` for each,
and `images/` with boot, vendor_boot and dtbo.

## Root

The kernel prebuilt's `main` branch has root built in. Install the root
manager the kernel's release notes name; don't patch the boot image with a
KernelSU LKM, since none is built for 7.3. For a build without root, set
`revision="noroot"` on `device/xiaomi/redwood-kernel-7.3` in `redwood.xml`.
