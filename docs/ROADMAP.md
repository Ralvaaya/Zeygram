# ZEYGRAM — Product Roadmap

ZEYGRAM is an independent, unofficial fan-community Android project. It is not affiliated with JKT48 or its management.

## Current milestone: Android UI prototype

- [x] Kotlin + Jetpack Compose Android foundation
- [x] Purple/lilac/pink visual identity
- [x] Home, chat, community, fan-project and profile tabs
- [x] Local chat conversation prototype (messages are in-memory only)
- [x] Local community selection prototype (not synchronized)
- [x] Android GitHub Actions build workflow definition

## Next milestones

### 1. Backend foundation
- Choose and provision a backend (Firebase or Supabase) with owner approval.
- Define authentication, user profile, chat room and message data models.
- Add security rules so users can only read/write permitted records.
- Store secrets only in local configuration or GitHub Actions secrets; never commit credentials.

### 2. Accounts and messaging
- Email sign-in and account recovery.
- Profile editing, avatar upload and block/report controls.
- One-to-one conversations and group rooms.
- Realtime message sync, pagination and push notifications.

### 3. Fan community tools
- Member/oshi interest tags entered by users.
- Community discovery and moderation roles.
- Fan-project proposals, team membership, schedules and status updates.
- Clear consent, privacy controls and anti-spam protections.

## Important limitations

The current chat and community screens are frontend demonstrations only. They do not create accounts, contact other devices, persist data after app restart, or provide real-time messaging. Fan-project progress values are sample data, not fundraising balances. No APK build has yet been confirmed by CI.

## Build environment

- Android Studio
- JDK 17
- Android SDK 35
- Gradle 8.9
- Run: `gradle assembleDebug`

## Privacy and safety

Do not upload passwords, API keys, signing keys, private user data, or service-account files to the repository. Use original or licensed creative assets and do not imply official affiliation.
