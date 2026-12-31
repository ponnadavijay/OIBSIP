# To-Do with Login

An Android to-do list where each person has an account and sees only their own tasks. Everything is stored on the phone.

**Stack:** Java, XML, SQLite

<img src="screenshots/login.png" alt="Login screen" width="280"> <img src="screenshots/tasks.png" alt="Task list" width="280"> <img src="screenshots/profile.png" alt="Profile" width="280">

## Features

- Sign up with name, email and password
- Passwords stored as salted hashes, never as plain text
- Log in, and log out to clear the session
- Profile screen to change name and password
- Add tasks with optional notes, mark them complete, or delete them
- Progress bar showing how many tasks are done
- Tasks linked to the account that created them
- A message when the list is empty

## Run it

1. Open this folder in Android Studio and let Gradle sync.
2. Install Android SDK 34 if Android Studio asks for it.
3. Choose an emulator or phone with Android 8.0 or newer, then press **Run**.

## Tests

```bash
./gradlew test
```

On Windows, use `gradlew.bat test`.

## Structure

```text
app/src/main/
  java/com/oibsip/todo/
    backend/    accounts, session, tasks and the SQLite database
    frontend/   login, sign-up, task list and profile screens
  res/          layouts, colours, styles, text
```

## Internship

Oasis Infobyte (AICTE OIB-SIP): Android Development, Task 2.
