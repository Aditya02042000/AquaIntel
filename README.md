# 💧 AquaIntel - Water Quality Data Management & AI Analysis System

AquaIntel is a modern, standalone Android application designed for **Water Quality Parameter Entry, Monitoring, Historical Analysis, and AI Recommendations**. Built with Kotlin, Jetpack Compose, Firebase Firestore, and Gemini AI, AquaIntel enables water inspectors, environmental researchers, community boards, and households to track water safety against WHO and IS 10500 standards.

---

## 📖 Overview

Access to clean and safe drinking water is a critical necessity. Many community water boards, environmental researchers, and households need a simple, portable, and offline-capable tool to manually record and analyze key water quality parameters.

AquaIntel solves this problem by providing a user-friendly Android interface for logging key water quality metrics—**pH, Turbidity, Total Dissolved Solids (TDS), Temperature, and Dissolved Oxygen (DO)**—without relying on external hardware or specialized bluetooth devices. 

---

## ✨ Key Features

- **Manual Water Quality Entry**: Fast, validated input system for logging pH (0-14), Turbidity (NTU), TDS (ppm), Temperature (°C), and Dissolved Oxygen (mg/L).
- **Automated Water Safety Classification**: Evaluates parameter values against standard drinking water thresholds to instantly categorize samples into **Safe**, **Moderate**, or **Unsafe**.
- **Firebase Firestore Persistence**: Multi-user cloud storage with user-scoped Firestore rules and full CRUD (`create`, `read`, `update`, `delete`) capabilities.
- **Offline & Guest Mode**: In-memory demo data mode allowing instant testing without forcing account creation.
- **AI Water Quality Report Analyzer**: Powered by Gemini 1.5 Flash to parse lab test reports or text snippets and extract structured parameters with purification advice.
- **Interactive AI Advisor**: Real-time Q&A assistant for WHO drinking water standards, filtration techniques, and parameter thresholds.
- **Water Analytics & Trends**: Parameter trend visualizers, safety compliance ratios, and historical log filters.
- **Modern Aquatic UI/UX**: Clean Jetpack Compose interface with deep ocean teal/cyan palette, Material 3 components, and dark mode support.

---

## 🛠 Tech Stack

- **Language**: Kotlin 2.3
- **UI Framework**: Jetpack Compose (Material 3)
- **Architecture**: MVVM (Model-View-ViewModel) + StateFlow
- **Database**: Firebase Firestore
- **Authentication**: Firebase Authentication (Email/Password, Guest Access, Credential Manager)
- **AI Integration**: Google Generative AI SDK (Gemini 1.5 Flash)
- **Build System**: Gradle 9.3 (Kotlin DSL)

---

## 📂 Directory Structure

```
AquaIntel/
└── app/src/main/java/com/example/aquaintel/
    ├── data/
    │   ├── local/          # ThemeManager (DataStore)
    │   ├── model/          # WaterSample, User, WaterQualityMetric, ChatMessage
    │   ├── remote/         # FirebaseUtils, GeminiUtils, AquaIntelChatModel
    │   └── repository/     # WaterQualityRepository
    ├── navigation/         # Screen routing destinations
    ├── ui/
    │   ├── components/     # AppBottomNav, SampleRow, AddSampleDialog, ChartCard, StatTile
    │   ├── screens/        # Dashboard, SampleHistory, Report, ReportUpload, Chat, Auth, Profile
    │   ├── theme/          # Color (Teal/Slate palette), Theme, Type
    │   └── viewmodel/      # WaterQualityViewModel, AuthViewModel
    └── MainActivity.kt     # Main entry point & ViewModel binding
```

---

## ⚙ Installation & Setup

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/Aditya02042000/AquaIntel.git
   ```
2. **Configure Local Properties**:
   Create a `local.properties` file in the root directory and specify your Gemini API key:
   ```properties
   gemini.api.key=YOUR_GEMINI_API_KEY
   ```
3. **Firebase Setup**:
   Ensure `google-services.json` is located inside `app/` directory.

4. **Build and Run**:
   Open in Android Studio and execute:
   ```bash
   ./gradlew assembleDebug
   ```

---

## 🏗 Architecture

AquaIntel follows Android's recommended Unidirectional Data Flow (UDF) & MVVM pattern:

```
[Jetpack Compose UI] <---> [ViewModels (StateFlow)] <---> [WaterQualityRepository] <---> [Firebase Firestore / Gemini AI]
```

---

## 📄 License

This project is open-source under the MIT License.
