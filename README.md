<p align="center">
  <img src="fastlane/metadata/android/en-US/images/featureGraphic.png" width="100%" alt="Sprich — Your words, on your phone. Offline dictation for Android in English, German, Spanish and French.">
</p>

<p align="center">
  <a href="#get-started"><strong>Get started</strong></a> &nbsp; · &nbsp;
  <a href="#the-voice-bar">Gestures</a> &nbsp; · &nbsp;
  <a href="#what-stays-on-your-phone">Privacy</a> &nbsp; · &nbsp;
  <a href="docs/DEVELOPMENT.md">Build from source</a> &nbsp; · &nbsp;
  <a href="release/RC22.md">Release notes</a>
</p>

**Sprich is a voice keyboard for Android.** Tap a text field in your notes, messages or email. Speak when the bar says **Listening…** and pause to insert your words. One tap takes you back to your typing keyboard.

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5-keyboard.png" width="31%" alt="The Sprich voice bar listening in the practice field, with a stop button and a keyboard switch">
  &nbsp;
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3-settings.png" width="31%" alt="Voice typing settings with Automatic selected, offline speech files ready and writing cleanup off">
  &nbsp;
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4-vocab.png" width="31%" alt="Personal vocabulary with guided word learning and manual correction rules">
</p>

<p align="center"><strong>English · Deutsch · Español · Français</strong><br>
Android 8.0+ &nbsp; · &nbsp; ARM64 &nbsp; · &nbsp; No account, ads or subscription</p>

## Get started

**Sprich is in testing.** The first public beta is planned for Zapstore. There is no official public APK yet. Developers can [build the Android app](docs/DEVELOPMENT.md) today.

1. **Open Sprich** and allow microphone access. Listening starts when the keyboard opens by default. Turn off **Start when the keyboard opens** if you prefer to tap first.
2. **Download the speech files** over Wi-Fi. Once installed, both dictation modes work offline.
3. **Enable and select Sprich** in Android’s keyboard settings. Use the practice field on the home screen to try a sentence.
4. **Speak, then pause.** Sprich inserts the finished phrase where your cursor is. Tap the bar to finish or use the keyboard button to switch back.

### Choose how you speak

| | When to use it | One-time download |
| --- | --- | --- |
| **Automatic** | Switch languages between phrases. Sprich detects the language of each phrase. | About 270 MB |
| **Accurate** | Stick with one language and skip language detection. | About 154 MB on its own, or nothing extra after Automatic |

Both modes use the same [Canary recognizer](docs/MODELS.md). Your interface language and your dictation language are independent.

### Teach Sprich a name

Open **Settings → Personal vocabulary → Teach Sprich a word**. Say the name three times, then type the spelling you want or select a single app or contact. Review the forms Sprich heard and choose which ones to correct. You can also add a rule by hand.

[How word learning works](docs/VOCABULARY_LEARNING.md) · [What the name picker can read](docs/LOCAL_NAME_LEARNING.md)

## The voice bar

| Gesture | Action |
| --- | --- |
| Tap | Start or finish dictation. Tap while the bar says Writing to cancel. |
| Swipe left quickly | Delete a word or symbol. Tap **Undo** to restore it. |
| Swipe left slowly or farther | Delete the last phrase. Hold at the end to keep deleting sentences. |
| Swipe right | Toggle Whisper mode for quiet speech. |
| Swipe up past the bar | Switch to your typing keyboard. |
| Swipe down | Stop listening and hide Sprich. |
| Hold still for 2½ seconds | Open Sprich settings. |

Moving the cursor, changing the selection or leaving the field cancels words that are still waiting to be inserted. Review your text before sending it.

## What stays on your phone

By default, speech recognition runs on your device. Sprich has no account system, analytics or dictation server. It reads nearby text locally to check where to insert, delete or undo. Password and PIN fields block dictation. Fields marked private by the receiving app require a manual tap to start.

If an insertion fails, Sprich can hold one recovery draft in memory for up to two minutes. You decide whether to discard it or put it in the practice field.

**Online services are optional.** Voice recognition can send audio to a provider you choose. Writing cleanup can send the transcript and relevant vocabulary. Each feature needs your own key, a connection check and separate activation. Provider policies and charges apply.

[Privacy notice](docs/PRIVACY.md) · [Personal API setup](docs/PERSONAL_APIS.md) · [Known limitations](docs/KNOWN_LIMITATIONS.md)

## Inside Sprich

- **Build and test** with the [developer guide](docs/DEVELOPMENT.md), [Android QA editor](qa-editor/README.md) and [release workflow](.github/workflows/ci.yml).
- **Explore the design** in the [architecture overview](docs/ARCHITECTURE.md), [speech models](docs/MODELS.md) and [native runtime notes](native/README.md).
- **Check the evidence** in the [RC22 measurements](release/RC22.md), [accuracy comparison](docs/BAKEOFF_2026-10-25.md) and [new model evaluation](docs/LOCAL_MODELS_2026-12-20.md).
- **Report a problem** in [GitHub Issues](https://github.com/mariusschober/sprich/issues). Include Android version, device model and steps using sample text. Leave private audio, credentials and personal messages out of reports.

The app source is [MIT licensed](LICENSE). Speech models and runtime components have [separate terms and attributions](licenses/README.md). See [third-party notices](licenses/THIRD_PARTY_NOTICES.txt) or **Settings → Licenses and notices**.
