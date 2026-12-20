# Build and test Sprich

Sprich targets Android 16 (API 36), supports Android 8 (API 26) and later, and ships ARM64 native code. Use JDK 17, Android SDK 36, Build Tools 36.0.0, NDK 27.0.12077973 and Python 3.9 or later. Set `ANDROID_HOME` or configure the SDK in Android Studio. Use the Gradle wrapper in the repository root.

## Development build

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
python3 scripts/verify-locales.py
python3 scripts/check-zapstore.py --metadata-only
```

The development APK is at `app/build/outputs/apk/debug/app-debug.apk`. Its package is `com.sprich.app.debug`. It includes developer tools, can coexist with the release app and uses separate data. Android can display both keyboards as Sprich. Check the package before selecting one. Use public sample text when testing.

To install on an authorized ARM64 test device, identify the serial with `adb devices -l`. Check any existing installation’s package, version and signing certificate before replacing it. With a matching certificate and an eligible version, use an in-place update.

```sh
adb -s "$SERIAL" install -r app/build/outputs/apk/debug/app-debug.apk
```

A signature conflict or downgrade is a reason to stop and check the installation. Uninstalling or clearing app data removes local vocabulary, preferences and speech files. Android backup is disabled.

Follow [first setup](../README.md#get-started). Speech files are downloaded by the app and verified against the [model manifest](MODELS.md). The optional [QA editor](../qa-editor/README.md) exercises native text fields, password and PIN handling, a WebView and public audio fixtures without adding test components to the release package.

## Reproduce the RC22 release configuration

The release package is `com.sprich.app`. A release build uses R8 and resource shrinking. Version name and code must be explicit. The following assumes a checkout without release signing configured.

```sh
./gradlew -PsprichVersionCode=99 -PsprichVersionName=1.0.0-rc22 \
  :app:lintRelease :app:assembleRelease :app:bundleRelease :app:writeReleaseDependencyInventory
python3 scripts/verify-inputs.py --inventory app/build/reports/release-runtime-dependencies.tsv
python3 scripts/verify-release.py app/build/outputs/apk/release/app-release-unsigned.apk
```

An unsigned APK cannot be installed. For a signed build, use the actual signed output for the verification command. A QA certificate cannot establish public update continuity. Keep private keys and passwords outside source control. For a new release, choose an unused increasing version code and update all four Fastlane changelogs and the release notes reference in [zapstore.yaml](../zapstore.yaml).

## Release evidence

[RC22](../release/RC22.md) records the current QA build. [RC21](../release/RC21.md) covers the original cold-start failure, download and setup tests. The [latency method](LATENCY.md) distinguishes keyboard opening, microphone readiness and end-of-speech to editor insertion. Keep physical and emulator results separate. Source and packaging checks alone cannot establish microphone quality, thermal behavior or battery use.

Run the [GitHub host checks](../.github/workflows/ci.yml) and review [native runtime provenance](../native/README.md) and [distribution terms](../licenses/README.md). For public distribution, follow [signing](../release/SIGNING.md) and [Zapstore submission](../release/SUBMISSION.md). Older [archived reports](archive/README.md) describe their own builds.
