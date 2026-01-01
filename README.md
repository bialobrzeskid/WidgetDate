<p align="center">
  <img src="images-github/icon.png" width="120" alt="WidgetDate Icon"/>
</p>

<h1 align="center">WidgetDate</h1>

<p align="center">
  <strong>Visualize your year. Track your progress. Build better habits.</strong>
</p>

<p align="center">
  <a href="https://github.com/bialobrzeskid/WidgetDate/releases/latest">
    <img src="https://img.shields.io/github/v/release/bialobrzeskid/WidgetDate?style=for-the-badge&color=blue" alt="Latest Release"/>
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-green?style=for-the-badge&logo=android" alt="Android 8.0+"/>
  <img src="https://img.shields.io/badge/Kotlin-1.9-purple?style=for-the-badge&logo=kotlin" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack_Compose-UI-4285F4?style=for-the-badge&logo=jetpackcompose" alt="Jetpack Compose"/>
</p>

<p align="center">
  <a href="#-screenshots">Screenshots</a> •
  <a href="#-features">Features</a> •
  <a href="#-download">Download</a> •
  <a href="#-tech-stack">Tech Stack</a> •
  <a href="#-building">Building</a>
</p>

---

## 📱 Screenshots

<p align="center">
  <img src="images-github/mainscreen-light.jpg" width="220" alt="Main Screen - Light Mode"/>
  &nbsp;&nbsp;
  <img src="images-github/mainscreen-dark.jpg" width="220" alt="Main Screen - Dark Mode"/>
  &nbsp;&nbsp;
  <img src="images-github/app-settings.jpg" width="220" alt="Settings"/>
</p>

<p align="center">
  <img src="images-github/widgets-showcase.jpg" width="280" alt="Widget Showcase"/>
  &nbsp;&nbsp;&nbsp;
  <img src="images-github/widget-customize.jpg" width="280" alt="Widget Customization"/>
</p>

---

## ✨ Features

<table>
<tr>
<td width="50%">

### 📊 Year Progress Widget
Beautiful dot-matrix visualization of your year's progress right on your home screen.

- **365 dots** representing each day
- Multiple widget sizes
- Auto-updates at midnight
- Tap to open the app

</td>
<td width="50%">

### 🎨 Full Customization
Make the widget truly yours.

- 10+ background colors
- 12+ accent colors for progress dots
- Square or rounded dot shapes
- Toggle year, days left, percentage

</td>
</tr>
<tr>
<td width="50%">

### 📝 Daily Reflection
Track your productivity and build consistency.

- Rate your daily productivity (0-100%)
- Custom habit tracking
- Add notes about your day
- Build and maintain streaks

</td>
<td width="50%">

### 🔔 Smart Reminders
Stay on track with gentle nudges.

- Morning motivation notifications
- Evening reflection prompts
- Customizable notification times
- Non-intrusive design

</td>
</tr>
</table>

### 🌍 Additional Features

- 🌓 **Dark & Light themes** — Easy on the eyes, day or night
- 🌐 **Multi-language** — English and Polish support
- 📱 **Material You** — Modern Material 3 design
- 🔒 **Privacy first** — All data stays on your device

---

## 📥 Download

<p align="center">
  <a href="https://github.com/bialobrzeskid/WidgetDate/releases/latest/download/WidgetDate-v1.0.apk">
    <img src="https://img.shields.io/badge/Download-APK-blue?style=for-the-badge&logo=android" alt="Download APK" height="50"/>
  </a>
</p>

<p align="center">
  <sub>Requires Android 8.0 (Oreo) or higher</sub>
</p>

---

## 🛠 Tech Stack

| Component | Technology |
|-----------|------------|
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose |
| **Widget** | Glance (AppWidget) |
| **Database** | Room |
| **Preferences** | DataStore |
| **Architecture** | MVVM |
| **Min SDK** | 26 (Android 8.0) |
| **Target SDK** | 34 (Android 14) |

---

## 🔨 Building

```bash
# Clone the repository
git clone https://github.com/bialobrzeskid/WidgetDate.git

# Navigate to project
cd WidgetDate

# Build release APK
./gradlew assembleRelease
```

APK will be at `app/build/outputs/apk/release/app-release.apk`

<details>
<summary><b>📁 Project Structure</b></summary>

```
app/src/main/kotlin/com/example/widgetdate/
├── 📂 data/
│   ├── AppDatabase.kt          # Room database
│   ├── DailyEntry.kt           # Entry entity
│   ├── DailyEntryDao.kt        # Entry DAO
│   ├── Habit.kt                # Habit entity
│   ├── HabitDao.kt             # Habit DAO
│   ├── HabitRepository.kt      # Habit repository
│   └── SettingsRepository.kt   # DataStore settings
├── 📂 ui/
│   ├── MainScreen.kt           # Main screen
│   ├── MainViewModel.kt        # ViewModel
│   ├── SettingsScreen.kt       # Settings
│   └── 📂 theme/               # Material3 theme
├── DateWidget.kt               # Glance widget
├── DateWidgetReceiver.kt       # Widget receiver
├── WidgetConfigActivity.kt     # Widget config
├── NotificationHelper.kt       # Notifications
└── MainActivity.kt             # Entry point
```

</details>

---

## 🤝 Contributing

Contributions are welcome! Feel free to:

- 🐛 Report bugs
- 💡 Suggest features  
- 🔧 Submit pull requests

---

## 📄 License

This project is open source under the [MIT License](LICENSE).

---

<p align="center">
  <sub>Built while mass-hangover, mass-yelling at AI for generating nonsense code,<br/>mass-caffeinating, and mass-refusing to use brain cells.<br/><br/>☕ Liters of coffee mass-consumed • 🤖 AI mass-blamed for everything • 🧠 Zero brain cells mass-harmed (none were used)</sub>
</p>

<p align="center">
  <a href="https://github.com/bialobrzeskid/WidgetDate/stargazers">
    <img src="https://img.shields.io/github/stars/bialobrzeskid/WidgetDate?style=social" alt="Stars"/>
  </a>
</p>
