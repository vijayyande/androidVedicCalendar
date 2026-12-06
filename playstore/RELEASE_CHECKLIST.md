# Release checklist

## Artifacts
- Upload to Play Console: `app/build/outputs/bundle/release/app-release.aab` (versionCode 1, versionName 1.0, targetSdk 36). Play requires the AAB, not the APK.
- `VedicPanchang-1.0.apk` is a signed APK for sideload testing only.
- Keep `app/build/outputs/mapping/release/mapping.txt` for crash deobfuscation (Play Console also accepts it with the bundle).

## Signing — do this first
- Back up `sss-upload-key.jks` and `keystore.properties` (password manager / offline copy). They are gitignored. Losing the upload key means a support request to Google to reset it.
- Enrol in Play App Signing when creating the app (default). Your key is then only the *upload* key.

## Play Console steps
1. Create app: name "SSS Vedic Calendar", default language English, App, Free.
2. Store listing: paste text from STORE_LISTING.md; upload icon-512.png, feature-graphic-1024x500.png and screenshots (min 2, up to 8).
3. Privacy policy: host PRIVACY_POLICY.md at a public URL and enter it. Add your support email.
4. App content:
   - Ads: No.
   - App access: all functionality available without login.
   - Target audience: 13+ / all ages (not designed for children); no Families program.
   - Data safety: "No data collected" and "No data shared"; the app has no network access.
   - Content rating (IARF questionnaire): category Reference/Utility; no violence, sexual content, gambling, user-generated content or location sharing. Expect rating Everyone.
   - Government/news/health/financial features: none.
5. Testing: new personal developer accounts must run a closed test with 12+ testers for 14 days before production. Start an Internal/Closed test with the AAB first.
6. Production release: select countries (India first), release notes, roll out.

## Before launch
- Ask native speakers to review the 8 regional-language translations (Marathi, Gujarati, Bengali, Tamil, Telugu, Kannada, Malayalam, Punjabi); they are partly produced by transliteration and a manual table.
- Spot-check festival dates for your region against a trusted local panchang; a one-day variation between traditions is normal and is disclosed in the description.
- Islamic dates are astronomical estimates (moon age at sunset) and can differ from local sighting.
- Bump versionCode in app/build.gradle.kts for every upload.

## Rebuild command
```powershell
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"; .\gradlew.bat bundleRelease assembleRelease
```
