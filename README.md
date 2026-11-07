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

## Architecture

The app follows the [official architecture guidance](https://developer.android.com/topic/architecture):
**UI → (Domain) → Data**, with unidirectional data flow.

- **Offline-first.** The database is the single source of truth. The UI only observes Room/DataStore
  flows; the network is used solely to refresh the local cache (on demand or via WorkManager).
- **Freshness policy.** A forecast is re-downloaded only when older than 30 minutes, unless forced
  (pull-to-refresh). `Clock` is injected so the policy is unit-testable.
- **Background sync.** WorkManager refreshes every saved city hourly (network-constrained, exponential
  backoff, max 3 attempts per run) and once at app start. `SyncManager.isSyncing` exposes progress to the UI.
- **Canonical units.** Network and database always use metric (°C, km/h). Conversion to the user's
  preferred units happens at the presentation edge via value classes (`Temperature`, `WindSpeed`).
- **Layered models.** Each layer owns its types: `Network*` DTOs → `*Entity` (Room) → domain models
  in `core:model`. Persisted settings (`UserPreferences`) are separate from the domain `UserData`,
  so renaming a domain enum can't corrupt stored data.
- **Testable seams.** Data sources are interfaces or take injected collaborators
  (`HttpClientEngine`, `DataStore`, `CoroutineDispatcher`), so tests swap in fakes without mocking frameworks.

## Modules

```
app                 Application, MainActivity, root navigation & theme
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
  ui                Domain-aware UI: weather condition icons/labels, unit formatting, CityItem
  testing           Test doubles (repositories, NetworkMonitor, SyncManager), MainDispatcherRule, test data
feature/
  search            City search & saved-city management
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
- **Text input** uses the state-based `TextField(TextFieldState)`; the ViewModel observes the text
  via `snapshotFlow` and debounces it.
- **Stability.** `compose_compiler_config.conf` marks `kotlin.collections.*` and `core:model` types as
  stable, so plain `List`s and domain models can be used in UI state without wrapper types.
- **Icons** are Material Symbols vector drawables (`BreezeIcons`), not `material-icons-extended`.
- **Previews.** `@PreviewThemes` / `@PreviewDevices` multi-previews, plus a `PreviewParameterProvider`
  that renders every UI state.

### Convention plugins

Each module's `build.gradle.kts` stays a few lines long — configuration lives in `build-logic`:

| Plugin                         | Applies                                                          |
|--------------------------------|------------------------------------------------------------------|
| `madai.android.application`    | AGP app, SDK levels, Java/Kotlin target, Spotless                |
| `madai.android.application.compose` | Compose compiler + BOM for the app                          |
| `madai.android.library`        | AGP library, resource prefix, test deps, Spotless                |
| `madai.android.library.compose`| Library + Compose                                                |
| `madai.android.feature`        | Library + Compose + Hilt + ViewModel + core UI/data deps         |
| `madai.android.room`           | Room + KSP, schema export to `schemas/`                          |
| `madai.hilt`                   | Hilt via KSP (`hilt-core` for JVM modules)                       |
| `madai.jvm.library`            | Pure Kotlin/JVM module                                           |

## Building

The Gradle daemon runs on JDK 21 (pinned in `gradle/gradle-daemon-jvm.properties`, auto-provisioned).

```bash
./gradlew assembleDebug        # build
./gradlew test                 # JVM + Robolectric unit tests
./gradlew spotlessApply        # format
./gradlew lint                 # Android Lint
./gradlew assembleRelease -PenableComposeCompilerReports=true   # Compose stability reports
```
