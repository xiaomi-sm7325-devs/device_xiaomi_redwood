# redwood Evolution X setup (6.18 kernel)

Scripts to build Evolution X (`cnb`, Android 17) for the POCO X5 Pro 5G
(redwood) with the 6.18 kernel prebuilt.

| Path | Repo |
| --- | --- |
| device/xiaomi/redwood | [xiaomi-sm7325-devs/device_xiaomi_redwood](https://github.com/xiaomi-sm7325-devs/device_xiaomi_redwood) `evox` |
| device/xiaomi/redwood-kernel-6.18 | [xiaomi-sm7325-devs/device_xiaomi_redwood-kernel-6.18](https://github.com/xiaomi-sm7325-devs/device_xiaomi_redwood-kernel-6.18) `main` |
| vendor/xiaomi/redwood | [suvojeet-sengupta/vendor_xiaomi_redwood_pixelos](https://github.com/suvojeet-sengupta/vendor_xiaomi_redwood_pixelos) `seventeen` |
| vendor/xiaomi/redwood-miuicamera | [genie1997/redwood_miuicamera](https://github.com/genie1997/redwood_miuicamera) `seventeen` |
| hardware/dolby | [suvojeet-sengupta/hardware_dolby](https://github.com/suvojeet-sengupta/hardware_dolby) `moto/dolby-dolbyvision` |
| hardware/redwood-compat | [suvojeet-sengupta/android_hardware_redwood_compat](https://github.com/suvojeet-sengupta/android_hardware_redwood_compat) `seventeen` |
| hardware/xiaomi | [LineageOS/android_hardware_xiaomi](https://github.com/LineageOS/android_hardware_xiaomi) `lineage-24.0` |
| vendor/lineage-priv/keys | [suvojeet-sengupta/keys](https://github.com/suvojeet-sengupta/keys) |

## Build

```bash
mkdir evox && cd evox
repo init -u https://github.com/Evolution-X/manifest -b cnb --git-lfs
repo sync -c -j8 --force-sync --no-tags
git clone -b evox-setup https://github.com/xiaomi-sm7325-devs/device_xiaomi_redwood ~/redwood-evox-setup
~/redwood-evox-setup/setup.sh
~/redwood-evox-setup/build.sh -i
```

`setup.sh` clones every repo in the table with `git clone`. A path that is
already there is skipped, so it is safe to run again; `UPDATE=1` pulls the
existing ones instead. It warns when an existing path comes from another repo.

`build.sh` takes `user`, `userdebug` (default) or `eng`, and `RELEASE` picks
another release config (default `cp2a`). Use `-i` for every build you
publish: an incremental build keeps the old build date.

`build.sh` sets `BUILD_NUMBER` to the build time (Unix seconds) unless you
export a number yourself, so the fingerprint, the description and
`ro.build.version.incremental` read like an official build's instead of
`eng.<user>`.

## Signing

The build signs itself with the release keys. `setup.sh` clones the
[keys](https://github.com/suvojeet-sengupta/keys) repo to
`vendor/lineage-priv/keys` (set `KEYS_REPO` for another one), since its
`keys.mk` uses that path, and writes `vendor/evolution-priv/keys/keys.mk`,
which Evolution X includes, to forward to it. Nothing else may sit in
`vendor/evolution-priv/keys`: a second copy of the keys (or a symlink) makes
soong fail with `module ... already defined`. `setup.sh` removes a symlink,
moves a second copy of the same keys to `~/redwood-keys-backup/`, and stops
if the keys there differ. Every APK and APEX, the OTA
package and the images come out signed and tagged `release-keys`, with no
re-signing afterwards. `build.sh` stops if the keys are missing or the build
would sign with anything else, checks that the finished zip carries
`releasekey`, and lists any APEX that kept its test key. Recovery only
installs a zip signed with the key of the build it runs, so don't mix
release-key and test-key builds.

The tree root then holds `EvolutionX-<version>.zip` for recovery,
`EvolutionX-<version>-fastboot.zip` for `fastboot update`, a `.sha256` for
each, and `images/` with boot, vendor_boot and dtbo.

## Root

KernelSU, KernelSU Next and KowSU patch the boot image with their
android17-6.18 module. Pick the KMI `android17-6.18` by hand.
