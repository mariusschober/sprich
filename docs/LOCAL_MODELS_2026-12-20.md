# Which local speech model should Sprich use?

20 December 2026 · Keep the verified offline stack for this beta. Test TinyASR first for live feedback, then TranscribePsy2 for final text. Neither has outperformed Sprich in a matched Android trial. Neither can remove Android's keyboard animation.

## What speed means

1. **Open the keyboard and start recording.** Sprich now starts the recorder before constructing the transcription models. Process startup, verification of installed bytes, voice detection and Android scheduling matter here. A smaller download helps only part of this wait.
2. **Show the first words.** For live text, use a streaming model and show provisional results inside the bar. Keep word deletion, commands and editor insertion limited to a verified final result. An incorrect early partial is harmless in the bar and costly if treated as a command.
3. **Insert after the pause.** The October phone harness recorded 2,427 ms median after playback for 28 successful insertions out of 30. Its separate frozen-clip language detector run measured 679 ms median. These are different trials. Do not subtract medians to predict a new phone time. Accurate already skips language detection when a fixed language is acceptable.

## Candidates

**1. [Telegram TinyASR](https://huggingface.co/TelegramMessenger/TinyASR) and [TinyLID](https://github.com/dkaraush/tinyasr).** The two packs covering English/Spanish and French/German are 32,201,841 and 32,274,593 bytes. The detector adds 3,877,996 bytes. Together they are 68,354,430 bytes, about 75% smaller than the current 269,897,189-byte Automatic archives. The tested implementation uses its own Silero file too, bringing those four downloads to 70,291,291 bytes before app/runtime overhead. The two ASR packs are separate, so automatic switching may require holding both in memory or paying a cold switch. The model and runtime list GPL-3.0. Review licensing and distribution for Sprich's MIT project before integration. No code or weights are included in Sprich.

**Isolated feasibility check.** Verified model bytes against [Hugging Face metadata](https://huggingface.co/TelegramMessenger/TinyASR/tree/444b8ff30da9237f4b0e9532bf483d158dde40cb/models) and the [pinned runtime tree](https://github.com/dkaraush/tinyasr/tree/27a9038d667b49350b529dfcadb45c210f98be75). The two gzip containers for TinyLID differed by 16 bytes but contained identical decompressed data. Ran single-threaded WebAssembly in Node 22 on macOS, greedy streaming, 100 ms input blocks at 16 kHz, with the expected language supplied separately to each ASR session. TinyLID ran independently on 1 second, 1.75 seconds and the full recording. All nine labels matched across three public clips. This was an isolated check of two components, without routing between packs.

| Fixture | First nonempty partial after this much audio | Observation |
|---|---:|---|
| Canary archive en.wav | 0.4 s | Early partial “Ask.” Later punctuation changed. |
| Canary archive de.wav | 0.8 s | First word “Alles”. Final sentence retained the German proverb. |
| QA editor jfk.wav | 0.7 s | Early partial “Answer.” was unreliable. This overlaps the source of the shorter English example. |

These durations measure input consumed, not live elapsed time. The detector used short-input mode on the raw clips. French, Spanish, out-of-set languages, accents, noise, Android performance and memory remain untested. No accuracy ranking follows from three samples. A native Android experiment should compare the detector alone with the current Whisper path and test the full streaming package independently.

**2. [QVAC TranscribePsy2 250M EU](https://huggingface.co/qvac/TranscribePsy2-250M-EU-sub-ggufs).** All four target languages are in the eight-language model. Apache-2.0 weights. [Q4 and Q5 artifacts](https://huggingface.co/qvac/TranscribePsy2-250M-EU-sub-ggufs/tree/f1e93df6b578d31f9f48a74b588f3de6c7206cab) are 188,327,616 and 221,505,216 bytes. Start with Q5 for the smaller reported accuracy penalty. It is batch-only. The [runtime](https://github.com/tetherto/qvac-fabric-speech.cpp) lists ARM64 Android, subject to engine-specific coverage. Validate the specific build, 16 KB support, language identification and unsupported-language behavior before assuming it can replace the whole pipeline. No phone measurements here.

**3. [Cohere Transcribe 2 Nano](https://huggingface.co/CohereLabs/cohere-transcribe-2.0-nano) and [IBM Granite Speech 5 TurboCTC](https://huggingface.co/ibm-granite/granite-speech-5.0-470m-turboctc).** Both list Apache-2.0 and cover the required languages. Cohere's 450M model includes language detection. IBM's 470M model is a throughput candidate. Neither has a verified size, RAM or first-word advantage in this APK. Keep them behind the two smaller candidates.

**Current choice.** [Canary 180M Flash](https://huggingface.co/nvidia/canary-180m-flash) with Whisper Tiny remains the reference. The repository's [earlier comparison](BAKEOFF_2026-10-25.md) found Parakeet TDT 0.6B v3 faster to decode but German mean word error rose from 6.6% to 9.6% and loaded PSS more than doubled. Canary's subsequent quiet-speech fix brought mean error to 7.1% over the frozen 200-clip set. Use that corrected baseline. Quoted phone results are repository history. They were not reproduced in December.

## Promotion test

Replay the [same 200 speech and 20 negative cases](bakeoff/fleurs-test-manifest.json) on the same physical phone, then add short names, bilingual switches, background speech and unsupported languages. Include the first phrase after switching packs. Measure tap to recorder, first stable partial, end of speech to correct insertion, language errors, per-language word error, peak and warm PSS, battery and sustained stability. Preserve the existing regression bounds, field ownership, cancellation, password and no-double-insert requirements. Do not enable a language guess from an early prefix in the current production path.
