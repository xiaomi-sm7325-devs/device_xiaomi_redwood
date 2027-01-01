# PixelOS 17 QPR2 for redwood (POCO X5 Pro 5G)

# 20270101-1640

Changes since 20261226-2329

## Audio
- Mi Sound is back in Parts, and its effects reach the speaker.
- Dolby turns off while Mi Sound is on, and comes back after.
- Fixed videos with added music playing without sound, for example in
  WhatsApp status.

## Kernel (Suvkernel 5.1 #111, Linux 7.3.11)
- Apps keep root access after a reboot.
- Suspend and memory changes from Linux 7.5.
- Camera: no more black lines in the preview of a second video call.
- Fixes in the charging, touch, fingerprint and USB drivers.

## System
- The CPU is slowed down for heat from 40 C.
- zram uses lz4, with zstd recompression.

## Notes
- This update is about 3 GB. Download it on Wi-Fi.
- If the download does not start, get the zip from
  https://sourceforge.net/projects/builds-by-suvojeet/files/PixelOS/20270101-1640/

# 20261226-2329

Changes since 20261226-1407

- Kernel updated to Linux 7.3.11 (Suvkernel 5.0 #99, KowSU built in).
- Fingerprint: fixed a bug that could make screen-off unlock stop
  responding at times.

# 20261226-1407

Changes since 20261226-0252

- Screen recording works again. On 20261226-0252 it stopped right away and
  saved nothing, because the hardware video encoder got buffers that were
  too small.

# 20261226-0252

Changes since 20261219-1043

## Kernel (Suvkernel 5.0 #97, Linux 7.3.6)
- New kernel: Linux 7.3.6 (android18-7.3).
- KowSU root built into the kernel, no SUSFS.

## Display
- New display stack: sm8450 composer and SDM with taro colour blobs. The
  sm8350 gralloc stays, so camera and video codecs stay stable.
- Night light fixed on the 36_02_0a panel and added for the 42_0d_0b panel.
- 4K YouTube no longer freezes for seconds at a time.

## Audio
- Qualcomm audio HAL built from source, with a spatializer output.
- Dolby DAP runs on the ADSP.
- Bluetooth music fixed: the audio extension libraries are built from
  source to match the HAL, so A2DP offload sets up the DSP encoder again.

## Parts
- Swipe fingerprint actions (notifications, Quick Settings and more).
- Force fast charging takes effect as soon as it is switched on.

## System
- USB webcam mode.
- Swappiness raised to 160, higher Wi-Fi TCP buffer limits.
- Goodix touch sysfs nodes fixed.

## Known issues
- The Dolby app's on/off switch makes no audible difference.

## Notes
- This update is about 3 GB. Download it on Wi-Fi.
- If the download does not start, flash the zip from recovery.
