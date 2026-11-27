# BOLO – A Voice-First AI Assistant for Real-Life Impact in India

**Product Tagline:** *Your Voice. Your Language. Your Digital Assistant.*  
**Core Principles:** *Speak. Understand. Act.*

---

## 🌟 Overview

BOLO is a voice-first, AI-powered Android application built using **Kotlin**, **Jetpack Compose**, and **Material 3**. Designed specifically for kirana shopkeepers, street vendors, small business owners, citizens in Tier 2 and Tier 3 cities, rural communities, and students, BOLO makes everyday digital workflows accessible through natural conversational interactions in regional Indian languages.

---

## 🇮🇳 Multilingual Voice Experience

BOLO provides complete voice-to-text and text-to-speech interaction across 5 major languages:
- **Hindi (हिंदी)**
- **Kannada (ಕನ್ನಡ)**
- **Tamil (தமிழ்)**
- **Telugu (తెలుగు)**
- **English**

### Key Voice Features:
1. **Dynamic Language Selection:** Language switcher available during onboarding, top bar, and settings.
2. **Android SpeechRecognizer:** High-accuracy multilingual speech-to-text input.
3. **Android TextToSpeech (TTS):** Natural spoken responses in the selected regional dialect.
4. **Hero Microphone UI:** Oversized, prominent mic button with pulsing animation.
5. **Interactive Voice Overlay Modal:** Shows speech preview, editable command text, TTS repeat playback, and confirmation controls.
6. **Fallback Options:** Manual text input field available on every screen.

---

## 🚀 Three Core Assistant Modules

### 1. 🛒 Shop & Billing Assistant (Kirana Store Management)
- **Voice-Based Order Creation:** "Do kilo cheeni aur ek litre tel add karo" automatically parses items, quantities, and calculates the total bill.
- **Product Inventory Catalogue:** Preloaded stock items (Rice, Sugar, Milk, Cooking Oil, Biscuits) with pricing and real-time inventory deduction upon confirmed sales.
- **Udhar (Credit) Ledger & Customer Tracking:** Preloaded customers (Ramesh Kumar, Sunita Devi, Anita Rao) with outstanding balances and single-tap balance clearance.
- **Digital Receipt Generator:** Generate, print, and share digital bill receipts with customer name, itemized breakdown, and payment mode (Cash, UPI, Credit).

### 2. 🏛️ Civic Services Assistant
- **Natural Voice Complaint Logging:** Explain civic issues naturally (water supply, broken streetlights, road damage, garbage collection, ration card, birth certificates).
- **AI Categorization & Detail Extraction:** Automatically categorizes complaints, assigns severity levels, and suggests municipal action steps.
- **Photo & Location Attachments:** Camera scanner trigger and GPS landmark address capture.
- **Local Complaint Drafts:** Clear disclaimer and "Local Draft" badges ensuring no official government portal is modified without explicit user authorization.

### 3. 📚 Learn & Education Assistant
- **AI-Powered Regional Q&A:** Answers science, mathematics, English, and general knowledge questions with everyday Indian real-life examples (e.g., auto-rickshaw for speed, chai boiling for boiling point).
- **Camera Textbook Scanner:** Capture worksheet or textbook photos for instant AI explanation.
- **Daily Vocabulary Lessons:** Word of the day with regional meaning and audio TTS pronunciation.
- **Interactive Practice Quizzes:** Multiple choice quizzes with instant answer feedback and score calculation.

---

## 🤖 Gemini AI & Firebase AI Integration

- **Dual AI Processing Modes:**
  - **Live AI Mode:** Uses Firebase AI Logic / Google Gemini (`gemini-1.5-flash`) for live context understanding and structured JSON intent generation.
  - **Demo Mode (Simulated):** Instant offline fallback engine returning rich, contextual multilingual responses without requiring active network connectivity or API keys.
- **Strict User Confirmation:** AI results require explicit user review and confirmation before performing financial transactions or saving record changes.

---

## 🛠️ Architecture & Tech Stack

- **Language:** Kotlin 2.2
- **UI Framework:** Jetpack Compose with Material 3 (Deep Blue `#1A365D`, Saffron `#FF9933`, Subtle Green `#2ECC71`)
- **Architecture Pattern:** MVVM (Model-View-ViewModel) with StateFlow and Coroutines
- **Database:** SQLite / Room Database with pre-populated demo data
- **Background Synchronization:** WorkManager (`SyncWorker`) for syncing offline transactions and complaint drafts
- **Voice Engines:** Android `SpeechRecognizer` & `TextToSpeech`
- **JSON Parsing:** Gson
- **Hardware Integration:** CameraX & Play Services Location

---

## 📂 Project Structure

```
com.scaler.hackos.bolo/
├── data/
│   ├── local/          # SQLite OpenHelper & Dao with Reactive StateFlow
│   ├── model/          # Data Models (Product, Customer, Transaction, CivicComplaint, LearningLesson, Language, AiIntentResult)
│   └── repository/     # Central Repository & Preferences
├── localization/       # BoloStrings (Translations for HI, KN, TA, TE, EN)
├── service/
│   ├── ai/             # GeminiAiService, DemoAiService, AiRepository
│   ├── sync/           # WorkManager SyncWorker
│   └── voice/          # VoiceServiceHelper (SpeechRecognizer & TTS)
├── ui/
│   ├── components/     # BoloTopBar, BoloBottomNav, MicButton, VoiceOverlayDialog, ReceiptDialog, CameraCaptureView
│   ├── screens/        # OnboardingScreen, HomeScreen, ShopScreen, CivicScreen, LearnScreen, MoreScreen
│   └── theme/          # Color, Theme, Type
├── viewmodel/          # MainViewModel
└── MainActivity.kt     # App Entry point & Permission handling
```

---

## 🏁 Building and Running BOLO

### Prerequisites
- **Android Studio:** Hedgehog (2023.1.1) or newer
- **JDK:** Java 11 / 17
- **Android SDK:** Compile SDK 35/37, Min SDK 24 (Android 7.0+)

### Steps
1. Open the project in Android Studio:
   ```bash
   cd /path/to/Bolo
   ```
2. Build the project using Gradle:
   ```bash
   ./gradlew assembleDebug
   ```
3. Run the app on an Android device or emulator with microphone support.

---

*BOLO – Speak. Understand. Act.*
