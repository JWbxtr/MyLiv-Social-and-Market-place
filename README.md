# MyLiv

A local marketplace and community app for Livingstone, Zambia.

I built this to give people in my city one place to sell things, offer services, find work, hire people, or just post in a community feed — without needing to scroll through dozens of WhatsApp groups.

## What it does

- Browse a feed split into **Goods, Services, Jobs, Hiring, and Community**
- Post listings with up to 3 photos
- Search by item, area, or person
- Save posts you want to come back to (saved on the phone, not the cloud)
- Tap any seller's avatar to see their profile and active listings
- Message or call directly through WhatsApp — phone numbers are auto-formatted to +260
- Pin an approximate area (rounded to ~100m so nobody's exact address is exposed)
- Light and dark mode

## How it's built

- Kotlin + Jetpack Compose
- Firebase Auth and Firestore
- ImgBB for image hosting (the free tier)
- Google Play Services for location

Everything lives in a single `MainActivity.kt` right now. It's not pretty, but it works. I'm planning to split it into smaller files once I get more comfortable with the language.

## Running it yourself

1. Clone the repo
2. Drop your `google-services.json` into `app/`
3. Put your ImgBB API key at the top of `MainActivity.kt`
4. Sync Gradle and run

## Firestore rules

Rules are in the Firebase Console. Basic summary:
- Users can only edit their own profile
- Listings require login to read, and only the owner can edit or delete
- Reports can only be created by the signed-in user

## Where I'm at

This is an MVP. It hasn't been published to the Play Store yet. Some parts work well, some parts are still rough. I'm learning as I go — this project is basically how I'm learning Android development.

## License

No license yet.
