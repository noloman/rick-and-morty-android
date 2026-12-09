# Rick and Morty episodes

This is my take on the Luscii Android assignment: an app for browsing the episodes and characters from the [Rick and Morty API](https://rickandmortyapi.com/). You can browse the episode list, open an episode to see its characters, open a character's details, and export them to a CSV file. It's written in Kotlin with Jetpack Compose.

The first pull requests set up the models, network and storage. From the episode list on, it's one pull request per feature, and I update this README as I go.

## Where it's at

- [x] Episode list with name, air date (dd/mm/yyyy) and episode code, plus a line at the end of the list
- [x] Episodes are stored on the device, so the list still works offline
- [x] If a refresh fails you get an error with a Retry button in a bar at the bottom, and the stored episodes stay on screen
- [x] Episode detail with its characters
- [x] Character detail: picture, name, status, species, origin and number of episodes
- [x] Characters you've opened are stored too, so their details still show offline (the picture only if the image cache still has it)
- [x] Export a character's details to a CSV file, then open or share it
- [x] The episode list also refreshes in the background, about every 12 hours
- [x] The list says when it was last updated, like "Updated 5 minutes ago"
- [x] Pull to refresh on the episode list, or tap the refresh button in the top bar. A second refresh while one is running does nothing

## Running it

You need Android Studio (JDK 21, the version CI uses) and a device or emulator on Android 8.0 (API 26) or newer.

```bash
./gradlew installDebug                              # build and install on a connected device
./gradlew spotlessCheck assembleDebug test lint     # formatting, build, unit tests and lint, same as CI
./gradlew connectedDebugAndroidTest                 # database, CSV export, worker and UI tests, need a device or emulator
./gradlew spotlessApply                             # format the code with ktlint, Android Studio style
```

## How it's put together

There are three modules:

- `:domain` is plain Kotlin: the models, the repository interfaces and the refresh result. No Android in here, so it doesn't need a device to test.
- `:data` talks to the API (Retrofit + kotlinx.serialization) and stores things (Room, plus DataStore for the last refresh time). Almost everything in it is `internal`; the app only sees its Koin module.
- `:app` has the screens, ViewModels and navigation, with one package per feature.

`:app` and `:data` both depend on `:domain`, never the other way round, and the compiler enforces that.

The database is the single source of truth. Screens observe Room, and a refresh downloads all episodes and swaps them in one transaction. That way a failed refresh never wipes what you already have; you just see the stored list with an error bar at the bottom.

A refresh returns `Success` or a `RefreshError` (`Network`, `Server`, `NotFound` or `Unknown`) instead of throwing when something I expect goes wrong, so the screen can show the right message and the compiler makes sure every case is handled. `NotFound` is a 404 for one character: retrying can't help, so that message has no Retry button. The episode list always exists, so a 404 there counts as `Server` and keeps Retry. The repository only catches exceptions it knows how to map. Anything else is a bug, and I'd rather see it crash than hide it.

Export writes one CSV file per character (RFC 4180: a header row, quotes only where a field needs them) in plain UTF-8 without a byte-order mark. Its columns are exactly the details the brief asks for: `name,status,species,origin,episode_count`. I left out the id and the picture link: the brief doesn't ask for them, and the id is only the API's internal number. The id is still used for the file name when a character's name has no letter or digit left (`character-1.csv`). Google Sheets, Numbers and LibreOffice read the names correctly; Excel can guess the wrong encoding on a double-click, so there "Data > From Text/CSV" is the way to open it. On Android 10 and newer it goes into Downloads through MediaStore, which needs no permission and shows up in the Files app. Android 8 and 9 would need a storage permission for that, so there the file stays in the app's own storage and Open and Share hand it over through a `FileProvider`. The writing happens on the IO dispatcher, and the storage errors MediaStore documents (`IOException`, `SecurityException`, `IllegalArgumentException`, `IllegalStateException`) come back as `ExportResult.Failed`, the same typed-result idea as a refresh.

The episode list also refreshes in the background with WorkManager, about every 12 hours, and only when there's a connection and the battery isn't low. Episodes rarely change, so twice a day is plenty, and it saves the battery. It's enqueued on every app start as unique periodic work with `UPDATE`, so opening the app again doesn't reset the timer, and a later version that changes the interval or the conditions still reaches phones that already have the app. The first run happens straight away once there's a connection, not 12 hours later. The worker calls the same repository `refresh()` as the screen, so a background and a manual refresh can't run at the same time: they share one lock, and the second one waits for the first to finish. A `Network` or `Server` error returns `retry()`, so WorkManager tries again later with backoff; `Unknown` returns `failure()`, and the next 12-hour run happens anyway. (`NotFound` can't reach the worker: the repository already turns it into `Server`.) The worker gets its repository from Koin through Koin's WorkManager factory, which is why the manifest turns off WorkManager's default start-up.

The first line of the list says when the episodes were last updated, like "Updated 5 minutes ago". It reads the refresh time the repository already keeps in DataStore, so it also moves on after a background refresh. While the screen is open, the ViewModel reads the clock once a minute. The app has one `Clock`, declared in the data module and injected into both the repository that stores the time and the ViewModel that reads it, so the two can't disagree. In the tests that clock follows the coroutine test's virtual time, so waiting a minute in a test also moves the clock a minute. Turning two times into "5 minutes ago" is a plain function with no Android in it, so it's tested on the JVM. I didn't use `DateUtils` for this, because it needs Android, and so a device or Robolectric to test. Before the first successful refresh there's no line at all.

To refresh the list you can pull it down or tap the refresh button in the top bar. The button is there for people who can't use the gesture, like TalkBack, keyboard or switch users. Both send the same action, and the ViewModel ignores it while a refresh is still running. The repository's lock would only make a second refresh wait and then download everything again, so the ViewModel guard keeps it to one request.

Navigation uses Navigation 3. Dependency injection is Koin.

## Tests

Unit tests run on the JVM and cover the ViewModels for the episode list, episode detail and character detail, both repositories, the API parsing, the mapping into Room, the error mapping, the date formatting and the "updated … ago" wording. I use hand-written fakes instead of a mocking library, and Turbine for flows. The API test uses OkHttp's MockWebServer, which is a real local server.

Every screen has Compose UI tests. They draw it from a hand-built state, with no Koin and no network, and check what it shows, its error states included, and that each tap sends the right action. Normally I'd write the UI tests together with each screen, but this is a time-boxed assignment, so I built the features first, with their unit tests alongside them, and added the Compose UI tests at the end.

The Room tests run on a device or emulator against an in-memory database. The background refresh worker is tested on a device too: it's built through Koin's WorkManager factory with a fake repository, and returns success, retry or failure for each refresh result. I run all the device tests, UI tests included, locally and keep them out of CI, so CI stays fast and doesn't burn emulator minutes. CI (GitHub Actions) checks the formatting, builds, and runs the unit tests and lint on every pull request and every push to `main`.

## Decisions

The choices you're most likely to ask about, and why I made them:

- No Paging. There are 51 episodes, so a `Flow<List<Episode>>` from Room is all the list needs. If it ever had thousands, I'd move to Paging 3 with a `RemoteMediator`.
- Offline first with Room, so the list still works without a connection.
- A typed refresh result rather than exceptions or `Result<Unit>`, so the UI doesn't need to know about Retrofit or Room.
- Three modules instead of one per feature. It enforces the layers without a lot of Gradle setup for three screens.
- Koin over Hilt: no code generation, and less setup for an app this size.
- Fakes over mocks, so tests check what happened rather than which methods were called.
- The air date is dd/mm/yyyy because the assignment asks for it. In a real app I'd use the phone's own date format, with `DateTimeFormatter.ofLocalizedDate`.
- java.time for dates and times, because the app is Android only and minSdk 26 has it built in. In a Kotlin Multiplatform project I'd use kotlinx-datetime and `kotlin.time`.
- The episode cache (the Room database and the DataStore with the refresh time) is left out of Android's backup and of the move to a new phone. It's public data that one refresh downloads again, so backing it up only uses the user's backup space and brings back an old list. Everything else is still backed up, including CSV exports on Android 8 and 9, which stay in the app's own storage and are the user's own files.
- CSV values that start with `=`, `+`, `-`, `@`, a tab or a carriage return get a leading `'`, so a spreadsheet opens them as text instead of running them as a formula (OWASP's advice against CSV injection). None of today's characters needs it; it's there in case the API data ever does. The catch is that a spreadsheet may show the `'`.
- If the API ever sends null for, or leaves out, an episode's air date or a character's status, species, origin or picture, I decode it instead of failing the whole refresh: no air date, `unknown` (the API's own word) for the details, and no picture. The ids, names, episode codes and the episode and character lists stay required, because without them the record would be wrong rather than incomplete.
- ktlint through Spotless, in the Android Studio style, so the formatter and Android Studio's Reformat Code agree, and the import order is set in `.editorconfig` so Optimize Imports agrees too. CI fails on unformatted code, so formatting never shows up in a review.

## If I had more time

I'll fill this in as I go. For now:

- Split into feature modules with convention plugins once there are more screens.
- Add a test that starts the app with the real Koin graph.
- Screenshot tests with Paparazzi for each screen state (loading, empty, error, large fonts, dark mode). It runs on the JVM, so it would fit in CI.
