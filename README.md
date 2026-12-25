# IMEI INFO PRO

Native Android Java application with a Premium Black & Gold interface.

## Version 3.0.0
- 15-digit IMEI input and local Luhn check-digit validation.
- TAC extraction (first 8 digits), serial segment and check digit display.
- No paid API key or account is required.
- First lookup downloads a public TAC CSV database; later lookups use the cached copy offline.
- Manual database refresh is available in the app.
- The user's full IMEI is never transmitted. TAC matching happens locally.

## Data source and license
The app downloads the public community TAC dataset from https://github.com/MoazEb/tac-database . The repository states that the dataset is licensed under the MIT License and contains Brand, TAC and SPECS fields. This is an independent community dataset, not the official GSMA database. Coverage and accuracy are not guaranteed. The CSV is cached in the app's private cache directory and can be refreshed in the app.

## Important limitations
- TAC lookup identifies a device model allocation; it does not prove that a particular handset is genuine.
- Blacklist / stolen-device status is not checked. That requires a separate authorized GSMA or mobile-operator service.
- IMEI does not reveal the owner's identity or live location.

## Build
Use Android Studio (app > assembleDebug) or GitHub Actions workflow Build IMEI INFO PRO APK.

Package: com.imeinfopro.app
Minimum Android: 6.0 (API 23)
Version: 3.0.0
