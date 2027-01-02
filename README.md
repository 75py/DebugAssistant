# Debug Assistant

Assists Android Developers!

## Features

* Proxy toggle in quick settings
* Adb toggle in quick settings

<img src="metadata/en-US/images/phoneScreenshots/1.png" width="280"> <img src="metadata/en-US/images/phoneScreenshots/3.png" width="280">

## Install

1. Download and install from [Google Play](https://play.google.com/store/apps/details?id=com.nagopy.android.debugassistant)
2. Grant WRITE_SECURE_SETTINGS permission by following command  
`adb shell pm grant com.nagopy.android.debugassistant android.permission.WRITE_SECURE_SETTINGS`
3. Input your proxy settings
4. Add quick setting icons

<img src="images/install_1.png" width="280"> <img src="images/install_2.png" width="280">

## Architecture

```
debugassistant
    ├─data
    │  └─repository
    │      │  GlobalSettingsRepository.kt
    │      │  UserPreferencesRepository.kt
    │      │  ...
    │      └─impl
    │              GlobalSettingRepositoryImpl.kt
    │              UserPreferencesRepositoryImpl.kt
    │              ...
    ├─domain
    │  │  ProxyInfo.kt
    │  │  ...
    │  └─usecase
    │      │  EnableProxyUseCase.kt
    │      │  DisableProxyUseCase.kt
    │      │  ...
    │      └─interactor
    │              EnableProxyInteractor.kt
    │              DisableProxyInteractor.kt
    │              ...
    └─ui
        ├─main
        │      MainActivity.kt
        │      MainViewModel.kt
        │      MainUiState.kt
        │      ...
        └─tile
                ProxyTileService.kt
                ...
```

```mermaid
 classDiagram
    
    MainActivity --> MainViewModel : events
    MainViewModel --> MainActivity : MainUiState
    MainViewModel ..> EnableProxyUseCase
    MainViewModel ..> DisableProxyUseCase
    EnableProxyUseCase <|.. EnableProxyInteractor : implements
    DisableProxyUseCase <|.. DisableProxyInteractor : implements

    EnableProxyInteractor ..> GlobalSettingsRepository
    DisableProxyInteractor ..> GlobalSettingsRepository

    GlobalSettingsRepository <|.. GlobalSettingsRepositoryImpl : implements
```

## Acceptance tests

`acceptance/` drives the release build on an emulator with Google Play, the way a person does:
the permission guide, the proxy and ADB switches in the app and in the tiles, Japanese, the links, the licenses, landscape,
and folding, rotation and a change of the language while the app is open. [GitHub Actions](.github/workflows/acceptance.yml) runs all of them for every pull
request and for `main`. The latest results, with a screenshot of each step, are in the
[acceptance-results](https://github.com/75py/DebugAssistant/tree/acceptance-results) branch.

The main tests, marked with `@OldestAndroid`, also run on Android 9, for `main` and when the tests
change ([workflow](.github/workflows/acceptance-oldest.yml),
[results](https://github.com/75py/DebugAssistant/tree/acceptance-results-oldest)).

[CHECKLIST.md](acceptance/CHECKLIST.md) (in Japanese) lists what the app should do and which test
checks it. The results page shows it with the results, and which screens changed since the last
passing run on `main`. A change on a screen does not fail the run.

If you change a screen or a feature, change its test and CHECKLIST.md in the same pull request. Not covered: real
devices and a real age signal response.

## Tests of an update

`update/` checks what a fresh install cannot show: that nothing is lost when someone who uses the
published version updates the app. It installs the published version, sets it up the way a person does,
installs the new version over it, and looks at the proxy, its settings, the permission that is given with
adb, and the tiles. [GitHub Actions](.github/workflows/update.yml) runs it for every pull request and for
`main`. The results are in the
[acceptance-results-update](https://github.com/75py/DebugAssistant/tree/acceptance-results-update)
branch, and [CHECKLIST.md](update/CHECKLIST.md) (in Japanese) lists what should stay.

Both versions are built from source and signed with **the same test key**. The files that Google Play
delivers, and an update with the real key, are not tested here.

After a new version is published, raise `update-from` in the workflow to its tag. If you save something
new, add it to these tests and to CHECKLIST.md in the same pull request.

## Guardrails

[Guardrails](.github/workflows/guardrails.yml) checks every pull request for things that a review can miss.
It runs once a week as well, because vulnerabilities are also found in libraries that did not change.

| It fails when | What to do |
| --- | --- |
| The permissions, or the screens and services of the release build, differ from [release-manifest.xml](app/release-manifest.xml) | If that is intended, build with `./gradlew :app:assembleRelease`, then run `scripts/check-release-manifest.sh --update` |
| The app contains a library or a version that is not in [gradle.lockfile](app/gradle.lockfile) | If that is intended, run `./gradlew :app:dependencies --configuration releaseRuntimeClasspath --write-locks` |
| A library, or a tool that builds the app, is not signed with a key in [verification-metadata.xml](gradle/verification-metadata.xml), or is not the recorded file | Find out why first. If it comes with an update, compare the file or the key with a second source, such as the [AndroidX source tree](https://android.googlesource.com/platform/prebuilts/androidx/internal/), and record it with that source |
| A library of the app has a [known vulnerability](https://osv.dev) | Update the library |
| Android lint finds a security problem in the code | Fix the code |
| Gradle itself, or the file that starts it, is not the one that Gradle published | Update Gradle with `./gradlew wrapper --gradle-version <version> --gradle-distribution-sha256-sum <checksum>`, and take the checksum from [the list by Gradle](https://gradle.org/release-checksums/) |
| [zizmor](https://docs.zizmor.sh/audits/) finds a risky setting in GitHub Actions or Dependabot | Fix the setting |
| The name of the branch starts with `claude/break-check-` | Do not merge it. The app is broken on purpose there, to see whether the tests notice |

Commit the updated file with the change that needs it, and say in the pull request why it changed.
Only the signature or the checksum is checked for the tools that build the app, such as Gradle plugins. Known
vulnerabilities in them are not.

`verification-metadata.xml` covers the files that run (jar and aar), not their descriptions (pom and module). Gradle can
write new entries with `--write-verification-metadata pgp,sha256 --export-keys`, but it records whatever it downloaded.
Dependabot does not update this file, so its pull requests can fail until the new files are checked and recorded.

## Release notes

Every pull request that raises `versionCode` adds the Google Play release notes for that version,
in Japanese and English, up to 500 characters each. They are sent to Google Play with the release.

```
metadata/ja-JP/changelogs/<versionCode>.txt
metadata/en-US/changelogs/<versionCode>.txt
```

## Store listing

`metadata/<language>/` also holds the Google Play page: the title, the descriptions and the images, in the
layout of fastlane. Edit the files there, not in Play Console, so that they do not drift apart.

## No network access

Debug Assistant must not have the `INTERNET` permission, so it cannot connect to the network by itself.
Libraries can add the permission without anyone noticing, so the acceptance tests look at the permissions
of the release build and fail when it is there (`apk` in `.github/workflows/acceptance.yml`, done by
[android-acceptance](https://github.com/75py/android-acceptance)).
Only the separate test apps in `acceptance/` and `update/` have it, to fold the emulator. They are never published.

## Age signal (California)

This app asks Google Play for the user's age range at launch, because California's
[Digital Age Assurance Act](https://california.public.law/codes/civil_code_section_1798.501)
requires every app developer to do so from January 1, 2027. The app behaves the same for all ages:
the answer is discarded, and is never stored or sent. Where Google Play does not report mandatory
sharing, nothing beyond that check is requested, and any failure is ignored.

- **Where:** `AgeSignal.kt`, called once from `MainActivity.kt`, and the
  `com.google.android.play:age-signals` dependency. Nothing else depends on them.
- **Review:** whenever the target SDK is raised, at least once a year. Check the
  [regions](https://developer.android.com/distribute/age-appropriate-experiences/regional-protections)
  and the [library release notes](https://developer.android.com/google/play/age-signals/release-notes).
  Last reviewed: 2026-12-29 (library 0.0.6).
- **Remove:** if the law no longer applies, delete `AgeSignal.kt`, its call, the dependency, and
  this section.

## License

```
Copyright 2022 75py

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

   http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
