# Magic Coloring — Google Play Store Submission Kit

Everything below is formatted to comply with Google Play Developer Program policies, Families Policy (COPPA / GDPR-K), and Google Play Console character limits.

---

## 1. Store Listing Copy

### App Name (Max 30 chars — 14 chars used)
```
Magic Coloring
```
*(Policy verified: 14 characters, no emojis, no ALL CAPS, no prohibited promotional buzzwords.)*

### Short Description (Max 80 chars — 77 chars used)
```
Color 1,070 named sketches, paint freely, and watch your artwork come alive.
```

### Full Description (Max 4000 chars — ~2,260 chars used)
```
Color It. Bring It to Life!

Magic Coloring is a calm, ad-free digital coloring book, drawing studio, and animated storybook created for children aged 3 to 10. Designed to be intuitive enough for toddlers while offering rich creative tools for older kids, Magic Coloring turns every finished picture into a delightful animated creation.

1,070 NAMED SKETCHES ACROSS 12 WORLDS
Explore 1,070 crisp, hand-crafted coloring sketches across 12 beloved worlds — Animals (90), Dinosaurs (89), Underwater World (89), Fantasy & Unicorns (89), Space Adventures (89), Vehicles (89), Nature & Flowers (89), Fairy Tales (89), Food & Sweets (90), Holidays & Festivals (89), Ocean Friends (89), and Insects & Butterflies (89). Search by name or sketch number, color cleanly with zero-leak tap-to-fill that keeps black outlines sharp on top, and give every finished masterpiece your own custom name!

BRING ARTWORK TO LIFE
Finish coloring any sketch and tap "Bring It to Life" to watch your child's exact colors animate on screen:
- Butterflies & garden insects flutter and float with sparkles
- Unicorns & fantasy friends shimmer with glowing starlight
- Flowers bloom gently while tiny butterflies visit
- Rockets & planets rumble into starry liftoff
- Ocean friends & reef fish swim through rising bubbles
- Dinosaurs hop happily, plus 9 optional magic effects (glitter burst, floating stars, rainbow shimmer, magic dust, fireflies, bubbles, flower petals, confetti, and soft glow)

CREATIVE TOOLS & DRAWING STUDIO
- 9 tools: Bucket Fill, Pencil, Crayon, Paintbrush, Marker, Glitter Brush, Rainbow Brush, Eraser, and Stamps
- Multi-touch zoom & pan, undo/redo, brush size & opacity sliders, and an extended color picker
- Freehand Drawing Studio with 5 paper backgrounds (White, Notebook, Pastel Cream, Night Canvas, and Dot Grid)
- Sticker Studio across 10 categories with drag, resize, rotate, and delete controls
- Interactive Color Mixing Lab teaching primary and secondary colors with voice read-aloud
- Daily Creative Challenges with virtual stars and positive encouragement (no timers, no leaderboards)

BUILT FOR CHILD SAFETY & ACCESSIBILITY
- Private on-device My Gallery with auto-save draft recovery, high-resolution 1080x1080 PNG export, and native Android printing
- Works completely offline — all 1,070 sketches and creative tools work without an internet connection
- Math-protected Parent Gate guarding settings, plans, offline packs, and privacy controls
- Accessibility options: Reduced Motion mode, High-Contrast palette, gentle audio controls, and optional voice guidance
- Zero ads, zero public profiles, zero messaging, and zero location tracking
```

---

## 2. Release Notes ("What's New" — Max 500 chars)
```
Welcome to Magic Coloring v1.0!
- 1,070 named coloring sketches across 12 themed worlds (60 free sketches across every world)
- Clean zero-leak tap-to-fill coloring, 9 drawing tools, Sticker Studio, and 5 studio papers
- Custom artwork naming ("Color it. Name it. Love it!")
- Bring It to Life animations preserving your child's exact colors + 9 magic effects
- Interactive Color Mixing Lab, Daily Challenges, private local Gallery, PNG export & printing
- Math-gated Parent Zone with accessibility and offline controls
```

