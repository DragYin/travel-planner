---
name: orbit-design
description: Design, implement, or review Travel Planner screens against the original Orbit Figma and approved Refined Extensions. Use for visual changes and new Compose Multiplatform screens in this repository.
---

# Orbit design

## Choose the visual reference

Start with the user's chosen frame and record the composition that makes it recognizable. Use the closest original Orbit frame for the screen's structure and Refined Extensions for the approved theme and interaction treatment.

- Use Friend Partners for profile and companion lists. [Private Friend Partners frame](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2368-630)
- Use Refined Extensions for the approved Settings and Trips adaptations. Check the reusable components and theme values before extending them. [Private Refined Extensions frame](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=6312-387) · [Orbit design guide](../../../docs/design-guide.md)
- Use the corresponding original frames for Login, Guide, and Weather. [Milestone 3 plan](../../../docs/milestone-3.md)

## Carry Orbit into the implementation

- Give the screen one focal point. Let real destination photography lead browsing and trip cards, then put destination text and dates where they are easy to scan. Keep a focused planning screen centered on its next useful action.
- Establish hierarchy with a Montserrat display heading, Inter supporting text where the app uses it, and a small set of weights. Reserve orange for the dominant action or a selected state. Repeat insets and row heights deliberately, with enough space to make groups legible.
- Keep Friend Partners on a flat surface. Place the outlined Home action at the upper right, then the left-aligned title and first profile row with its compact orange action. Align circular 48 dp portraits, names, subdued roles, and trailing actions in clean rows with fine dividers. Let row heights grow when text wraps.
- Reuse the exact relevant Orbit photos and icons from the project's licensed assets or the referenced Figma export. Preserve meaningful crops. Read the reference's actual colors, then map their roles through `TravelPlannerTheme` for light and dark mode. Use the Orbit orange gradient `#FC4B08` to `#FFA360` where the reference calls for it and use the app's contrast-adjusted action colors for labels.

## Compare what ships

Compare a rendered screen at roughly 390 dp against the reference. Check the first visible block, photo crops, type hierarchy, spacing, and emphasis of the main action. Then render English and Vietnamese in both themes and retry at a narrow width with enlarged text. Wrap labels and move the profile action below the copy when a single row gets crowded. Keep touch targets at least 48 dp and represent selection with an indicator and a checked semantic state. Report the comparison and any visual differences supported by the available evidence. [Android Developers on Compose accessibility](https://developer.android.com/develop/ui/compose/accessibility/api-defaults)

Use these designers' ideas as review lenses for Orbit's own visual language.

- Steve Schoger and Adam Wathan use type weight and contrast to clarify hierarchy. Apply that to the name and role in each companion row and give the main action the most visual weight. [Refactoring UI](https://medium.com/refactoring-ui/7-practical-tips-for-cheating-at-design-40c736799886)
- Charlie Aufmann and Maxime Heckel prioritize predictable action placement and reduce the visual weight of navigation. Apply that to Orbit by aligning recurring actions and letting the content lead each screen. [Linear's 2026 design refresh](https://linear.app/now/behind-the-latest-design-refresh)
- Emil Kowalski uses motion to confirm actions or explain changes in state. Apply that test to Orbit's feedback and transitions, especially between frequently used screens. [Emil Kowalski on purposeful motion](https://emilkowal.ski/ui/you-dont-need-animations)
