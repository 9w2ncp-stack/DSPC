# Build #187 — Full Audit and Upgrade Record

## Baseline and branch policy

- Confirmed stable baseline: Build #187.
- Baseline commit: `e0ff2fe552bbdc37f01d7368b6d78f2d09af0f96`.
- Upgrade branch: `feature/full-audit-from-build187`.
- The baseline branch and commit must not be modified or replaced by this work.
- No merge or baseline promotion is permitted without explicit user confirmation.

## Audit findings from the initial source review

### Profile persistence

- Profile save previously used asynchronous `SharedPreferences.apply()` and reported success immediately.
- Stored profiles were parsed and applied to live app state without running the import validator first.
- The import validator covered EQ/PEQ bounds but did not validate all optional crossover, speaker-distance, source, and home-control fields.

Changes in this branch:
- Save now validates the snapshot and uses synchronous `commit()` to confirm persistence before reporting success.
- Profile load validates the complete profile before applying any values, preventing partially applied corrupt profiles.
- Validation now checks finite numeric values, EQ/PEQ bounds, channel counts, speaker distances, crossover slope/frequency ranges, and supported local source enums.
- Existing version 1 profiles remain supported; optional legacy fields remain optional.

### Measurement and tuning boundaries

- Phone RTA remains relative amplitude only; it is not calibrated SPL.
- Auto EQ remains advisory, bounded to +/-3 dB, and does not send settings to hardware.
- Time alignment remains a calculation based on supplied speaker distances.
- Crossover validity is numeric validation, not proof of acoustic integration or speaker safety.
- Phase/polarity records remain manual observations, not acoustic phase verification.

### Hardware integration

- Stellar and Nakamichi evidence remains separate.
- No protocol frame, command ID, checksum, payload encoding, UUID role, scale, or acknowledgement behavior may be inferred without evidence.
- Hardware write remains fail-closed until protocol, model compatibility, readback, and physical acceptance are independently verified.

## Ordered delivery phases

1. UI/UX audit and accessibility/layout improvements.
2. DSP tuning engine correctness, validation, and regression tests.
3. RTA and Auto EQ analysis quality and honest measurement labels.
4. Profile management integrity, compatibility, and backup/export workflow.
5. Hardware integration readiness and protocol verification center.

Each phase requires a successful CI build and unit tests. Physical hardware validation is a separate final gate.
