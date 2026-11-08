# Breeze

An offline-first weather app showcasing modern Android development practices.
Data comes from [Open-Meteo](https://open-meteo.com) — free, no API key.

## Tech stack

| Area          | Choice                                                                 |
|---------------|------------------------------------------------------------------------|
| Language      | Kotlin 2.4, Coroutines + Flow                                          |
| UI            | Jetpack Compose, Material 3, adaptive layouts                          |
| Navigation    | Navigation 3                                                           |
| DI            | Hilt (KSP)                                                             |
| Network       | Ktor client (OkHttp engine) + kotlinx.serialization                    |
| Persistence   | Room (relational cache), DataStore (typed settings, JSON-serialized)   |
| Background    | WorkManager                                                            |
| Build         | AGP 9 (built-in Kotlin), version catalog, convention plugins, Gradle configuration cache |
| Quality       | Spotless + ktlint + Compose rules, Android Lint                        |
| Testing       | JUnit4 + kotlin.test, Turbine, Robolectric, Ktor MockEngine            |
| Screenshots   | Roborazzi + ComposablePreviewScanner (every `@Preview` is a test)      |
| Performance   | Baseline Profiles, Macrobenchmark, UiAutomator 2.4 DSL                 |
| CI            | GitHub Actions, Dependabot                                             |

## Architecture

The app follows the [official architecture guidance](https://developer.android.com/topic/architecture):
**UI → (Domain) → Data**, with unidirectional data flow.

- **Offline-first.** The database is the single source of truth. The UI only observes Room/DataStore
  flows; the network is used solely to refresh the local cache (on demand or via WorkManager).
- **Freshness policy.** A forecast is re-downloaded only when older than 30 minutes, unless forced
  (pull-to-refresh). `Clock` is injected so the policy is unit-testable.
- **Background sync.** WorkManager refreshes every saved city hourly (network-constrained, exponential
  backoff, max 3 attempts per run) and once at app start. `SyncManager.isSyncing` exposes progress to the UI.
- **Aging cache.** Past hours and days are dropped when cached data is read (in the city's own time
  zone), so an offline user never sees yesterday labelled as "Today".
- **Canonical units.** Network and database always use metric (°C, km/h). Conversion to the user's
  preferred units happens at the presentation edge via value classes (`Temperature`, `WindSpeed`).
- **Layered models.** Each layer owns its types: `Network*` DTOs → `*Entity` (Room) → domain models
  in `core:model`. Persisted settings (`UserPreferences`) are separate from the domain `UserData`,
  so renaming a domain enum can't corrupt stored data.
- **Testable seams.** Data sources are interfaces or take injected collaborators
  (`HttpClientEngine`, `DataStore`, `CoroutineDispatcher`), so tests swap in fakes without mocking frameworks.

## Modules

```
app                 Application, MainActivity, Navigation 3 graph, list-detail & dialog scene strategies
benchmarks          Baseline profile generator and startup macrobenchmark (com.android.test)
build-logic         Convention plugins shared by all modules (madai.*)
core/
  model             Pure Kotlin domain models (no Android)
  common            Dispatchers, app CoroutineScope, Result wrapper (pure Kotlin)
  network           Open-Meteo API: Ktor client, DTOs
  database          Room DB, DAOs, entities, entity → model mappers
  datastore         User preferences via typed DataStore
  data              Repositories (offline-first), NetworkMonitor, SyncManager API
  domain            Use cases for logic spanning several repositories
  designsystem      Theme (brand + dynamic color), typography, Material Symbols icons, base components
  ui                Domain-aware UI: condition icons/labels, unit formatting, CityItem,
                    weather-tinted backgrounds, OfflineBanner
  testing           Test doubles (repositories, NetworkMonitor, SyncManager), MainDispatcherRule, test data
feature/
  forecast          City list (with current conditions) and the full forecast screen
  search            City search & saved-city management
  settings          Units, theme, dynamic color, about
sync/
  work              WorkManager sync: SyncWorker (@HiltWorker), periodic + on-demand scheduling
```

```
app ──► feature:* ──► core:ui ──► core:designsystem
 │          └───────► core:domain, core:data
 └────► sync:work ──► core:data ──► core:network ─┐
  │                      ▲    ├───► core:database ├──► core:model, core:common
  └────► core:domain ────┘    └───► core:datastore┘
```

Dependency rules:
- `core:model` and `core:common` are pure JVM modules — fastest to build and test.
- `core:network`, `core:database`, `core:datastore` are *sources*; only `core:data` combines them.
  Features never talk to sources directly.
- `core:domain` is optional per call site: ViewModels read repositories directly unless the logic
  spans several repositories (e.g. adding a city = save + select + fetch forecast).
- Test doubles in `core:testing` are hand-written fakes (no mocking library): they implement the same
  interfaces as production code, so tests exercise behavior rather than interactions.
- Implementation classes are `internal`; modules expose interfaces and Hilt bindings.

### UI conventions

- **Route / Screen split.** `XxxRoute` gets the ViewModel and collects state;
  `XxxScreen` is stateless, takes `UiState` + lambdas, and is what previews and UI tests use.
- **UI state** is a single `StateFlow<XxxUiState>` built with `combine(...).stateIn(WhileSubscribed(5s))`.
  Loading/error/success are modelled as sealed interfaces.
- **Events as state.** Navigation requests are fields in the UI state (`openCityId`) that the UI
  consumes and acknowledges, instead of `Channel`/`SharedFlow` events that can be lost.
- **Settings apply instantly.** There is no Save button: each choice is written to DataStore, and the
  activity's theme observes the same flow, so the whole app (including the open Settings screen) restyles at once.
- **Text input** uses the state-based `TextField(TextFieldState)`; the ViewModel observes the text
  via `snapshotFlow` and debounces it.
- **Stability.** `compose_compiler_config.conf` marks `kotlin.collections.*` and `core:model` types as
  stable, so plain `List`s and domain models can be used in UI state without wrapper types.
- **Icons** are Material Symbols vector drawables (`BreezeIcons`), not `material-icons-extended`.
- **Previews.** `@PreviewThemes` / `@PreviewDevices` multi-previews, plus a `PreviewParameterProvider`
  that renders every UI state.

### Navigation

[Navigation 3](https://developer.android.com/guide/navigation/navigation-3): the back stack is a
plain snapshot list of `@Serializable` `NavKey`s that the app owns.

- **Keys live in features** (`CityListNavKey`, `ForecastNavKey(cityId)`, `SearchNavKey`, `SettingsNavKey`); the graph
  (`BreezeApp`) and all back stack changes (`BreezeNavigator`) live in `app`. Features expose
  callbacks such as `onOpenCity` and never navigate themselves.
- **Process death**: `rememberNavBackStack` persists the keys; per-entry decorators keep
  `rememberSaveable` state and scope a `ViewModelStore` to each entry, so a ViewModel is cleared
  when its entry is popped.
- **Arguments** reach ViewModels through Hilt assisted injection
  (`hiltViewModel<ForecastViewModel, Factory> { it.create(cityId) }`), not through `SavedStateHandle` key strings.
- **Adaptive list-detail**: a custom `ListDetailSceneStrategy` shows the list and forecast side by side
  from 600dp wide. Entries opt in with typed metadata (`ListPaneKey`, `DetailPaneKey`). On compact
  windows it returns `null` and `NavDisplay` falls back to single-pane navigation. The back stack is the
  same in both layouts (`[CityList, Forecast(id)]`), so rotating or unfolding the device keeps your place.
- **Adaptive dialogs**: Settings carries `DialogSceneStrategy.dialog()` metadata, but `WideDialogSceneStrategy`
  only honours it on wide windows, where Settings floats over the list-detail layout. On phones the same entry
  is a full-screen destination. The entry itself is unchanged; only its presentation differs.
- **Start destination**: the last viewed city's forecast on top of the city list. The splash screen
  stays up until settings are loaded, so the initial back stack is correct from the first frame.

### Convention plugins

Each module's `build.gradle.kts` stays a few lines long — configuration lives in `build-logic`:

| Plugin                         | Applies                                                          |
|--------------------------------|------------------------------------------------------------------|
| `madai.android.application`    | AGP app, SDK levels, Java/Kotlin target, Spotless                |
| `madai.android.application.compose` | Compose compiler + BOM for the app                          |
| `madai.android.library`        | AGP library, resource prefix, test deps, Spotless                |
| `madai.android.library.compose`| Library + Compose                                                |
| `madai.android.feature`        | Library + Compose + Hilt + ViewModel + core UI/data deps + screenshots |
| `madai.android.room`           | Room + KSP, schema export to `schemas/`                          |
| `madai.android.screenshot`     | Roborazzi; generates a screenshot test for every `@Preview`      |
| `madai.android.test`           | `com.android.test` module (benchmarks)                           |
| `madai.hilt`                   | Hilt via KSP (`hilt-core` for JVM modules)                       |
| `madai.jvm.library`            | Pure Kotlin/JVM module                                           |

## Testing

| Layer                | How                                                                              |
|----------------------|----------------------------------------------------------------------------------|
| Models, mappers      | Plain JVM tests                                                                  |
| Network              | Ktor `MockEngine` with recorded JSON fixtures                                    |
| Room, DataStore      | Real in-memory Room database (Robolectric); real DataStore in a temp folder      |
| Repositories, use cases, ViewModels | Hand-written fakes from `core:testing`, `MainDispatcherRule`, Turbine |
| WorkManager          | `TestListenableWorkerBuilder`                                                    |
| Composables          | Robolectric Compose UI tests against the stateless `XxxScreen` (no emulator)     |
| Visuals              | Screenshot tests generated from every `@Preview` (light/dark, phone/foldable/tablet) |
| Navigation           | `BreezeNavigator` and scene strategies are plain classes, unit-tested directly   |
| Performance          | Macrobenchmark on a device (`:benchmarks`)                                       |

- **Deterministic time.** `Clock` is injected; UI state carries `now`, so text like "Updated 5 minutes ago"
  is stable in tests and screenshots.
- **Screenshots** live in each module's `src/test/screenshots` and are committed. CI fails on any pixel
  difference and uploads the diff images. After an intended UI change, run `recordRoborazziDebug` and commit
  the new images. Robolectric renders with its own bundled fonts, so record on Linux, as CI does.

## Performance

- **Baseline profile.** `BaselineProfileGenerator` runs the main journey (start, add a city, open its forecast,
  settings) and records the code it uses. The profile is shipped with the app and AOT-compiled at install
  time, so first launch and first navigations don't run interpreted code. It also feeds DEX layout optimization.
- **Generation is on demand** (`automaticGenerationDuringBuild = false`), on a Gradle managed emulator, so it is
  reproducible locally and in the manual "Baseline profile" workflow. Commit the result.
- **`StartupBenchmark`** measures cold start with and without the profile. Run it on a physical device.
- Journeys find elements by their accessibility text with the UiAutomator 2.4 `uiAutomator { onElement { } }`
  DSL, so production code needs no test tags.

## CI

- **`build.yml`** (push and PR): formatting, unit, UI and screenshot tests, lint, release build, and benchmark
  build. Superseded runs are cancelled; only the main branch writes the Gradle cache; reports and screenshot
  diffs are uploaded on failure.
- **`baseline-profile.yml`** (manual): generates the profile on an emulator and uploads it.
- **Dependabot**: weekly PRs for Gradle dependencies (Compose and Kotlin/KSP grouped) and GitHub Actions.

## Guidelines & sources

The architecture and code style follow these official guides and reference projects:

- **Architecture**
  - [Guide to app architecture](https://developer.android.com/topic/architecture)
  - [Architecture recommendations](https://developer.android.com/topic/architecture/recommendations)
  - Layers: [UI](https://developer.android.com/topic/architecture/ui-layer),
    [UI events](https://developer.android.com/topic/architecture/ui-layer/events) (events as state),
    [state holders](https://developer.android.com/topic/architecture/ui-layer/stateholders),
    [domain](https://developer.android.com/topic/architecture/domain-layer),
    [data](https://developer.android.com/topic/architecture/data-layer),
    [offline-first](https://developer.android.com/topic/architecture/data-layer/offline-first)
- **Modularization**
  - [Guide to Android app modularization](https://developer.android.com/topic/modularization)
  - [Common modularization patterns](https://developer.android.com/topic/modularization/patterns)
  - [Now in Android](https://github.com/android/nowinandroid), Google's reference app: the module
    layout, convention plugins and test doubles here are modelled on it
- **Compose**
  - [Architecting your Compose UI](https://developer.android.com/develop/ui/compose/architecture)
  - [State hoisting](https://developer.android.com/develop/ui/compose/state-hoisting)
  - [Stability](https://developer.android.com/develop/ui/compose/performance/stability)
  - [Compose API guidelines](https://github.com/androidx/androidx/blob/androidx-main/compose/docs/compose-api-guidelines.md)
  - [Compose rules](https://mrmans0n.github.io/compose-rules/), enforced by ktlint
- **Navigation & adaptive UI**
  - [Navigation 3](https://developer.android.com/guide/navigation/navigation-3)
  - [Adaptive layouts](https://developer.android.com/develop/ui/compose/layouts/adaptive)
  - [Window size classes](https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes)
- **Libraries & build**
  - [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
  - [WorkManager](https://developer.android.com/develop/background-work/background-tasks/persistent)
  - [Version catalogs](https://developer.android.com/build/migrate-to-catalogs)
- **Testing & style**
  - [Testing fundamentals](https://developer.android.com/training/testing/fundamentals)
  - [Test doubles](https://developer.android.com/training/testing/fundamentals/test-doubles) (fakes over mocks)
  - [Screenshot testing](https://developer.android.com/training/testing/ui-tests/screenshot), [Roborazzi](https://github.com/takahirom/roborazzi)
  - [Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/overview),
    [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
  - [Kotlin style guide](https://developer.android.com/kotlin/style-guide)

## Building

The Gradle daemon runs on JDK 21 (pinned in `gradle/gradle-daemon-jvm.properties`, auto-provisioned).

```bash
./gradlew assembleDebug        # build
./gradlew test                 # JVM + Robolectric unit tests
./gradlew verifyRoborazziDebug # screenshot tests (compare with references)
./gradlew recordRoborazziDebug # re-record reference screenshots
./gradlew :app:generateBaselineProfile                 # baseline profile (managed emulator)
./gradlew :benchmarks:connectedBenchmarkReleaseAndroidTest  # startup benchmark (connected device)
./gradlew spotlessApply        # format
./gradlew lint                 # Android Lint
./gradlew assembleRelease -PenableComposeCompilerReports=true   # Compose stability reports
```
