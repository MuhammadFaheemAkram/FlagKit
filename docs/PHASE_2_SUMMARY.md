# Phase 2 Summary — Storage and Cache Layer

## Phase Goal

Give FlagKit a durable, reactive local source of truth that can survive process restarts and safely support the offline-first repository added in Phase 3. Define cache freshness independently from networking or public flag evaluation.

## What Was Implemented

- Added Room runtime, KSP code generation, schema export, coroutine, and Turbine test support.
- Added the `flags` Room table with typed source and flag metadata.
- Added DAO operations for save, update, read-all, read-by-key, observe, replace, and clear.
- Added a production database factory using the application context.
- Added entity/domain mapping at the persistence boundary.
- Added an internal cache abstraction and Room-backed implementation.
- Added `FRESH`, `STALE`, `EXPIRED`, and `EMPTY` cache policy evaluation.
- Added repository contracts for Phase 3's offline-first implementation.
- Added JVM cache-policy tests and emulator-backed Room/Flow tests.
- Exported and versioned the Room version-1 JSON schema.

## SDK Concepts Demonstrated

- Local storage is hidden behind a cache interface rather than exposed to the public SDK.
- The repository contract depends on domain models, not Room entities.
- Persistence mapping prevents database schema concerns from leaking across layers.
- Transactional full replacement avoids exposing a partially written remote configuration.
- Cache policy is deterministic because time is injected behind `TimeProvider`.
- Point-in-time status queries complement reactive streams when time changes without a database write.

## Android Concepts Demonstrated

- Room entities, DAO queries, `@Upsert`, transactions, and `RoomDatabase`.
- KSP annotation processing with AGP built-in Kotlin.
- Room schema export for future migration testing.
- Coroutines for non-blocking database access.
- Room observable queries exposed as Kotlin `Flow`.
- In-memory Room databases in Android instrumentation tests.
- Turbine assertions against database and cache emissions.

## Flag Evaluation Flow

Phase 2 builds the durable half of the future evaluation path:

```text
Room flags table
      │
      ▼
FlagDao observable query
      │
      ▼
RoomFlagCache maps entities to FeatureFlag
      │
      ├── flags Flow
      └── CachePolicy → cache status Flow
                            │
                            ▼
                Repository contract (Phase 3)
```

Public accessors are not hydrated from Room yet. Phase 3 will own that integration so there is one coherent repository path for startup cache loading, remote refresh, and fallback behavior.

## Important Files Added

- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/database/FlagEntity.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/database/FlagDao.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/database/FlagDatabase.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/cache/CachePolicy.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/cache/FlagCache.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/cache/RoomFlagCache.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/repository/FlagRepository.kt`
- `flagkit/schemas/bitfuse.flagkit.sdk.internal.database.FlagDatabase/1.json`
- `flagkit/src/test/java/bitfuse/flagkit/sdk/CachePolicyTest.kt`
- `flagkit/src/androidTest/java/bitfuse/flagkit/sdk/internal/database/FlagDaoTest.kt`
- `flagkit/src/androidTest/java/bitfuse/flagkit/sdk/internal/cache/RoomFlagCacheTest.kt`

## Important Classes Added

- `FlagEntity` — persisted representation of a feature flag.
- `FlagDao` — transactional and observable flag storage API.
- `FlagDatabase` — versioned Room database and factory.
- `CachePolicy` — pure freshness evaluator.
- `CacheStatus` — public freshness-state vocabulary.
- `FlagCache` — storage abstraction consumed by repositories.
- `RoomFlagCache` — Room-backed cache and mapping implementation.
- `FlagRepository` — contract for the Phase 3 data pipeline.
- `TimeProvider` — deterministic clock seam for cache behavior.

## Interview Notes

- Room entities should not become SDK domain models; separate models reduce migration coupling.
- `@Upsert` uses the primary key to make save and update idempotent.
- A transaction around clear-then-insert preserves atomic cache replacement.
- A conservative cache uses the oldest flag timestamp, preventing a mixed-age collection from being marked fresher than it really is.
- `STALE` and `EXPIRED` are different decisions: stale data may be served while refresh is recommended; expired data requires an explicit repository fallback policy.
- Cold Room flows are lifecycle-neutral and let the eventual SDK-owned scope decide collection lifetime.
- Exported schemas are essential for proving future database migrations preserve user data.

## Learning Checklist

- [x] Explain why Room was selected for structured flags.
- [x] Save and update a flag by primary key.
- [x] Observe database changes through `Flow`.
- [x] Replace the entire cache transactionally.
- [x] Clear and read the cache.
- [x] Distinguish fresh, stale, expired, and empty states.
- [x] Inject time for deterministic tests.
- [x] Run Room tests on an Android emulator.
- [x] Inspect the exported version-1 Room schema.
- [ ] Fetch and persist a remote configuration.
- [ ] Hydrate the public SDK facade from the repository.

## Future Improvements

- Implement `FlagRepository` with local-first startup and remote refresh in Phase 3.
- Add fake remote DTOs, network failure simulation, and refresh-state flows in Phase 3.
- Define whether expired data is served or replaced by caller defaults in the evaluation layer.
- Add schema migration tests when the database version changes.
- Add periodic status/refresh scheduling when automatic refresh is introduced.
- Add live cache state and database diagnostics to the Phase 5 dashboard.
