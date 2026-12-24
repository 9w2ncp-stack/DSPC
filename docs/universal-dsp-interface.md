# Universal DSP Interface

## Product direction
DSP SMART TUNING PRO uses one consistent control layout inspired by the information architecture of the Nakamichi-K reference screenshots. It is an original interface and does not use third-party logos or claim to be an official Nakamichi or Stellar application.

## Shared control areas
- Channel: output selection, level, delay and polarity.
- EQ: 31-band graphic EQ with per-channel band values.
- Mixer: input-to-output routing and input level controls.
- System: six local simulation preset slots and Noise Gate toggle.
- Existing professional tools remain available in the main application: RTA, crossover, phase, measurement, Auto EQ recommendations, time alignment and profile management.

## Brand/model profiles
- Nakamichi: NDSK4085AU is the initial UI reference profile based on user-provided Nakamichi-K V1.3.0 screenshots.
- Stellar: generic 8-channel profile entry point. Exact model-specific capabilities and protocol are not yet verified.
- Both brands share the UI layout, but device capabilities, channel maps, filters, mixer inputs and communication adapters must be model-specific.

## Safety and protocol status
This screen is a local UI simulation. It does not write DSP settings over Bluetooth or USB. Do not implement hardware writes, UUIDs, packet formats, checksums or command payloads until verified against the exact model and firmware. A successful Android build does not prove hardware compatibility.

## Next engineering steps
1. Persist simulation settings and PR1-PR6 locally.
2. Introduce a DSP model capability descriptor so controls can be enabled/hidden per exact model.
3. Add verified protocol adapters separately for each supported model.
4. Test read/write operations against physical devices before marking a model supported.
