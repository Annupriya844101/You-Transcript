# You Transcript

An Android speech-to-text starter app built with Kotlin and Jetpack Compose.

## Current MVP
- Hindi, English and Hinglish (Hindi language recognition setting)
- Offline-preferred and online speech-service modes
- Live microphone transcription
- Editable transcript and copy action
- GitHub Actions debug APK build

## Important limitations
The current MVP uses Android's installed speech-recognition service. Offline mode requests on-device/offline recognition, but availability and language packs depend on the phone and installed speech service. Online mode may use a network service. This first version does **not yet** include embedded Whisper.cpp, audio/video file transcription, word timestamps, transcript history, or TXT/PDF/SRT export. Those need to be added and tested in later stages.

## Build
Run `gradle assembleDebug` with JDK 17 and Android SDK configured, or use the GitHub Actions workflow. The generated debug APK is uploaded as a workflow artifact.
