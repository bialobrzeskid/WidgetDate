# WidgetDate

A beautiful Android app to track your year's progress with customizable home screen widgets and daily productivity journaling.

## Features

### Year Progress Widget
- Visual dot-matrix representation of your year's progress
- Fully customizable colors, shapes, and display options
- Multiple widget sizes supported
- Auto-updates daily

### Daily Reflection & Productivity Tracking
- Log your daily productivity percentage
- Track custom habits (Gym, Reading, etc.)
- Add notes to remember what you accomplished
- Build streaks to stay motivated

### Customization
- Light and dark theme support
- Multiple language support (English, Polish)
- Customizable widget appearance:
  - Background colors
  - Accent colors for progress dots
  - Square or rounded dot shapes
  - Show/hide year, days left, percentage

### Notifications
- Morning motivation reminders
- Evening reflection prompts
- Configurable notification times

## Screenshots

<p align="center">
  <img src="images-github/mainscreen-light.jpg" width="250" alt="Main Screen - Light Mode"/>
  <img src="images-github/mainscreen-dark.jpg" width="250" alt="Main Screen - Dark Mode"/>
  <img src="images-github/app-settings.jpg" width="250" alt="Settings"/>
</p>

<p align="center">
  <img src="images-github/widgets-showcase.jpg" width="250" alt="Widget Showcase"/>
  <img src="images-github/widget-customize.jpg" width="250" alt="Widget Customization"/>
</p>

## Download

Get the latest release APK from the [releases](releases/) folder or download directly:

**[Download WidgetDate v1.0](releases/WidgetDate-v1.0.apk)**

## Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Widget Framework:** Glance (AppWidget)
- **Database:** Room
- **Architecture:** MVVM with ViewModels
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 34 (Android 14)

## Building from Source

1. Clone the repository
```bash
git clone https://github.com/bialobrzeskid/WidgetDate.git
```

2. Open in Android Studio

3. Build the project
```bash
./gradlew assembleRelease
```

The APK will be generated at `app/build/outputs/apk/release/app-release.apk`

## Project Structure

```
app/src/main/kotlin/com/example/widgetdate/
├── data/
│   ├── AppDatabase.kt       # Room database setup
│   ├── DailyEntry.kt        # Daily entry entity
│   ├── DailyEntryDao.kt     # Daily entry DAO
│   ├── Habit.kt             # Habit entity
│   ├── HabitDao.kt          # Habit DAO
│   ├── HabitRepository.kt   # Habit repository
│   └── SettingsRepository.kt # Settings with DataStore
├── ui/
│   ├── MainScreen.kt        # Main app screen
│   ├── MainViewModel.kt     # Main ViewModel
│   ├── SettingsScreen.kt    # Settings screen
│   └── theme/               # Material3 theme
├── DateWidget.kt            # Glance widget implementation
├── DateWidgetReceiver.kt    # Widget broadcast receiver
├── WidgetConfigActivity.kt  # Widget configuration screen
├── NotificationHelper.kt    # Notification scheduling
└── MainActivity.kt          # Main activity
```

## License

This project is open source and available under the MIT License.

## Contributing

Contributions are welcome! Feel free to open issues or submit pull requests.

---

Made with Kotlin and Jetpack Compose
