# Unit Converter

An Android app that converts length, weight, volume and temperature.

**Stack:** Java, XML

<img src="screenshots/converter.png" alt="Converting 180 mm to 18 cm" width="280">

## Features

- Number input with a Toast when it is empty or not a number
- Measurement selector that resets both unit lists
- Spinners for the source and target units
- Convert button and a result with unit labels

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
  java/com/oibsip/unitconverter/features/converter/
    ConverterActivity.java   screen
    model/                   categories, units and conversion
  res/                       layouts, colours, styles, text
```

## Internship

Oasis Infobyte (AICTE OIB-SIP): Android Development, Task 1.
