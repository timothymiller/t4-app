# T4 iOS app (SwiftUI)

Native SwiftUI client for the T4 API (`packages/api`). It talks to the same tRPC endpoints as the
web app over plain HTTP, and signs in through Supabase (`supabase-swift`), whose access token the
API already verifies.

| Folder | What lives there |
| --- | --- |
| `T4App/App` | Entry point, config, navigation (`Router`) |
| `T4App/Networking` | `TRPCClient` (tRPC wire format), `API` (typed procedures), models |
| `T4App/Auth` | `AuthStore`: email, Sign in with Apple, OAuth, password reset, deep links |
| `T4App/Features` | Screens |
| `Config` | `*.xcconfig` build settings (API URL, Supabase keys, team) |

## Run

Requirements: Xcode 26+, [XcodeGen](https://github.com/yonaskolb/XcodeGen) (`brew install xcodegen`).

```bash
bun api                 # local API on :8787, from the repo root
bun ios:native          # generates T4App.xcodeproj and opens it
```

The `.xcodeproj` is generated from `project.yml` and git-ignored; rerun `xcodegen generate`
after adding files.

Copy `Config/Local.xcconfig.example` to `Config/Local.xcconfig` and set your Supabase URL and anon
key to enable sign-in. Without them the app runs and auth screens report that Supabase is not
configured. On a physical device, set `T4_API_URL` to your Mac's LAN address.

Tests: `xcodebuild test -project T4App.xcodeproj -scheme T4App -destination 'platform=iOS Simulator,name=iPhone 17'`

## Release to the App Store

1. In `Config/Local.xcconfig` (or CI), set `T4_DEVELOPMENT_TEAM`, `T4_SUPABASE_URL`,
   `T4_SUPABASE_ANON_KEY` and `T4_API_URL` (your deployed worker, `bun run deploy` in `packages/api`).
2. Change `PRODUCT_BUNDLE_IDENTIFIER` in `project.yml` to an identifier you own, and enable
   **Sign in with Apple** for it in the Apple Developer portal.
3. Create the app in App Store Connect with the same bundle ID.
4. Supabase: add `t4://auth-callback` and `t4://password-reset/update-password` to
   **Authentication › URL Configuration › Redirect URLs**, and enable the Apple provider with your
   bundle ID as client ID.
5. Bump `MARKETING_VERSION` / `CURRENT_PROJECT_VERSION` in `project.yml`, then
   `bun build:ios:native` and upload the archive from Xcode's Organizer.

`T4App/Resources/PrivacyInfo.xcprivacy` declares email and user ID (app functionality, not
tracking); keep the App Store privacy labels consistent with it.
