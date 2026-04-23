# MindTrack

MindTrack is an Android wellbeing application developed for my Final Year Project.  
It allows users to track habits, log moods, write journal entries, and view personalised insights based on their activity.

## Project Type
Android mobile application built with Kotlin and Jetpack Compose.

## Main Features
- User sign up and log in
- Guest mode
- Habit tracking with daily completion and streaks
- Mood logging (score, energy, sleep, anxiety, activities, notes)
- Journal entries with mood linking
- Home dashboard with progress and insights
- Insights and predictive insights based on tracked data
- Profile and settings
- Daily reminder notifications

## Technologies Used
- Kotlin
- Jetpack Compose
- MVVM architecture
- Room Database
- Android Studio

## Requirements
To run this project, you will need:
- Android Studio installed
- Android SDK installed
- An Android emulator or physical Android device

## How to Open and Run the Project
1. Open Android Studio.
2. Select **Open**.
3. Choose the project folder named **MindTrackApp**.
4. Allow Gradle to sync completely.
5. Run the app on an emulator or a physical Android device.

## How to Use the App

### Welcome Screen
- Press **Begin** to enter the app.

### Guest Mode
- Users can explore the app as a guest.
- Guests can view screens, but saving habits, moods, and journal entries requires an account.

### Sign Up / Log In
- Create an account using full name, email, and password.
- Existing users can log in from the login screen.

### Home Screen
- View today’s date, mood check-in status, progress summary, journal count, and a quick insight.
- Tap cards to move to other parts of the app.

### Habits
- Add a new habit using the **New Habit** button.
- Tap today’s circle to mark a habit as completed.
- View current streak and best streak.
- Tap a habit card to edit its name.
- Delete a habit using the delete option.

### Mood
- Select a date using the arrows or tap the date to open the date picker.
- Choose a mood from 1 to 5.
- Add details such as energy, sleep, anxiety, activity tags, and an optional note.
- Save or update the mood entry.
- View recent mood entries.

### Journal
- Create a new journal entry with title, reflection, and optional mood.
- Open saved entries to view full details.
- Edit or delete entries when needed.

### Insights
- View summaries based on mood history, habit completion, wellbeing factors, and recent patterns.
- Switch between weekly and monthly views.

### Profile and Settings
- View guest or logged-in profile details.
- Edit profile
- Change password
- Sign out
- Enable or disable daily reminders
- Delete all saved data

## Data Storage
The application stores data locally using Room Database.

## Notes
- This project is intended as a wellbeing support and self-monitoring tool.
- It is not a medical or diagnostic application.
- Internet access is not required for the core features of the app.

## Author
Mohammed Salah Uddin

## Final Year Project
University of Westminster
BEng (Hons) Software Engineering