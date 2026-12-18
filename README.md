# DayBook

**Offline-first daily organizer for Android | Kotlin · Jetpack Compose · Room**

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white) ![Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white) ![Android](https://img.shields.io/badge/Android%209%2B-3DDC84?logo=android&logoColor=white)

DayBook brings tasks, notes and ideas together in a notebook-inspired daily planning experience. This personal project explores reactive UI state, local persistence, and practical Android architecture.

## Features

- Create, complete and delete daily entries.
- Navigate between dates and filter by category.
- Create customizable categories with icons and colors.
- Track daily completion progress.
- Personalize the experience with onboarding and saved preferences.
- Work offline with local Room storage.

## Engineering overview

| Area | Technology |
| --- | --- |
| Presentation | Jetpack Compose, Material 3, ViewModel, StateFlow |
| Navigation | Navigation Compose |
| Persistence | Room, DAOs, repository pattern |
| Preferences | Jetpack DataStore |
| Concurrency | Coroutines, Flow, viewModelScope |
| Dependency wiring | Application container, ViewModel factory |
| Build | Gradle Kotlin DSL, KSP, version catalog |

```mermaid
flowchart TD
    UI[Compose UI] --> VM[HomeViewModel]
    VM --> R[Task and category repositories]
    R --> DAO[Room DAOs]
    DAO --> DB[(Local database)]
    VM --> P[DataStore preferences]
    VM -->|StateFlow UI state| UI
```

### Design decisions

- **Reactive data:** Room-backed flows propagate changes from the data layer to the ViewModel.
- **State-driven UI:** A HomeUiState data class represents tasks, categories, date selection, loading and errors.
- **Cancellation:** The ViewModel cancels the previous task collection when a date or category changes.
- **Dependency wiring:** Repositories are provided through an application-level container and ViewModel factory.

## Source layout

```text
app/src/main/java/com/bhavna/dailytasks/
├── data/
│   ├── local/          # Room entities, DAOs, database
│   ├── repository/     # Task and category repositories
│   └── UserPreferences.kt
├── ui/
│   ├── home/           # HomeViewModel and UI state
│   ├── categories/
│   ├── components/
│   ├── onboarding/
│   ├── splash/
│   └── theme/
├── TodaysPageScreen.kt
└── DailyTasksApplication.kt
```

## Getting started

Open the repository in an Android Studio version compatible with its Gradle configuration. Install Android SDK 37 as configured in the project, then run on an emulator or device with API 28 or newer.

```bash
git clone https://github.com/bhavnamulani/DayBook.git
cd DayBook
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

The repository contains starter tests; full functional coverage and build verification are pending. See [release preparation](RELEASE.md) for distribution planning.

## Roadmap

- [ ] Add real screenshots and a demo video.
- [ ] Expand search and accessibility.
- [ ] Add ViewModel, repository and Compose UI tests.
- [ ] Add verified CI checks for build, tests and lint.
- [ ] Review migrations and publish a tested release.

## Author

[Bhavna Mulani](https://github.com/bhavnamulani) · Senior Android Developer
