# Release engineering and software supply chain

## Distribution decision

**GitHub Releases is the only active public distribution channel for miLauncher.**
The initial public beta was **1.42.1-beta.1**, distributed as a GitHub prerelease using the earlier package identity. The first release built with miLauncher's independent package namespace will install as a separate Android application. The signed APK,
SHA-256 checksum, signing-certificate details, build metadata, and provenance attestation are
published together on the
[miLauncher GitHub Releases page](https://github.com/allen-s-projects-D/miLauncher/releases).
Stable releases will use the same channel after beta validation is complete.

| Channel | Current decision | Conditions for adoption |
| --- | --- | --- |
| GitHub Releases | **Active; beta prereleases first.** | Publish the signed APK with verification metadata. Promote to stable only after beta validation. |
| F-Droid | **Deferred; not ready for distribution.** | Revisit after a maintained miLauncher repository, F-Droid build definition, reproducible build verification, and metadata are ready. |
| GitHub Actions nightly artifacts | Development/testing only; not public release downloads. | Artifacts expire after 30 days and must not be advertised as stable or beta releases. |

Do not treat the upstream MM20 F-Droid dispatch or upstream app listing as miLauncher distribution
channels. Do not publish or link to those as official miLauncher downloads.

Daily development builds are uploaded as the `miLauncher-nightly` artifact by
[`build-nightly.yml`](https://github.com/allen-s-projects-D/miLauncher/actions/workflows/build-nightly.yml).
Workflow artifacts are retained for 30 days and should be treated as development builds, not stable
release downloads.

## Preparing a release

Maintainers prepare every public release from the current `main` branch:

1. Open **Actions → Prepare miLauncher release** and select **Run workflow**.
2. Choose `alpha`, `beta`, `rc` (release candidate), or `stable`.
3. The workflow validates that the run targets the current `main` commit and derives the next semantic version from the configured base version and existing release tags.
4. It runs Android lint and release-variant assembly, JVM unit tests, Android emulator integration tests, and the reproducible-build check.
5. After all checks pass, it verifies the production signing secrets, builds and signs the APK, verifies the signature, computes the checksum, and creates the provenance attestation.
6. It creates a GitHub draft release with the selected version/tag name targeting the validated `main` commit, then attaches `miLauncher.apk`, `SHA256SUMS`, `signing-certificate.txt`, and `build-info.txt`. GitHub creates the Git tag when the draft is published.
7. Review the draft release and publish it manually when ready. Publishing triggers the verification-only `release.yml` workflow; it does not rebuild or replace the release assets.

The workflow prevents preparation from a non-`main` branch, aborts if `main` moves during validation, rejects release-stage downgrades, and refuses to overwrite an existing published tag. A rerun can reuse its matching draft when the draft's original target is part of the current `main` history; it updates the draft target to the current `main` commit before replacing the assets. An unrelated open draft must be published or deleted before another version can be prepared.

The four signing secrets in the **Release signing** section must be configured before preparation reaches the signing stage. Missing or invalid secrets stop the workflow before it creates a draft release.

## Application versioning

Application versions use semantic version names:

- Stable: `MAJOR.MINOR.PATCH`, for example `1.42.1`.
- Prereleases: `MAJOR.MINOR.PATCH-alpha.N`, `-beta.N`, or `-rc.N`.
- The first public beta is `1.42.1-beta.1`, with the Git tag `v1.42.1-beta.1`.

The current release name and Android `versionCode` are maintained in the root
`gradle.properties` as `milauncher.versionName` and `milauncher.versionCode`. Release builds
take the displayed version name from the release tag; the configured version code remains the
numeric installation/update order. **Every distributable build must use a version code greater
than the highest version code already published for that application ID. Never reuse or lower it.**

Nightly display names use `MAJOR.MINOR.PATCH-nightly.YYYYMMDD` and reserve the `00` suffix
of a UTC `YYYYMMDDNN` version code. The release-preparation workflow derives the date from the UTC build day and the sequence from the selected stage:
alpha builds use `01`–`30`, beta builds use `31`–`60`, release candidates use `61`–`90`,
and stable releases use `99`. The prerelease number is added within its range, so
`1.42.1-beta.1` built on 2026-12-19 UTC receives `2026121931`, after that day's nightly
`2026121900`. Before building, the workflow reads the latest published release's `version_code`
and advances the UTC date prefix when necessary so every published APK has a strictly greater
Android versionCode than its predecessor. A rerun of the same draft reuses its existing versionCode
when it is still newer than the latest published release. Prerelease numbers are limited to 1–30
per stage and base version. Android's maximum `versionCode` is `2100000000`; revisit the
numbering scheme before approaching that limit.

The application ID and release signing certificate must remain compatible across beta and stable
releases so users can install a beta and receive later updates without uninstalling.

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

The release-preparation workflow builds and signs the `release` APK, verifies it with Android's `apksigner`, and attaches the APK, SHA-256 checksum, signing-certificate details, and build metadata to a draft GitHub Release. GitHub artifact provenance is attested before the draft is ready for review. The workflow triggered by publication verifies the uploaded checksum, metadata, and APK signature without rebuilding or replacing release assets. The nightly workflow uses the same key and verifies its output as well.

F-Droid is not currently configured as a build flavor or distribution channel. Do not produce or publish F-Droid APKs until a separately designed package identity, reproducible build definition, and distribution metadata have been prepared and reviewed.

### Key management

Generate the production upload/signing key outside the repository and maintain a secure offline backup. Restrict GitHub secret administration to trusted maintainers. Never paste secrets into workflow logs, Gradle properties committed to Git, issue comments, or artifacts. If a signing key is suspected compromised, stop publishing with it and follow the applicable distribution channel's key-rotation procedure.

Existing installations can only be upgraded by APKs signed with the same certificate and using a compatible application ID.

### miLauncher application identity

The active Android application ID is based on the miLauncher-owned namespace
io.github.allen_s_projects_d.milauncher. Build types append their own suffix:

- Release: io.github.allen_s_projects_d.milauncher.release
- Nightly: io.github.allen_s_projects_d.milauncher.nightly
- Debug: io.github.allen_s_projects_d.milauncher.debug
- Benchmark: io.github.allen_s_projects_d.milauncher.benchmark

There is no upstream de.mm20 package identity and no F-Droid product flavor. A future F-Droid
distribution must receive a separately designed application ID and build configuration; it must
not reuse or silently restore the upstream package identity.

Changing the application ID creates a new Android application. APKs from earlier miLauncher beta
builds use the previous package ID and cannot update this application or share its private data.
Keep the new release application ID stable from this point forward.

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

The reproducibility workflow performs two clean, unsigned `release` builds in the same pinned runner/JDK/Gradle environment and compares the resulting APK bytes. The job fixes timezone and locale, disables the Gradle build cache, and records the source commit and hashes. A mismatch fails the job and preserves the report artifact for investigation.

The Gradle wrapper checksum protects the Gradle distribution download. Re-running the same workflow on the same commit checks build repeatability in that environment; it does not by itself prove that every independent machine or Android SDK installation will produce identical output. Release signing is intentionally excluded from the byte-for-byte test because signed APK metadata can depend on signing inputs and tooling.

## Release verification

After downloading a release, compare the APK against `SHA256SUMS` and verify the APK certificate using Android SDK Build Tools:

```bash
sha256sum --check SHA256SUMS
apksigner verify --verbose --print-certs miLauncher.apk
```

For published releases, verify the GitHub artifact attestation as well. The certificate fingerprint in `signing-certificate.txt` should match the expected miLauncher release certificate.
