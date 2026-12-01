# Travel Planner · Orbit

Travel Planner is an offline travel planning app for Android and iOS. Find a destination, choose travel dates, and build a day-by-day itinerary that stays on the device. Both platforms share their UI, navigation, and data layer through Kotlin Multiplatform.

<p>
  <img src="docs/screenshots/android-home.png" width="270" alt="Travel Planner on Android showing the search bar and destination carousel">
  <img src="docs/screenshots/android-place-details.png" width="270" alt="Destination details on Android showing a photo, travel information, and the bookmark control">
  <img src="docs/screenshots/android-vietnamese-settings.png" width="270" alt="Travel Planner appearance settings in Vietnamese and dark mode">
</p>

*Screenshots captured on Android 16 and Android 17 emulators.*

## Current features

- Splash screen and destination browsing in carousel and list views.
- Search destinations by name or region and clear unmatched searches in one tap. The sort sheet offers **Most Viewed**, **Nearby**, and **Latest** using bundled sample data.
- Explore destinations in the **Overview** and **Details** tabs. Prices, weather, and ratings come from the offline catalog.
- Add or remove bookmarks and revisit them in **Saved places**, with destination photos and locations. The app saves bookmark changes on the device, including when offline.
- Create a trip from a destination, choose an inclusive date range, and add, edit, or remove timed activities for each day. Save the itinerary and find it again under **Trips**, even after restarting the app offline.
- Open a destination’s **Travel guide** or **Weather** from its details. Guides use bundled travel tips, and weather screens show labeled examples.
- Open **Profile** from Home to try the demo profile and choose sample travel companions. The app saves those choices on the device.
- Use the app in English or Vietnamese. It follows the language selected for the app in system settings or the device language when no app-specific language is set.
- Choose **Follow system**, **Light**, or **Dark** under **Settings → Appearance**. The selection is saved on the device.
- Browse and plan in adaptive layouts that respond to the usable window. On wider windows, destinations can use two columns and the trip calendar or agenda sits alongside its context. Android uses an unobstructed pane when a separating hinge is reported.

## Beta releases

