# QuickMart Admin

An Android administration app for managing the QuickMart store, built in Java with Material Design 3 and Firebase.

## Features

- **Dashboard & Analytics:** Store revenue and order statistics overview with charts (`MPAndroidChart`).
- **Order Management:** View orders, inspect order details, update statuses, and assign delivery riders.
- **Product & Category Management:** Create, edit, and delete categories and products, upload images, and scan barcodes.
- **Rider Management:** Review pending rider registrations, approve/reject riders, and view rider details.
- **Reports:** Generate date-range sales/order reports and export them as PDFs.
- **Notifications:** Real-time push notifications via Firebase Cloud Messaging (FCM) and an in-app notification center.
- **Settings & Connectivity:** Manage store admin phone settings and monitor network availability.

## Tech Stack

- **Language:** Java 17
- **Min / Target / Compile SDK:** 28 / 35 / 35
- **UI:** Material Components (`com.google.android.material`), ViewBinding, `ViewPager2`, `RecyclerView`, `SwipeRefreshLayout`, `Lottie`
- **Networking:** Retrofit 2, OkHttp Logging Interceptor, Gson
- **Firebase:** Firebase Cloud Messaging & Firebase Realtime Database
- **Images & Charts:** Glide, CircleImageView, MPAndroidChart

## Project Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Amiru-dev/quickmart-admin-app.git
   ```

2. **Configure Firebase:**
   - Create a Firebase project (or use an existing one) with Android app package name `com.sparkflow.quickmart.admin`.
   - Download `google-services.json` from the Firebase Console and place it at `app/google-services.json` (you can use [`app/google-services.json.example`](app/google-services.json.example) as a reference).
   - `app/google-services.json` is gitignored so your Firebase configuration is not committed.

3. **Configure the Backend API URL:**
   - Open [`app/src/main/java/com/sparkflow/quickmart/admin/util/Constants.java`](app/src/main/java/com/sparkflow/quickmart/admin/util/Constants.java) and update `BASE_URL` to match your backend server address.

4. **Build & Run:**
   - Open the project in Android Studio, let Gradle sync, and run on an emulator or Android device (Android 9.0 / API 28+).
