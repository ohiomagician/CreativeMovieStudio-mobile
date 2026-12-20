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
