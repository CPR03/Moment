# Moment

A photo-journal app for Android, written in **Kotlin** with **Jetpack Compose** (2024).

Take a photo, give it a title and a short description, and keep it as a "moment". Your moments are saved on the phone and backed up to the cloud, and the app keeps working when you're offline.

> A school project (ITWM104, Android development) by [Christian Rosales](https://github.com/CPR03), built in 2024 at Manuel S. Enverga University Foundation. It has not been updated since, and the Firebase project behind it may no longer be active.

## What it does

- **Sign in** with email and password, or with Google. The forms check the input: email format, and passwords of at least 8 characters.
- **Capture a moment** with the in-app camera, then add a title and description.
- **Browse your history** of moments, and edit or delete one (after a confirmation).
- **Works offline.** A moment taken without signal is saved on the phone and marked to sync. When the phone is back online, the photo uploads and the moment is backed up. Deletes made offline are applied the same way later.

## How it's built

| Part | What it uses |
|---|---|
| UI | Jetpack Compose, Material 3, Compose Navigation, Coil for images |
| Architecture | MVVM: a `ViewModel` (with a factory) holds the app state; screens only display it |
| Local storage | Room database (`AllMomentsEntity`, DAO, type converters for dates) |
| Camera | CameraX (`camera2`, `lifecycle`, `view`), with runtime camera permission via Accompanist |
| Cloud | Firebase Authentication (email and Google), Realtime Database for moments, Cloud Storage for photos |
| Offline sync | Each moment carries `needsSync` and `markForDeletion` flags; `ConnectivityManager` decides whether to save locally or sync now |

```
app/src/main/java/.../
  Authentication/   login, sign-up, Google sign-in
  Camera/           camera preview, capture, photo sheet
  Model/            MainViewModel, AuthModel, ViewModel factory
  Room/             entity, DAO, database
  Navigation.kt     screen routes
```

## Run it

Open the project in Android Studio and run it on an emulator or a phone. It needs a Firebase project (`app/google-services.json`) with Authentication, Realtime Database and Storage turned on.
