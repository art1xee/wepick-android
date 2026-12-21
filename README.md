# WePick!

Android app that helps two people agree on what to watch together. Pick a content type (movies, TV series or anime), choose a partner (a friend on the same phone or one of the built-in characters), let each player select liked and disliked genres and a decade, and WePick! finds titles that fit both.

Built with Kotlin and Jetpack Compose.

**[Download the APK (v1.0)](https://github.com/art1xee/wepick-android/releases/latest)** - Android 7.0 (API 24) or newer.

## Screenshots

| Home | Character | Genres | Pass the phone |
|---|---|---|---|
| <img src="docs/screenshots/01_home.png" width="200" alt="Home screen with content type and character of the day"> | <img src="docs/screenshots/02_partner.png" width="200" alt="Character picker with the selected character's genres"> | <img src="docs/screenshots/03_genres.png" width="200" alt="Genre selection for player one"> | <img src="docs/screenshots/04_pass_phone.png" width="200" alt="Pass the phone screen between players"> |

| Summary | Match | Favorites |
|---|---|---|
| <img src="docs/screenshots/05_summary.png" width="200" alt="Summary of both players' genres"> | <img src="docs/screenshots/06_match.png" width="200" alt="Matched title with poster"> | <img src="docs/screenshots/07_favorites.png" width="200" alt="Favorites list with an expanded card"> |

## Features

- **Pick together on one phone.** You and a friend take turns choosing genres; a "pass the phone" screen separates the players.
- **Characters as partners.** Nine characters with fixed genres and a decade that fit their personality, plus a character of the day on the home screen.
- **Strict matching rule.** Only genres liked by both players are searched; titles with a genre disliked by anyone are excluded; years span from the earliest to the latest chosen decade.
- **Summary table** that shows which genres are shared, liked by one player, or excluded.
- **Results** in batches, with swipe between titles, sharing via the Android share sheet and a favorites button.
- **Favorites** stored in Cloud Firestore, with search, type filter, sorting and undo after removal.
- Email and Google sign-in, password reset, profile with a unique username and an avatar.
- Account deletion that removes the profile, favorites, friends data, avatar and sign-in account (asks to sign in again if the last sign-in is not recent).
- English, Russian and Ukrainian, with an in-app language switch.
- Push notifications via Firebase Cloud Messaging.

## Tech stack

| Area | Tools |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Architecture | MVVM: `UiState` + `ViewModel` + `StateFlow`, Route / Screen split, feature-based packages |
| Async | Kotlin Coroutines (`async` / `awaitAll`, job cancellation) |
| Network | Retrofit, OkHttp, Gson |
| Backend | Firebase Authentication, Cloud Firestore, Cloud Storage, Cloud Messaging |
| Images | Coil |
| Tests | JUnit 4 (16 unit tests for the matching logic, share links and language mapping) |
| CI | GitHub Actions (`assembleDebug testDebugUnitTest`) |

## Technical highlights

- **Matching logic as pure functions.** `buildMatchPlan()` and `groupGenres()` in `domain/` take both players' choices and return shared likes, exclusions and the year range. They have no Android dependencies and are covered by unit tests.
- **Screen state.** Matching goes through `sealed interface ContentUiState` (`Idle / Loading / Success / Error`); the UI shows a searching indicator, an error banner and a retry button.
- **Cancellation.** Leaving the summary screen or starting a new search cancels the previous coroutine job, so stale results never reach the UI. `CancellationException` is always rethrown.
- **Parallel paginated requests.** TMDB pages load concurrently with `async` / `awaitAll`, then are merged and deduplicated by id.
- **Rate-limit aware anime loading.** Jikan requests are sequential with a delay between pages and stop early if the first page fails.
- **Optimistic favorites.** The list updates immediately and is written to Firestore in the background; removal can be undone and the title returns to its old position.

## Project structure

```
app/src/main/java/com/example/wepick/
  data/          models, Retrofit services, Firebase repository, characters and genres
  domain/        pure logic (match plan, character genres, share links) and repository interfaces
  feature/       screens with their ViewModels and UiState: auth, home, pick, favorite, profile
  navigation/    NavHost, routes, bottom bar
  messaging/     FCM service
  ui/            theme and shared components
  util/          constants, locale helpers
```

## Getting started

Requirements: Android Studio (latest stable), JDK 17, Android SDK 36.

1. Clone the repository.
2. Get a free API key at [themoviedb.org](https://www.themoviedb.org/settings/api).
3. Add it to `local.properties` in the project root (this file is not committed):
   ```properties
   TMDB_API_KEY=your_key_here
   ```
4. Run the `app` configuration, or build from the command line:
   ```bash
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest
   ```

The Firebase config (`app/google-services.json`) is included, so authentication and Firestore work out of the box with the project's Firebase instance.

## Known limitations

- **Anime is served by [Jikan](https://jikan.moe/)**, an unofficial MyAnimeList API. It is sometimes slow or unavailable; in that case the app shows an error with a retry button. Moving anime to AniList is planned for the next version.
- Friends are not accounts yet: a friend picks genres on your phone. Online sessions are planned for v2.

## Roadmap

- [ ] Anime via AniList (GraphQL) instead of Jikan
- [ ] Redesign of the profile edit screen in the dark style
- [ ] Friends: search by username, friend requests, online sessions on separate phones
- [ ] Move TMDB / Jikan calls from `ContentViewModel` into a content repository
- [ ] UI test for the main matching flow
- [ ] Dependency injection (Hilt)

## Privacy

See the [privacy policy](PRIVACY.md). Third-party licenses are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

This product uses the TMDB API but is not endorsed or certified by TMDB. Anime data comes from MyAnimeList via Jikan.

## Author

Maksym Zubrytskyi, Junior Android Developer. [GitHub](https://github.com/art1xee)
