#!/usr/bin/env python3
"""One-time migration to miLauncher's independently owned application identity."""
from __future__ import annotations
import os
import re
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OLD = "de.mm20.launcher2"
NEW = "io.github.allen_s_projects_d.milauncher"
OLD_PATH = "de/mm20/launcher2"
NEW_PATH = "io/github/allen_s_projects_d/milauncher"
SKIP = {".git", ".gradle", "build", "node_modules", ".idea", ".kotlin"}
SELF = {".github/workflows/milauncher-identity-migration.yml", "scripts/migrate_milauncher_identity.py"}


def edit(path: Path) -> bool:
    try:
        raw = path.read_bytes()
        if b"\0" in raw:
            return False
        s = raw.decode("utf-8")
    except (OSError, UnicodeDecodeError):
        return False
    old = s
    s = s.replace(OLD, NEW)
    s = s.replace(NEW + ".github.", NEW)
    for a, b in [
        ("assembleDefaultDebugAndroidTest", "assembleDebugAndroidTest"),
        ("connectedDefaultDebugAndroidTest", "connectedDebugAndroidTest"),
        ("assembleDefaultNightly", "assembleNightly"),
        ("assembleDefaultRelease", "assembleRelease"),
        ("assembleDefaultDebug", "assembleDebug"),
        (":benchmark:assembleBenchmarkBenchmark", ":benchmark:assembleBenchmark"),
        ("app/app/build/outputs/apk/default/release", "app/app/build/outputs/apk/release"),
        ("app/app/build/outputs/apk/default/debug", "app/app/build/outputs/apk/debug"),
        ("app/app/build/outputs/apk/default/nightly", "app/app/build/outputs/apk/nightly"),
        ("app-default-nightly.apk", "app-nightly.apk"),
        ("defaultRelease", "release"),
        ("defaultNightly", "nightly"),
        ("defaultDebug", "debug"),
    ]:
        s = s.replace(a, b)

    rel = path.relative_to(ROOT).as_posix()
    if rel == "app/app/build.gradle.kts":
        pat = re.compile(
            r'(?m)^\s*flavorDimensions \+= "variant"\s*\n'
            r'\s*productFlavors\s*\{\s*\n'
            r'\s*create\("default"\)\s*\{\s*\n'
            r'\s*dimension = "variant"\s*\n'
            r'\s*// Keep GitHub-distributed builds separate from the F-Droid package\.\s*\n'
            r'\s*applicationIdSuffix = "\.github"\s*\n'
            r'\s*\}\s*\n'
            r'\s*create\("fdroid"\)\s*\{\s*\n'
            r'\s*dimension = "variant"\s*\n'
            r'\s*versionNameSuffix = "-fdroid"\s*\n'
            r'\s*\}\s*\n'
            r'\s*\}'
        )
        s, n = pat.subn("", s)
        if n != 1:
            raise RuntimeError(f"Expected one old product-flavor block, found {n}")
    if rel == "benchmark/build.gradle.kts":
        s, n = re.subn(r'(?m)^\s*missingDimensionStrategy\("variant",\s*"default"\)\s*\n', "", s)
        if n != 1:
            raise RuntimeError(f"Expected one flavor strategy, found {n}")

    if rel == ".github/workflows/build.yml":
        pat = re.compile(r"      - name: Verify flavor-specific application IDs\n.*?(?=      - name: Upload APK build outputs)", re.S)
        block = """      - name: Verify miLauncher application IDs
        shell: bash
        run: |
          set -euo pipefail
          sdk_dir="$ANDROID_HOME"
          if [[ -z "$sdk_dir" ]]; then sdk_dir="$ANDROID_SDK_ROOT"; fi
          test -n "$sdk_dir"
          aapt="$(find "$sdk_dir/build-tools" -type f -name aapt -print | sort -V | tail -n 1)"
          test -x "$aapt"
          verify_application_id() {
            local variant_dir="$1"
            local expected="$2"
            local apk
            apk="$(find "$variant_dir" -maxdepth 1 -type f -name '*.apk' -print -quit)"
            test -n "$apk"
            local actual
            actual="$("$aapt" dump badging "$apk" | sed -n "s/^package: name='\\\\([^']*\\\\)'.*/\\\\1/p" | head -n 1)"
            if [[ "$actual" != "$expected" ]]; then
              echo "::error::Expected $expected in $apk, found $actual."
              exit 1
            fi
            echo "Verified $apk uses $actual."
          }
          verify_application_id app/app/build/outputs/apk/debug io.github.allen_s_projects_d.milauncher.debug
          verify_application_id app/app/build/outputs/apk/release io.github.allen_s_projects_d.milauncher.release

"""
        s, n = pat.subn(block, s)
        if n != 1:
            raise RuntimeError("Could not replace application ID verification step")
        s = s.replace("Build distribution variants", "Build miLauncher and plugin samples")
        s = s.replace(
            "assembleDefaultDebug assembleFdroidDebug \\\\\n              assembleDefaultRelease assembleFdroidRelease",
            "assembleDebug assembleRelease",
        )

    if rel in {"README.md", "readme.md"}:
        s = s.replace(
            "miLauncher is a search-focused, free and open-source launcher for Android. It is a community-maintained rebrand and continuation of the Kvaesitso codebase.",
            "miLauncher is a free and open-source Android launcher developed as an independent application. Its initial implementation was derived from Kvaesitso, but miLauncher has its own application identity, package namespace, plugin contract, branding, and release process.",
        )
        s = re.sub(
            r"The GitHub release uses Android package ID [^.]+\. It can be installed alongside an F-Droid-signed build using [^;]+; Android keeps their app data separate, and one cannot update the other\. GitHub release updates must be signed with the GitHub release key\.",
            "GitHub release builds use Android application ID io.github.allen_s_projects_d.milauncher.release. This new identity installs as a separate Android application from earlier miLauncher beta APKs; Android does not automatically migrate private app data between package IDs. Export any data you need before removing an older installation.",
            s,
        )
        s = s.replace(
            "miLauncher is based on the open-source Kvaesitso project. Upstream copyright notices and license terms are retained. The launcher is distributed under GPL-3.0-or-later; the plugin SDK modules (plugins/sdk and core/shared) are licensed under Apache-2.0.\n\nCopyright notices identify the original authors and contributors. The miLauncher name and artwork identify this fork and do not transfer ownership of upstream contributions.",
            "miLauncher is an independently maintained application derived from the open-source Kvaesitso codebase originally developed by MM2-0 and its contributors. We credit the upstream authors and contributors and retain their copyright notices and applicable license terms. miLauncher is not affiliated with or endorsed by the upstream maintainers. The launcher is distributed under GPL-3.0-or-later; the plugin SDK modules (plugins/sdk and core/shared) are licensed under Apache-2.0. The miLauncher name, package namespace, plugin identifiers, and artwork identify this independent project and do not transfer ownership of upstream contributions.",
        )

    if rel == "docs/docs/contributor-guide/index.md":
        s = s.replace(
            "miLauncher is a community-maintained continuation of the Kvaesitso codebase. Contributions are welcome, whether you are improving code, documentation, translations, or plugin examples.",
            "miLauncher is an independently maintained Android application derived from the open-source Kvaesitso codebase. It has its own product identity, package namespace, plugin contract, and release process. Upstream authorship and licensing are credited in the project README and preserved in the source. Contributions are welcome across code, documentation, translations, and plugin examples.",
        )

    if rel == "docs/docs/developer-guide/release.md":
        s = s.replace(
            "F-Droid builds are built without the production signing environment so F-Droid can apply its own reproducible signing process. Do not publish a locally signed fdroidRelease APK as an F-Droid source build.",
            "F-Droid is not currently configured as a build flavor or distribution channel. Do not produce or publish F-Droid APKs until a separate package identity, reproducible build definition, and distribution metadata have been designed and reviewed.",
        )
        start = s.find("### Distribution-specific application IDs")
        end = s.find("## Dependency auditing", start)
        if start < 0 or end < 0:
            raise RuntimeError("Could not find old distribution-ID section")
        s = s[:start] + """### miLauncher application identity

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

""" + s[end:]

    if rel == "plugins/sdk/build.gradle.kts":
        for a, b in [
            ('name = "Kvaesitso SDK"', 'name = "miLauncher Plugin SDK"'),
            ('description = "Plugin SDK for the Kvaesitso launcher"', 'description = "Plugin SDK for miLauncher"'),
            ('url = "https://kvaesitso.mm20.de"', 'url = "https://github.com/allen-s-projects-D/miLauncher"'),
            ('id = "MM2-0"', 'id = "allen-s-projects-D"'),
            ('name = "MM2-0"', 'name = "miLauncher contributors"'),
            ('url = "https://github.com/MM2-0"', 'url = "https://github.com/allen-s-projects-D"'),
            ('scm:git:git://github.com/MM2-0/Kvaesitso.git', 'scm:git:git://github.com/allen-s-projects-D/miLauncher.git'),
            ('scm:git:ssh://github.com:MM2-0/Kvaesitso.git', 'scm:git:ssh://github.com:allen-s-projects-D/miLauncher.git'),
            ('https://github.com/MM2-0/Kvaesitso/tree/main/plugins/sdk', 'https://github.com/allen-s-projects-D/miLauncher/tree/main/plugins/sdk'),
        ]:
            s = s.replace(a, b)

    if rel == "docs/docs/developer-guide/plugins/get-started.md":
        s = s.replace(
            'implementation("io.github.allen_s_projects_d.milauncher:plugin-sdk:2.3.0")',
            'implementation("io.github.allen_s_projects_d.milauncher:plugin-sdk:2.4.0")',
        )
        s = s.replace(
            "The source tree's SDK version is tracked in gradle/libs.versions.toml. Review the",
            "Use the miLauncher-owned Maven coordinate when the independent SDK artifact is published. The source tree's SDK version is tracked in gradle/libs.versions.toml. Review the",
        )

    if rel == "docs/docs/developer-guide/plugins/compatibility.md":
        s = s.replace(
            "The latest published Maven Central coordinate remains io.github.allen_s_projects_d.milauncher:plugin-sdk:2.3.0; the 2.4.0 artifact must be published before\nexternal plugins can depend on it.",
            "The miLauncher SDK source has not yet been published under its independent Maven coordinate. Do not use the former upstream Maven artifact as a substitute; publish and verify the miLauncher-owned artifact before directing external plugin developers to it.",
        )

    if s != old:
        path.write_text(s, encoding="utf-8")
        return True
    return False


