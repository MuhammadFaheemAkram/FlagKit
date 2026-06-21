# FlagKit

FlagKit is a production-inspired Android feature flag SDK built as a reusable library. It is a learning-focused implementation of the core ideas behind remote configuration platforms: typed flags, offline-first evaluation, deterministic rollouts, user targeting, observable state, and safe runtime controls.

The repository is being delivered in six verified phases. **Phase 3 is complete:** FlagKit now loads cached values from Room, refreshes from a replaceable fake remote API, evaluates typed flags, publishes runtime state with `StateFlow`, and retains cached behavior when refresh fails.

## Why feature flags?

Feature flags decouple deployment from release. They let teams ship dormant code, enable it gradually, run experiments, tune runtime values, and disable risky behavior without publishing another app build.

## Modules

- `flagkit` — reusable Android library and public SDK API.
- `sample-app` — Compose host application demonstrating integration.
- `docs` — architecture notes and phase-by-phase learning summaries.

The sample depends on `:flagkit`; the SDK never depends on the sample.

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
import dev.flagkit.sdk.FlagKit
import dev.flagkit.sdk.api.FlagKitConfig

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
```

Initialization starts cache observation immediately. If the cache is empty, stale, or expired, FlagKit also schedules a remote refresh. Typed accessors return caller defaults while no valid value is available, so startup and network failures remain safe.

## Public API

FlagKit exposes:

- `initialize(context, config)`
- `isEnabled(key, defaultValue)`
- `getString`, `getInt`, and `getDouble`
- `getValue(key)`
- `refresh()`, `clearCache()`, and `shutdown()` lifecycle operations
- `flags`, `cacheStatus`, and `refreshState` observable `StateFlow` values
- `FeatureFlag`, `FlagType`, `FlagSource`, and validated `FlagKitConfig` models

## Architecture direction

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

## Storage and cache policy

Room is the authoritative local flag store. The `flags` table keeps each flag's key, serialized value, type, source, and update timestamp. Upserts support individual changes, while transactional replacement prevents consumers from observing a partially refreshed configuration.

Cache age is evaluated from the oldest stored flag:

- `FRESH` — younger than the configured refresh interval.
- `STALE` — refresh is recommended, but cached values remain usable.
- `EXPIRED` — the configured expiration boundary has been reached.
- `EMPTY` — no cached configuration exists.

The repository exposes Room changes as `Flow`; the public facade publishes stable `StateFlow` snapshots for host applications.

## Remote refresh and offline behavior

`FakeRemoteConfigApi` returns Boolean, String, Int, Double, and JSON examples after an artificial delay. It implements a small `RemoteConfigApi` interface, so a Retrofit adapter can replace it without changing the repository or public SDK.

Refresh follows an atomic pipeline:

```text
fetch DTOs → validate keys → map and timestamp → replace Room cache → publish Flow update
```

If fetching, validation, or mapping fails, the cache is not replaced. Existing flags continue to drive runtime behavior and `refreshState` becomes `Failed`, including whether cached flags remain available. Expired cached values are still served offline in this phase; callers always retain their explicit defaults as the final fallback.

```kotlin
lifecycleScope.launch {
    FlagKit.refreshState.collect { state ->
        // Update diagnostics or react to refresh completion.
    }
}
```

## Build and test

```bash
./gradlew :flagkit:assembleDebug :flagkit:testDebugUnitTest
./gradlew :flagkit:connectedDebugAndroidTest
./gradlew :sample-app:assembleDebug :sample-app:testDebugUnitTest
```

## Roadmap

1. SDK foundation — complete
2. Persistent storage and cache policy — complete
3. Remote configuration and offline-first refresh — complete
4. Deterministic rollouts and targeting
5. Debug dashboard, network state, and management tools
6. Complete open-source documentation and CI

See [Phase 3 Summary](docs/PHASE_3_SUMMARY.md) for implementation and learning notes.

## License

An open-source license will be added with the Phase 6 repository-readiness work.
