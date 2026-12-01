# Milestone 3 · Offline exploration

The milestone adds the demo account, destination guide, sample weather, and sample travel companions agreed in the Orbit roadmap. The home screen and saved itineraries remain available in guest mode.

| Step | Scope and dependencies | Acceptance |
| --- | --- | --- |
| 1. Design | Compare the [Refined Extensions](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=6312-387) with the original Orbit [Login](https://www.figma.com/design/sL4770fbscUijyBxPW4oPV/Orbit?node-id=2357-88), [Guide](https://www.figma.com/design/sL4770fbscUijyBxPW4oPV/Orbit?node-id=2367-73), [Weather](https://www.figma.com/design/sL4770fbscUijyBxPW4oPV/Orbit?node-id=2367-58), and the [Friend Partners frame in Travel Planner · Orbit](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2368-630). | The extension screens use the approved typography and colors. Friend Partners follows the original flat list, ordered portraits, thin dividers, and orange actions. |
| 2. Screens | Build the profile, destination information, and companions in parallel with shared Compose colors and layout. | A traveler can activate and exit the demo profile, read distinct guides and weather examples for both destinations, and choose sample companions. Copy is available in English and Vietnamese. |
| 3. Integration | Add Navigation3 routes and store demo and companion choices in the existing Room preferences table. | The Home avatar opens Profile, Profile opens Travel companions, and destination details open Guide and Weather. Back navigation returns to the previous context. Theme and itinerary data survive an update. |
| 4. Verification | Build and lint Android, run offline device checks, and check small screens, larger text, and the itinerary keyboard. The iOS smoke workflow covers the published branch after milestone review. | Deliver the debug APK and report the actual device and simulator results. |

Demo sign-in uses a supplied profile on this device. Weather and companion information use clearly marked bundled examples. The guide’s trip action opens the existing planning flow.

The five companion portraits are PNG exports from layers `Ellipse 298` through `Ellipse 302` in the project’s Friend Partners frame. The [README](../README.md) lists the original Orbit design attribution.