Releases use Semantic Versioning with a pre-release suffix such as `v0.2.0-beta.2`. Download the signed Android APK or the iOS Simulator ZIP from the private [release page](https://github.com/DragYin/travel-planner/releases).

| Package | Intended use |
| --- | --- |
| `TravelPlanner-0.2.0-beta.2-Android.apk` | Signed Android beta for devices and emulators. It uses `com.example.travelplanner.beta` and can be installed alongside the debug app. |
| `TravelPlanner-0.2.0-beta.2-iOS-Simulator.zip` | Release build for iPhone Simulator on Apple silicon. The ZIP contains `TravelPlanner.app`. A physical iPhone requires a build signed through Xcode. |

For an Android release build, supply `TRAVEL_PLANNER_BETA_KEYSTORE`, `TRAVEL_PLANNER_BETA_STORE_PASSWORD`, `TRAVEL_PLANNER_BETA_KEY_ALIAS`, and `TRAVEL_PLANNER_BETA_KEY_PASSWORD` outside the repository, then run `:androidApp:assembleRelease`. Use the same beta signing key for future APK updates.

To package the iOS simulator build, select **Release** and the **standard** device profile when dispatching the iOS smoke workflow. The iOS 26.4 job uploads the ZIP after the launch check succeeds. iOS uses the numeric marketing version `0.2.0` and build number `3` for this beta.

## Run the app

Clone the private repository with an account that has access, then work from the project root.

```sh
git clone https://github.com/DragYin/travel-planner.git
cd travel-planner
```

### Android

1. Install Android Studio and Android SDK 37. Set the Gradle JDK to 21 in **Settings → Build, Execution, Deployment → Build Tools → Gradle**.
2. Open the folder containing `settings.gradle.kts` and wait for Gradle sync to finish.
3. Select the `androidApp` run configuration, connect a device or start an emulator, and choose **Run**.

Build a debug APK from PowerShell on Windows.

```powershell
.\gradlew.bat :androidApp:assembleDebug
```

On macOS or Linux, run `./gradlew :androidApp:assembleDebug`. The APK is written to `androidApp/build/outputs/apk/debug/androidApp-debug.apk`. Install it on a connected device with Android SDK Platform-Tools.

### iOS

1. Use a Mac with Apple silicon, JDK 21, Xcode, and iOS Simulator. JetBrains lists Xcode 26.4 for Kotlin 2.4.21. [Kotlin Multiplatform compatibility guide](https://kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html)
2. Open `iosApp/iosApp.xcodeproj`, select the **TravelPlanner** scheme and an iPhone simulator, then choose **Run**.
3. Xcode runs Gradle to build and embed the `ComposeApp` framework. To run on a physical iPhone, select your development team in **Signing & Capabilities** and use a bundle identifier that the team can sign.

Build for the simulator from a macOS terminal.

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
xcodebuild -project iosApp/iosApp.xcodeproj -scheme TravelPlanner \
  -configuration Debug -destination 'generic/platform=iOS Simulator' \
  ARCHS=arm64 CODE_SIGNING_ALLOWED=NO build
```

## Tech stack and configuration

| Component | Version or configuration |
| --- | --- |
| Build tools | Gradle Wrapper 9.6.1, Android Gradle Plugin 9.3.1 |
| Kotlin and UI | Kotlin 2.4.21, Compose Multiplatform 1.12.2, Material 3 Multiplatform 1.9.0 |
| Navigation | Navigation 3 Multiplatform 1.2.0 |
| Offline storage | Room 2.8.5, SQLite Bundled 2.6.2, Kotlinx Datetime 0.8.0 |
| Android integration | AndroidX Activity Compose 1.13.0, `minSdk 26`, `compileSdk 37`, `targetSdk 37` |
| iOS integration | SwiftUI host, iOS 16 deployment target, `iosArm64` and `iosSimulatorArm64` |
| iOS CI JDK | Temurin 21 |

Gradle 9.6.1 is a patch release in the 9.6 series. AGP 9.3.1 and Gradle Wrapper 9.6.1 fall within the compatibility ranges that JetBrains documents for Kotlin 2.4.21. [Gradle release notes](https://docs.gradle.org/9.6.1/release-notes.html) · [Kotlin Multiplatform compatibility guide](https://kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html)

## Project structure

| Directory | Purpose |
| --- | --- |
| `composeApp/src/commonMain` | Compose screens, navigation, the sample catalog, Room trip storage, translations, and bundled assets. |
| `composeApp/schemas` | Exported Room schemas for migration and review. |
| `composeApp/src/iosMain` | Creates the `ComposeUIViewController` that hosts the Kotlin UI in SwiftUI. |
| `androidApp` | Android entry point, platform resources, and APK configuration. |
| `iosApp` | SwiftUI entry point, Xcode project, and app signing configuration. |

## Verification

- **Android** passed debug build and lint. Milestone 3 was tested offline on Android 16 and 17, including demo sign-in, companion selections across restarts, the destination guides, and sample weather. The companion list was checked in English and Vietnamese in both themes. An itinerary saved in Milestone 2 reopened after updating, with both activity records intact. A 320 dp screen at 135% text size was used to verify companion selection and activity entry with the keyboard.
- **Milestone 4** passed Android build and lint, offline discovery and itinerary checks, and layout checks on phone and tablet-sized windows. The Pixel Fold emulator was tested open and closed, with simulated separating folds in both orientations. [Interface review results](docs/milestone-4.md#verification)
- **Milestone 5** passed Android debug build, lint, and an offline upgrade test on Android 16. Bookmarks and removals survived force-stop and relaunch. The existing trip, activity, appearance, demo profile, and companion choices remained available. [Offline upgrade results](docs/milestone-5.md#verification)
- **iOS** smoke tests passed for Milestone 4 on iPhone simulators running iOS 26.4 and 27.2. [Milestone 4 CI](https://github.com/DragYin/travel-planner/actions/runs/46590427711)

Run the iOS smoke test from **Actions → iOS Simulator smoke test → Run workflow**. Choose the **standard** profile for the iOS 26.4 and 27.2 iPhone simulators or the **adaptive** profile for iPad and iPhone Duo on runtime 27.2. Each job identifies its simulator and saves screenshot evidence, launch logs, and any available crash reports. If Vision OCR fails, a rendered screenshot and a running app process provide the launch evidence. Check window resizing and fold poses separately in Xcode Device Hub. [iOS Simulator workflow](.github/workflows/ios-smoke.yml) · [Milestone 5 plan](docs/milestone-5.md)

## Design sources and licenses

The [Orbit design guide](docs/design-guide.md) documents the shared patterns, and the [Orbit Design skill](.agents/skills/orbit-design/SKILL.md) guides new UI work. The [Milestone 4 interface review](docs/milestone-4.md) lists the Figma frames used for discovery and planning. The [Milestone 3 plan](docs/milestone-3.md) links to Friend Partners in the private design file.

The UI is adapted from **Orbit: Your Ultimate Travel Companion!** by Rohan (@patilrohan) under CC BY 4.0. [Original design on Figma Community](https://www.figma.com/community/file/1448038428005819520/orbit-your-ultimate-travel-companion) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)

Inter and Montserrat are distributed under the SIL Open Font License. [Inter license](licenses/inter-OFL.txt) · [Montserrat license](licenses/montserrat-OFL.txt)
