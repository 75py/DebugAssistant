# Debug Assistant

An Android app for developers that switches the HTTP proxy and ADB, in the app and from quick settings tiles. README.md describes the setup, the architecture and the tests. This file holds what is easy to get wrong.

## Rules

- **No `INTERNET` permission in the published app.** This matters most, because libraries can add it without anyone noticing. Only the test apps in `acceptance/` and `update/` have it. If a library needs it, do without the library.
- **A change to a screen or a feature includes its acceptance test and its row in `acceptance/CHECKLIST.md`** (in Japanese). CI checks that both name the same tests.
- **A change to the acceptance or update tests is tried on a broken app before the pull request.** Push the branch, start `break-check.yml` on it and read why each test failed. CI fails until then. A new test gets a break of its own in `breaks.json`.
- **A change to what the app keeps (settings, records, permissions, widgets, tiles) includes its test in `update/` and its row in `update/CHECKLIST.md`** (in Japanese).
- **A change to logic includes a unit test** that fails without the change. There is no coverage target, so do not add tests that only repeat the code.
- **The records of the release build change only on purpose.** `app/release-manifest.xml` and `app/gradle.lockfile` hold its permissions, components and libraries. `gradle/verification-metadata.xml` holds the signing keys and checksums of libraries and build tools. Never accept what Gradle generated for it without a comparison with a second source, and list in the pull request what could not be compared. When the Guardrails check fails, find the cause first. Update a record only if the change is intended, and name it in the pull request. Do not silence a finding to get green.
- **The age signal changes nothing in the app.** The answer is thrown away. Do not store, send, show or branch on it. README has the reason and the place.
- **Raising `versionCode` includes release notes** in `metadata/ja-JP/changelogs/<versionCode>.txt` and `metadata/en-US/changelogs/<versionCode>.txt`, up to 500 characters each. List only what users notice, compared with the version now on Google Play, as plain `・` (Japanese) and `•` (English) bullets.
- **Screens follow Material Design** and stay simple.
- **Texts that users read are short and plain**, in Japanese and English: name the feature, then stop. No slogans, and no explanation of what the screen already shows.
- **Releases are made outside this repository.** Do not create tags or GitHub Releases, and do not add signing keys or publishing steps.
- **GitHub Actions are pinned to a commit hash**, with the version in a comment. Keep that for new ones.

## Good to know

- `domain/usecase` holds an interface per action (`EnableProxyUseCase`) and its implementation (`EnableProxyInteractor`). `data/repository` reads and writes the settings. Koin modules connect them: register a new class there.
- The app works only after `WRITE_SECURE_SETTINGS` was granted over ADB. Without it, the app has to show the guide and must not crash.
- The proxy is turned off by writing `:0`, not by deleting the setting.
- Turning ADB off cuts the connection of the tests. Such tests go in `scripts/adb-switch-test.py`, which uses the emulator console, not in `acceptance/`.

## Check your work

JDK 17 and Android SDK 37.

```sh
./gradlew testDebugUnitTest detekt
```

Run what fits the change. A change to documents alone needs no Gradle run. The acceptance tests need an emulator and run in CI for every pull request, so let CI run them, then read its result. When a test fails, fix the cause. Do not skip, loosen or delete the test to get green.

## Commits and pull requests

- Commit subjects are short English imperatives. Titles and bodies of pull requests are in English.
- In the body, say what changes for users, what you checked and how, and what nobody has checked yet, such as a real device. For a changed screen, add pictures from before and after.

## Code Review Rules

- **Network access.** Flag a change that can give the published app the `INTERNET` permission: the manifest, a manifest merge rule, a new or updated library, or a weaker permission check in CI. `acceptance/` and `update/` may have it.
- **Settings that stay behind.** Flag a path that leaves the proxy or ADB in another state than the switch and the tile show, or that loses the host and port that the user typed.
- **Tests that stop testing.** Flag a changed behavior without a change in `acceptance/` or `update/`, and an assertion or a wait that was loosened so that a broken app would pass. Changes that users cannot notice need no new acceptance test.
