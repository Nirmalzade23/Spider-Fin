# Spider-Fin

A Spider-Man themed, 100% on-device expense tracker for Android.

Spider-Fin listens for the UPI payment notifications your phone already receives (Google Pay, PhonePe, Paytm, BHIM, CRED, WhatsApp), parses them locally, and turns them into budgets, cashflow charts, a searchable ledger and a chatbot you can ask about anyone you've paid.

> The app does not declare the `INTERNET` permission. Your transactions physically cannot leave the phone.

## Features

- **Automatic capture** through a `NotificationListenerService`. No SMS permission, no root, no account.
- **On-device parsing** of amount, direction (sent / received) and person, with auto-categorisation and de-duplication.
- **Overview**: monthly net flow, a cashflow chart you can tap or drag to inspect, and a daily-spending "Spidey-Sense" alert.
- **Spending**: donut breakdown by category with per-category focus.
- **Budgets**: editable monthly cap per category.
- **Ledger**: search, filter, rename people, re-categorise, delete and export to CSV.
- **WebBot**: an offline chatbot. Type a name and get that person's full history as a list.
- **Home-screen widget** showing today's spend and recent transactions.
- **Spider-Man animations** drawn entirely in Canvas. No image assets.

## Tech stack

| Layer | Choice |
| --- | --- |
| Language | Kotlin 2.2 |
| UI | Jetpack Compose, Material 3 |
| Data | Room (SQLite), `StateFlow` |
| Widget | Glance |
| Capture | `NotificationListenerService` + regex parser |
| Build | Android Gradle Plugin 9.5, Gradle 9.6 (Kotlin DSL + version catalog) |

## Requirements

| Tool | Version | Notes |
| --- | --- | --- |
| Android Studio | A release that supports AGP 9.5 | Gradle sync will tell you if yours is too old |
| JDK | 25 | **Nothing to install.** Gradle downloads it automatically on the first build (see `gradle/gradle-daemon-jvm.properties`) |
| Gradle | 9.6.0 | The wrapper downloads it |
| Android SDK | Platform 37, Platform-Tools | Install through the SDK Manager |
| Device or emulator | Android 8.0 (API 26) or newer | |

## Run it locally

### 1. Clone

```bash
git clone https://github.com/Nirmalzade23/Spider-Fin.git
cd Spider-Fin
```

On macOS or Linux, make the wrapper executable first (it is stored without the executable bit):

```bash
chmod +x gradlew
```

### 2. Open in Android Studio

1. Choose **File > Open** and select the `Spider-Fin` folder.
2. Wait for Gradle sync. The first sync downloads Gradle, JDK 25 and every dependency, so expect a few minutes.
3. If Studio reports that SDK Platform 37 is missing, open **SDK Manager > SDK Platforms**, tick **Android SDK Platform 37** and apply.

Android Studio creates `local.properties` with your SDK path. That file is git-ignored and never needs to be committed.

<details>
<summary>Set the SDK path by hand (only if sync complains about it)</summary>

Create a file named `local.properties` in the project root:

```properties
# Windows (note the doubled backslashes and escaped colon)
sdk.dir=C\:\\Users\\you\\AppData\\Local\\Android\\Sdk

# macOS
sdk.dir=/Users/you/Library/Android/sdk

# Linux
sdk.dir=/home/you/Android/Sdk
```

</details>

### 3. Run

1. Connect a phone with **USB debugging** enabled, or start an emulator running API 26 or newer.
2. Select the `app` configuration and press **Run**.

Or build and install from the terminal:

