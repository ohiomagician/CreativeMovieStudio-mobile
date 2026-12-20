# Platform parity: Creative Movie Studio

Two native apps, one backend (the existing shared Supabase project), one design. Any shared feature, change or fix lands in BOTH apps in the same change.

| Concern | iOS (`ios/CreativeMovieStudio/`) | Android (`android/app/src/main/java/app/rork/chhozzkwyuoxqsc9mjt5x/`) |
|---|---|---|
| Bundle / package | `com.creativesoftwarestudios.creativemoviestudio` | applicationId `com.creativesoftwarestudios.creativemoviestudio` |
| Theme tokens | `Core/Theme.swift` | `ui/theme/Theme.kt` |
| Backend config (env) | `Core/AppConfig.swift` | `core/AppConfig.kt` |
| Supabase client | `Services/SupabaseService.swift` | `data/SupabaseService.kt` |
| Routes / navigation | `AppRoute.swift`, `CreativeMovieStudioApp.swift` | `ui/navigation/AppNavigation.kt` |
| Welcome screen | `Features/Welcome/WelcomeView.swift` | `ui/screens/welcome/WelcomeScreen.kt` |
| Coming-soon placeholder | `Features/Welcome/ComingSoonView.swift` | `ui/screens/welcome/ComingSoonScreen.kt` |
| Components | `Components/BrandMark, PrimaryButton, ProjectorBeam` | `ui/components/BrandMark, PrimaryButton, ProjectorBeam` |
| Data models | `Models/` (future; mirror Supabase tables) | `data/` models (future; same names and fields) |

## Backend rules
- Environment variables (same on both): `EXPO_PUBLIC_SUPABASE_URL`, `EXPO_PUBLIC_SUPABASE_ANON_KEY`. Only the public anon key ever ships in an app.
- Never create another Supabase project or duplicate tables. Model names and fields follow the Supabase schema so the future web app can reuse them.
- Out of scope for now: video generation, AI, payments, subscriptions.

## Phase 1: Authentication (email/password)

| Concern | iOS (`ios/CreativeMovieStudio/`) | Android (`android/app/src/main/java/app/rork/chhozzkwyuoxqsc9mjt5x/`) |
|---|---|---|
| Models, error mapping, validation | `Models/AuthModels.swift` | `data/AuthModels.kt` |
| Supabase Auth + PostgREST client | `Services/AuthService.swift` | `data/AuthService.kt` |
| Secure session storage | `Services/KeychainStore.swift` (Keychain) | `data/SecureSessionStore.kt` (Keystore AES-GCM) |
| Session state / refresh / profile | `Core/SessionManager.swift` | `core/SessionManager.kt` |
| Routes | `AppRoute.swift` | `ui/navigation/AppNavigation.kt` |
| Shared components | `Components/AuthComponents.swift`, `PrimaryButton.swift` | `ui/components/AuthComponents.kt`, `PrimaryButton.kt` |
| Screens | `Features/Auth/*`, `Features/Profile/ProfileView.swift` | `ui/screens/auth/AuthScreens.kt`, `ui/screens/profile/ProfileScreen.kt` |

Rules: only the public publishable key ships in the apps; all data calls use the user's token (RLS applies);
client password minimum is 8 (server minimum is 6); registration sends `data.full_name` so the existing trigger fills `display_name`.

### Phase 1 completion notes (2026-12-20)
- Layout parity: `AuthScaffold` pins its footer (banner + primary button) above the keyboard on both platforms; content is capped at 560 pt/dp and centered (auth screens, Profile, Welcome text block). Profile rows stack label over value when the value is long (iOS `ViewThatFits`, Android `Row2`).
- Verify and reset also work by an 8-digit code typed in the app (`mailer_otp_length=8`).
- Known limits (see the Phase 1 report): email templates cannot be edited on the free tier with the default sender (no `{{ .Token }}` in emails); mobile deep links need an approved `uri_allow_list` entry (unregistered `redirect_to` falls back to `site_url`, currently `http://localhost:3000`); default sender allows very few emails per hour; production needs custom SMTP.
- Verified on simulators: iOS full recovery by code; both platforms register/verify/profile/sign-out/keyboard. Android recovery not yet verified (email quota).

## GitHub synchronization rules (permanent)

Canonical mobile repository: https://github.com/ohiomagician/creativemoviestudio-mobile (branch `main`).
Note: GitHub is case-insensitive; the repository's canonical display name is `CreativeMovieStudio-mobile`.

1. After every development task that changes application source code, commit and push the changes to the `main` branch of `ohiomagician/creativemoviestudio-mobile`.
2. Report the resulting commit hash and a brief summary of the files changed.
3. Never commit `.env` files, secrets, service-role keys, private credentials or other sensitive configuration. Also excluded: `.rork/` project state, generated `Config.swift`/`Config.kt` (can contain Rork's toolkit secret), and build outputs. Use `scripts/export-mobile-repo.sh` staging rules and scan before pushing.
4. Keep the iOS (Swift, `ios/`) and Android (Kotlin, `android/`) implementations synchronized and maintain this parity document.
5. Never modify the separate `CreativeMovieStudio-backend` repository unless explicitly requested.

Caveats: each GitHub push goes through an approval card; binary assets (e.g. app icon PNG, Gradle wrapper jar) cannot be sent through the text-based bulk push API and are excluded rather than corrupted. If files are edited directly on GitHub, pull/merge them before the next push instead of overwriting.
