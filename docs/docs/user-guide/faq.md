---
sidebar_position: 3
---

# Frequently Asked Questions

## How do I get app icons on the home screen?

There are two options:

1. Enable **Settings → Home screen → Dock**.
2. Open the widgets list, select **Edit widgets → Add widget → Favorites**, and add the Favorites widget to the home screen.

## What are the categories "Personal", "Private", and "Work" above the app grid?

These categories represent Android's different profiles. Profiles are isolated spaces on your device that can contain separate apps, accounts, and data.

**Personal** is the main profile.

**Work** is a work profile. Learn more about [Android work profiles](https://www.android.com/enterprise/work-profile/). Apps such as [Insular](https://f-droid.org/de/packages/com.oasisfeng.island.fdroid/) or [Shelter](https://f-droid.org/de/packages/net.typeblog.shelter/) can also help manage work profiles.

**Private** is Android's private space feature, available on Android 15 and newer. See [Google's private space documentation](https://support.google.com/android/answer/15341885?hl=en).

## Can I remove or customize the clock?

Yes. Open **Settings → Home screen → Clock** and select a different style. The empty style removes the clock.

## The toggle to grant notification access or enable the accessibility service is disabled

See [Restricted Settings on Android 13+](/docs/user-guide/troubleshooting/restricted-settings).

## The launcher keeps asking for notification access or accessibility access

See [Recurring Permission Requests](/docs/user-guide/troubleshooting/granted-permissions).

## I cannot update to the latest version

Android requires compatible application IDs and signing certificates for in-place updates. See [Launcher Cannot Be Updated](/docs/user-guide/troubleshooting/update-not-installed).

## Why is wallpaper blur not supported on my device?

Wallpaper blur requires Android 12 or newer, battery saver to be disabled, and device support for [cross-window blur](https://source.android.com/docs/core/display/window-blurs). The device manufacturer controls whether this capability is enabled.

## How can I install a development or nightly build?

Follow the [Download and install guide](/docs/user-guide/downloads). Development APKs are workflow artifacts, may contain incomplete changes, and are not stable releases. Scheduled signing is disabled for this repository because scheduled workflows on forked repositories do not receive repository secrets. A maintainer must manually run the workflow after configuring signing secrets.

## Is miLauncher available on Google Play or F-Droid?

This repository does not currently provide a Google Play listing or an F-Droid distribution. Check the [official GitHub Releases page](https://github.com/allen-s-projects-D/miLauncher/releases) for beta and stable APK availability.
