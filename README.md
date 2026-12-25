# ValleSites Android

A native Android companion from AppsValle for [ValleSites](https://vallesites.com).

Browse 24 website designs across six industries, search and save a shortlist, compare packages and prepare a project enquiry. Top-level Search finds designs and bundled public article summaries offline; live search opens the latest website results in the browser. Contact Tanzania on +255 743 460 858 or Kenya on +254 715 176153 using WhatsApp or the dialler. Nothing is sent or called automatically. Drafts are saved privately on the device. Export a text brief, share it through a chosen app, or open an email composer; the user reviews and sends it. Live previews and WordPress administration open in the system browser.

This uses native Android Views, not an embedded website. Requires Android 8+. Catalogue and prices are a 25 December 2026 snapshot: confirm the current scope and quote with AppsValle. It is an enquiry companion; it does not process payments or replace the WordPress editor.

## Screenshots

Public catalogue screens only; no customer records.

<img src="docs/screenshots/phone-dark.png" alt="ValleSites native phone interface in dark appearance" width="280">

<img src="docs/screenshots/tablet-light.png" alt="ValleSites catalogue companion at tablet size" width="560">

<img src="docs/screenshots/search-phone.png" alt="Native offline design and article search with live website search option" width="280">
<img src="docs/screenshots/contacts-dark.png" alt="Tanzania and Kenya WhatsApp and dialler contacts in dark mode" width="280">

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

For a disposable emulator, set `ANDROID_SERIAL` and run `bash ci/test-device.sh`. This reinstalls only the demo and test packages. Local core tests have 22 assertions; native tests have 22 checks, including intercepted contact and live-search intents. Two additional upgrade checks verify existing draft and shortlist preservation. Emulator results do not replace real-phone and accessibility review.

## Licence

Android source: Apache-2.0, see [LICENSE](LICENSE). Branding and service names are not permission to impersonate AppsValle. No WordPress backups or private records are included.

## Version 1.1.0

Adds global search, a dated offline article index, safe live search URLs, and the same Tanzania/Kenya contact numbers as ValleSites and ValleCards. The package ID and private signing identity stay unchanged, so installing the new APK over 1.0.0 preserves local data. Do not uninstall first. The app still requests zero permissions and makes no background network requests. Live content and WhatsApp open external apps.
