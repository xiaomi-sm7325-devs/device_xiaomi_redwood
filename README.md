Copyright (C) 2025 - The LineageOS Project

Device configuration for Xiaomi Poco X5 Pro 5G/Redmi Note 12 Pro Speed
==============

The Xiaomi Poco X5 Pro 5G/Redmi Note 12 Pro Speed (codenamed _"redwood"_) is a mid-range smartphone from Xiaomi.

It was released in February 2023.

## PixelOS (seventeen-qpr2) with the 7.3 kernel

This branch builds PixelOS 17.2, on Android 17 QPR2 (`custom_redwood`) and LineageOS
(`lineage_redwood`) on the 7.3 kernel prebuilt
([device_xiaomi_redwood-kernel-7.3](https://github.com/xiaomi-sm7325-devs/device_xiaomi_redwood-kernel-7.3)),
with the vendor blobs from
[android_vendor_xiaomi_redwood_pixelos](https://github.com/suvojeet-sengupta/android_vendor_xiaomi_redwood_pixelos),
Dolby from [hardware_dolby](https://github.com/xiaomi-sm7325-devs/hardware_dolby)
and the MIUI camera from
[redwood_miuicamera](https://github.com/genie1997/redwood_miuicamera).

The `seventeen-qpr2-setup` branch has the local manifest and the scripts:

```bash
repo init -u https://github.com/PixelOS-AOSP/android_manifest.git -b seventeen-qpr2 --git-lfs
repo sync -c -j8 --force-sync --no-tags
git clone -b seventeen-qpr2-setup https://github.com/xiaomi-sm7325-devs/device_xiaomi_redwood ~/redwood-pixelos-setup
~/redwood-pixelos-setup/setup.sh
~/redwood-pixelos-setup/build.sh -i
```

Root is built into the kernel: the prebuilt's `main` branch has it, its
`noroot` branch doesn't. Don't patch the boot image with a KernelSU LKM: no
KernelSU module is built for 7.3.

### Updates

The Updater reads its feed, changelog and maintainer info from the
[`ota`](https://github.com/xiaomi-sm7325-devs/device_xiaomi_redwood/tree/ota) branch,
so a push there is a release; its README says how to make the entries.

### Device settings

Settings > Display holds the device's own pages:

- Screen color: red, green and blue, saturation, hue, value and contrast,
  applied by Suvkernel's KCAL in the display pipeline. For inverted colors,
  use Android's own switch under Accessibility.
- DC dimming: flicker-free low brightness, with a threshold slider.
- High touch polling rate and Touch game mode.

## Device specifications

Basic   | Spec Sheet
-------:|:-------------------------
CPU     | Kryo 670, Up to 2.4 GHz, Octa-core CPU
Chipset | Qualcomm Snapdragon 778G 5G (SM7325-2-AB)
GPU     | Adreno 642L
Memory  | 6/8 GB, LPDDR4X
Storage | 128/256 GB, UFS 2.2
Shipped Android Version | 12
Battery | Non-removable 5000 mAh
Display | 2400 x 1080 pixels, 6.67 inches
Camera  | 108 MP main, 8 MP ultra-wide angle, 2 MP telemacro, 16 MP front

## Device picture

![Poco X5 Pro 5G/Redmi Note 12 Pro Speed](https://i.blogs.es/98a725/poco-x5-pro/1366_2000.jpeg "Poco X5 Pro 5G/Redmi Note 12 Pro Speed")