# Travel Planner · Orbit

Orbit is an offline trip planner for Android phones running Android 8.0 or later. Build a day around your arrival time, check the forecast and keep your itinerary on your phone. You can start as a guest. A private account adds sync between phones.

[Download the signed Android APK](https://github.com/DragYin/travel-planner/releases/latest) · [Release notes](https://github.com/DragYin/travel-planner/releases) · [Account service](server/README.md)

**Updating from 1.2.1?** Install the new APK over the old one to keep your local data. If you use sync, update the [account service](server/README.md) and every phone on the account before syncing new Vietnamese destinations. Trips and bookmarks for Munnar and Rohtang Tunnel still open from **Trips** and **Saved places**.

<p>
  <img src="docs/screenshots/android-home.png" width="250" alt="Home showing Hội An and Đà Lạt in the destination list">
  <img src="docs/screenshots/android-place-details.png" width="250" alt="Đà Lạt guide with links to weather and trip planning">
  <img src="docs/screenshots/android-activity-suggestions.png" width="250" alt="Suggested morning activities in Đà Lạt with durations and reference prices">
</p>

*Destination browsing and planning on an Android 17 emulator.*

## Plan your first trip

1. Open **Trips → New trip**. Choose Đà Lạt, Hội An or Phú Quốc for local suggestions. You can also enter your own destination and choose its time zone.
2. Choose a start date and an end date, or tap **One day**. Select **Next step**. Enter your arrival time and an optional rest of one or two hours, or tap **Skip**.
3. Tap **Add to morning**, **Add to afternoon** or **Add to evening**. Pick a suggestion or type your own activity, check the time and tap **Save activity**.
4. Tap **Save trip** to return to **Home**. Tap **View** in the confirmation or reopen the plan from **Trips**. The timeline follows the destination clock, even offline.

For example, arriving in Đà Lạt at 07:00 and resting for an hour makes 08:00 the first suggested start. A sample itinerary drops earlier stops on day one. You can edit the times later. The editor flags scheduling conflicts and shows estimated durations and reference prices for catalog activities. Check opening hours and ticket prices with the venue before traveling. Saved activity names stay in their original language. After a rename or language change, price and duration hints may no longer match.

## Trip reminders

With notifications enabled, Orbit schedules a reminder for 09:00 **on the phone’s clock** the day before departure. If you save a trip later that day, the reminder is due immediately. Android controls delivery and may delay it. A reminder that runs after the trip has started is skipped.

Moving the trip changes its reminder. Deleting the trip cancels it. Orbit checks the active account again before posting a private reminder. If you decline the permission request, planning still works. You can enable notifications later in the phone’s app settings and reopen Orbit.

## Explore and organize

- Switch between cards and a list on **Home**. Search by name or region, sort by rating or name, or put saved places first. Sample ratings and prices are illustrative.
- Open **For you** and choose **Explore** or **Relax**. Bookmarks, visited places and skipped suggestions influence the order on this phone.
- Open **Visit conditions** to see recommended months, crowd estimates and notices for a chosen date. The estimates use calendar rules. For example, the guide flags the 4–10 February 2027 Tết holiday window. It has no live visitor counts. [Holiday source](https://luutru.moha.gov.vn/tin-tong-hop/lich-nghi-tet-nguyen-dan-dinh-mui-va-le-quoc-khanh-nam-2027.htm)
- Open **Weather** for up to 16 days of forecasts from [Open-Meteo](https://open-meteo.com/en/docs). A failed refresh can use a labeled copy less than 48 hours old if the requested day is available. Custom destinations without catalog coordinates have no forecast.
- Use a sample itinerary as a starting point or add stops individually. Open a trip to edit the itinerary, change dates or prepare an email draft. Orbit blocks shorter date ranges that would drop a stop.
- Open **Profile** to edit your traveler card and choose sample companions. **Profile → Settings** is also available to guests. Choose English, Vietnamese or the system language and select a light, dark or system theme. Both languages ship with the app.
- On wider phone windows, the calendar or agenda can sit beside trip details. On supported foldables, the layout avoids the separating hinge.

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

Download the signed APK and its SHA-256 checksum from [GitHub Releases](https://github.com/DragYin/travel-planner/releases/latest). Anyone can install the APK and plan trips as a guest. Sign-in and sync require access to the private network. The release build keeps the original application ID `com.example.travelplanner.beta` and signing identity so installing an update preserves local trips. The debug build has a separate data directory.

For an Android release build, supply `TRAVEL_PLANNER_BETA_KEYSTORE`, `TRAVEL_PLANNER_BETA_STORE_PASSWORD`, `TRAVEL_PLANNER_BETA_KEY_ALIAS`, and `TRAVEL_PLANNER_BETA_KEY_PASSWORD` outside the repository, then run `:androidApp:assembleRelease`. Keep using the existing signing key for updates. Signing credentials and the server's TLS private key stay outside Git.

## Run the app

Clone the repository and run the following build commands from the project root.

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

The 1.3.0 release candidate passed 86 Android host tests and 17 server tests. Android Lint reported no issues in either build variant.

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
