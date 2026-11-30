# KASIR TOKO – Android Print Framework fallback (development)

This Android wrapper bundles the revised KASIR TOKO web POS and exposes two receipt paths:

1. **Direct Bluetooth Classic/SPP** (existing bridge): paired device listing, RFCOMM connect, direct ESC/POS text, test, disconnect, saved address and reconnect attempt.
2. **Android Print Framework fallback (new)**: when direct SPP is unavailable, the app renders the receipt HTML in a temporary WebView and opens Android's system print dialog via `PrintManager`. A compatible Android print service must be installed and enabled. The system dialog/service will handle the connection; this app does not itself guarantee that a Bluetooth printer appears in the dialog.

## Use the fallback

1. Install and configure a compatible Android print service/connector for your printer (if the service offers Bluetooth thermal ESC/POS support).
2. Open Android Settings > Printing and enable the installed print service.
3. Pair the printer in Android Bluetooth settings if required by that service.
4. In KASIR TOKO, complete a transaction and choose **Cetak struk**, or use the Test Print option in Settings.
5. The Android print UI should appear when the wrapper calls the print framework. Select the configured service/printer and confirm.

The print framework fallback is not direct SPP; it depends on the print service and its supported printers. Receipt HTML includes a 58mm layout hint, but the service may scale or ignore page sizing.

## Build free using GitHub Actions

- Upload the contents of this project folder to a GitHub repository.
- Push to `main` or run the `Build KASIR TOKO APK` workflow manually.
- Download the artifact named `kasir-toko-debug-apk`.

## Validation limitations

This is a development snapshot, not a verified release. JS syntax has been checked, but Android SDK/Gradle build, device installation, Android print-service compatibility and physical printer output have not been tested. Blank profile/data defaults are embedded; local data is stored on the user's device after use.
