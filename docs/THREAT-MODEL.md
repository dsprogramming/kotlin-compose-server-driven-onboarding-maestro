# Threat model

## Assets

- The bundled flow and configuration contract.
- The debug-only fixture override path.
- The source tree, build dependencies, and release artifacts.
- The user's delivery choices and computed capacity estimate.

## Trust boundaries and threats

| Boundary | Threat | Mitigation |
|---|---|---|
| Bundled assets to domain | Malformed or misleading configuration | Version, bounds, identifiers, duplicates, prerequisites, and capacity are validated; any failure atomically selects the built-in definition. |
| Debug launch intent to loader | Automation bypasses validation | The reader decodes text only; it enters the same repository pipeline and cannot skip validation. |
| Release APK | A test hook ships to users | Debug reader lives only in the debug source set; the release-APK check proves its key is absent. |
| Local app state | Account details or choices leave the device | No account, network permission, analytics, or persistence exists; process death clears the session. |
| Build and release | Unreviewed dependencies or artifacts | Actions are commit-SHA pinned, Gradle versions are cataloged, APKs are attested, and the release job needs both CI jobs. |
| Release signing | A production signing key is exposed | Releases use the debug-signed demo APK; a production key is not stored or read by the agent. |

## Out of scope

Remote configuration, authentication, payments, and server-side data have no current implementation and no trust boundary here.
Appium and Maestro scripts are test harnesses and are not shipped in the APK.

## Residual risks

- A debug override can alter behavior in a debug build by design.
- A debug-signed release is a demo artifact and must not be treated as a production distribution.
- Manual TalkBack and truncated-label review remain release checks rather than automated guarantees.
