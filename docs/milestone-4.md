# Milestone 4 · Orbit interface review

Review the shipped screens and replace remaining generic controls with Orbit patterns. The two priorities are the empty Saved places view and the sort dialog reported on Android. The milestone covers the shared Compose interface for Android and iOS.

| Step | Scope | Acceptance |
| --- | --- | --- |
| 1. Reference audit | Review the original Orbit page, App Extensions, and Refined Extensions in the private file. | Use a matching frame where one exists. Use the Home controls and refined Trips layouts for sort and saved places, which have no dedicated frame in the reviewed pages. |
| 2. Discovery | Rework Saved places, sort, empty search, Home navigation alignment, and the destination details controls. | Keep original photos and navigation. Verify sort and dismissal, save and remove, and recovery from an empty search. |
| 3. Planning and secondary screens | Check the calendar, itinerary, activity editor, profile, guide, weather, Settings, Trips, and companions against the reference. Apply the Orbit heading, action, and status treatments where needed. | Keep existing trip data and interactions. Check confirmation, errors, keyboard input, narrow layouts, and both languages. |
| 4. Verification | Build and lint Android, test the affected flows offline, and compare actual captures with the reference at a phone width and larger text. | Deliver the debug APK and a visual review. Run the iOS simulator workflow after the milestone branch is approved for publishing. |

## Figma references

- [Home Screen](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2313-2) provides the photo crops, warm selection treatment, and navigation rhythm.
- [Refined Extensions](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=6312-387) provides the header, round back control, empty Trips composition, and saved Trips card.
- [Calendar Schedule](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2368-423) and [Travel Arrangement Page](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2368-539) provide the planning rhythm and field structure.
- The [Milestone 3 plan](milestone-3.md) links to the existing Login, Guide, Weather, and Friend Partners frames.

## Interface changes

| Area | Treatment |
| --- | --- |
| Home and destination details | The search and sort controls use the Home frame’s hierarchy. The bottom sheet applies a choice immediately and the empty search state provides a reset action. Destination facts wrap as needed and guide and weather shortcuts follow the overview. |
| Saved places | The empty state uses a real destination crop and an Explore action. Saved cards show the destination photo, name, and location and open its details. |
| Planning | The calendar header reflows at narrow widths. The itinerary uses the blue day underline and outlined activity rows from the original frame. The activity editor uses an inset, scrollable panel with labeled fields and a prominent save action. |
| Profile, Guide, Weather, Trips, Settings, and companions | The existing screen references guide their hierarchy. The demo profile uses the companion portrait when active. Shared title and body roles use Montserrat and Inter. |
| Loading and unavailable states | Loading uses the Orbit accent and an accessible label. Unavailable screens reuse the circular Back control and display Retry when the operation supports it. |

The [Orbit size and spacing reference](../.agents/skills/orbit-design/references/size-and-spacing.md) records the type hierarchy and phone checks added during this review. It includes default-scale proportions and reflow at larger system text sizes.

## Adaptive layouts

- Home shows two featured destinations at 600 dp of usable width. Saved places and Trips use two aligned columns at 640 dp when populated. Shorter labels, centered content bounds, and restored list state carry over to smaller windows.
- Details can put the destination photograph and information side by side from 760 × 440 dp. The wide layout waits for 900 dp when system text is enlarged. Planning uses a two-pane presentation from 760 × 420 dp with the trip context alongside the calendar or agenda.
- Android uses Jetpack WindowManager to place controls and dialogs in the larger unobstructed pane when a hinge or separating fold is reported. The shared layout measures the resulting safe space. [Android fold-aware layout](https://developer.android.com/develop/adaptive-apps/guides/foldables/make-your-app-fold-aware)
- The iOS project supports iPhone and iPad window sizes. The shared layout consumes safe insets, including asymmetric iPhone Duo insets. Xcode Device Hub provides simulator checks for iPad windows and iPhone Duo poses. [Apple iPad multitasking](https://developer.apple.com/documentation/uikit/multitasking-on-ipad-mac-and-apple-vision-pro) · [Apple iPhone Duo](https://developer.apple.com/iphone-duo/prepare/)

## Verification

| Environment | Results |
| --- | --- |
| Android debug build | `assembleDebug` and `lintDebug` passed. The APK signature was verified locally. |
| Android 16 phone and large window | Verified layout at 390 × 844 dp and 890 × 710 dp. Home and Saved places reflowed between one and two columns. Details and the planner used adjacent content on the wide viewport. Search, dates, and an open editor draft survived resizing. |
| Android 17 | Reviewed Vietnamese dark-mode discovery. Checked sorting and dismissal, search reset, saving and removing both destinations, and the companion, guide, weather, and Trips screens. Verified the planner at 320 dp with 135% text, including the keyboard, an invalid hour, cancel, save, reopen, edit, and remove. |
| Android Pixel Fold emulator | Open and closed displays retained the search query. A fold was supplied to the emulator’s platform display-feature setting for vertical and horizontal half-open checks. The sort controls stayed inside the selected pane. |
| Apple simulators | The iPhone launch checks passed on iOS 26.4 and 27.2. Milestone 5 adds separate iPad and iPhone Duo targets. [Milestone 4 CI](https://github.com/DragYin/travel-planner/actions/runs/46590427711) |
