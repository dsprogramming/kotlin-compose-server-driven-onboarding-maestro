# Maestro smoke

Maestro 2.14.0 is pinned by the SHA-256 in `cli.env`.
The official release is [cli-2.14.0](https://github.com/mobile-dev-inc/Maestro/releases/tag/cli-2.14.0), published on 2026-12-14 and retrieved on 2026-12-22.
`scripts/smoke.sh` downloads that release into the ignored `build/maestro/` directory and verifies the checksum before use.
The flows use only the shared test-tag identifiers and Maestro waits.
Two steps with a choice share the option identifiers, so a flow waits until the previous step is gone before it taps an option.
The narrow-hours flow passes the byte-identical iOS fixture through the debug-only Base64 intent-extras reader.