def rename_package_dirs() -> int:
    dirs = [
        p for p in ROOT.rglob("*")
        if p.is_dir()
        and not any(part in SKIP for part in p.relative_to(ROOT).parts)
        and OLD_PATH in p.as_posix()
    ]
    n = 0
    for p in sorted(dirs, key=lambda x: len(x.parts), reverse=True):
        dest = Path(p.as_posix().replace(OLD_PATH, NEW_PATH))
        if dest == p:
            continue
        dest.parent.mkdir(parents=True, exist_ok=True)
        if dest.exists():
            for child in p.iterdir():
                target = dest / child.name
                if target.exists():
                    raise RuntimeError(f"Package directory merge conflict: {target}")
                shutil.move(str(child), str(target))
            p.rmdir()
        else:
            p.rename(dest)
        n += 1
    return n


def main() -> None:
    changed = 0
    for p in ROOT.rglob("*"):
        if not p.is_file() or any(part in SKIP for part in p.relative_to(ROOT).parts):
            continue
        if ".github/workflows" in p.relative_to(ROOT).as_posix():
            continue
        if p.relative_to(ROOT).as_posix() in SELF:
            continue
        if edit(p):
            changed += 1

    renamed = rename_package_dirs()
    # Keep this temporary runner until the migrated commit has been pushed.
    # The workflow files are managed separately because the Actions token cannot
    # update workflow definitions without the repository's Workflows permission.
    funding = ROOT / ".github/FUNDING.yml"
    if funding.exists():
        funding.unlink()

    app_gradle = (ROOT / "app/app/build.gradle.kts").read_text(encoding="utf-8")
    if OLD in app_gradle or 'applicationId = "io.github.allen_s_projects_d.milauncher"' not in app_gradle:
        raise RuntimeError("App application ID migration did not complete")
    if "productFlavors" in app_gradle or "flavorDimensions" in app_gradle:
        raise RuntimeError("Legacy distribution flavors remain")
    leftovers = []
    for p in ROOT.rglob("*"):
        if not p.is_file() or p.suffix.lower() not in {
            ".kt", ".java", ".kts", ".xml", ".md", ".yml", ".yaml", ".toml",
            ".properties", ".gradle", ".pro", ".txt", ".html", ".js", ".ts",
            ".json", ".sh", ".py", ".svg", ".css", ".cfg", ".conf",
        }:
            continue
        if any(part in SKIP for part in p.relative_to(ROOT).parts):
            continue
        if ".github/workflows" in p.relative_to(ROOT).as_posix():
            continue
        if p.relative_to(ROOT).as_posix() in SELF:
            continue
        try:
            content = p.read_text(encoding="utf-8")
        except (OSError, UnicodeDecodeError):
            continue
        if OLD in content:
            leftovers.append(p.relative_to(ROOT).as_posix())
    if leftovers:
        raise RuntimeError("Old namespace still present: " + ", ".join(leftovers[:50]))

    summary = [
        "## miLauncher independent identity migration",
        f"- Text files updated: {changed}",
        f"- Source package directories renamed: {renamed}",
        f"- Application ID base: {NEW}",
        "- Removed upstream distribution flavors and retained build-type suffixes.",
        "- Removed inherited sponsorship metadata pending an explicit miLauncher sponsorship setup.",
    ]
    Path(os.environ.get("GITHUB_STEP_SUMMARY", "/tmp/milauncher-identity-summary.md")).write_text(
        "\n".join(summary) + "\n", encoding="utf-8"
    )
    print("\n".join(summary))


if __name__ == "__main__":
    main()
