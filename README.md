<div align="center">

<img src="docs/assets/readme-banner.svg" alt="StudyMate AI — Android study companion" width="100%" />

# StudyMate AI

**An Android study companion combining productivity tools with Gemini-powered learning assistance.**

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-9575CD?style=flat-square&logo=kotlin&logoColor=white) ![Jetpack Compose](https://img.shields.io/badge/Jetpack-Compose-3A83F1?style=flat-square&logo=jetpackcompose&logoColor=white) ![Room](https://img.shields.io/badge/Storage-Room%20SQLite-4CC9AF?style=flat-square) ![Gemini](https://img.shields.io/badge/AI-Gemini%20API-87A6FF?style=flat-square)

[Overview](#overview) · [Features](#features) · [Architecture](#architecture) · [Setup](#getting-started) · [Roadmap](#roadmap)

</div>

## Overview

StudyMate AI is a student-focused Android project designed to bring academic planning, self-study and AI-assisted explanations into one interface. It combines local productivity features with an integration to Google's hosted Gemini model. **It does not train a proprietary machine-learning model.**

> **Project status:** Portfolio prototype / ongoing development. The repository currently lacks several standard root Gradle project files; a clean build has **not** been verified from this snapshot. Authentication and API-key handling also need work before production use.

## Features

| Area | Implemented in source |
| --- | --- |
| AI study assistant | Chat interface, explanations, note summarization, study plans and quiz generation via Gemini API |
| Organization | Study planner with assignments, quizzes, exams and due dates |
| Attendance | Track attendance by subject and compare with target percentages |
| Grades | Semester and subject GPA / CGPA workflows |
| Notes | Create, edit, pin, categorize and search notes |
| Flashcards | Create cards and track learning progress |
| Focus | Pomodoro timer and session tracking |
| Quizzes | Quiz interface and stored quiz results |
| Offline data | Room database for core local study records |

These are source-code features, not a claim that every workflow has been independently tested on a device.

## Tech stack

- **Language / UI:** Kotlin, Android Jetpack Compose, Material 3
- **Architecture:** ViewModel, repository and DAO layers; Kotlin coroutines / Flow
- **Local persistence:** Room (SQLite) and Android DataStore
- **AI integration:** Gemini API via a `GeminiService` implementation
- **Testing dependencies:** JUnit, Robolectric and Compose UI testing libraries

## Architecture

```text
app/src/main/java/com/example/
├── MainActivity.kt
├── ui/
│   ├── screens/           # AI, notes, attendance, planner, quiz, focus...
│   └── viewmodel/         # StudyMateViewModel
└── data/
    ├── dao/               # Room data access
    ├── database/          # AppDatabase
    ├── model/             # Local data entities
    ├── repository/        # StudyRepository
    └── service/           # GeminiService, AuthManager
```

## Getting started

1. Clone the repository and open it in Android Studio.
2. Review and restore any missing root Gradle wrapper, settings or version-catalog files before attempting a fresh build.
3. Use a test emulator or device with Android 7.0+ (minimum SDK 24).
4. Configure Gemini credentials securely for **development only**; avoid shipping an unrestricted key inside a mobile application.
5. Sync Gradle, build the project and run it after resolving any environment issues.

**No downloadable APK or verified deployment is provided in this repository at present.**

## Screenshots

Screenshots will be added after verifying the application on a test device or emulator. Until then, screenshots and demo links are intentionally omitted rather than fabricated.

## Security and reliability notes

- The current `AuthManager` simulates login based on input validation; it **does not** verify account credentials with an identity provider.
- The current Gemini integration reads a key through Android `BuildConfig`. API secrets should be handled through a secure backend in any public deployment.
- Test coverage, error handling, dependencies and release configuration require validation before production use.

## Roadmap

- [ ] Restore/verify a reproducible Gradle build and run automated tests
- [ ] Replace demonstration authentication with verified sign-in
- [ ] Move sensitive AI requests behind a secure service
- [ ] Add screenshots and a short recorded demo
- [ ] Add CI checks, architecture diagrams and accessibility improvements
- [ ] Evaluate AI responses with transparent test cases and limitations

## Credits

Developed as an academic/portfolio project. Google AI Studio is referenced in the original project setup; AI-assisted development and external services should be credited where applicable. Contributions by collaborators can be documented after confirmation.

---

<div align="center"><sub>Built to explore responsible AI integration and practical Android engineering.</sub></div>

## 🌐 Personal developer portfolio

The responsive developer portfolio for **M. Maarij Iqbal** is stored in [`docs/index.html`](docs/index.html), with styles, interactions, visual assets and a browser-based test workflow. It features selected Android and web applications and a placeholder for verified Coursera / NDG Linux Essentials credentials.

**Publication status:** The source is in GitHub; GitHub Pages must be enabled before the website URL is advertised. See [portfolio publishing instructions](docs/PORTFOLIO_SETUP.md) for the `main` / `docs` configuration and the subsequent LinkedIn steps.
