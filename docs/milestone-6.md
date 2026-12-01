# Milestone 6 · Visit planning and personalized recommendations

Orbit helps travelers decide where and when to go. The current catalog covers the Atal Tunnel area near Manali and Munnar.

| Step | Implementation | Acceptance |
| --- | --- | --- |
| Visit conditions | Combine recommended seasons, a date-based crowd estimate, and locally relevant calendar notices. | A date from the calendar or itinerary keeps its value when opened in Visit conditions and Weather. Notices show the affected area and link to their sources. |
| Weather | Resolve destination coordinates through Open-Meteo, with daily forecasts in the destination time zone and a bounded local cache. | Weather distinguishes live forecasts, stored forecasts, network failures, and dates beyond the forecast window. |
| Recommendations | Keep style and visit or skip feedback with the existing Room preferences. Use bookmarks as another ranking signal. | Explore and Relax rank destinations differently. Bookmarks and feedback change suggestions and survive relaunch. Skipped places remain available through browsing and saved trips. |
| Orbit UI | Extend Home, destination details, Guide, Calendar, Weather, and Settings using existing navigation and design patterns. | Android phone screens keep usable actions, language and theme support, and the existing offline itinerary flow. |

## Data coverage

- **Weather** uses public destination coordinates. Forecasts are model estimates for the Atal Tunnel south portal and Munnar. Requests include destination coordinates and forecast parameters. Bookmarks, itinerary dates, travel style, and feedback remain on the device. The Open-Meteo free endpoint is for non-commercial use. [Forecast API](https://open-meteo.com/en/docs) · [Terms](https://open-meteo.com/en/terms)
- **Estimated crowds** use each destination’s tourist seasons, weekends, and published holidays or festivals. The estimate represents likely demand. It can change with access, weather, or events. [Himachal Tourism](https://himachaltourism.gov.in/destination/manali/) · [Kerala Tourism](https://www.keralatourism.org/faq/20-things-to-know-before-you-visit-kerala)
- **Planning notices** come from a curated offline calendar with recurring public holidays, selected 2027 regional dates, and seasonal advisories. Dated notices and recurring advisories carry different confirmation states. The winter advisory is for Rohtang Pass. The calving-season advisory is for Eravikulam National Park near Munnar. [India holiday calendar](https://www.iirs.gov.in/holidaycalender/) · [Kerala government diary](https://gad.kerala.gov.in/sites/default/files/inline-files/diary27.pdf#page=181) · [Forest Department order](https://forest.kerala.gov.in/forestapp/public/uploads/whatsnew/govtorder24012026074544.pdf#page=1) · [Official road status](https://hplahaulspiti.nic.in/road-status/)

## Design references

The Home recommendation entry uses Orbit’s existing search and destination-card layout. Visit conditions reuse the calendar and the Guide’s photo and information hierarchy. Weather keeps the destination image and uses a date strip to switch the daily forecast. [Home](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2313-2) · [Calendar](https://www.figma.com/design/LiYB9tKeDk65sz2KdZfoKv/Travel-Planner-%C2%B7-Orbit?node-id=2368-423) · [Guide](https://www.figma.com/design/sL4770fbscUijyBxPW4oPV/Orbit?node-id=2367-73) · [Weather](https://www.figma.com/design/sL4770fbscUijyBxPW4oPV/Orbit?node-id=2367-58)

## Verification

| Check | Result |
| --- | --- |
| Android build | Debug build, release build, debug lint, and APK signature verification passed. |
| Ranking and dates | A Kotlin probe exercised both styles, bookmark and visit affinity, skip behavior, preference encoding, peak weekends, Republic Day, Onam, and the dated versus seasonal closure rules. |
| Android 16 upgrade | Installing Milestone 6 over Milestone 5 in airplane mode preserved the Room v1 identity, existing settings, and saved destination. |
| Android 16 recommendations | Explore and Relax changed the visible order. Visited and skipped signals survived force-stop. Undo skip restored the suggestion, with the existing bookmark intact. |
| Android 17 forecast | Live forecasts loaded for both locations. After force-stopping the app, refreshing Munnar in airplane mode showed the saved forecast. The December 25 holiday and crowd estimate appeared in Visit conditions. Opening Weather retained December 25 and explained the 16-day limit. The final APK rendered the precipitation percentage with one percent sign. |
| Android 17 calendar and light theme | The final APK kept the selected day when opening Visit conditions from New plan. The recommendations and travel-style choices rendered with the light theme on a phone viewport. |
| Compact dark theme | The recommendations and style controls remained readable and usable in Vietnamese at 320 dp with 135% text size. Resetting style and feedback preserved the Munnar bookmark. |