```bash
# macOS / Linux
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug

# Then, with a device or emulator connected
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## First launch: turn on capture

Spider-Fin has no account and no server. To record transactions it needs permission to read notifications:

1. Open the app. The Overview screen shows a **Notification Listener Inactive** banner. Tap **Grant Access**.
2. In the system settings screen that opens, choose **Spider-Fin** and enable **Allow notification access**. (The exact labels vary by phone manufacturer.)
3. Return to the app. The banner disappears.
4. Make a UPI payment in Google Pay, PhonePe or Paytm. It appears in the Ledger a moment later.

Only payment notifications are parsed. OTPs, payment requests, failed payments and cashback offers are ignored.

### No UPI app handy? Add test data

Go to **Ledger > Log**, then type a notification as a payment app would show it:

| Field | Example |
| --- | --- |
| Notification Title | `Rahul Sharma` |
| SMS / UPI Body | `Paid ₹450.00 to Rahul Sharma via UPI` |

Press **Parse & Save**. Repeat with a few names and amounts to see the charts, budgets and WebBot fill in.

## Using the app

| Where | What you can do |
| --- | --- |
| Overview | Net flow for the month, cashflow chart (drag across it to read a period), daily cap |
| Spending | Breakdown by category. Tap a chip or a legend row to focus one category |
| Budgets | Tap **Edit** on a category to set its monthly limit |
| Ledger | Search, filter by direction, tap a row to rename or re-categorise, share icon to export CSV |
| WebBot | Type a name for their full history. Also understands `today spend`, `monthly summary` and `top people` |
| Home screen | Long-press the home screen > **Widgets** > **Spider-Fin** to add the widget |

## How it works

```
Payment app posts a notification
        |
        v
BankNotificationListener  (NotificationListenerService)
        |
        v
NameFirstMessageParser    filter noise -> direction -> amount -> person -> category
        |
        v
Room database             transactions (de-duplicated by message hash), budget caps, aliases
        |
        v
Repository (Flow)  -->  DashboardViewModel / WebBotViewModel  -->  Jetpack Compose UI
                       \-->  Glance widget
```

The chatbot is rule-based. It uses regex queries and fuzzy name matching over the local database. There is no language model, no API and no network call.

## Project structure

```
app/src/main/java/com/example/spider_fin/
├── chatbot/          WebBot engine and reply models
├── data/
│   ├── local/        Room entities, DAOs, preferences
│   └── repository/   Repository and Application class
├── listner/          NotificationListenerService and the UPI message parser
├── ui/
│   ├── animations/   Canvas-drawn Spider-Man, swing animation, motion helpers
│   ├── navigation/   Scaffold, header and bottom tabs
│   ├── screens/      Overview, Spending, Budgets, Ledger, WebBot, shared rows
│   ├── theme/        Palette, category colours, typography
│   └── viewmodel/    DashboardViewModel, WebBotViewModel
├── util/             Currency and date formatting
└── widget/           Glance home-screen widget
```

## Troubleshooting

| Problem | Fix |
| --- | --- |
| `SDK location not found` during sync | Open the project in Android Studio so it creates `local.properties`, or create the file yourself (see above) |
| SDK Platform 37 missing | **SDK Manager > SDK Platforms** > install **Android SDK Platform 37** |
| `Permission denied` when running `./gradlew` | Run `chmod +x gradlew` once |
| JDK 25 could not be downloaded (restricted network) | Install JDK 25 manually (for example Eclipse Temurin), then pick it in Android Studio under **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK** |
| First sync fails | It needs internet access to `google()` and `mavenCentral()`. Check any proxy or VPN |
| Transactions are not appearing | Confirm notification access is on, that notifications are enabled inside the payment app, and that the payment happened **after** access was granted |

## Known limitations

- The parser is written for **Indian UPI notification formats** (₹ amounts, "Paid / Sent to / Received from" phrasing). Banks and wallets from other countries are not recognised.
- Spider-Fin only sees notifications posted after notification access was granted. It cannot import past history.
- There is no release signing configuration, so builds made from this repo are debug builds.
- The application id is still `com.example.spider_fin`. Change it before publishing anywhere.

## Before publishing a build of your own

- Change the `applicationId` and `namespace` in `app/build.gradle.kts` and the package names.
- Add a license (see below).
- Spider-Man is a Marvel character. Using the name and likeness in a published or commercial app needs permission. The theme is easy to swap: colours live in `ui/theme/Color.kt` and the character is drawn in `ui/animations/Motion.kt`.

## License

No license has been chosen yet. Until one is added, other people may view and fork this repository but have no right to use, copy, modify or distribute the code.

<!-- Screenshots: add a "## Screenshots" section here once you have images, for example:
     ![Overview](docs/screens/overview.png)
     Use test data only (Ledger > Log), never real names or amounts. -->
