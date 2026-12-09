# Rick and Morty episodes

An Android app for browsing the episodes and characters of Rick and Morty, using the free [Rick and Morty API](https://rickandmortyapi.com/). You can scroll through every episode, open one to see who's in it, open a character's details, and export them to a CSV file. The episodes are stored on the phone, so the app keeps working offline.

It's written in Kotlin with Jetpack Compose, and it's open source: issues and pull requests are welcome (see [Contributing](#contributing)).

<p align="center">
  <img src="docs/screenshots/episode-list.png" width="250" alt="The episode list: each episode's name, air date and episode code, with when the list was last updated at the top">
  <img src="docs/screenshots/episode-detail.png" width="250" alt="An episode's detail: its name, air date and the list of its characters">
  <img src="docs/screenshots/character-detail.png" width="250" alt="A character's detail: picture, name, status, species, origin and number of episodes, with the snackbar shown after exporting it to CSV">
</p>

## Features

- Episode list with name, air date and episode code
- Episodes are stored on the device, so the list still works offline
- If a refresh fails you get an error with a Retry button in a bar at the bottom, and the stored episodes stay on screen
- Episode detail with its characters
- Character detail: picture, name, status, species, origin and number of episodes
- Characters you've opened are stored too, so their details still show offline (the picture only if the image cache still has it)
- Export a character's details to a CSV file, then open or share it
- The episode list also refreshes in the background, about every 12 hours
- The list says when it was last updated, like "Updated 5 minutes ago"
- Pull to refresh on the episode list, or tap the refresh button in the top bar. A second refresh while one is running does nothing

## Tech stack

| Area | Library |
| --- | --- |
| Language | Kotlin, coroutines and Flow |
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation 3 |
| Dependency injection | Koin |
| Network | Retrofit, OkHttp, kotlinx.serialization |
| Storage | Room, DataStore |
| Images | Coil |
| Background work | WorkManager |
| Tests | JUnit 4, Turbine, OkHttp MockWebServer, Compose UI tests, hand-written fakes |
| Formatting | ktlint through Spotless, with the Compose rules |

The versions are in [`gradle/libs.versions.toml`](gradle/libs.versions.toml). The app runs on Android 8.0 (API 26) and newer.

## Getting started

You need Android Studio with JDK 21 (the version CI uses) and a device or emulator on Android 8.0 or newer. The API needs no key.

```bash
git clone https://github.com/noloman/rick-and-morty-android.git
cd rick-and-morty-android
./gradlew installDebug          # build and install on a connected device
```

Or open the folder in Android Studio and run the `app` configuration.

## Running the checks

```bash
./gradlew spotlessCheck assembleDebug test lint     # formatting, build, unit tests and lint, same as CI
./gradlew connectedDebugAndroidTest                 # database, CSV export, worker and UI tests, need a device or emulator
./gradlew spotlessApply                             # format the code with ktlint, Android Studio style
```

CI (GitHub Actions, [`.github/workflows/ci.yml`](.github/workflows/ci.yml)) runs the first line on every pull request and every push to `main`. The device tests aren't in CI: run them locally before you open a pull request.

## Architecture

There are three modules:

- `:domain` is plain Kotlin: the models, the repository interfaces and the refresh result. No Android in here, so it doesn't need a device to test.
- `:data` talks to the API (Retrofit + kotlinx.serialization) and stores things (Room, plus DataStore for the last refresh time). Almost everything in it is `internal`; the app only sees its Koin module.
- `:app` has the screens, ViewModels and navigation, with one package per feature.

`:app` and `:data` both depend on `:domain`, never the other way round, and the compiler enforces that.

```mermaid
flowchart LR
    subgraph app[":app"]
        Screen["Compose screen"] --> VM["ViewModel"]
        Worker["RefreshEpisodesWorker"]
    end
    subgraph domain[":domain"]
        Repo["Repository interfaces"]
    end
    subgraph data[":data"]
        Impl["Repository implementations"] --> Api["Retrofit API"]
        Impl --> Db[("Room + DataStore")]
    end
    VM --> Repo
    Worker --> Repo
    Impl -. implements .-> Repo
    Api --> Net(["rickandmortyapi.com"])
```

The database is the single source of truth. Screens observe Room, and a refresh downloads all episodes and swaps them in one transaction. That way a failed refresh never wipes what you already have; you just see the stored list with an error bar at the bottom.

A refresh returns `Success` or a `RefreshError` (`Network`, `Server`, `NotFound` or `Unknown`) instead of throwing when something I expect goes wrong, so the screen can show the right message and the compiler makes sure every case is handled. `NotFound` is a 404 for one character: retrying can't help, so that message has no Retry button. The episode list always exists, so a 404 there counts as `Server` and keeps Retry. The repository only catches exceptions it knows how to map. Anything else is a bug, and I'd rather see it crash than hide it.

Export writes one CSV file per character (RFC 4180: a header row, quotes only where a field needs them) in plain UTF-8 without a byte-order mark. Its columns are the details you see on the character's screen: `name,status,species,origin,episode_count`. I left out the id and the picture link: the id is only the API's internal number, and a link is no use in a spreadsheet. The id is still used for the file name when a character's name has no letter or digit left (`character-1.csv`). Google Sheets, Numbers and LibreOffice read the names correctly; Excel can guess the wrong encoding on a double-click, so there "Data > From Text/CSV" is the way to open it. On Android 10 and newer it goes into Downloads through MediaStore, which needs no permission and shows up in the Files app. Android 8 and 9 would need a storage permission for that, so there the file stays in the app's own storage and Open and Share hand it over through a `FileProvider`. The writing happens on the IO dispatcher, and the storage errors MediaStore documents (`IOException`, `SecurityException`, `IllegalArgumentException`, `IllegalStateException`) come back as `ExportResult.Failed`, the same typed-result idea as a refresh.

The episode list also refreshes in the background with WorkManager, about every 12 hours, and only when there's a connection and the battery isn't low. Episodes rarely change, so twice a day is plenty, and it saves the battery. It's enqueued on every app start as unique periodic work with `UPDATE`, so opening the app again doesn't reset the timer, and a later version that changes the interval or the conditions still reaches phones that already have the app. The first run happens straight away once there's a connection, not 12 hours later. The worker calls the same repository `refresh()` as the screen, so a background and a manual refresh can't run at the same time: they share one lock, and the second one waits for the first to finish. A `Network` or `Server` error returns `retry()`, so WorkManager tries again later with backoff; `Unknown` returns `failure()`, and the next 12-hour run happens anyway. (`NotFound` can't reach the worker: the repository already turns it into `Server`.) The worker gets its repository from Koin through Koin's WorkManager factory, which is why the manifest turns off WorkManager's default start-up.

The first line of the list says when the episodes were last updated, like "Updated 5 minutes ago". It reads the refresh time the repository already keeps in DataStore, so it also moves on after a background refresh. While the screen is open, the ViewModel reads the clock once a minute. The app has one `Clock`, declared in the data module and injected into both the repository that stores the time and the ViewModel that reads it, so the two can't disagree. In the tests that clock follows the coroutine test's virtual time, so waiting a minute in a test also moves the clock a minute. Turning two times into "5 minutes ago" is a plain function with no Android in it, so it's tested on the JVM. I didn't use `DateUtils` for this, because it needs Android, and so a device or Robolectric to test. Before the first successful refresh there's no line at all.

To refresh the list you can pull it down or tap the refresh button in the top bar. The button is there for people who can't use the gesture, like TalkBack, keyboard or switch users. Both send the same action, and the ViewModel ignores it while a refresh is still running. The repository's lock would only make a second refresh wait and then download everything again, so the ViewModel guard keeps it to one request.

## Project structure

```
app/        screens, ViewModels, navigation and the background worker, one package per feature
data/       API, Room database, DataStore, CSV export and the data Koin module
  schemas/  exported Room schemas, kept in git for migrations
domain/     models, repository interfaces and results; testFixtures holds the shared fakes
docs/       screenshots
.github/    CI workflow
```

The package is `me.manulorenzo.rickandmorty`, with `.data` and `.domain` for those modules.

## Tests

Unit tests run on the JVM and cover the ViewModels for the episode list, episode detail and character detail, both repositories, the API parsing, the mapping into Room, the error mapping, the date formatting and the "updated … ago" wording. I use hand-written fakes instead of a mocking library, and Turbine for flows. The ViewModel tests build each ViewModel through Koin with those fakes, the way the app does. The API test uses OkHttp's MockWebServer, which is a real local server.

Every screen has Compose UI tests. They draw it from a hand-built state, with no Koin and no network, and check what it shows, its error states included, and that each tap sends the right action.

The Room tests run on a device or emulator against an in-memory database. The CSV export is tested on a device too, against a fake Downloads provider that can fail at each step. So is the background refresh worker: it's built through Koin's WorkManager factory with a fake repository, and returns success, retry or failure for each refresh result. I run all the device tests, UI tests included, locally and keep them out of CI, so CI stays fast and doesn't burn emulator minutes.

## Decisions

The choices you're most likely to ask about, and why I made them:

- No Paging. There are 51 episodes, so a `Flow<List<Episode>>` from Room is all the list needs. If it ever had thousands, I'd move to Paging 3 with a `RemoteMediator`.
- Offline first with Room, so the list still works without a connection.
- A typed refresh result rather than exceptions or `Result<Unit>`, so the UI doesn't need to know about Retrofit or Room.
- Three modules instead of one per feature. It enforces the layers without a lot of Gradle setup for three screens.
- Koin over Hilt: no code generation, and less setup for an app this size.
- Fakes over mocks, so tests check what happened rather than which methods were called.
- The air date is shown as dd/mm/yyyy, one fixed format everywhere. Using the phone's own date format, with `DateTimeFormatter.ofLocalizedDate`, would be the next step.
- java.time for dates and times, because the app is Android only and minSdk 26 has it built in. In a Kotlin Multiplatform project I'd use kotlinx-datetime and `kotlin.time`.
- The episode cache (the Room database and the DataStore with the refresh time) is left out of Android's backup and of the move to a new phone. It's public data that one refresh downloads again, so backing it up only uses the user's backup space and brings back an old list. Everything else is still backed up, including CSV exports on Android 8 and 9, which stay in the app's own storage and are the user's own files.
- CSV values that start with `=`, `+`, `-`, `@`, a tab or a carriage return get a leading `'`, so a spreadsheet opens them as text instead of running them as a formula (OWASP's advice against CSV injection). None of today's characters needs it; it's there in case the API data ever does. The catch is that a spreadsheet may show the `'`.
- If the API ever sends null for, or leaves out, an episode's air date or a character's status, species, origin or picture, I decode it instead of failing the whole refresh: no air date, `unknown` (the API's own word) for the details, and no picture. The ids, names, episode codes and the episode and character lists stay required, because without them the record would be wrong rather than incomplete.
- ktlint through Spotless, in the Android Studio style, so the formatter and Android Studio's Reformat Code agree, and the import order is set in `.editorconfig` so Optimize Imports agrees too. CI fails on unformatted code, so formatting never shows up in a review.

## Known limitations and ideas

- The episode screen lists its characters by number ("Character 1"), because the episode endpoint only returns their ids. Fetching their names in one batch request would make it friendlier.
- Dates use one fixed format instead of the phone's.
- Split into feature modules with convention plugins once there are more screens.
- A test that starts the app with the real Koin graph.
- Screenshot tests with Paparazzi for each screen state (loading, empty, error, large fonts, dark mode). It runs on the JVM, so it would fit in CI.

## Contributing

Contributions are welcome. Open an issue first for anything bigger than a small fix, so we can agree on the approach. [CONTRIBUTING.md](CONTRIBUTING.md) explains the setup, the checks to run and the code rules.

## License

[MIT](LICENSE) © Manuel Lorenzo. The episode and character data and pictures come from the [Rick and Morty API](https://rickandmortyapi.com/). This app isn't affiliated with the show or the API.
