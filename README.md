# DevDesk — Developer Command Center

A local-first Android developer toolbox built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, and Jetpack Glance.

## Features

- Create, edit, delete, search, favorite, and copy developer commands.
- Organize commands into Flutter, React Native, Swift, Kotlin, Git, Python, C++, C, Java, and JavaScript categories.
- Save project notes and reusable code snippets.
- Persistent Light/Dark theme preference.
- Large, resizable, scrollable Android home-screen widget.
- All data is stored locally. No account, server, or API key is needed.

## Requirements

- Android Studio Ladybug (2024.2.1) or newer recommended.
- JDK 17.
- Android SDK Platform 35 and Build Tools installed.
- An Android device or emulator running Android 8.0 (API 26) or newer.

## Open and run

1. Extract `DevDesk-Android-Project.zip`.
2. In Android Studio choose **Open**, then select the extracted `DevDesk` folder (the folder containing `settings.gradle.kts`).
3. Allow Android Studio to use JDK 17. Set it under **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK** if necessary.
4. Install Android SDK 35 if Android Studio prompts you.
5. Wait for Gradle Sync to finish.
6. Connect a device or start an emulator, then press **Run**.

The first Gradle sync requires an internet connection to download Android Gradle Plugin and libraries.

## Add the home-screen widget

1. Install and launch DevDesk once.
2. Long-press an empty area of the Android home screen.
3. Open **Widgets**.
4. Find **DevDesk** and drag the widget onto the home screen.
5. Resize it using the launcher handles. The widget is configured for horizontal and vertical resizing.

The widget shows saved commands. It refreshes when commands are changed and when the widget is next updated by Android. Widget refresh behavior can vary slightly by launcher.

## How the project is organized

```text
DevDesk/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/devdesk/
│       │   ├── MainActivity.kt
│       │   ├── data/
│       │   │   ├── AppDatabase.kt
│       │   │   ├── Entities.kt
│       │   │   └── ThemePreferences.kt
│       │   ├── ui/
│       │   │   ├── DevDeskApp.kt
│       │   │   └── Theme.kt
│       │   └── widget/
│       │       ├── DevDeskWidget.kt
│       │       └── DevDeskWidgetReceiver.kt
│       └── res/
│           ├── drawable/
│           ├── values/
│           └── xml/
└── README.md
```

## Architecture

- **Compose UI:** `DevDeskApp.kt` contains the app screens and forms.
- **Room:** `AppDatabase.kt` and `Entities.kt` persist commands, projects, and snippets.
- **DataStore:** `ThemePreferences.kt` persists the dark-mode setting.
- **Glance:** `DevDeskWidget.kt` renders a compact command list on the launcher.
- **MainActivity:** observes theme preference and supplies the database to the UI.

## Data model

- `CommandEntity`: title, command text, category, description, favorite flag, and creation timestamp.
- `ProjectEntity`: project name, technology, and notes.
- `SnippetEntity`: title, language, and source text.

All records remain on the device. Clearing app data or uninstalling the app removes the local database.

## Add a category

The initial categories are defined in `DevDeskApp.kt` in the `commandCategories` list. Add another string to that list. Existing records keep their stored category value.

## Build an APK

1. In Android Studio choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
2. When the build finishes, choose **locate** in the notification.
3. For a signed release, choose **Build → Generate Signed Bundle / APK** and follow the wizard.

## Troubleshooting

- **Gradle sync fails:** check internet access, JDK 17, and SDK Platform 35. Use Android Studio's Gradle JDK setting rather than changing your system Java installation.
- **KSP/Room errors:** keep the Kotlin, Compose compiler plugin, and KSP versions in the supplied Gradle files aligned.
- **Widget does not appear:** launch the app once, then check the launcher's Widgets list. Some launchers update that list after a restart.
- **Widget looks stale:** open DevDesk and make a small data change; Android launchers may defer widget refreshes to save battery.
- **No data after reinstall:** this is expected; this starter project uses local storage only and does not include cloud backup.

## Version choices

This project is configured with Android Gradle Plugin 8.7.3, Kotlin 2.0.21, KSP 2.0.21-1.0.28, Compose BOM 2024.12.01, Room 2.6.1, DataStore 1.1.1, and Glance 1.1.1.

These versions are intentionally pinned for reproducibility. You can update them later from the root and app Gradle files.
