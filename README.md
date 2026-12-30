# Dot Calendar

Two dot-style widgets for the Android Home screen: a **monthly calendar** with your Google Calendar events, and a **clock** with the date, in matching colours.

<p align="center"><img src="docs/preview.png" width="420" alt="The dotted clock shows 10:42 on Wednesday 30 December; below it, the December calendar with coloured events and today highlighted in orange"></p>

*The images are previews generated from the widget's drawing code, with made-up events. On your phone, the clock and text font may look different.*

The app is in **English** and **Italian**, following the phone's language; any other language falls back to English.

## Features

**Calendar**

- Shows the whole month, with today highlighted.
- Draws events in their Google Calendar colours; events lasting several days become a single bar.
- Each day has room for one event: three small dots tell you there are more.
- Updates by itself a few seconds after a calendar change.

| Tap… | What happens |
|---|---|
| the month name | goes back to the current month |
| **<** and **>** | moves to the previous or next month |
| **+** | creates a new event in Google Calendar |
| the grid of days | opens Google Calendar |

**Clock**

- Shows hours, minutes and date, always in 24-hour format.
- Uses the panel and accent colours chosen for the calendar.

## Requirements

- A phone with **Android 13 or later**
- The **Google Calendar** app, which opens when you tap the widget

## Installation

**1. Download the app.** On your phone, open the [Releases](https://github.com/nicola-uba/dot-calendar/releases/latest) page and download `dot-calendar.apk`.

**2. Install it.** Open the downloaded file. The app does not come from the Play Store, so Android asks you to allow your browser (or file manager) to install apps: allow it, go back and tap **Install**. You can remove that permission afterwards.

**3. Grant the permission.** Open **Dot Calendar** and allow access to your calendar. Without it, the widget cannot read your events.

**4. Add the widgets.** Touch and hold an empty spot on the Home screen, choose **Widgets**, look for **Dot Calendar** and drag the calendar, the clock (**Dot Clock**) or both onto the Home screen. The wording may vary slightly between phones.

To resize a widget, touch and hold it, then drag its edges. The clock can only be resized vertically.

## Colours

Open the **Dot Calendar** app. There are three ready-made themes: **Grey and orange**, **Grey and yellow** and **Black and red**.

![Both widgets in the three themes: grey and orange, grey and yellow, black and red](docs/themes.png)

You can also pick the colour of the **Panel**, the **Accent** and each group of events, or give the events shades of the accent with **Match the accent**. **Original colours** restores the original event colours.

## Privacy

The only permission requested is **reading the calendar**. The app has no permission to access the Internet, so your events stay on your phone.

## Troubleshooting

| Problem | Solution |
|---|---|
| The widget says "Tap to allow access" | Tap it and grant the permission. If no request appears, use the **Allow calendar access** button in the app |
| Some events are missing | Check that their calendar is visible in Google Calendar. Declined invitations are not shown |
| Tapping the widget opens nothing | Install or re-enable Google Calendar |
| After midnight, the previous day is still highlighted | This is expected: it can take up to half an hour |
| "App not installed" during an update | The installed version is signed with a different key: uninstall it and try again. Your chosen colours will be lost |

## Building from source

You need neither Gradle nor Android Studio: `build.sh` calls the SDK tools directly, on macOS or Linux. You need:

- **JDK 17 or later** and the `zip` command
- the **Android SDK** with `build-tools;35.0.0` and `platforms;android-35`
- `adb` (package `platform-tools`), only to install over USB

If you have `sdkmanager`, install the packages with:

```bash
sdkmanager "build-tools;35.0.0" "platforms;android-35" "platform-tools"
```

Download and build the project, setting `SDK` to your SDK folder. On macOS it is usually `~/Library/Android/sdk`, on Linux `~/Android/Sdk`:

```bash
git clone https://github.com/nicola-uba/dot-calendar.git
cd dot-calendar
SDK=~/Library/Android/sdk ./build.sh
```

The script runs the test first, then creates `build/dot-calendar.apk`. With **USB debugging** enabled on the phone, install it with:

```bash
adb install -r build/dot-calendar.apk
```

The first build creates `debug.keystore`, the key that signs the app. Keep it and do not publish it: Android rejects updates signed with a different key.

## How it works

| File | Purpose |
|---|---|
| `Month.java` | month grid, event placement and colour calculations |
| `Draw.java` | reads the events and draws the calendar |
| `Widget.java` | calendar widget and its tap actions |
| `Clock.java` | clock widget |
| `Settings.java`, `Colors.java` | app screen and chosen colours |
| `Refresh.java` | updates the widget when the calendar changes |
| `res/values`, `res/values-it` | English and Italian texts |

Android widgets cannot use their own font. That is why the calendar is drawn as a single image, while the clock uses the system font covered by a grid of holes that makes it look dotted.

## Credits

The calendar's dotted font is [Doto](https://github.com/oliverlalan/Doto), licensed under the SIL Open Font License 1.1 ([text](assets/OFL.txt)).