---

## 3. Play Console Categorization & Tags

- **App / Game**: App
- **Primary Category**: `Art & Design` (Alternative: `Education`)
- **Tags (choose up to 5)**: `Coloring`, `Drawing`, `Kids`, `Creativity`, `Offline`
- **Target Age Group**: `5 and under`, `6-8`, `9-12` (Families Program eligible)
- **Content Rating (IARC)**: `Everyone` / `PEGI 3` (No violence, no user-generated public content, no ads, no location sharing)
- **Contains Ads**: `No`
- **In-App Purchases**: Set to `No` while running in local preview mode; switch to `Yes` once Google Play Billing Library SKUs are connected.
- **Application ID**: `com.shritechkit.magiccoloring`

---

## 4. Google Play Data Safety Form Guide

Because Magic Coloring stores child nicknames, preferences, and artwork strictly on-device using Room and DataStore (with zero third-party analytics SDKs, zero ads, and zero cloud uploads):
- **Does your app collect or share any of the required user data types?** -> `No`
- **Is all of the user data collected by your app encrypted in transit?** -> Not applicable (no data transmitted off-device)
- **Do you provide a way for users to request that their data is deleted?** -> Yes, parents can permanently delete all local profiles, artworks, and settings in **Parent Zone → Privacy & Child Safety → Delete All Local Data & Reset**.

---

## 5. Ready-to-Upload Graphic Assets (`playstore_assets/graphics/`)

| Play Console Field | File Path | Required Spec | Verified Size |
|---|---|---|---|
| App Icon | `graphics/app_icon_512x512.png` | 512 × 512 px, 32-bit PNG | 512 × 512 px |
| Feature Graphic | `graphics/feature_graphic_1024x500.png` | 1024 × 500 px, PNG/JPEG | 1024 × 500 px |
| Phone Screenshot 1 | `graphics/phone_screenshot_1_welcome.png` | 9:16 portrait, PNG | 1080 × 1920 px |
| Phone Screenshot 2 | `graphics/phone_screenshot_2_worlds.png` | 9:16 portrait, PNG | 1080 × 1920 px |
| Phone Screenshot 3 | `graphics/phone_screenshot_3_animate.png` | 9:16 portrait, PNG | 1080 × 1920 px |
| Phone Screenshot 4 | `graphics/phone_screenshot_4_studio.png` | 9:16 portrait, PNG | 1080 × 1920 px |
| Phone Screenshot 5 | `graphics/phone_screenshot_5_safe.png` | 9:16 portrait, PNG | 1080 × 1920 px |
| Tablet Screenshot 1 | `graphics/tablet_screenshot_1_worlds.png` | 16:10 landscape, PNG | 1920 × 1200 px |
| Tablet Screenshot 2 | `graphics/tablet_screenshot_2_magic.png` | 16:10 landscape, PNG | 1920 × 1200 px |

---

## 6. Quick Upload Steps to Google Play Console

1. **Generate Release AAB**: In AI Studio, open the project settings menu and export/build the **Android App Bundle (`.aab`)** and download the project ZIP (which includes this `playstore_assets/` folder).
2. **Host Privacy Policy**: Publish `playstore_assets/PRIVACY_POLICY.md` on a public HTTPS URL (e.g., GitHub Pages or your website) and paste that URL in Play Console → *App content → Privacy policy*.
3. **Upload Store Listing**: Copy the App Name, Short Description, and Full Description from Section 1 above into *Grow → Main store listing*, and upload all graphics from `playstore_assets/graphics/`.
4. **Complete App Content Declarations**: Fill out *Data Safety* (Section 4), *Target Audience* (Ages 3–10 with Parent Gate), *Content Rating*, and *Ads* (`No`).
5. **Upload `.aab` to Production / Closed Testing**: Paste the Release Notes from Section 2 and submit for review!
