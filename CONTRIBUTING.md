# Contributing

Thanks for helping out. Bug reports, ideas and pull requests are all welcome.

## Before you start

- For a bug, open an issue with what you did, what you expected and what happened, plus the Android version and device.
- For anything bigger than a small fix, open an issue first so we can agree on the approach before you write the code.

## Setup

1. Install Android Studio with JDK 21, and set up a device or emulator on Android 8.0 (API 26) or newer.
2. Fork the repository and clone your fork.
3. Run `./gradlew installDebug`, or open the folder in Android Studio and run `app`.

The [README](README.md) explains how the app is put together; read the Architecture and Decisions sections before a larger change.

## Branches and pull requests

- Branch off `main` (for example `fix/export-crash` or `feature/character-names`) and open the pull request against `main`.
- One change per pull request. A fix and an unrelated refactor are two pull requests.
- Keep each commit self-contained, with a message that says what changed and why.
- Describe in the pull request what changed, why, and how you tested it (which checks you ran, on which device).
- If the change alters what the app does, update the README in the same pull request.

## Checks

Run these before you open a pull request:

```bash
./gradlew spotlessApply                             # format the code
./gradlew spotlessCheck assembleDebug test lint     # what CI runs
./gradlew connectedDebugAndroidTest                 # device tests, with an emulator or device connected
```

CI runs the second line on every pull request. The device tests (Room, CSV export, the background worker and the Compose UI tests) aren't in CI, so run them locally, and say in the pull request that you did.

## Code rules

- **Fakes, not mocks.** Tests use hand-written fakes (the shared ones are in `domain/src/testFixtures`). Don't add MockK, Mockito or another mocking library.
- **No Robolectric.** Logic that needs no Android is tested on the JVM; anything that needs Android is a device test under `androidTest`.
- **ViewModel tests go through Koin.** Build the ViewModel with `KoinTest` and a test module that supplies fakes, the way the existing ViewModel tests do.
- **Every change comes with a test** that fails without it.
- **Keep the layers.** `:domain` stays plain Kotlin with no Android; `:app` and `:data` depend on `:domain`, never the other way round; things in `:data` stay `internal` unless the app needs them.
- **Expected failures are typed results** (`RefreshResult`, `ExportResult`), not exceptions. Catch only the exceptions you can map, never a catch-all, and let `CancellationException` through.
- **Strings go in `strings.xml`**, and every icon or image that means something gets a content description.
- **Formatting** is ktlint through Spotless in the Android Studio style. Run `spotlessApply` rather than formatting by hand.

## License

By contributing, you agree that your contribution is released under the [MIT License](LICENSE) of this project.
