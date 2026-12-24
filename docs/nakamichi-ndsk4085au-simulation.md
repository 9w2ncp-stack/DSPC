# Nakamichi NDSK4085AU — Simulation Profile

Status: offline simulation foundation only.

## Source observations

Based on user-provided screenshots of Nakamichi-K V1.3.0 for model NDSK4085AU:

- Eight output channel tabs (CH1–CH8).
- Displayed channel labels: FL-Full, FR-Full, RL-Full, RR-Full, L-Subwoofer, R-Subwoofer, NULL, NULL.
- Channel page displays delay units MS, CM, INCH; per-channel level; polarity control; and Link.
- EQ page displays 31 bands, HP/LP controls, PEQ, Bypass, Reset, and Q values.
- Mixer page displays Analog-1..4 and BT/USB-L/R per output channel, each with an enable switch and level.
- System page displays Noise-gate, PR1..PR6 preset slots, Save/Delete, preset name, Local effect, USB and Bluetooth levels, and factory reset.
- System page identifies software as Nakamichi-K V1.3.0.

## Safety and implementation boundary

This profile is an offline data model for UI development and calculation testing. It does not scan, connect, read from, or write to Nakamichi hardware. No proprietary command IDs, UUIDs, packet formats, checksums, or device protocol are inferred from screenshots.

Bluetooth/USB hardware control must remain disabled until the exact transport and protocol are verified against authorized documentation and the physical NDSK4085AU.
