# Milestone 7 · Complete trip planning journey

This milestone connects the seven Orbit frames into an Android phone journey. It follows the destination from browsing through an editable itinerary and a saved timeline.

| Figma frame | App flow |
| --- | --- |
| Aditi | Open the destination photo and details. Bookmark the place, switch to another place, or enter its plan. |
| Manali Plan | See the destination photo, current travel companions, and a suggested timeline. Open a saved trip to review its actual activities, edit it, or draft an email. |
| Itinerary Form | Choose a destination-specific theme and preview its day-by-day stops. Take the chosen plan into the date selector. Weather has its separate location and date flow. |
| Guide | Read travel guidance and visit conditions. Check flights and lodging through provider links, or start planning the trip. |
| Calendar Schedule | Select an inclusive date range, search for optional stops, and choose whether to open an email draft after saving. |
| Travel Arrangement | Build a blank itinerary or edit a saved trip. Add, edit, and remove timed activities, then save changes. |
| Friend Partners | Edit the local profile, open companion details, add or remove companions, go Home, and sign out of the demo profile. |

## Behavior

- The bundled Munnar and Manali templates provide suggested stops across up to three days. Shorter trips use the stops that fit. Individually selected stops also fit the chosen dates. A chosen template saves directly from the date picker. The saved timeline opens immediately, with an explicit edit action. Back returns to Trips. Blank plans still open the editor before the first save. [Kerala Tourism](https://www.keralatourism.org/faq/which-are-the-best-places-to-visit-in-munnar) · [Himachal Tourism](https://himachaltourism.gov.in/destination/manali/)
- Calendar search and all itinerary editing work offline. Room keeps the existing trip and activity schema. Profile edits and companion selections are local preferences.
- Email opens a draft with the destination, dates, and saved agenda. The traveler enters a recipient and sends it in their email app. [Android email intent](https://developer.android.com/guide/components/intents-common#Email)
- Guide links open current flight and lodging information from the relevant providers. Check routes, availability, and prices on those pages. [Cochin airport](https://www.cial.aero/Flights/Departures) · [Kullu–Manali airport](https://www.aai.aero/en/airports/flights-schedule/kullu-manali) · [Munnar lodging](https://www.keralatourism.org/where-to-stay/munnar/202) · [Himachal lodging](https://hptdchotelbooking.hp.gov.in/PublicPages/PubHome.aspx)
- The bottom navigation follows the Home, Trips, Saved places, and Profile order. Open Settings from Profile.

## Design references

The new screens use the supplied Orbit frames, the bundled destination photography and companion portraits, and the project's existing typography, color, and layout patterns. [Calendar](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2368-423) · [Travel Arrangement](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2368-539) · [Friend Partners](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2368-630)

The itinerary form uses rounded theme chips, flat day tabs with an orange underline, and an aligned time rail. Stop-type badges distinguish landmarks, views, waterways, and nature stops. The primary itinerary action is pinned above the navigation rail. Saved timelines follow the destination clock and show the current stop and elapsed time between stops. Undated previews stay neutral.

The design review covered discovery and destination details, saved places and trips, Guide and Weather, calendar and editing, itineraries, profile and companions, and the approved appearance controls. Guide uses the original provider glyphs exported from the referenced frame. Primary buttons share the warm Orbit gradient.

## Verification

| Check | Result |
| --- | --- |
| Build | Android debug, release and lint passed. The debug APK signature verified. |
| Templates | A Kotlin probe verified destination-specific themes, date clipping, stable and distinct stops, and the inclusion of individually selected stops. |
| Android 17 itinerary | Selected the Forest route and a new stop from Calendar, added, edited and removed draft activities, then saved offline. Later edits appeared in the saved timeline, and the trip reopened from Trips after force-stop. |
| Android 17 email | Saving with the email option enabled opened Gmail's Android compose activity. Sending remains an explicit action in the email app. |
| Android 17 Guide | Flights and Hotels dispatched their external links to the Android browser. |
| Android 16 profile | Rejected a missing name, saved a new name and role, and verified add and remove actions after restarting. Home and logout worked. The existing M6 trip, activity, bookmark and companion selection remained in Room v1. |
| Compact dark theme | Friend Partners, the profile editor and companion details were visually checked in Vietnamese at 320 dp and 135% text. The old trip timeline displayed the selected companion portrait after logout. |
| Android 17 visual and navigation pass | Opened Home, Sort, For you, Saved places, Trips, Aditi details, Guide, Calendar and Weather. The fourth bottom tab opened Profile, which led to Settings and returned to Home. Verified the selector and pinned itinerary action in English light and Vietnamese dark at 320 dp and 135% text. |
| Final APK | Checked the common primary gradient in the rendered Guide and itinerary screens at 390 dp. Both pinned actions opened Calendar. Verified the Profile tab and Settings path again. |
