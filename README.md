# IMEI INFO PRO

Native Android Java application with a Premium Black & Gold interface.

## Version 2.0.0
- 15-digit IMEI input and local Luhn check-digit validation.
- TAC extraction (first 8 digits), serial segment and check digit display.
- Optional online TAC lookup using the HiCellTek REST API.
- Sends only the 8-digit TAC to the provider; the full IMEI remains on-device.
- Displays manufacturer, model, model code, year and chipset when returned by the provider.
- API key is entered by the user at runtime and is not bundled into the APK or saved by the app.
- Clear fallback messages when the provider has no matching TAC or the request fails.

## Provider setup
The online lookup requires a personal HiCellTek API key. Request a test/evaluation key using the provider's documentation page: https://hicelltek.com/en/api-documentation/ . Enter that key in the app before running an online lookup. The provider documents `POST https://imei.hicelltek.com/api/v1/tac/lookup` with `X-Api-Key` authentication.

HiCellTek is an independent TAC data provider, not the official GSMA database. TAC coverage may be incomplete. A missing match does not prove that a phone is counterfeit.

## Important limitations
- TAC lookup identifies a device model; it does not establish that a particular handset is genuine.
- Blacklist / stolen-device status is not checked. That requires a separate authorized GSMA or mobile-operator service.
- IMEI does not reveal the owner's identity or live location.

## Build
Use Android Studio (`app` > `assembleDebug`) or GitHub Actions workflow `Build IMEI INFO PRO APK`.

Package: `com.imeinfopro.app`  
Minimum Android: 6.0 (API 23)  
Version: 2.0.0
