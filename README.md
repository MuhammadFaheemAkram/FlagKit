# FlagKit

FlagKit is a production-inspired Android feature flag SDK built as a reusable library. It is a learning-focused implementation of the core ideas behind remote configuration platforms: typed flags, offline-first evaluation, deterministic rollouts, user targeting, observable state, and safe runtime controls.

The repository is being delivered in six verified phases. **Phase 2 is complete:** the independent SDK foundation now includes durable Room storage, observable cache access, cache freshness policy, and repository boundaries. Remote fetching and public API hydration remain reserved for Phase 3.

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
```

Until the repository is connected to the public facade in Phase 3, typed accessors safely return their supplied defaults. `refresh()` already belongs to the public contract but its remote behavior arrives in Phase 3.

## Public API foundation

Phase 1 exposes:

- `initialize(context, config)`
- `isEnabled(key, defaultValue)`
- `getString`, `getInt`, and `getDouble`
- `getValue(key)`
- `refresh()`, `clearCache()`, and `shutdown()` lifecycle operations
- `FeatureFlag`, `FlagType`, `FlagSource`, and validated `FlagKitConfig` models

## Architecture direction

```text
Host application
      │
      ▼
Public FlagKit API
      │
      ▼
Evaluation + repository (later phases)
      │
      ├── Local Room/DataStore cache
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

Both flags and cache status are exposed internally as cold `Flow` streams. The Phase 3 repository will connect these streams to SDK evaluation and add resilient remote refresh behavior.

## Build and test

```bash
./gradlew :flagkit:assembleDebug :flagkit:testDebugUnitTest
./gradlew :flagkit:connectedDebugAndroidTest
./gradlew :sample-app:assembleDebug :sample-app:testDebugUnitTest
```

## Roadmap

1. SDK foundation — complete
2. Persistent storage and cache policy — complete
3. Remote configuration and offline-first refresh
4. Deterministic rollouts and targeting
5. Debug dashboard, network state, and management tools
6. Complete open-source documentation and CI

See [Phase 2 Summary](docs/PHASE_2_SUMMARY.md) for implementation and learning notes.

## License

An open-source license will be added with the Phase 6 repository-readiness work.
