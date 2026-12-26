# Hardware Integration Completion Gate

Software baseline for this audit: Build #187 (`e0ff2fe552bbdc37f01d7368b6d78f2d09af0f96`).

Upgrade work is isolated on `feature/full-audit-from-build187`. This document does not authorize hardware writes or promote a new stable baseline.

## Targets
- Stellar 8-channel DSP: independent protocol implementation.
- Nakamichi NDSK4085AU: independent protocol implementation.

## Evidence currently available
- Nakamichi: BLE service AE00 and characteristics AE01/AE02 are identified. The transport can scan, connect, discover services and inventory characteristic properties. TX/RX mapping, notification descriptor setup, parser grammar, packet framing, command IDs, payload encoding, checksum/ACK and model/firmware compatibility remain unresolved.
- Stellar: command-family names were observed in a reference APK. UUID mapping, frame format, numeric command IDs, payload encoding, checksum/ACK and exact model/firmware compatibility remain unresolved.

## Fail-closed policy
No characteristic writes or guessed packets are allowed. A protocol is eligible for read/write only after its exact target model and firmware, GATT mapping, frame grammar, command identifiers, field encoding, checksum/sequence/ACK behavior and read/write round-trip are independently verified.

## Work that can be completed without a vehicle
- UI/navigation, offline tuning calculations, profile validation, measurement processing, Bluetooth permission/lifecycle handling, diagnostics, error handling and automated unit tests.
- Protocol parsers/encoders only where authoritative source evidence establishes the wire format.
- Mock-transport tests for verified protocol components.

## Final physical acceptance
A real DSP of each target model must be used to verify discovery, identity, read-back, safe bounded parameter changes, acknowledgement/error handling, reconnect behavior and restoration of the original settings. CI success alone is not hardware acceptance.
