# SkillExchangeApp

An Android app for exchanging skills with other people: post a skill you can
teach, browse what others are offering, and send swap requests to learn
something new in return.

Built with Kotlin and Jetpack Compose, using Firebase Authentication and
Cloud Firestore for accounts and data, plus the Google Gemini API for an
in-app AI assistant screen.

## Features

- Email/password registration and login (Firebase Authentication)
- Skill board: browse skill posts from other users
- Create a post offering a skill, with details and category
- Swap requests: ask to exchange skills with another user, track requests
- User profiles with editable details
- AI assistant screen powered by the Gemini API

## Tech stack

- **Language/UI:** Kotlin, Jetpack Compose, Material 3
- **Architecture:** MVVM with ViewModels and repositories
  (`data/model`, `data/repository`, `ui/viewmodel`, `ui/screens`)
- **Backend:** Firebase Authentication, Cloud Firestore
- **AI:** Google Gemini API (`com.google.ai.client.generativeai`)
- **Navigation:** Navigation Compose
- **Min SDK:** 24 · **Target SDK:** 36

## Project structure

```text
app/src/main/java/com/example/skillexchange/
├── MainActivity.kt          # Entry point
├── ai/GeminiService.kt      # Gemini API wrapper
├── data/
│   ├── model/               # User, Post, SwapRequest
│   └── repository/          # Firestore access per model
└── ui/
    ├── auth/                # Login, register, auth ViewModel
    ├── screens/             # Dashboard, skill board, posts, profile, AI
    ├── viewmodel/           # Screen state holders
    └── theme/               # Compose theme
```

## Running it

1. Open the project in Android Studio.
2. Create your own Firebase project, enable Email/Password authentication
   and Cloud Firestore, and place your `google-services.json` in `app/`
   (the one in this repo points at the author's project).
3. Add your own Gemini API key where `GeminiService` is created in
   `ui/SkillExchangeApp.kt` — replace the `YOUR_GEMINI_API_KEY`
   placeholder. Never commit a real key.
4. Run on an emulator or device (Android 7.0 / API 24 or newer).

## Honest limitations

- This is a learning/portfolio project, not a production service; there are
  no real users or usage metrics behind it.
- Firestore security rules and abuse handling are not part of this repo.
- Only the template instrumented test is included; meaningful unit tests
  are still to be added.
- The Gemini key is supplied in code for simplicity in this project; a
  production app should keep keys server-side.

## Author

K L Nithin — [github.com/Vinsmoke473](https://github.com/Vinsmoke473)
