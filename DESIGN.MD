# AttendX - Design Plan

## Purpose
AttendX helps students track subject-wise attendance and stay above the 75% minimum required by most colleges.

## Target Users
College students who need to know, for each subject, whether they can afford to miss the next class.

## Core Features
- Subject list with attendance percentage for each subject
- Add a new subject with classes attended and total classes
- Mark Present: attended +1, total +1
- Mark Absent: total +1
- Safe / Danger status based on the 75% rule
- Data saved on the device so it is not lost when the app closes

## Screens
### Home Screen
- App name at the top
- List of subject cards
- Each card shows subject name, percentage, attended/total, progress bar, status text, Present and Absent buttons
- Floating + button to add a subject

### Add Subject Dialog
- Subject Name field
- Classes Attended field
- Total Classes field
- Validation with clear error messages in English
- Save and Cancel buttons

## Design Rules
- All text inside the app is in English
- Green (0xFF2E7D32) means safe, attendance is 75% or above
- Red (0xFFC62828) means danger, attendance is below 75%
- Cards with rounded corners and light elevation
- One main action per screen, no clutter

## Tech Stack
- Kotlin
- Jetpack Compose with Material 3
- SharedPreferences for local storage (Room database planned later)

## Future Plans
- Room database instead of SharedPreferences
- Delete and edit subject
- Show how many classes can be missed safely
- Show how many classes must be attended to reach 75%
- Timetable and daily reminders