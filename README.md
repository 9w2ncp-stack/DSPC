# DSP SMART TUNING PRO — Android starter

This repository contains an Android/Kotlin starter built from structural analysis of the supplied DSP reference APKs.

## Included
- Dark Android interface inspired by the Nakamichi-K controller.
- BLE discovery and GATT inspection components.
- Separate reference research for Nakamichi-K and the Stellar companion app.
- GitHub Actions workflow to build a debug APK.

## Nakamichi-K reference findings

Source: user-supplied `Nakamichi-K.apk`.

Observed identifiers:
- GATT service: `0000ae00-0000-1000-8000-00805f9b34fb`
- Characteristics: `0000ae01-0000-1000-8000-00805f9b34fb`, `0000ae02-0000-1000-8000-00805f9b34fb`
- Client Characteristic Configuration Descriptor (CCCD): `00002902-0000-1000-8000-00805f9b34fb`

Static DEX analysis identified the `BTService` receive callback path:
`onCharacteristicChanged -> BTService.h(byte[]) -> BTService.o0(byte[])`.
The outgoing path includes a command-base logger, an internal send/queue helper and a worker thread. The APK also contains GATT notification setup and characteristic write callbacks.

**Still unknown:** AE01/AE02 direction mapping, CCCD target/value, parser structure, command IDs, packet framing, payload offsets/scaling, checksum and acknowledgement rules. The three-byte `cmdBase` log is not sufficient to reconstruct the complete packet.

## Stellar reference findings

Source: user-supplied `Document from 9W2NCP.apk`.

The reference APK contains UUID strings AE01, AE02 and AE30 and named command families for EQ, gain, delay, HPF/LPF, mixer, input source, output mode, booster, noise gate and presets. It also contains checksum-related method names. These names do not establish numeric command IDs or payload formats.

## Hardware and write status

The current Nakamichi screen is a **local simulation**. BLE discovery/connection code is a separate transport component and is not proof that EQ, delay, mixer or crossover controls are communicating with hardware.

No guessed DSP control packets are sent. Do not enable hardware writes until the relevant model's characteristic roles, framing, command IDs, parameter encoding, checksum and response handling have been verified. Nakamichi and Stellar protocols must remain isolated.

Auto EQ and time alignment also require reliable acoustic measurements, ideally from a calibrated measurement microphone.

## Build

Push to `main` or run **Actions → Build Android APK → Run workflow**. Download the `DSP-Smart-Tuning-Pro-debug` artifact from the completed run. The workflow builds a debug APK; it is not a signed release APK.
