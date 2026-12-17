# Firebase setup for ZEYGRAM

ZEYGRAM uses Firebase Authentication, Cloud Firestore and Cloud Storage. No Firebase project credentials are committed to this repository.

## 1. Create and configure a Firebase project

1. Create a project in the Firebase Console.
2. Add an Android app with package name `com.zeygram`.
3. Download its `google-services.json` and place it at `app/google-services.json` locally. Never commit this file.
4. Enable Email/Password in Authentication.
5. Create a Cloud Firestore database in production mode.
6. Enable Cloud Storage and choose a suitable region.
7. In Firebase Console, configure authorized domains and account recovery settings.

## 2. Deploy security rules

Install Firebase CLI, sign in as the project owner, copy `.firebaserc.example` to `.firebaserc`, and replace the placeholder with the real project ID.

Run:

```bash
firebase deploy --only firestore:rules,storage
```

Review the rules in the Firebase Console after deployment. Do not use test mode or public read/write rules.

## 3. Android configuration

The Android Gradle setup includes Firebase Auth, Firestore and Storage libraries. The Google Services Gradle plugin is applied only when the local `app/google-services.json` exists, so contributors can still compile the UI without credentials.

Never place service-account JSON, private keys, passwords or admin SDK credentials in the Android app or Git repository. Android app configuration is not a secret; security must be enforced by Firebase Rules and trusted server code.

## 4. Data model

- `users/{uid}`: public profile fields; document ID must equal Firebase Auth UID.
- `chats/{chatId}`: memberIds, title, createdBy, createdAt, type.
- `chats/{chatId}/messages/{messageId}`: senderId, text, createdAt, kind.
- `reports/{reportId}`: report submissions; private to trusted moderation services.

Chat membership changes and moderation actions are intentionally not client-writable in this initial ruleset. Add trusted Cloud Functions or another authenticated server endpoint before implementing those workflows.

## 5. Important production hardening

- Test Firestore and Storage rules with the Firebase Emulator Suite before launch.
- Add App Check enforcement after registering the Android app.
- Configure billing alerts, quotas and budget monitoring.
- Add abuse reporting, blocking, rate limits and moderation workflows.
- Define data retention, deletion and privacy policy before public release.
- Storage read access is currently limited to signed-in users, not per-chat membership. Do not store sensitive/private files there until per-resource authorization is implemented.
- Firestore profile reads are authenticated but not limited to a user's friends; keep profile documents free of sensitive data.

## Current implementation status

Rules and Android client dependencies are a starter foundation, not a completed live messaging service. The Firebase project must be created and configured by the repository owner. Authentication screens, realtime listeners, trusted membership management and integration tests remain future work.
