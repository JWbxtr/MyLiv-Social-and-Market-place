# MyLiv

A hyper-local marketplace and community hub for Livingstone, Zambia.

Built with **Kotlin**, **Jetpack Compose**, and **Firebase**.

## Features

- **Feed** with category tabs (All, Goods, Services, Jobs, Hiring, Community)
- **Post listings** with title, description, price, and up to 3 photos (via ImgBB)
- **Search** across titles, descriptions, areas, and users
- **Saved posts** stored locally per account
- **User profiles** with active listings
- **WhatsApp and Call** integration with normalized Zambian phone numbers (+260)
- **Approximate location pinning** (rounded to ~100m for privacy)
- **Light / Dark mode** with custom theme
- **30-day feed window** and **3 active post limit** per user to stay within Firebase free tier

## Tech Stack

- Kotlin + Jetpack Compose
- Firebase Auth (Email/Password)
- Cloud Firestore
- Google Play Services Location
- Coil (image loading)
- OkHttp (ImgBB uploads)
- ImgBB (image hosting)

## Project Structure

\`\`\`
app/src/main/java/com/example/myliv/
├── MainActivity.kt          # Entire app (UI, logic, forms, detail view)
└── ui/theme/                # Color, Theme, Type
\`\`\`

## Setup

1. Clone the repo
\`\`\`bash
git clone https://github.com/JWbxtr/MyLiv-Social-and-Market-place.git
\`\`\`

2. Open in Android Studio

3. Add your Firebase config file:
   - Download \`google-services.json\` from Firebase Console
   - Place it in \`app/\`

4. Add your ImgBB API key:
   - Get one at [imgbb.com](https://imgbb.com)
   - Set \`IMGBB_API_KEY\` in \`MainActivity.kt\`

5. Sync Gradle and run on a device (minSdk 24)

## Firestore Security Rules

\`\`\`javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{uid} {
      allow read, create, update: if request.auth != null && request.auth.uid == uid;
    }
    match /listings/{id} {
      allow read: if request.auth != null;
      allow create: if request.auth != null
        && request.resource.data.userId == request.auth.uid
        && request.resource.data.category in ['Goods','Service','Job','Hiring','Community'];
      allow update: if request.auth != null
        && resource.data.userId == request.auth.uid;
      allow delete: if request.auth != null
        && resource.data.userId == request.auth.uid;
    }
    match /reports/{id} {
      allow create: if request.auth != null
        && request.resource.data.reporterId == request.auth.uid;
    }
  }
}
\`\`\`

## Status

MVP. Not published to the Play Store yet. Currently being tested locally.

## License

No license yet.
