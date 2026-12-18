# T4 Android app (Kotlin, Jetpack Compose)

Native Compose client for the T4 API (`packages/api`). It talks to the same tRPC endpoints as the
web app over plain HTTP (Ktor), and signs in through Supabase (`supabase-kt`), whose access token
the API already verifies.

| Package | What lives there |
| --- | --- |
| `com.t4.app.data` | `TrpcClient` (tRPC wire format), `Api` (typed procedures), models |
| `com.t4.app.auth` | `AuthRepository`: email, OAuth (Google, Apple, Discord), password reset, deep links |
| `com.t4.app.ui` | Navigation routes, theme, screens |

## Run

Requirements: Android Studio (JDK 17), Android SDK platform 37.1.

```bash
bun api                 # local API on :8787, from the repo root
bun android:native      # builds and installs the debug app on a running emulator/device
```

Debug builds call `http://10.0.2.2:8787`, the host machine from the emulator. Copy
`local.properties.example` into `local.properties` to set Supabase keys or another API URL.

Tests: `./gradlew :app:testDebugUnitTest`

## Release to Google Play

1. Create an upload key (keep it out of git):
   `keytool -genkeypair -v -keystore upload.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload`
2. In `local.properties` (or `ORG_GRADLE_PROJECT_*` env vars in CI) set `T4_API_URL`,
   `T4_SUPABASE_URL`, `T4_SUPABASE_ANON_KEY`, `T4_UPLOAD_*` and `T4_VERSION_CODE`.
3. Change `applicationId` in `app/build.gradle.kts` to an ID you own.
4. Supabase: add `t4://auth-callback` and `t4://password-reset` to the allowed redirect URLs.
5. `bun build:android:native` writes `app/build/outputs/bundle/release/app-release.aab`; upload
   it to an internal testing track in Play Console with Play App Signing enabled.

Release builds allow HTTPS only; cleartext to the emulator host is enabled in the debug variant.
