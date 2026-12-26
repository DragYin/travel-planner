# Travel Planner · Orbit

Orbit is a travel planner for Android phones. Create a trip to any destination, choose a time zone and build a day-by-day itinerary. Plan offline as a guest or sign in to keep trips and saved places in sync across Android phones.

[Download the signed Android APK](https://github.com/DragYin/travel-planner/releases/latest) · [Release notes](https://github.com/DragYin/travel-planner/releases) · [Account service](server/README.md)

<p>
  <img src="docs/screenshots/android-home.png" width="270" alt="Travel Planner on Android showing the search bar and destination carousel">
  <img src="docs/screenshots/android-place-details.png" width="270" alt="Destination details on Android showing a photo, travel information, and the bookmark control">
  <img src="docs/screenshots/android-vietnamese-settings.png" width="270" alt="Language and appearance settings in Vietnamese and dark mode">
</p>

*Screenshots captured on Android 16 and Android 17 emulators.*

## Plan your first trip

1. Open **Trips → New trip**. Enter a city or a trip name and check the local time zone.
2. Tap **Choose dates**. Select the first day, then choose an end date or **One day**.
3. Add timed activities and tap **Save trip**. Orbit returns to **Home**. Tap **View** in the confirmation to open the saved itinerary.
4. Reopen it later from **Trips**. The timeline follows the destination clock. Use **Edit itinerary** to change activities or **Change dates** to move the trip. Shorter dates are blocked when they would drop a stop.

Home features Đà Lạt, Hội An and Phú Quốc. Each has a guide, weather and visit conditions. Prices and ratings are illustrative. Custom trips work offline without coordinates or a forecast.

Existing trips and bookmarks for Munnar and Rohtang Tunnel stay in **Trips** and **Saved places**. Update the account server and install the compatible app on each phone before syncing trips or bookmarks that use the new destination IDs. See the [server upgrade notes](server/README.md).

## Current features

- Splash screen and destination browsing in carousel and list views.
- Search destinations by name or region and clear unmatched searches in one tap. Sort by rating, name or saved places first.
- Explore destinations in the **Overview** and **Details** tabs. Sample prices and ratings come from the bundled catalog.
- Add or remove bookmarks and revisit them in **Saved places**, with destination photos and locations. The app saves bookmark changes on the device, including when offline.
- Create a trip from a destination, choose an inclusive date range, and add, edit, or remove timed activities for each day. Save the itinerary and find it again under **Trips**, even after restarting the app offline.
- Get a notification around 09:00 on the day before a trip starts. Android can group background work, so it may arrive up to about 30 minutes later. A trip saved after that time is announced right away. Changing the dates moves the reminder and deleting the trip cancels it. Reminders for a private account appear only while it is signed in. Android asks for permission after you save an upcoming trip, and the app works the same if you decline.
- Preview destination itineraries by theme and day, use one as an editable starting point, and add individual stops from the calendar search. Open a saved trip to read its timeline, edit it, or open a draft in an Android email app.
- Open **For you** from Home and choose **Explore** or **Relax**. Orbit adjusts suggestions on this device using bookmarks and places you mark visited or skip.
- Open **Visit conditions** in a destination guide or while planning a trip. Compare recommended seasons, estimated crowds, and listed holidays, festivals, and closures for a selected date. [Planning coverage](docs/milestone-6.md)
- Check current conditions and daily forecasts from **Weather**. Open-Meteo provides weather at the catalog’s destination coordinates, with up to 16 days of forecast data. Forecasts can use a labeled saved copy when offline. [Open-Meteo](https://open-meteo.com/)
- Use **Profile** to edit your traveler card, choose sample companions and open Settings. Your chosen name appears on Home.
- Edit the local traveler name and role from **Travel companions**. Open a companion’s profile to add or remove them, then see your selected companion portraits on the trip overview. [Milestone 7 journey flow](docs/milestone-7.md)
- Choose **Follow system**, **English** or **Tiếng Việt** under **Profile → Settings → Language**, even as a guest. Both languages ship with the app. The choice stays on this phone and works offline. On Android 13 and newer, changing it in the Android app settings also updates Orbit.
- Open **Profile → Settings → Appearance** to choose **Follow system**, **Light**, or **Dark**. The selection is saved on the device.
- Browse and plan in adaptive layouts that respond to the usable window. On wider windows, destinations can use two columns and the trip calendar or agenda sits alongside its context. Android uses an unobstructed pane when a separating hinge is reported.

## Accounts and offline data

Guest mode works without a connection. To use a private profile, connect your phone to the Tailscale network that hosts the [account service](server/README.md).

1. Open **Profile → Sign in → Create account**. Choose a username and a password of at least 10 characters.
2. Save the single-use recovery code in a password manager. You will need it if you forget your password.
3. Use **Forgot password?** to reset your password with the code. Save the replacement code after a reset.

If you still know your password, you can replace a lost code from **Profile**. **Losing both the password and the code prevents recovery.** There is no email reset.

<p>
  <img src="docs/screenshots/android-sign-in.png" width="216" alt="Sign in and password recovery in English on a 390 dp phone in light mode">
  <img src="docs/screenshots/android-sign-in-vi.png" width="177" alt="Vietnamese sign-in screen in dark mode with larger text on a 320 dp phone">
</p>

### Move your trips to another phone

1. Update the original phone without uninstalling the previous release. Connect to Tailscale and sign in to the same account you used to create your plans.
2. Open **Profile → Sync now** and wait for **Synced**. Check this before removing the app or clearing its storage. Only changes that have reached the server can be restored.
3. On the new phone, sign in to that account and open **Trips** or **Saved places**. The app fetches your plans, including custom destinations, time zones, dates, activities and bookmarks. You can tap **Sync now** to refresh immediately.

**Offline use.** After signing in, the app keeps a local copy and a session protected by Android Keystore. You can restart the app, browse, edit or delete trips and change bookmarks offline. The app checks for updates when opened, after local changes, and periodically while in the foreground. Open it with Tailscale connected to send pending edits. While editing a saved trip or moving its dates, finish or close the editor to resume sync.

**Changes from two phones.** Independent trips and bookmarks merge. If both phones change the same itinerary differently, both versions are preserved for review in **Trips**. An edit takes precedence over a simultaneous deletion. Repeating a request after a lost connection does not create a second trip.

**Privacy and limits.** Guest trips, profile details, companions, appearance and discovery preferences stay on the phone. Signing out returns to the guest profile and leaves the account database on the phone for the next sign-in. Offline sign-out clears local access without contacting the server. Sessions expire on the server after 30 days. Password reset revokes earlier sessions. A phone learns of revocation when it next connects. Sign in again to send local changes.

The private server stores the current trips and bookmarks in a restricted SQLite file. The sync request limit is 2 MiB per account snapshot. If the limit is exceeded, changes stay local until the snapshot fits. Deletions propagate to other devices. Sync does not provide version history.

## Android releases

Download the signed APK and the SHA-256 checksum file from the private release page. The release build keeps the original application ID `com.example.travelplanner.beta` and signing identity so installing an update preserves local trips. The debug build has a separate data directory.

For an Android release build, supply `TRAVEL_PLANNER_BETA_KEYSTORE`, `TRAVEL_PLANNER_BETA_STORE_PASSWORD`, `TRAVEL_PLANNER_BETA_KEY_ALIAS`, and `TRAVEL_PLANNER_BETA_KEY_PASSWORD` outside the repository, then run `:androidApp:assembleRelease`. Keep using the existing signing key for updates. Signing credentials and the server's TLS private key stay outside Git.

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
.\gradlew.bat :composeApp:testAndroidHostTest :androidApp:lintDebug
```

From a Bash shell, run `./gradlew :androidApp:assembleDebug`. The APK is written to `androidApp/build/outputs/apk/debug/androidApp-debug.apk`. Install it on a connected device with Android SDK Platform-Tools.

## Tech stack and configuration

| Component | Version or configuration |
| --- | --- |
| Build tools | Gradle Wrapper 9.9.4, Android Gradle Plugin 9.3.1 |
| Kotlin and UI | Kotlin 2.4.21, Compose Multiplatform 1.12.2, Material 3 Multiplatform 1.9.0 |
| Navigation | Navigation 3 Multiplatform 1.2.0 |
| Screen state | Lifecycle ViewModel Compose Multiplatform 2.10.0, Kotlinx Coroutines 1.11.0 |
| Offline storage | Room 2.8.5, SQLite Bundled 2.6.2, Preferences DataStore 1.3.0, Kotlinx Datetime 0.8.0 |
| Background work | WorkManager 2.12.0 |
| Android integration | AndroidX Activity Compose 1.13.1, `minSdk 26`, `compileSdk 37`, `targetSdk 37` |
| Build JDK | 21 |

The wrapper pins [Gradle 9.9.4](https://docs.gradle.org/9.9.4/release-notes.html) and verifies its distribution checksum. This version is newer than the [fully supported range for Kotlin 2.4.21](https://kotlinlang.org/docs/gradle-configure-project.html#apply-the-plugin). Run both build variants, Android lint and the host tests with JDK 21 before changing the toolchain.

## Project structure

| Directory | Purpose |
| --- | --- |
| `composeApp/src/commonMain` | Compose screens, navigation, the sample catalog, Room trip storage, translations, and bundled assets. |
| `composeApp/schemas` | Exported Room schemas for migration and review. |
| `composeApp/src/androidMain` | Per-profile Room databases, HTTPS account requests and forecast access. |
| `androidApp` | Android entry point, account session, platform resources and APK configuration. |
| `server` | Private account and sync service with isolated tests. |

## Verification

The Android workflow runs for pull requests from this repository into `main` and on manual dispatch. Its dedicated `orbit-android` runner uses a Linux VM with JDK 21, Android SDK Platform 37.0, Build Tools 36.0.0 and Python 3. The VM has no release signing key or access to the account database. It builds an unsigned release APK for verification. Release signing runs separately.

Run the Android checks from a clean checkout with JDK 21 and Android SDK 37.

```sh
./gradlew :composeApp:testAndroidHostTest :androidApp:lintDebug :androidApp:lintRelease :androidApp:assembleDebug :androidApp:assembleRelease
python3 -B -m unittest discover -s server -v
```

Before shipping, verify the APK signature, installation over the previous release, guest data after a restart, account separation and offline editing. Restore the same account on a second phone, then confirm that concurrent additions and offline bookmark removals converge after reconnection. Check small and large phone windows in English and Vietnamese. The earlier [adaptive layout review](docs/milestone-4.md) and [bookmark upgrade tests](docs/milestone-5.md) document prior device coverage.

## Design sources and licenses

The [Orbit design guide](docs/design-guide.md) documents the shared UI patterns. The [Milestone 4 interface review](docs/milestone-4.md) lists the Figma frames used for discovery and planning. The [Milestone 3 plan](docs/milestone-3.md) links to Friend Partners in the private design file.

The UI is adapted from **Orbit: Your Ultimate Travel Companion!** by Rohan (@patilrohan) under CC BY 4.0. [Original design on Figma Community](https://www.figma.com/community/file/1448038428005819520/orbit-your-ultimate-travel-companion) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)

The Vietnam destination photographs are distributed under their respective licenses.

| Destination | Photograph | License |
| --- | --- | --- |
| Đà Lạt | [Xuân Hương Lake by P. Hughes](https://commons.wikimedia.org/wiki/File:Da_Lat_-_Xuan_Huong_Lake.jpg) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) |
| Hội An | [Old house in Hội An by AJ Oswald](https://commons.wikimedia.org/wiki/File:Nh%C3%A0_c%E1%BB%95_H%E1%BB%99i_An.jpg) | [CC BY-SA 2.0](https://creativecommons.org/licenses/by-sa/2.0/) |
| Phú Quốc | [Sao Beach by ntt](https://commons.wikimedia.org/wiki/File:Phu_quoc_plage_sao.jpg) | [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/) |

Inter and Montserrat are distributed under the SIL Open Font License. [Inter license](licenses/inter-OFL.txt) · [Montserrat license](licenses/montserrat-OFL.txt)
