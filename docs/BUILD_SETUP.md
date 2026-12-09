# StudyMate AI - Android build recovery

This review branch restores missing Gradle configuration and Android manifest files based on the existing Android tooling in the GHSS project. **This is not a verified passing build.**

## Changes
- Root Gradle build, settings, project properties and dependency version catalog.
- Gradle wrapper properties (the binary `gradle-wrapper.jar` remains missing).
- AndroidManifest launcher activity and Internet permission.
- .gitignore to exclude sensitive keys, build outputs and signing materials.
- .env.example placeholder (never commit a real key).
- Minimal ProGuard rules placeholder.

## Validation before merging
1. Install a compatible Android Studio, SDK and JDK for the versions in `gradle/libs.versions.toml`.
2. Regenerate the wrapper JAR from a trusted local Gradle installation: `gradle wrapper --gradle-version 9.3.1`.
3. Provide a **development-only** Gemini API key in a local `.env` file; never commit it.
4. Perform a clean Gradle sync and `assembleDebug`.
5. Run `testDebugUnitTest` and verify app flows on an emulator.
6. Fix plugin or dependency compatibility issues found during testing.

## Security notes
- The app currently uses *demo authentication* without real account verification.
- An API key embedded in an Android app is not a production-safe secret. Move Gemini requests behind a secure backend.
- This branch changes the Gemini request key placement from a URL query parameter to a header; it **does not fully secure the client-side key**.
- Review Android storage, backup behavior, signing and package namespace before release.
- Do not merge this branch without checking builds, tests and application behavior.
