# DSP SMART TUNING PRO — Android starter

This repository contains an Android/Kotlin starter built from a structural audit of the uploaded DSP C APK.

## Included
- Dark Android starter interface (Jetpack Compose).
- BLE scan, device selection, GATT connection and service/characteristic inspection.
- 17 DSP profile entries extracted from the APK's `assets/devs_app.xml`.
- GitHub Actions workflow to build a debug APK.

## BLE findings from the reference APK
UUID strings observed:
- `0000ae01-0000-1000-8000-00805f9b34fb`
- `0000ae02-0000-1000-8000-00805f9b34fb`
- `0000ae30-0000-1000-8000-00805f9b34fb`

The UUID roles and packet format on Stellar hardware are **not yet verified**. The current app is discovery-only and performs no DSP writes.

## Safety / compatibility
Do not enable DSP writes until Stellar's service/characteristic mapping, packet framing, checksums, parameter encoding and channel mapping have been verified against the actual device. Auto EQ and time alignment also require reliable acoustic measurements, ideally from a calibrated measurement microphone.

## Build
Push to `main` or run **Actions → Build Android APK → Run workflow**. Download the `DSP-Smart-Tuning-Pro-debug` artifact from the completed run. The workflow builds a debug APK; it is not a signed release APK.
