# Orbit type, spacing, and control sizes

Measure the closest Figma frame at its original width. Use the following default-scale ranges for Orbit extensions and preserve the composition of the reference. The ranges are project starting points, informed by the visual roles in Material and the text hierarchy in Apple’s guidelines. [Material type roles](https://m3.material.io/styles/typography/applying-type) · [Apple typography](https://developer.apple.com/design/human-interface-guidelines/typography)

| Role | Compose size and line height | Apply it in Orbit |
| --- | --- | --- |
| Screen heading | 24–28 sp, 30–34 sp | Montserrat semibold or bold. Leave room for Vietnamese and screen actions. |
| Section or dialog heading | 18–22 sp, 24–28 sp | Use size and weight to distinguish it from the screen heading. |
| Body and inputs | 14–16 sp, 20–24 sp | Inter regular or medium. Use the roomier end for longer descriptions. |
| Buttons and row labels | 14–16 sp, 20–22 sp | Inter medium or semibold. Let long labels wrap. |
| Supporting metadata | 12–13 sp, 16–18 sp | Use for secondary details such as location or date hints, with readable contrast. |

Use display sizes for a short brand treatment or key data such as the weather temperature. Establish emphasis with weight, color, and surrounding space before raising font size. Use `sp` for type and line height so user scaling applies. On native iOS controls, follow the corresponding Dynamic Type text role. [Apple typography](https://developer.apple.com/design/human-interface-guidelines/typography) · [Android font scaling](https://developer.android.com/about/versions/14/features#non-linear-font-scaling)

- Start with **20–24 dp** side margins for a screen, **12–16 dp** card or row insets, **4–8 dp** within a related text group, and **16–24 dp** between groups. Repeat a small set of gaps and align shared edges. Use the measured Orbit frame where its distinctive spacing calls for a different value. [Nathan Curtis on insets, stacks, and spacing](https://eightshapes.com/articles/space-in-design-systems/) · [Apple layout](https://developer.apple.com/design/human-interface-guidelines/layout)
- Give interactive controls a **48 × 48 dp** touch area in shared Compose. A glyph can be visually smaller, often **18–24 dp**, inside that target. Native iOS controls follow Apple's default **44 × 44 pt** target recommendation. Grow rows and forms with their labels. [Compose touch targets](https://developer.android.com/develop/ui/compose/accessibility/api-defaults) · [Apple accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)
- Compare the initial viewport at about **390 dp and 100% text** to judge proportions. Recheck around **320 dp and 135% text**, then exercise the highest practical system text setting on each available platform. Verify wrapping, diacritics, scroll reachability, selection, and keyboard clearance in English and Vietnamese. Prefer more lines, taller rows, and stacked actions as space tightens. [Apple layout](https://developer.apple.com/design/human-interface-guidelines/layout) · [Android font scaling](https://developer.android.com/about/versions/14/features#non-linear-font-scaling)

## Changing window sizes

Measure the usable window after applying safe areas and separating folds. Keep Orbit’s compact layout in a narrow pane. Use additional width for aligned cards or related content side by side once each column fits readable text and full controls. Hold the text scale steady across layout breakpoints. Check that a resize retains the route, search, date selection, and activity draft. On Android, keep actions and modal content in an unobstructed pane when Jetpack WindowManager reports a separating fold. Review iPad window resizing and iPhone Duo poses through Xcode Device Hub when available. [Android fold-aware layout](https://developer.android.com/develop/adaptive-apps/guides/foldables/make-your-app-fold-aware) · [Apple iPad windows](https://developer.apple.com/documentation/uikit/multitasking-on-ipad-mac-and-apple-vision-pro) · [Apple iPhone Duo](https://developer.apple.com/iphone-duo/prepare/)
