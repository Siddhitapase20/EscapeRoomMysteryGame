# 🔐 Escape Room Mystery Game

## 📌 Overview
Escape Room Mystery Game is an Android application where players solve puzzles, manage time, and escape through different levels. The game includes themes, difficulty levels, scoring system, and leaderboard tracking.

## 🎮 Features

- 🔑 Multiple Levels (Level 1, Level 2, Level 3)
- 🧩 Puzzle-based gameplay
- ⏳ Countdown Timer
- 🎯 Score Calculation System
- 💡 Hint System
- 🎨 Theme Selection (Horror, Mystery, Sci-Fi)
- 📅 Date Selection (Mission Start)
- 🏆 Leaderboard (SQLite Database)
- 🔔 Notifications on level unlock
- 💾 Data Storage using SharedPreferences & SQLite


## 🛠️ Technologies Used

- Java (Android Development)
- XML (UI Design)
- SQLite Database
- SharedPreferences
- Android SDK
- Git & GitHub

## 📂 Project Structure

- `activities/` → All screens (Login, Setup, Game, Levels)
- `database/` → SQLite helper class
- `utils/` → Helper classes (PrefsManager, ThemeManager, etc.)
- `models/` → Data model (GameRecord)
- `res/layout/` → UI XML files
- `res/values/` → Colors, styles


## 🧠 How It Works

1. User logs in using email & password  
2. Sets game preferences (name, difficulty, time, date)  
3. Game starts with puzzles  
4. User solves puzzles within time  
5. Score is calculated  
6. Data is stored in SQLite database  
7. Leaderboard displays top scores  


## 🗄️ Database

- Database Name: `escape_room.db`
- Table: `game_records`

### Columns:
- Player Name
- Level
- Score
- Theme
- Date

## 🚀 How to Run

1. Open project in Android Studio  
2. Sync Gradle  
3. Run on emulator or real device  

## 🎯 Future Enhancements

- Add more levels  
- Add sound effects  
- Online leaderboard  
- Multiplayer mode  


## 📌 Conclusion

This project demonstrates Android development concepts including UI design, data storage, activity navigation, and user interaction.
