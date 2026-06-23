# FlagKit

FlagKit is a production-inspired Android feature flag SDK built as a reusable library. It is a learning-focused implementation of the core ideas behind remote configuration platforms: typed flags, offline-first evaluation, deterministic rollouts, user targeting, observable state, and safe runtime controls.

The six-phase implementation is complete. FlagKit includes typed evaluation, Room persistence, fake remote configuration, deterministic rollouts, contextual targeting, network-aware refresh, live diagnostics, a Compose sample, comprehensive tests, and GitHub CI.

> **Project status:** architecture showcase / pre-1.0. The bundled backend, API key, and network monitor are fakes. See [Production gaps](#production-gaps) before adapting this project for a real service.

## Why feature flags?

Feature flags decouple deployment from release. They let teams ship dormant code, enable it gradually, run experiments, tune runtime values, and disable risky behavior without publishing another app build.

## Modules

- `flagkit` — reusable Android library and public SDK API.
- `sample-app` — Compose host application demonstrating integration.
- `docs` — architecture notes and phase-by-phase learning summaries.

The sample depends on `:flagkit`; the SDK never depends on the sample.

## Requirements

- Android API 24 or newer
- JDK 17 or newer for development
- Android SDK platform 36.1 to build this repository
- An Android device or emulator for Room, SDK, and Compose instrumentation tests

## Installation

During local development, add the library module to the host application:

```kotlin
dependencies {
    implementation(project(":flagkit"))
}
```

Artifact publication coordinates will be added to the roadmap after the SDK reaches a stable API.

## Quick start

Initialize once from the host application's `Application` or startup path:

```kotlin
import bitfuse.flagkit.sdk.FlagKit
import bitfuse.flagkit.sdk.api.FlagKitConfig
import bitfuse.flagkit.sdk.model.EvaluationContext

FlagKit.initialize(
    context = applicationContext,
    config = FlagKitConfig(
        apiKey = "demo_key",
        debugMode = true,
    ),
)

if (FlagKit.isEnabled("new_home_screen")) {
    // Show the new experience.
}

val pageSize = FlagKit.getInt("feed_page_size", defaultValue = 20)
val theme = FlagKit.getString("home_theme", defaultValue = "classic")
val discount = FlagKit.getDouble("discount_percentage", defaultValue = 0.0)

// Non-blocking. Observe refreshState for completion or failure.
FlagKit.refresh()

val checkoutEnabled = FlagKit.isEnabled(
    key = "new_checkout",
    userId = "user123",
)

val pkExperience = FlagKit.isEnabled(
    key = "pk_home_banner",
    context = EvaluationContext(
        userId = "user123",
        country = "PK",
        appVersion = "2.1",
    ),
)
```

Initialization starts cache observation immediately. If the cache is empty, stale, or expired, FlagKit also schedules a remote refresh. Typed accessors return caller defaults while no valid value is available, so startup and network failures remain safe.

## Public API

FlagKit exposes:

- `initialize(context, config)`
- `isEnabled(key, defaultValue)`
- `getString`, `getInt`, and `getDouble`
- `getValue(key)`
- `refresh()`, `clearCache()`, and `shutdown()` lifecycle operations
- `flags`, `cacheStatus`, `refreshState`, `isOnline`, and `statistics` observable
  `StateFlow` values
- `FeatureFlag`, `FlagType`, `FlagSource`, and validated `FlagKitConfig` models
- `EvaluationContext` and `TargetingRule` contextual evaluation models

## Feature types

| Type | Example | Accessor |
| --- | --- | --- |
| Boolean | `new_home_screen = true` | `isEnabled` |
| String | `home_theme = modern` | `getString` |
| Int | `feed_page_size = 30` | `getInt` |
| Double | `discount_percentage = 15.5` | `getDouble` |
| JSON | `home_config = {...}` | `getValue` |

JSON values are exposed as serialized `FeatureFlag` values so host applications can choose their own parser and schema.

## Architecture

```text
Host application
      │
      ▼
Public FlagKit API
      │
      ▼
Typed evaluation + offline-first repository
      │
      ├── Room cache (source of truth)
      └── Fake remote configuration API
```

The public API is kept separate from implementation details so storage and network components can evolve without forcing host applications to change.

See [Architecture](docs/ARCHITECTURE.md) for module boundaries, lifecycle, concurrency, persistence, refresh, evaluation, and extension points. [SDK Design](docs/SDK_DESIGN.md) documents the public contract and compatibility philosophy.

## Storage and cache policy

Room is the authoritative local flag store. The `flags` table keeps each flag's key, serialized value, type, source, and update timestamp. Upserts support individual changes, while transactional replacement prevents consumers from observing a partially refreshed configuration.

Cache age is evaluated from the oldest stored flag:

- `FRESH` — younger than the configured refresh interval.
- `STALE` — refresh is recommended, but cached values remain usable.
- `EXPIRED` — the configured expiration boundary has been reached.
- `EMPTY` — no cached configuration exists.

The repository exposes Room changes as `Flow`; the public facade publishes stable `StateFlow` snapshots for host applications.

## Percentage rollouts

Boolean flags can include a rollout percentage from 0 to 100. FlagKit hashes `flagKey:userId` with SHA-256 and maps the result into 10,000 buckets. Membership is deterministic: the same user and flag always produce the same result across sessions and devices, while including the flag key prevents unrelated experiments from sharing a cohort.

```kotlin
FlagKit.isEnabled(
    key = "new_checkout", // configured for a 25% rollout
    userId = "user123",
)
```

The same algorithm supports 10%, 25%, 50%, 100%, or any integer percentage. A user ID is required for rollout-constrained flags; without it, the caller's default is returned.

## User targeting

Targeting rules are combined with AND semantics. Missing context fails closed to the caller default.

Supported rules include:

- Country equality, case-insensitive (`Country = PK`).
- Dotted numeric app-version comparison (`AppVersion >= 2.0`).
- Case-sensitive user-ID suffix (`UserId suffix = 5`).

```kotlin
val context = EvaluationContext(
    userId = "customer125",
    country = "PK",
    appVersion = "2.3.1",
)

val enabled = FlagKit.isEnabled("targeted_experience", context)
```

When a flag has both targeting and rollout configuration, every targeting rule must match and the user must also fall inside the rollout cohort.

## Remote refresh and offline behavior

`FakeRemoteConfigApi` returns Boolean, String, Int, Double, and JSON examples after an artificial delay. It implements a small `RemoteConfigApi` interface, so a Retrofit adapter can replace it without changing the repository or public SDK.

Refresh follows an atomic pipeline:

```text
fetch DTOs → validate keys → map and timestamp → replace Room cache → publish Flow update
```

If fetching, validation, or mapping fails, the cache is not replaced. Existing flags continue to drive runtime behavior and `refreshState` becomes `Failed`, including whether cached flags remain available. Expired cached values are still served offline; callers always retain their explicit defaults as the final fallback.

```kotlin
lifecycleScope.launch {
    FlagKit.refreshState.collect { state ->
        // Update diagnostics or react to refresh completion.
    }
}
```

## Network-aware automatic refresh

FlagKit owns a `NetworkMonitor` abstraction and ships with a controllable fake implementation for this fake-backend project. The repository rejects remote work while offline without touching Room, and cached values remain available.

An in-process coroutine scheduler:

- refreshes on startup when the cache is not fresh;
- refreshes when connectivity returns;
- refreshes at `refreshIntervalMinutes` while online;
- cancels interval work while offline or after `shutdown()`.

WorkManager is intentionally deferred. Its periodic-work minimum is 15 minutes, while the SDK configuration accepts shorter intervals that are useful for testing and foreground sessions. A future production adapter can use WorkManager for process-independent refresh without changing the repository.

## Debug dashboard and statistics

The Compose sample includes a live dashboard showing:

- every flag's value, type, source, and update time;
- rollout percentages and targeting rules;
- cache, refresh, and network state;
- initialization time, last successful refresh, evaluations, refresh outcomes, and cache clears;
- refresh and clear-cache management actions.

Host applications can build their own diagnostics from the same public flows:

```kotlin
lifecycleScope.launch {
    FlagKit.statistics.collect { statistics ->
        logger.debug(
            "flags=${statistics.flagCount}, evaluations=${statistics.evaluationCount}",
        )
    }
}
```

## Build and test

```bash
./gradlew :flagkit:assembleDebug :flagkit:testDebugUnitTest
./gradlew :flagkit:connectedDebugAndroidTest
./gradlew :sample-app:assembleDebug :sample-app:testDebugUnitTest
./gradlew :sample-app:connectedDebugAndroidTest
```

CI runs lint, both builds, 42 JVM tests, 12 SDK/Room instrumentation tests, and the Compose dashboard test. See [Testing](docs/TESTING.md) for the test pyramid and full local quality gate.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [SDK design](docs/SDK_DESIGN.md)
- [Feature flags](docs/FEATURE_FLAGS.md)
- [Percentage rollouts](docs/ROLLOUTS.md)
- [User targeting](docs/TARGETING.md)
- [Cache policy](docs/CACHE_POLICY.md)
- [Testing](docs/TESTING.md)
- [Roadmap](docs/ROADMAP.md)
- Phase learning summaries: [1](docs/PHASE_1_SUMMARY.md), [2](docs/PHASE_2_SUMMARY.md), [3](docs/PHASE_3_SUMMARY.md), [4](docs/PHASE_4_SUMMARY.md), [5](docs/PHASE_5_SUMMARY.md), [6](docs/PHASE_6_SUMMARY.md)

## Production gaps

Before production use, replace the fake backend and network monitor, authenticate requests, enforce TLS and response integrity, define key rotation, review targeting identifiers for privacy, add process-independent scheduling if required, and publish a versioned artifact. `debugMode` is a reserved configuration seam; the current dashboard is explicitly integrated by the sample application.

## Roadmap

1. SDK foundation — complete
2. Persistent storage and cache policy — complete
3. Remote configuration and offline-first refresh — complete
4. Deterministic rollouts and targeting — complete
5. Debug dashboard, network state, and management tools — complete
6. Complete open-source documentation and CI — complete

See [Phase 6 Summary](docs/PHASE_6_SUMMARY.md) for the final repository-readiness work and [Roadmap](docs/ROADMAP.md) for future production capabilities.

## Contributing and security

Contributions are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) before opening a pull request. Report vulnerabilities privately as described in [SECURITY.md](SECURITY.md).

## License

FlagKit is available under the [Apache License 2.0](LICENSE).
