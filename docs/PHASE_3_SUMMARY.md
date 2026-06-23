# Phase 3 Summary — Remote Configuration Pipeline

## Phase Goal

Connect FlagKit's public API to a complete offline-first data path: emit persisted flags first, refresh from a replaceable remote source, write valid responses atomically, evaluate typed values safely, and retain cache behavior when the network fails.

## What Was Implemented

- Added `RemoteConfigApi`, transport DTOs, and a replaceable fake implementation.
- Added representative Boolean, String, Int, Double, and JSON remote flags.
- Added configurable artificial delay and error simulation to the fake API.
- Implemented the offline-first repository with serialized refresh operations.
- Added atomic remote-to-Room replacement and duplicate-key validation.
- Added observable idle, refreshing, succeeded, and failed refresh states.
- Connected initialization to Room observation and freshness-aware bootstrap refresh.
- Connected manual refresh, clear cache, and shutdown to an SDK-owned coroutine runtime.
- Added strict typed evaluation with safe defaults for missing, malformed, or mismatched flags.
- Exposed flags, cache status, and refresh status as public `StateFlow` values.
- Updated the Compose sample to display live SDK values and pipeline diagnostics.
- Added repository, fake API, evaluator, Flow, and full public SDK tests.

## SDK Concepts Demonstrated

- Offline-first means local state is observable independently of remote availability.
- The database is the source of truth; successful remote results flow through Room before evaluation.
- A transport interface makes the fake backend replaceable without changing consumers.
- Full payload validation occurs before transactional cache replacement.
- SDK-owned structured concurrency isolates work with a supervisor and supports shutdown.
- Public synchronous accessors read an immutable snapshot instead of blocking on disk or network.
- Observable refresh state gives asynchronous operations a developer-friendly completion channel.

## Android Concepts Demonstrated

- Coroutine scopes, `SupervisorJob`, cancellation, mutexes, and IO dispatching.
- Cold Room `Flow` collection bridged into public hot `StateFlow` values.
- Application-context database ownership and explicit runtime cleanup.
- Compose `collectAsState` integration with an SDK-owned stream.
- Emulator-backed SDK integration tests across Room, coroutines, and public APIs.
- MockK coroutine stubbing for remote success and failure behavior.

## Flag Evaluation Flow

```text
SDK initialization
      │
      ├── observe Room immediately ───────────────┐
      │                                           │
      └── cache not fresh → fetch fake remote     │
                              │                   │
                              ▼                   │
                    validate + map DTOs           │
                              │                   │
                              ▼                   │
                    transactional Room replace ───┘
                                                  │
                                                  ▼
                                      public StateFlow snapshot
                                                  │
                                                  ▼
                                      strict typed evaluator
                                         │                 │
                                    valid value       caller default
```

On remote failure the replace step is skipped, so Room continues emitting the previously cached configuration.

## Important Files Added

- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/network/RemoteConfigApi.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/network/FakeRemoteConfigApi.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/network/FlagDto.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/repository/OfflineFirstFlagRepository.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/evaluation/FlagEvaluator.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/runtime/FlagKitRuntime.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/model/RefreshState.kt`
- `flagkit/src/test/java/bitfuse/flagkit/sdk/internal/repository/OfflineFirstFlagRepositoryTest.kt`
- `flagkit/src/test/java/bitfuse/flagkit/sdk/internal/evaluation/FlagEvaluatorTest.kt`
- `flagkit/src/androidTest/java/bitfuse/flagkit/sdk/FlagKitTest.kt`

## Important Classes Added

- `RemoteConfigApi` — backend-agnostic fetch contract.
- `FakeRemoteConfigApi` — deterministic learning backend with failure simulation.
- `FlagDto` — remote transport representation.
- `OfflineFirstFlagRepository` — cache-first refresh coordinator.
- `FlagEvaluator` — strict typed-value parser and fallback boundary.
- `FlagKitRuntime` — SDK coroutine, repository, and database lifecycle owner.
- `RefreshState` — public asynchronous refresh diagnostics.

## Interview Notes

- A remote response should be validated completely before replacing a known-good cache.
- Catch expected exceptions but allow coroutine cancellation and fatal JVM errors to propagate.
- Room remains the single source of truth so refresh and restart behavior follow the same path.
- A mutex prevents overlapping refreshes from racing writes or publishing misleading state.
- Synchronous getters should never perform disk or network IO; they read the latest snapshot.
- Type metadata must be checked before parsing so a String value like `"30"` is not silently treated as an Int flag.
- `StateFlow` is appropriate for SDK state because every new collector immediately receives the latest snapshot.
- Refresh completion and Room invalidation are asynchronous streams; consumers should react to state guarantees rather than assume cross-stream ordering.

## Learning Checklist

- [x] Fetch flags from a fake remote source.
- [x] Simulate remote latency and failure.
- [x] Serve cached flags before remote completion.
- [x] Preserve cached flags after remote failure.
- [x] Replace the cache only after payload validation.
- [x] Evaluate Boolean, String, Int, Double, and generic values.
- [x] Fall back for missing, malformed, and mismatched values.
- [x] Observe flags, cache freshness, and refresh state.
- [x] Trigger manual and initialization refreshes.
- [x] Clear cache and shut down SDK resources.
- [x] Run the public SDK pipeline on an emulator.
- [ ] Evaluate percentage rollouts and user targeting.

## Future Improvements

- Add deterministic rollout bucketing and targeting rules in Phase 4.
- Replace the fake API with a Retrofit adapter in a production integration.
- Add network reachability awareness and explicit online/offline diagnostics in Phase 5.
- Add scheduled refresh using WorkManager when background freshness is required.
- Add richer refresh metadata, SDK statistics, and dashboard controls in Phase 5.
- Define production JSON serialization and schema validation for JSON flag payloads.
