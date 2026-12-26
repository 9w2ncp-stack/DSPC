# Six-phase DSP SMART TUNING PRO execution tracker

This branch is a safe, additive engineering track. The official baseline remains Build #187 until the user installs and verifies a newer APK. Build #225 is recorded as CI-passing/stable by user confirmation, not as a replacement baseline.

## Phase 1 — Code, UX and regression audit
- Inventory existing screens, state, navigation, persistence, BLE lifecycle and tests.
- Preserve existing routes and features; changes must be additive where possible.
- Acceptance: audit findings, regression tests and no lost user workflows.

## Phase 2 — Measurement and tuning mathematics
- Validate 31-band EQ input, conservative gain limits and smoothing.
- Calculate relative speaker delays with temperature-adjusted speed of sound.
- Validate crossover frequency ordering and supported slopes.
- Acceptance: deterministic unit tests and documented units/limits.

## Phase 3 — Explainable auto-tuning
- Derive suggestions only from measured input and an explicit target curve.
- Expose bounds, assumptions, confidence and warnings; never silently apply settings.
- Acceptance: reproducible tests and manual review before profile export.

## Phase 4 — Stellar and Nakamichi hardware
- Keep each model/firmware protocol independent.
- No guessed packets or writes. Require identity, verified framing, read-back and round-trip evidence.
- Acceptance: physical-device validation for each exact model before enabling writes.

## Phase 5 — Advanced calibration
- Add microphone correction support, multi-position averaging, measurement snapshots and profile comparison.
- Distinguish relative phone-microphone data from calibrated SPL/phase measurements.
- Acceptance: test fixtures and a documented measurement procedure.

## Phase 6 — Release QA
- Run JVM tests, Android debug build, permission/navigation/persistence smoke tests and APK artifact inspection.
- Physical acceptance on the user's phone and both target DSP families remains separate from CI.
- Acceptance: all checks green, installable artifact, reviewed PR and user device confirmation.

## Current implementation milestone
AcousticCalibrationEngine adds isolated, offline calculations for bounded 31-band EQ suggestions, temperature-adjusted relative delays, crossover validation, relative-polarity correlation and spectrum smoothing. It does not communicate with hardware or automatically write tuning values.
