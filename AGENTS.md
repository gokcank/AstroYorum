# AstroYorum

Turkish astrology and tarot app for Android (`com.gokcank.astroyorum`): AI-generated daily horoscopes, tarot spreads,
moon phase; backend on Supabase (Postgres + Edge Functions) with Groq-hosted models.

## Build & test
- JDK 17; Kotlin 2.3.20; compile/target SDK 36, minSdk 26.
- Debug APK: `./gradlew assembleDebug --stacktrace`
- Unit tests: `./gradlew testDebugUnitTest --stacktrace`
- Release AAB: `./gradlew bundleRelease` (R8 + resource shrinking, full native debug symbols). Needs `astroyorum.jks`
  in the repo root and `KEYSTORE_PASSWORD` / `KEY_PASSWORD` in `local.properties`; without them, falls back to debug signing.
- `app/google-services.json` (Firebase Analytics + Crashlytics) is required and git-ignored. CI writes a mock one.
- Other `local.properties` keys: `SUPABASE_URL`, `SUPABASE_ANON_KEY` (fall back to empty strings if absent).
- CI: `.github/workflows/android-ci.yml` (testDebugUnitTest + assembleDebug on push/PR to `main`; runs queue).

## Layout
- `app/src/main/java/com/gokcank/astroyorum/`: Navigation 3 (`Navigation.kt`, `NavigationKeys.kt`), `ui/` (one
  package per screen: home, tarot, moon, zodiac, birthchart, profile, onboarding, splash), `data/` (repositories,
  local tarot/zodiac data, remote config), `scheduler/` + `receiver/` (daily 09:00–09:30 reminder + boot/update rescheduler).
- `supabase/functions/update-horoscopes/` — Deno Edge Function that generates horoscopes via Groq.
- `supabase/migrations/` — database schema. `supabase/.env` holds server secrets (git-ignored).

## Project rules
- No secrets in Kotlin, Gradle or the manifest: Supabase keys and keystore passwords come only from `local.properties`
  via `BuildConfig` / signing config.
- The Groq API key lives only in the Edge Function environment; the app holds only the Supabase anon key.
  Never call Groq from the client.
- Never commit `google-services.json` or `supabase/.env`; CI uses a mock config file.
- The app is ad-free and strips Advertising ID permissions (`AD_ID` / `ACCESS_ADSERVICES_AD_ID`) in `AndroidManifest.xml`.
- Horoscopes have three parts (`general`, `love`, `career`). If today's horoscope is missing, the app triggers
  generation on demand; network errors show a retry button, never an empty screen.
- Notifications use a 30-minute `09:00–09:30` window without exact-alarm permissions and require Android 13+ runtime permission (`POST_NOTIFICATIONS`).
- Use `MaterialTheme.colorScheme` tokens for text and icons (no fixed black/white); use Material 3 only, no Material 2.
- `androidx.fragment` is pinned in `gradle/libs.versions.toml` to silence a Play Console advisory; keep the direct dependency.
- Git push (project exception, set by user 2026-12-06): agents are permanently authorized to push verified commits in this repo without asking each time (still never push secrets or include AI attribution).

## Status (as of 2026-12-07)
- Project status: **active — v1.1.4 in Play Console review** (source of truth: the brain page).
- v1.1.4 (`versionCode = 9`): submitted to Google Play production review (`2026-12-07`); ad-free (`AD_ID` permissions stripped), portrait lock removed (`rememberSaveable` on splash/tab), natal chart wheel & light-theme contrast polished, morning reminder `09:00–09:30` + boot receiver added, Supabase `update-horoscopes` v6 and `00:00` + `00:15` 60s cron jobs live.
- Google Play closed test (14 days, 20 testers) completed on v1.1.3 (`versionCode = 8`, 2026-09-26).

## Open items
- Verify Play Console Data Safety has no stale ad data flags, submit Non-trader declaration (deadline Feb 2027), and monitor crash rates after production rollout.
- Planned v1.2 visual refresh (Stitch design exploration): enrich Tarot card visuals/3-card summary/redraw flow and decide bottom-bar placement (Moon tab vs Birth Chart).

## More context
Background, decisions and history are in the second brain: `/home/gokcank/ikinci-beyin/projects/astroyorum.md` (read on demand).
