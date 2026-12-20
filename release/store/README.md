# Zapstore listing assets

The [beta listing](../../zapstore.yaml) references the English images in [Fastlane](../../fastlane/metadata/android/en-US/images). English, German, French and Spanish listing copy is available. Check the actual catalog rendering and approve the images against the permanent-key build before publication.

These are unedited 1080 × 2340 screen captures from non-debuggable QA-signed ARM64 builds on a disposable Android 16 emulator. English interface, font scale 1.0, empty vocabulary and no personal content. The welcome, Settings and vocabulary screens are from 1.0.0-rc21 (98), source eac2680. The Home and keyboard images are from 1.0.0-rc22 (99), source 9c740e8, after both in-app downloads with airplane mode on. The keyboard image demonstrates the listening state only.

## Carousel order and alt text

1. A stop button, “Listening…” and a keyboard switch appear below the empty Sprich practice field.
2. Sprich is ready to dictate on device in English, German, Spanish and French.
3. Settings shows Automatic selected, offline speech files ready and writing cleanup off.
4. Personal vocabulary offers a guided word lesson or a manually added rule.
5. The Sprich welcome screen explains the one-time download and optional online services.

The existing 512 × 512 icon uses the launcher paths in [icon.svg](icon.svg). The optional 1024 × 500 [feature graphic](feature-graphic.svg) is outside the configured carousel. The SVG exports used Sharp 0.35.4.
