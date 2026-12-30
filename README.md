# AttendX

AttendX is an Android app that helps college students track subject-wise attendance and stay above the 75% minimum required by most colleges.

Instead of only showing a percentage, AttendX tells you exactly what to do next: how many classes you can safely miss, or how many classes you must attend in a row to get back to 75%.

## Features

- **Subject list** with attendance percentage, attended/total classes and a progress bar for every subject
- **Safe / Danger status** based on the 75% rule, shown in green and red
- **Bunk calculator**
    - Safe subject: "You can miss 2 more classes"
    - Danger subject: "Attend the next 9 classes to reach 75%"
- **Mark Present / Absent** in one tap, percentage updates instantly
- **Add, edit and delete subjects** with input validation and clear error messages
- **Delete confirmation** so a subject is never removed by mistake
- **Data saved on the device**, subjects are still there after closing the app
- **Empty state message** when no subjects have been added yet
- **Overall attendance card** showing total percentage across all subjects and how many subjects are below 75%
- **Undo** after marking Present or Absent, in case of a wrong tap

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose with Material 3
- **Local storage:** SharedPreferences
- **IDE:** Android Studio

## How It Works

For each subject the app stores the subject name, classes attended and total classes.

- Percentage = attended / total x 100
- Classes that can be missed = (attended - 0.75 x total) / 0.75
- Classes needed to reach 75% = ceil((0.75 x total - attended) / 0.25)


## Getting Started

1. Clone this repository: `git clone https://github.com/baiju13/AttendX.git`
2. Open the project in Android Studio
3. Connect an Android phone with USB debugging enabled, or start an emulator
4. Press the Run button

## Project Structure

- `app/src/main/java/com/example/attendx/MainActivity.kt` - All screens, dialogs and storage logic
- `app/src/main/java/com/example/attendx/ui/theme/` - Compose theme, colours and typography
- `DESIGN.md` - Design plan and decisions
- `README.md` - This file

## Future Plans

- Move local storage from SharedPreferences to Room database
- Timetable with daily class reminders
- Attendance history by date

## Author

**Baiju Kumar**
B.Tech, Computer Science and Engineering
Government Engineering College, Palamu

- GitHub: https://github.com/baiju13
- LinkedIn: https://www.linkedin.com/in/baijukumar/