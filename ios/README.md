# WorkCalendar for iPhone

This port starts from Android build 128 (8735d2c). Calendar.kt contains the port of the Compose UI and calculations from the Kotlin block in the Android workflow. Android changes are not synced automatically. Keep the two implementations aligned when changing calculations or screens.

## Build locally

Use macOS, Xcode 16.4, JDK 17, Gradle 8.12.1 and XcodeGen. Install the iOS simulator runtime in Xcode. From this directory run

```sh
swift icon.swift
xcodegen generate
gradle iosSimulatorArm64Test
open WorkCalendar.xcodeproj
```

On an Intel Mac use iosX64Test. The Xcode target builds CalendarUI using Gradle before compiling Swift. Ensure Gradle and Java are available to Xcode. Choose an iPhone simulator running iOS 16 or newer. For a real device, select your Apple development team and an available bundle identifier under Signing & Capabilities. The identifier must match the App Store listing for update checks. Use Xcode signing for devices and Organizer for distribution.

## Build outputs

GitHub Actions builds a simulator app and an unsigned arm64 device app. Neither ZIP can be installed directly on an iPhone. The simulator check records the first launch and checks the process. It does not exercise every screen.

## Validation before release

- Complete onboarding in Russian, English and Latvian. Check light and dark themes, accents, and card ordering after relaunch.
- Verify start and end digits on a small iPhone and at enlarged text sizes. Add 08:00–17:00 with the default 60 minutes and verify 8 hours. Change the break to 30 minutes and verify 8.5 hours.
- Check overnight shifts, multipliers, weekly overtime across months, earnings filters, rate changes and deletion.
- Start a timer, pause, reopen the app, resume and finish. Check that the calendar contains one entry.
- Test the App Store lookup after the listing becomes available. Validate signing, privacy declarations and distribution separately.

The phone keeps its own shifts and settings in UserDefaults. No Android data is imported or synchronized. The update check uses the public Apple lookup endpoint. It sends the bundle identifier and region, without shift or salary data.
