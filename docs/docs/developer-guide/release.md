# Release engineering and software supply chain

## Distribution decision

**GitHub Releases is the canonical distribution channel for the first stable miLauncher release.**
The signed APK, SHA-256 checksum, signing-certificate details, build metadata, and provenance
attestation will be published together on the
[miLauncher GitHub Releases page](https://github.com/allen-s-projects-D/miLauncher/releases).
The first stable release is not considered ready until its signing and upgrade verification steps
below are complete.

| Channel | Current decision | Conditions for adoption |
| --- | --- | --- |
| GitHub Releases | **Primary stable channel.** | Use the signed release workflow and publish the APK with verification metadata. |
| F-Droid | Deferred; no miLauncher-owned repository or F-Droid build target is configured. | Revisit after a maintained miLauncher repository/build definition exists and can produce reproducible, independently signed F-Droid builds. |
| Google Play | Not enabled; there is no miLauncher Play listing. | Revisit only when a Play developer account, store listing, Play App Signing configuration, and policy/privacy disclosures are ready. |
| GitHub Actions nightly artifacts | Development/testing only; not a stable channel. | Artifacts expire after 30 days and must not be advertised as production downloads. |

Do not treat the upstream MM20 F-Droid dispatch or upstream app listing as miLauncher distribution
channels. Do not publish or link to those as official miLauncher downloads.

Daily development builds are uploaded as the `miLauncher-nightly` artifact by
[`build-nightly.yml`](https://github.com/allen-s-projects-D/miLauncher/actions/workflows/build-nightly.yml).
Workflow artifacts are retained for 30 days and should be treated as development builds, not stable
release downloads.

## Release signing

Production signing keys are never stored in Git. The release and nightly workflows expect these repository secrets:

| Secret | Purpose |
| --- | --- |
| `KEYSTORE` | Base64-encoded JKS file |
| `KEYSTORE_PASSWORD` | Keystore password |
| `SIGNING_KEY_ALIAS` | Key alias inside the keystore |
| `SIGNING_KEY_PASSWORD` | Private-key password |

The workflows decode the keystore into the runner's temporary directory, restrict its file permissions, and pass its path and credentials to Gradle through environment variables. The temporary key file is not uploaded as an artifact.

Gradle deliberately leaves release variants unsigned when no complete signing configuration is present. This allows pull-request CI and local developers to assemble release-like APKs without a production key, while preventing a release build from silently inheriting the debug certificate. Supplying only some signing variables fails configuration.

The published GitHub release workflow builds the signed `defaultRelease` APK, verifies it with Android's `apksigner`, and publishes the APK, SHA-256 checksum, signing-certificate details, and build metadata. GitHub artifact provenance is attested for published releases. The nightly workflow uses the same key and verifies its output as well.

F-Droid builds are built without the production signing environment so F-Droid can apply its own reproducible signing process. Do not publish a locally signed `fdroidRelease` APK as an F-Droid source build.

### Key management

Generate the production upload/signing key outside the repository and maintain a secure offline backup. Restrict GitHub secret administration to trusted maintainers. Never paste secrets into workflow logs, Gradle properties committed to Git, issue comments, or artifacts. If a signing key is suspected compromised, stop publishing with it and follow the applicable distribution channel's key-rotation procedure.

Existing installations can only be upgraded by APKs signed with the same certificate and using a compatible application ID. The package/application ID is intentionally unchanged by the miLauncher rebrand.

## Dependency auditing

- Dependabot checks the Gradle catalog and wrapper, GitHub Actions, and documentation npm dependencies weekly.
- Once GitHub Dependency Graph is enabled, pull requests that change dependencies run GitHub Dependency Review and fail when a newly introduced vulnerability is rated high or critical.
- A scheduled Gradle dependency submission publishes the resolved Gradle graph to GitHub's Dependency Graph so repository security alerts can be generated.
- The Gradle version catalog pins direct dependency versions, the npm lockfile locks documentation dependencies, and the Gradle wrapper distribution has a committed SHA-256 checksum.

### Enable GitHub dependency analysis

The repository's current settings have Dependency Graph disabled, so the first run reports a warning and skips Dependency Review/graph submission rather than failing unrelated build checks. A maintainer must:

1. Open repository **Settings → Code security & analysis** and enable **Dependency graph**.
2. Under **Settings → Secrets and variables → Actions → Variables**, add the repository variable `DEPENDENCY_GRAPH_ENABLED` with value `true`.

After those settings are applied, pull requests receive the high-severity dependency review gate and main-branch/scheduled runs submit the resolved Gradle dependency graph. Dependabot version-update PRs remain configured independently.

Review update PRs for compatibility, licensing, Android API changes, transitive dependencies, and security advisories. Do not accept a version update solely because an automated tool proposes it.

## Reproducible builds

The reproducibility workflow performs two clean, unsigned `defaultRelease` builds in the same pinned runner/JDK/Gradle environment and compares the resulting APK bytes. The job fixes timezone and locale, disables the Gradle build cache, and records the source commit and hashes. A mismatch fails the job and preserves the report artifact for investigation.

The Gradle wrapper checksum protects the Gradle distribution download. Re-running the same workflow on the same commit checks build repeatability in that environment; it does not by itself prove that every independent machine or Android SDK installation will produce identical output. Release signing is intentionally excluded from the byte-for-byte test because signed APK metadata can depend on signing inputs and tooling.

## Release verification

After downloading a release, compare the APK against `SHA256SUMS` and verify the APK certificate using Android SDK Build Tools:

```bash
sha256sum --check SHA256SUMS
apksigner verify --verbose --print-certs miLauncher.apk
```

For published releases, verify the GitHub artifact attestation as well. The certificate fingerprint in `signing-certificate.txt` should match the expected miLauncher release certificate.
