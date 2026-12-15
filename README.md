# LAFZ AI — Phase 1 (Core Offline Voice Dictionary)

## What is included in Phase 1
- **Android Studio Kotlin + Jetpack Compose (Material 3) project** (`app/`).
- **Pre-populated Room SQLite database** (`app/src/main/assets/lafz_seed.db`) with indexed lookup, multi-sense Urdu meanings, IPA/pronunciation, simple Urdu explanations, synonyms/antonyms, and bilingual examples.
- **Voice Input (`VoiceInputManager.kt`)**: Single-word English speech recognition with explicit `RECORD_AUDIO` permission handling.
- **Urdu & English TTS (`LafzTtsManager.kt`)**: Spoken Urdu meaning (`ur-PK`) and English pronunciation playback with adjustable speed.
- **Home Screen (`HomeScreen.kt`)**: Pure White `#FFFFFF` + Sky Blue `#38BDF8` + Deep Tech Blue `#1677D2` UI with central voice button, search bar, autocomplete, Word of the Day, Recent Searches, Favourites, and live Online/Offline badge.

## How to run in Android Studio
1. Extract `LafzAI-Phase1.zip` and open the `LafzAI` folder in **Android Studio (Ladybug or newer)**.
2. Let Gradle sync (requires internet on your machine to download AndroidX/Room/Compose dependencies).
3. Run on an Android smartphone or emulator (API 26+).
4. **Urdu Font Licensing Note**: Before bundling *Jameel Noori Nastaleeq*, verify its redistribution license. As an open-licensed alternative, you can download Google's **Noto Nastaliq Urdu** (OFL-1.1) and place it in `app/src/main/res/font/`.
