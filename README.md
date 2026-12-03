<p align="center">
    <a href="https://github.com/yogeshpaliyal/Deepr" target="_blank" rel="noopener noreferrer">
        <img width="100" src="./app_logo.png" alt="Deepr logo" />
    </a>
</p>

<p align="center"><b>Deepr</b>, save links and app deep links. Open them in one tap.</p>
<p align="center">
<a href="https://github.com/yogeshpaliyal/Deepr/releases/latest"><img alt="GitHub release" src="https://img.shields.io/github/v/release/yogeshpaliyal/Deepr?style=flat-square" /></a>
<a href="https://github.com/yogeshpaliyal/Deepr/releases"><img alt="GitHub downloads" src="https://img.shields.io/github/downloads/yogeshpaliyal/Deepr/total?style=flat-square" /></a>
<a href="https://f-droid.org/packages/com.yogeshpaliyal.deepr/"><img alt="F-Droid" src="https://img.shields.io/f-droid/v/com.yogeshpaliyal.deepr?style=flat-square" /></a>
<a href="https://github.com/yogeshpaliyal/Deepr/commits"><img alt="GitHub last commit" src="https://img.shields.io/github/last-commit/yogeshpaliyal/Deepr?style=flat-square" /></a>
<a href="https://github.com/yogeshpaliyal/Deepr/actions/workflows/master-apk.yml"><img alt="Build" src="https://img.shields.io/github/actions/workflow/status/yogeshpaliyal/Deepr/master-apk.yml?branch=master&style=flat-square&label=build" /></a>
<a href="https://github.com/yogeshpaliyal/Deepr/blob/master/LICENSE"><img alt="License" src="https://img.shields.io/github/license/yogeshpaliyal/Deepr?style=flat-square" /></a>
<a href="http://androidweekly.net/issues/issue-685"><img alt="Android Weekly #685" src="https://img.shields.io/badge/Android%20Weekly-%23685-2CA3E6?style=flat-square" /></a>
<br />
<a href="https://github.com/yogeshpaliyal/Deepr/releases/latest">Download</a> ·
<a href="https://play.google.com/store/apps/details?id=com.yogeshpaliyal.deepr">Play Store</a> ·
<a href="https://f-droid.org/packages/com.yogeshpaliyal.deepr/">F-Droid</a> ·
<a href="https://hosted.weblate.org/engage/deepr/">Translate</a> ·
<a href="https://github.com/yogeshpaliyal/Deepr/issues">Issues</a>
</p>

![Deepr](./fastlane/metadata/android/en-US/images/featureGraphic.png)

---

## What is Deepr?

Deepr is a native Android app for storing, organizing and testing links. Save any URL or app deep link, tag it, find it again with search and sort, and open it in one tap. It is built with Jetpack Compose and Material 3 Expressive and has no tracking in the open source builds.

<p align="center">
  <img width="15%" src="./fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" alt="Screenshot 1" />
  <img width="15%" src="./fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" alt="Screenshot 2" />
  <img width="15%" src="./fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" alt="Screenshot 3" />
  <img width="15%" src="./fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" alt="Screenshot 4" />
  <img width="15%" src="./fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" alt="Screenshot 5" />
  <img width="15%" src="./fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" alt="Screenshot 6" />
</p>

## Quick start

Install Deepr from any of these sources:

| Source | Link |
|---|---|
| GitHub Release | [Download](https://github.com/yogeshpaliyal/Deepr/releases/latest) |
| F-Droid | [Download](https://f-droid.org/packages/com.yogeshpaliyal.deepr/) |
| Play Store | [Download](https://play.google.com/store/apps/details?id=com.yogeshpaliyal.deepr) |
| Play Store (all features unlocked) | [Download](https://play.google.com/store/apps/details?id=com.yogeshpaliyal.deepr.pro) |
| Latest master build | [Download APK](https://github.com/yogeshpaliyal/Deepr/releases/download/latest-master/app-debug.apk) |

All sources support cross-platform updates. For example, if you installed the app from F-Droid, you can update it from any of the other sources.

## Features

- [x] Search and sort your links
- [x] Open counter for every link
- [x] Home screen shortcuts
- [x] Import and export links
- [x] QR codes: generate and scan
- [x] Organize links by tags
- [x] Manage multiple profiles
- [x] Save a link by sharing it from another app (Chrome, etc.)
- [x] **Silent save:** save links from the share sheet without opening the app
- [x] Save links to a Markdown file in local storage (works with Obsidian)
- [x] **Local network server:** access and manage links from other devices on the same network

## Editions

**GitHub Release & F-Droid**: free and open source, no analytics

- [x] Every feature listed above

**Play Store**: free

- [x] Every feature listed above
- [x] Firebase Analytics

**Play Store Pro**: all features unlocked

- [x] Every feature listed above
- [x] Firebase Analytics
- [x] Google Drive backup
- [x] Profile-specific themes

## Tech stack

- **UI:** Jetpack Compose with Material 3 Expressive
- **Navigation:** Jetpack Compose Navigation 3
- **ViewModel:** Android ViewModel
- **Database:** SQLDelight
- **Dependency injection:** Koin
- **Asynchronous operations:** Kotlin Coroutines
- **HTTP client & server:** Ktor

## Translations

[![Translation status](https://hosted.weblate.org/widget/deepr/horizontal-auto.svg)](https://hosted.weblate.org/engage/deepr/)

Want to help translate Deepr? [Contribute on Weblate](https://hosted.weblate.org/engage/deepr/).

## Stats

GitHub release downloads, stars, forks and open issues are saved once a day to the
[`stats` branch](https://github.com/yogeshpaliyal/Deepr/tree/stats) by the `Stats snapshot`
workflow (`.github/workflows/stats.yml`). The data comes only from GitHub's own APIs; the app
itself has no analytics or tracking.

Repo views, clones and referrers are optional. GitHub's traffic API can't be read with the
default Actions token, so to collect them create a fine-grained personal access token with
**Administration: Read-only** access to this repository and save it as the `TRAFFIC_TOKEN`
repository secret. Without it, the workflow skips the traffic files and records everything else.

## License

[![license](https://img.shields.io/github/license/yogeshpaliyal/Deepr?style=flat-square)](https://github.com/yogeshpaliyal/Deepr/blob/master/LICENSE)

Deepr is open source under the GPL-2.0 license.

## Contributing

Issues and pull requests are welcome. Special thanks to [ARME](https://github.com/ALE-ARME) for the unconditional commitment to quality assurance.

<a href="https://github.com/yogeshpaliyal/Deepr/graphs/contributors"><img src="https://contrib.rocks/image?repo=yogeshpaliyal/Deepr" alt="Contributors" /></a>

## Star history

<a href="https://www.star-history.com/#yogeshpaliyal/Deepr&type=date&legend=bottom-right">
 <picture>
   <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=yogeshpaliyal/Deepr&type=date&theme=dark&legend=bottom-right" />
   <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=yogeshpaliyal/Deepr&type=date&legend=bottom-right" />
   <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=yogeshpaliyal/Deepr&type=date&legend=bottom-right" />
 </picture>
</a>
