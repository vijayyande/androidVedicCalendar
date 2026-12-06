# SSS Vedic Calendar

Android app showing the Vedic (Hindu) calendar on a Gregorian month view: daily panchang
(tithi, nakshatra, yoga, karana, sunrise/sunset, Rahu Kalam and more), Indian and international
festivals, Amanta/Purnimanta lunar months, 10 languages, pinch-to-zoom. Fully offline; no
permissions, no data collected.

- Kotlin, Jetpack Compose, Material3; minSdk 26, targetSdk 36
- Astronomical calculations (Meeus, Lahiri ayanamsa) run on-device
- Package: `app.vedic.panchang`

## Build
```
set JAVA_HOME=<Android Studio>\jbr
gradlew.bat assembleDebug
```
For a signed release, create `keystore.properties` (storeFile, storePassword, keyAlias, keyPassword)
in the project root; it is git-ignored and never committed.

## License
GPL-3.0, see [LICENSE](LICENSE).

Developed by SSSSoft Technologies, https://ssssoftapps.com/
