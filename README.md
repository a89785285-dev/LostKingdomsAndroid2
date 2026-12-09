# LOST KINGDOMS — Native Android Prototype

A native Android 3D game starter built with **Kotlin + OpenGL ES 3.0**. No Unity, Godot, Unreal, or other game engine is used.

## Included
- Android Activity and OpenGL ES 3.0 rendering surface.
- A simple 3D island scene with water, sand, trees, a cabin, and a placeholder player.
- On-screen left-side movement joystick.
- Basic player, camera, inventory, seven-kingdom, and local-save data foundations.
- Landscape mobile layout.
- GitHub Actions workflow to build a debug APK.

## Build
Requirements: JDK 17, Android SDK Platform 35, Gradle 8.9 or compatible wrapper.

Run from the project root:

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Current prototype limitations
This is the first technical foundation, not the complete game described in the GDD. The player is currently represented by simple 3D shapes. Character models, animation, harvesting interactions, inventory UI, building placement, NPC schedules, quests, audio, weather, and the remaining kingdoms are planned milestones.

The project has not been compiled or tested on a physical Android device. Build and device testing are required before treating the APK as release-ready.
