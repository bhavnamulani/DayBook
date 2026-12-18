# DayBook — Play Store Release Guide

## 1. Generate a Signing Key (one-time)

```bash
keytool -genkey -v -keystore daybook-release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias daybook
```

You'll be prompted for passwords and identity info.
**Keep this keystore safe** and back it up securely. Release signing and future update procedures depend on your signing setup.

## 2. Configure Signing

Add these Gradle project properties to your private `~/.gradle/gradle.properties` file (never commit signing credentials or the keystore):

```properties
DAYBOOK_KEYSTORE_FILE=../daybook-release.jks
DAYBOOK_KEYSTORE_PASSWORD=your_store_password
DAYBOOK_KEY_ALIAS=daybook
DAYBOOK_KEY_PASSWORD=your_key_password
```

## 3. Build Release APK / AAB

```bash
# AAB (recommended for Play Store)
./gradlew bundleRelease

# APK (for direct install / testing)
./gradlew assembleRelease
```

Output locations:
- AAB: `app/build/outputs/bundle/release/app-release.aab`
- APK: `app/build/outputs/apk/release/app-release.apk`

## 4. Play Store Checklist

### Required Assets
- [ ] **App icon**: 512×512 PNG (use the DayBook logo)
- [ ] **Feature graphic**: 1024×500 PNG
- [ ] **Screenshots**: At least 2 phone screenshots (1080×1920 recommended)
- [ ] **Short description** (80 chars max): "Your personal daily companion for tasks, thoughts & ideas."
- [ ] **Full description** (4000 chars max): See below

### Suggested Full Description
```
DayBook is a beautiful, offline-first personal daily organizer.

Capture your tasks, thoughts, and ideas — organized by categories like Office, Home, Personal, and more.

Features:
• Clean notebook-style design
• Daily task management with satisfying animations
• Flexible categories (Office, Home, Market, Personal, Ideas)
• Create custom categories with icons and colors
• Day-by-day navigation
• Fully offline — your data stays on your device
• No account required

DayBook is designed to feel like your personal journal — lightweight, private, and focused on what matters today.
```

### Content Rating
- Select "Everyone" (no objectionable content)

### Privacy Policy
Since DayBook stores data locally only and does NOT:
- Collect personal data
- Use analytics
- Connect to the internet
- Share data with third parties

You can use a simple privacy policy stating:
> "DayBook stores user-entered tasks, categories and names locally on the device. Review the final app before making claims about data collection or sharing."

Review the final build, dependencies and data handling before publishing a privacy policy. Host the reviewed policy on a public page.

### App Category
- Category: **Productivity**
- Tags: notebook, tasks, daily planner, organizer

## 5. Version Bumping

For each update, increment in `app/build.gradle.kts`:
```kotlin
versionCode = 2        // Must increase by at least 1 each upload
versionName = "1.1.0"  // Semantic versioning
```

## 6. Important Notes

- **applicationId**: `com.bhavna.daybook` — this cannot change after first upload
- **Signing key**: Back up your keystore and follow the signing and key-management process for your distribution channel.
- **minSdk 28**: Configured for Android 9+
- **targetSdk 37**: Configured target SDK; verify current Play Store requirements before publishing.
