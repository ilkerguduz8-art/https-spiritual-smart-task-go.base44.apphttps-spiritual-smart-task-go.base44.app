# ShieldFive Privacy Policy

Last updated: December 30, 2026

ShieldFive processes app-lock settings and security checks on your device.

## Information processed on your device

- The five-digit PIN is stored as a random-salt PBKDF2-HMAC-SHA256 hash in the app's private preferences. The PIN itself is not intentionally stored.
- If you enable the optional Accessibility Service and select apps to lock, Android's foreground-app events are used on-device to identify whether a selected app is open. The service does not request access to window content, read screen text, or send app-usage events off the device.
- The permission check examines the permissions declared by launcher-visible installed apps. It does not inspect their private files or determine whether they contain malware.
- PIN failure counts, the temporary lock timer, selected package names, and preferences remain in app-private storage.
- Android app-data backup is disabled so these private preferences are not included in the device's app-backup data by ShieldFive.
- The assistant uses fixed offline hint rules. It does not send questions to an AI service.

## Collection and sharing

ShieldFive does not include an account, advertising SDK, analytics SDK, or app server. It does not transmit the information listed above. Android, Google Play, and the device manufacturer may separately process information under their own privacy policies when you use their services or device settings.

## Your choices and deletion

The Accessibility Service is optional and can be turned off in Android Accessibility settings. You can remove selected apps in ShieldFive. Uninstalling ShieldFive removes its private preferences.

## Security limitations

The local permission check is not an antivirus scan. The app-lock feature depends on Android Accessibility settings and may not cover system screens or every device-specific app transition. Do not rely on ShieldFive as the sole protection for sensitive information.

## Contact

For privacy questions, use the repository's contact or issue link: <https://github.com/ilkerguduz8-art/https-spiritual-smart-task-go.base44.apphttps-spiritual-smart-task-go.base44.app/issues>.
