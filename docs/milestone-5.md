# Milestone 5 · Offline bookmarks and Apple simulator coverage

This milestone starts from Milestone 4 on `main` and closes two gaps in the beta. Saved places should survive an offline restart. The Apple smoke workflow should be able to target iPad and iPhone Duo as well as the existing iPhones.

| Step | Work | Acceptance |
| --- | --- | --- |
| 1. Offline bookmarks | Store the saved place IDs through the shared Room layer and use the stored result on the details and Saved places screens. | Saving, removing, and reopening places work across process restarts in airplane mode. The existing Room schema and trip data are compatible with an upgrade. |
| 2. Apple simulator targets | Keep the current iPhone profile and add an optional iPad and iPhone Duo profile. Select and report the actual device and retain its launch evidence. | Standard Debug and Release behavior remains available. The adaptive profile checks the exact requested device types on a compatible runtime. |
| 3. Verification | Build and lint Android, exercise an upgrade and offline restarts, and validate workflow syntax and simulator selection locally. | Provide an Android debug APK and record which checks ran. Run the Apple workflow on macOS when the branch is approved for publishing. |

The Apple workflow covers build, installation, and launch. Window resizing and iPhone Duo poses are additional visual checks in Xcode Device Hub. [Apple Device Hub](https://developer.apple.com/documentation/xcode/interacting-with-your-app-in-device-hub)

## Implementation

Bookmark IDs use the existing Room preferences table under `saved_place_ids`. Each toggle reads and writes the set in one transaction. The details screen uses the stored selection and Saved places waits for the initial read. An empty stored set records removal of the last bookmark. Earlier builds held bookmarks in session state, so durable bookmark data starts with this milestone.

The **standard** Apple profile keeps the iPhone jobs on iOS 26.4 and 27.2 and the existing Release archive on 26.4. The **adaptive** profile selects iPad and iPhone Duo on runtime 27.2. The selector checks runtime and device type and uses an available simulator or creates a supported one. The Duo launch check allows a longer capture window and requires an image with rendered content for the OCR fallback. [Xcode 27.2 release notes](https://developer.apple.com/documentation/xcode-release-notes/xcode-27_2-release-notes)

## Verification

| Check | Result |
| --- | --- |
| Android build | `assembleDebug` and `lintDebug` passed. The debug APK signature verified. |
| Upgrade and restart | Installed Milestone 5 over the Milestone 4 APK on Android 16 in airplane mode. Both saved places reappeared after force-stop. Each removal remained effective after another restart, including the last bookmark. |
| Stored data | The previous Room identity hash, trips, activities, dark appearance, demo profile, and companion preference matched after updating. An existing itinerary reopened in the app. |
| Workflow validation | `actionlint`, shell syntax, both matrices, and eight simulator inventory fixtures passed. macOS execution is pending for both profiles. |
