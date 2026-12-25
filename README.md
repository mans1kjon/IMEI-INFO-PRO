# IMEI INFO PRO

Android starter project: Java + native Android UI, Premium Black & Gold.

## Current functionality
- 15-digit IMEI input
- Local Luhn check-digit validation
- TAC extraction (first 8 digits)
- Serial segment and check digit display
- Explicit status for manufacturer/model, blacklist and network data when no provider is configured

## Important data limitation
An IMEI alone does not publicly reveal the owner's identity, phone number, messages or live location. Manufacturer/model and blacklist status require a maintained TAC dataset and/or an authorized data provider. This starter does not pretend to perform those remote checks.

## Build
Open this folder in Android Studio and build `app` > `assembleDebug`, or push to GitHub and run Actions workflow `Build IMEI INFO PRO APK`.

Package: `com.imeinfopro.app`  
Minimum Android: 6.0 (API 23)  
Version: 1.0.0

## Next development milestone
Add a documented TAC lookup provider and a lawful blacklist-check provider, with API credentials stored server-side (not embedded in the APK). Add local history and PDF report export after provider integration.
