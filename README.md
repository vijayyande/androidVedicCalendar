# SSS Vedic Calendar

An Android app that shows the Vedic (Hindu) calendar on a familiar Gregorian month view: one month at a time, with festivals marked visually and a complete daily panchang. It works fully offline, requests no permissions and collects no data.

Developed by [SSSSoft Technologies](https://ssssoftapps.com/). Package: `app.vedic.panchang`.

## Features

**Month view**
- Gregorian month grid with swipe between months, a Today shortcut and month navigation arrows
- Each day shows its tithi, moon phase (Purnima / Amavasya) and the main festival, with a "+N" badge when there are more
- Colour-coded festival categories: Hindu, Sikh / Jain / Buddhist, National, Islamic, Christian, International
- Pinch-to-zoom (80% to 150%) on the grid, or A− / 100% / A+ in Settings; the choice is remembered

**Daily panchang**
- Tithi, Nakshatra (with pada), Yoga and Karana, each with exact end times
- Sunrise, sunset, moonrise, moonset
- Rahu Kalam, Yamaganda, Gulika Kalam, Abhijit Muhurta, Brahma Muhurta
- Sun and Moon rashi, sankranti, Vikram Samvat and Shaka Samvat
- Hindu calendar card showing the lunar month in both systems

**Festivals**
- Major Hindu festivals (Diwali, Dussehra, Holi, Ganesh Chaturthi, Navratri, Maha Shivaratri, Gudi Padwa / Ugadi, Janmashtami, Raksha Bandhan, Makar Sankranti, Pongal, Onam, Karva Chauth, Bhai Dooj, Ram Navami, Hanuman Jayanti and more)
- Recurring observances: Ekadashi, Purnima, Amavasya, Sankashti Chaturthi, Pradosh, Masik Shivaratri
- Indian national days, Christian, Islamic and international observances (Easter, Christmas, Eid, New Year and others)
- Monthly festival list in the detail panel

**Amanta / Purnimanta**
Choose whether the lunar month ends on the new moon (Amanta: Maharashtra, Gujarat, Karnataka, Andhra, Tamil Nadu) or the full moon (Purnimanta: North India). Month names and the Hindu calendar card follow the choice.

**Locations**
32 cities in India and abroad, each with its own time zone. Sunrise-based timings are calculated for the selected city.

**10 languages**
English, Hindi, Marathi, Gujarati, Bengali, Tamil, Telugu, Kannada, Malayalam, Punjabi.

## How the calendar is computed

Everything is calculated on the device; there is no network access and no bundled almanac.

- **Astronomy** (`core/Astro.kt`): Meeus-style solar and lunar longitude using the main periodic terms, Lahiri ayanamsa, ΔT of 69 s, sunrise / sunset / moonrise by altitude scanning plus bisection.
- **Panchang** (`core/Panchang.kt`): tithi, nakshatra, yoga and karana boundaries are solved by iteration. The lunar month is derived from new moons and the Sun's sidereal sign, including adhika (leap) month detection. Purnimanta names are derived from the Amanta month.
- **Festival engine** (`core/Festivals.kt`): each rule is defined by lunar month, tithi and a time of day (sunrise, madhyahna, aparahna, pradosh, nishitha or moonrise); the first matching day wins, with a fallback for skipped tithis. It also handles solar sankranti dates, nakshatra-based festivals such as Onam, fixed dates, nth-weekday holidays and Easter. Minor observances are hidden on days that already have a major Hindu festival.
- **Islamic dates** (`core/IslamicCalendar.kt`): estimated from the astronomical moon age at sunset plus tabular month numbering.

### Accuracy
Results follow the Lahiri (Chitrapaksha) ayanamsa and sunrise-based Udaya tithi. Festival dates can differ by a day between regional traditions and published almanacs, and Islamic dates depend on actual moon sighting. Confirm important observances with your local panchang or priest.

## Project layout

```
app/src/main/java/app/vedic/panchang/
  MainActivity.kt        entry point, edge-to-edge Compose host
  core/
    Astro.kt             sun / moon positions, ayanamsa, rise and set
    Panchang.kt          daily panchang and lunar month calculation
    Festivals.kt         festival rules and engine
    IslamicCalendar.kt   Hijri date estimate
    Cities.kt            32 locations with IANA time zones
    Names.kt             bilingual name tables (tithi, nakshatra, etc.)
    Lang.kt              language enum and script transliteration
  data/MonthRepo.kt      cached month computation, preferences
  ui/
    App.kt               pager, dialogs, state
    CalendarUi.kt        header, month grid, day cells, legend
    DetailPanel.kt       selected-day panchang and festival list
    Strings.kt           UI translations
    Theme.kt             colours and Material theme
playstore/               store listing text, graphics, screenshots, privacy policy
```

## Tech stack

Kotlin 2.1, Jetpack Compose (BOM 2024.12.01), Material 3, Android Gradle Plugin 8.9.2, Gradle 8.13. `minSdk` 26, `compileSdk` and `targetSdk` 36. The release build uses R8 minification and resource shrinking.

## Building

Requirements: Android Studio (or JDK 17+) and the Android SDK with platform 36.

Debug build:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

Install on a connected device or emulator:

```powershell
.\gradlew.bat installDebug
```

### Signed release build

Create `keystore.properties` in the project root (it is git-ignored and must never be committed):

```properties
storeFile=your-upload-key.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

Then build the Play Store bundle and APK:

```powershell
.\gradlew.bat bundleRelease assembleRelease
```

Outputs: `app/build/outputs/bundle/release/app-release.aab` and `app/build/outputs/apk/release/app-release.apk`. Without `keystore.properties` the release build is produced unsigned.

Increase `versionCode` in `app/build.gradle.kts` for every Play Store upload.

## Publishing

The `playstore/` folder holds the store listing text, a privacy policy (Markdown and HTML), a release checklist, the 512 px icon, the feature graphic and phone screenshots.

## Privacy

No accounts, ads, analytics, network access or permissions. City, language, lunar-month system and zoom level are stored locally on the device only. See [playstore/PRIVACY_POLICY.md](playstore/PRIVACY_POLICY.md).

## Contributing

Issues and pull requests are welcome. Corrections to festival dates or regional rules and native-speaker improvements to the translations are especially useful; please include the year, the location and a reference almanac when reporting a date.

## License

GPL-3.0, see [LICENSE](LICENSE).
