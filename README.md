# ValleSites Android

A native Android companion from AppsValle for [ValleSites](https://vallesites.com).

Browse 24 website designs across six industries, search and save a shortlist, compare packages and prepare a project enquiry. Drafts are saved privately on the device. Export a text brief, share it through a chosen app, or open an email composer; the user reviews and sends it. Live previews and WordPress administration open in the system browser.

This uses native Android Views, not an embedded website. Requires Android 8+. Catalogue and prices are a 25 December 2026 snapshot: confirm the current scope and quote with AppsValle. It is an enquiry companion; it does not process payments or replace the WordPress editor.

## Screenshots

Public catalogue screens only; no customer records.

<img src="docs/screenshots/phone-dark.png" alt="ValleSites native phone interface in dark appearance" width="280">

<img src="docs/screenshots/tablet-light.png" alt="ValleSites catalogue companion at tablet size" width="560">

## Privacy

No Android permissions, analytics or advertising SDKs. Drafts and favourites stay in private storage; Android backup is disabled. Clear drafts in the app. Exported/shared copies are controlled by their destination. The read-only file provider grants temporary access only to the prepared brief.

Source only: no customer records, databases, credentials, signing keys, backups or compiled packages are published.

## Build

Install JDK 17, Python 3, zip and Android SDK command-line tools. Install Android platform 36 and build-tools 36.0.0.

```sh
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk
export ANDROID_PLATFORM=android-36
export ANDROID_BUILD_TOOLS=36.0.0
bash ci/test-policy.sh
APP_VARIANT=release bash build.sh
APP_VARIANT=demo bash build.sh
```

Unsigned APKs appear in `dist/`. Sign separately with Android apksigner and your private key. Updates require the same application ID and signing identity. Never commit keys or passwords.

## Checks

GitHub Actions builds both variants and checks catalogue, pricing, validation and privacy policies. Disposable Android emulator tests exercise navigation, saved designs, draft persistence and file-provider restrictions using fictional data. CI uses a temporary signing identity, retains reports only and does not publish to Google Play.

For a disposable emulator, set `ANDROID_SERIAL` and run `bash ci/test-device.sh`. This reinstalls only the demo and test packages. Local core tests have 14 assertions; native tests have 12 checks. Emulator results do not replace real-phone and accessibility review.

## Licence

Android source: Apache-2.0, see [LICENSE](LICENSE). Branding and service names are not permission to impersonate AppsValle. No WordPress backups or private records are included.
