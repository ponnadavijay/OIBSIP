# Calculator

An Android calculator that follows the usual order of operations.

**Stack:** Java, XML

<img src="screenshots/calculator.png" alt="5 + 3 × 2 = 11" width="280">

## Features

- Digits, decimal point, and + − × ÷
- Equals, clear and backspace
- Shows "Error" when dividing by zero
- Button grid built with GridLayout
- Ignores invalid input such as repeated operators or decimal points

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
  java/com/oibsip/calculator/features/calculator/
    CalculatorActivity.java   screen
    model/                    input handling and evaluation
  res/                        layouts, colours, styles, text
```

## Internship

Oasis Infobyte (AICTE OIB-SIP): Android Development, Task 3.
