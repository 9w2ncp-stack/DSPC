# Release signing check

This file records the persistent Android release-signing setup. Signing credentials are stored only in GitHub Actions repository secrets and must never be committed to this repository.

Required secret names:
- DSP_KEYSTORE_BASE64
- DSP_KEYSTORE_PASSWORD
- DSP_KEY_ALIAS
- DSP_KEY_PASSWORD
