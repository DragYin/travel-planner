# Milestone 5 · Offline bookmarks for Android

This milestone starts from Milestone 4 on `main`. Saved places should survive an offline restart. Development and release checks target Android phones.

| Step | Work | Acceptance |
| --- | --- | --- |
| 1. Offline bookmarks | Store the saved place IDs through the shared Room layer and use the stored result on the details and Saved places screens. | Saving, removing, and reopening places work across process restarts in airplane mode. The existing Room schema and trip data are compatible with an upgrade. |
| 2. Android build | Configure Android as the sole app target and keep the existing UI, packaged resources, and Room integration. | Android debug and beta build configurations remain available. |
| 3. Verification | Build and lint Android, then exercise an upgrade and offline restarts. | Provide an Android debug APK and record which checks ran. |

## Implementation

Bookmark IDs use the existing Room preferences table under `saved_place_ids`. Each toggle reads and writes the set in one transaction. The details screen uses the stored selection and Saved places waits for the initial read. An empty stored set records removal of the last bookmark. Earlier builds held bookmarks in session state, so durable bookmark data starts with this milestone.

## Verification

| Check | Result |
| --- | --- |
| Android build | `assembleDebug`, `lintDebug`, and `assembleRelease` passed. The debug APK signature verified. |
| Phone launch | The debug APK installed and opened Home on the Android 17 phone emulator. |
| Upgrade and restart | Installed Milestone 5 over the Milestone 4 APK on Android 16 in airplane mode. Both saved places reappeared after force-stop. Each removal remained effective after another restart, including the last bookmark. |
| Stored data | The previous Room identity hash, trips, activities, dark appearance, demo profile, and companion preference matched after updating. An existing itinerary reopened in the app. |
