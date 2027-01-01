# ShieldFive Privacy Policy

Last updated: December 30, 2026

ShieldFive processes the PIN and security checks on your device.

## Information processed on your device

- The five-digit PIN is stored as a random-salt PBKDF2-HMAC-SHA256 hash in the app's private preferences. The PIN itself is not intentionally stored.
- The PIN gates ShieldFive and, if the user opts in, a lock screen for specifically selected apps.
- The optional Accessibility service listens only for window-state-change events and uses the event's package name to detect selected apps. It does not request window-content access and does not read screen text, taps, or keystrokes.
- The selected-app list and lock preferences remain on device. Android's Accessibility settings can disable the service at any time.
- The permission check examines permissions declared by launcher-visible installed apps. It does not inspect their private files or determine whether they contain malware.
- PIN failure counts, the temporary lock timer, and preferences remain in app-private storage.
- Android app-data backup is disabled so these private preferences are not included in the device's app-backup data by ShieldFive.
- The offline helper uses a small set of fixed local responses; it is not ChatGPT or a general-purpose AI. Questions are not sent to a server.
- The car game runs locally and does not use network access.

## Collection and sharing

ShieldFive does not include an account, advertising SDK, analytics SDK, or app server. It does not transmit the information listed above. Android, Google Play, and the device manufacturer may separately process information under their own privacy policies when you use their services or device settings.

## Your choices and deletion

ShieldFive does not request phone-number, call, SMS, or contacts permissions. The optional app-lock feature requires the user to enable a special Accessibility service in Android Settings. Uninstalling ShieldFive removes its private preferences.

## Security limitations

The local permission check is not an antivirus scan. The optional app lock depends on Android's Accessibility service and can be disabled in system settings; it does not lock Android system screens or prevent uninstalling the app. Do not rely on ShieldFive as the sole protection for sensitive information.

## Contact

For privacy questions, use the repository's contact or issue link: <https://github.com/ilkerguduz8-art/https-spiritual-smart-task-go.base44.apphttps-spiritual-smart-task-go.base44.app/issues>.
