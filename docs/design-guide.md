# Orbit design guide

Use this guide for Travel Planner screens that extend Rohan’s Orbit design. The app targets Android phones, including foldables.

## Pick a reference that fits the task

| Reference | Pattern to carry forward |
| --- | --- |
| [Home Screen](https://www.figma.com/design/sL4770fbscUijyBxPW4oPV/Orbit?node-id=2313-2) | Give browsing a clear title and generous spacing. Use destination photography as the focus. The light peach arcs and warm selected chips establish the Orbit palette. |
| [Friend Partners](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2368-630) | Keep the circular portrait crops, a consistent text column, thin dividers, and compact trailing actions on a flat surface. |
| [New Plan](https://www.figma.com/design/sL4770fbscUijyBxPW4oPV/Orbit?node-id=2368-423) | For a focused step, use a round back button, a clear title, and one primary action. Use a small photo banner when the destination matters to the task. |
| [Add itinerary](https://www.figma.com/design/sL4770fbscUijyBxPW4oPV/Orbit?node-id=2368-539) | Put day selection before activities. Use soft rounded outlines, align rows consistently, and place the primary action after the inputs. |

The original Figma page includes the screens above. Settings and the dark palette are app extensions. Settings takes its header from Home and its list structure from Friend Partners.

<p>
  <img src="screenshots/android-settings-light.png" width="220" alt="Settings in English with the Light option selected">
  <img src="screenshots/android-vietnamese-settings.png" width="220" alt="Settings in Vietnamese with the Dark option selected and a phone icon for Follow system">
</p>

## Shared visual rules

- **Hierarchy.** Lead with the screen title and the next useful action. Use the bundled Montserrat for display titles and Inter for supporting text where the app already uses them. Keep headings and body styles consistent with the reference screen.
- **Spacing.** Start with a 24 dp inset for browsing and settings. The app’s planning forms use 20 dp, adapted from the 16–18 px in the Figma frames. Let text wrap and allow the page to scroll on smaller screens.
- **Color.** Orbit’s warm gradient runs from `#FC4B08` to `#FFA360`. Use it as the reference for a primary action or a selected state. Use `TravelPlannerTheme` for foreground and surface colors and `TripPrimaryButton` for planning actions with contrast-adjusted gradients. In dark mode, preserve surface hierarchy and selection cues.
- **Controls.** Reuse `TripTopBar` for focused planning steps and `TripPlaceBanner` for relevant destination context. Carry over round controls, soft outlines, and fine dividers where the reference uses them. Give new controls at least a 48 dp touch target and pair color with a check, icon, or semantic selection state.
- **Content.** Use photos for destinations and purposeful icons for actions. Use localized resources for each label. Check the actual Vietnamese text at the intended width and font scale.

## Appearance and saved trips

- Give each appearance choice a preview of the same Home layout. Changing a theme should preserve the information hierarchy. Use the phone outline for the option that follows the device.
- Show a recognizable destination crop on saved trips. Keep the trip name and dates easy to scan on a solid surface below the photo. An empty list should lead the traveler to browse destinations. [Polarsteps on trip cover photos](https://support.polarsteps.com/hc/en-us/articles/24267106363282-Can-I-change-the-cover-photo-of-my-trip)
- Saved places takes its layout from refined Trips. Use a destination photo, a short explanation, and an Explore action when empty. Put the photo, name, and location in a single tappable card for each saved place. [Refined Extensions](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=6312-387)
- The sort sheet uses the same choices as Home. Mark the selected row with a check, apply changes when a row is selected, and give dismissal a round icon with an accessible label. [Home Screen](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2313-2)

## Itinerary, Guide and profile extensions

- Use compact centered headers for guided steps. Themes are rounded capsules with a glyph and a warm selection. Days and forecast dates use a flat tab with one short underline. In a timeline, align times on the left, connect the stops with one rail, and use an outline marker after the first orange point. Position the itinerary action above the four-icon navigation bar. [Itinerary Form](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2367-58) · [Manali Plan](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2367-43)
- In Guide, place the destination name and back action on the photo, overlap the photo with a rounded content surface, and use flat provider rows with the original flight and lodging glyphs. Place the planning action at the foot of the viewport. Weather and visit conditions use the same date and type rhythm. [Guide](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2367-73)
- The account entry uses the original compact title and warm primary action for the local demo. Profile links lead to Friend Partners and Settings. Friend Partners keeps the original portraits, separators and Home action. Settings extends the approved appearance previews with travel preferences. [Login](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2357-88) · [Friend Partners](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2368-630) · [Refined Settings](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=6312-388)

## Review a new screen

1. Link the closest Figma frame and identify which patterns apply to the new task.
2. Reuse shared Compose elements and theme colors. Keep related screens consistent when inventing a new pattern.
3. Capture the implementation in light and dark mode. Compare it with the chosen Figma reference at a similar width.
4. Check English and Vietnamese, a small viewport or enlarged text, and the selection or navigation behavior. Review the rendered screen on an Android phone or phone emulator.
