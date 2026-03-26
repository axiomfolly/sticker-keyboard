# Sticker Keyboard

A custom Android sticker keyboard (IME) that works in any app — WhatsApp, Signal, Telegram, and more. No ContentProvider hacks, no app-specific setup.

## How it works

Uses Android's `InputConnectionCompat.commitContent()` to send sticker images directly to any focused text field. Enable it once as a keyboard, then switch to it whenever you want to send a sticker.

## Setup

1. Install the APK
2. Create packs and add stickers in the app
3. **Settings → General Management → Keyboard → On-screen keyboard → Manage keyboards** → enable "Sticker Keyboard"
4. When chatting, tap the keyboard icon → switch to Sticker Keyboard
5. Tap any sticker → it appears in the chat

## Adding stickers

- Tap the **+** button in a pack to pick images from gallery (multi-select supported)
- Or share any image directly: **Google Photos → tap subject → Share → Sticker Keyboard → pick pack**

## Tech Stack

- Kotlin + Jetpack Compose (management UI)
- Android IME / InputMethodService (keyboard view)
- RecyclerView (keyboard sticker grid)
- Room (local database)
- Coil (image loading)
- EXIF rotation correction
- WebP compression (512×512, <100KB)

## Build

```
./gradlew assembleDebug
```

- minSdk: 28
- targetSdk: 35
- JDK: 17
