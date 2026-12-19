---
sidebar_position: 0
---

# Get Started

miLauncher is an independently maintained, search-focused Android launcher with its own application ID, package namespace, brand, plugin SDK, and release process. Its initial implementation was derived from the open-source Kvaesitso codebase. It supports Android 8.0 (API 26) and newer.

## Install miLauncher

Start with the [download and installation guide](/docs/user-guide/downloads). It explains current release availability, how to obtain development builds, how to verify APKs, and what to do when switching from another launcher build.

Only install APKs from sources you trust. Official stable releases, when available, include a SHA-256 checksum and signing-certificate details. A checksum helps detect file changes; compare the signing certificate with a previously trusted certificate before installing an update.

## Explore the launcher

- **Search:** use the launcher search experience to find apps, shortcuts, and results from enabled providers.
- **Customize:** personalize colors, themed icons, widgets, tags, and per-item appearance.
- **Integrations:** connect supported weather, media, and plugin providers.
- **Privacy:** manage Android permissions, online results, connected services, plugins, backups, and diagnostics in [Privacy & data](/docs/user-guide/privacy).

## Important notes

Online results and third-party providers may send queries or other required information to external services. Review the [Privacy & data guide](/docs/user-guide/privacy) before enabling them.

The current miLauncher application ID is separate from upstream Kvaesitso and from the earlier miLauncher beta package ID. Android treats these as separate applications with separate private data; install the new build alongside the old one and migrate data using a backup where compatible. See the [download and installation guide](/docs/user-guide/downloads).
