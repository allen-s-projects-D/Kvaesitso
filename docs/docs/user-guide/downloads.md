---
sidebar_position: 1
---

# Download and install

miLauncher supports Android 8.0 (API 26) and newer. A recent Android version is recommended for the best compatibility with current platform features.

## Stable releases

Stable APKs, when published, are listed on the [official miLauncher GitHub Releases page](https://github.com/allen-s-projects-D/miLauncher/releases). Release downloads include the APK, a SHA-256 checksum, signing-certificate details, and build metadata.

**As of December 19, 2026, miLauncher has a public beta prerelease but no stable release.** The published `1.42.1-beta.1` APK predates the independent package-ID migration. The first release using the new miLauncher application ID will install as a separate Android application.

## Development builds

Development builds are distributed as GitHub Actions artifacts when a maintainer runs the [miLauncher nightly build workflow](https://github.com/allen-s-projects-D/miLauncher/actions/workflows/build-nightly.yml).

1. Open the workflow and select a completed successful run on the `main` branch.
2. Download the `miLauncher-nightly` artifact from the run's Artifacts section.
3. Extract the APK and verification files.
4. Verify the checksum and inspect the APK signing certificate before installing.

Scheduled signing is disabled for this repository because GitHub does not provide repository secrets to scheduled workflows on forked repositories. A maintainer can manually dispatch the workflow after configuring the release-signing secrets. Artifacts are retained for 30 days and are development builds, not stable releases.

To verify a downloaded nightly APK from the directory containing the files:

```sh
sha256sum --check SHA256SUMS
apksigner verify --verbose --print-certs miLauncher-nightly.apk
```

The stable release APK is named `miLauncher.apk`; use that filename when verifying a stable release. Compare the reported certificate fingerprint with a previously trusted miLauncher certificate before installing an update. A checksum detects file changes but does not, by itself, establish who published the APK.

## Installing updates or switching launchers

Android only permits an in-place update when the application ID and signing certificate are compatible. miLauncher now uses its own application ID, `io.github.allen_s_projects_d.milauncher.release`, instead of the upstream `de.mm20` namespace. The published `1.42.1-beta.1` APK uses the previous miLauncher beta ID, `de.mm20.launcher2.github.release`; Android treats it as a separate app and does not share private app data between the two installations.

When moving from Kvaesitso or the earlier miLauncher beta, install the new miLauncher build without uninstalling the old app first. They have separate application IDs and separate private data, so the old installation remains available while you test the new one. To move settings, create a backup from **Settings → Backup & restore**, copy it outside the app's storage, install the new build, and attempt to restore it. Backup compatibility between unrelated builds is not guaranteed; verify the restored data before removing the old installation.

See [Launcher Cannot Be Updated](/docs/user-guide/troubleshooting/update-not-installed) for signing-certificate update failures.

## Other distribution channels

This project does not currently provide a miLauncher Google Play listing or a miLauncher-owned F-Droid repository. Use the official repository's Releases page for stable APKs when available, and do not treat upstream Kvaesitso distribution links as miLauncher releases.

## Build from source

Developers can build the application from this repository. Follow the [developer setup guide](/docs/developer-guide/setup) and review the [release and signing documentation](/docs/developer-guide/release) before creating or distributing signed builds.
