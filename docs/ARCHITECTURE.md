# FlagKit Architecture

## Purpose

FlagKit is an Android library, not an application. Its architecture keeps synchronous flag evaluation fast and safe while persistence, refresh, and observation happen asynchronously. The sample app is a consumer and debugging showcase; it is never a dependency of the SDK.

## Module boundaries

```text
repository
├── flagkit       reusable Android library
├── sample-app    Compose integration example
├── docs          design and learning documentation
└── .github       collaboration and CI configuration
```

Inside `flagkit`, the public surface is deliberately small:

```text
bitfuse.flagkit.sdk
├── FlagKit.kt        singleton facade
├── api               initialization configuration
├── model             immutable public values and states
└── internal          storage, networking, evaluation, and runtime details
```

Kotlin `internal` visibility prevents host applications from coupling to replaceable implementation classes.

## Runtime data flow

```text
FakeRemoteConfigApi
        │ fetch DTOs
        ▼
OfflineFirstFlagRepository
        │ validate + map + transactional replace
        ▼
RoomFlagCache ──► FlagDao ──► Room database
        │                         │
        └──────── Flow ◄──────────┘
                  │
                  ▼
             FlagKitRuntime
                  │ collect
                  ▼
       public StateFlow snapshots
                  │
                  ▼
       synchronous typed evaluator
                  │
                  ▼
            host application
```

Room is the source of truth. Remote responses are not published directly: they must first pass validation and replace the persisted configuration. Startup cache hydration and successful refreshes therefore use the same observable path.

## Initialization and ownership

`FlagKit.initialize` validates configuration, retains only `applicationContext`, builds the Room database and repository graph, creates an IO `CoroutineScope` with a `SupervisorJob`, and begins collecting repository state.

Initialization is replaceable: calling it again disposes the previous runtime before creating another. `shutdown` cancels automatic work, cancels the SDK scope, closes Room, and resets public snapshots. Host applications should initialize once from `Application` and call `shutdown` mainly in tests or controlled process lifecycles.

## Concurrency model

- Typed getters read an immutable in-memory index and do no disk or network IO.
- Room and remote work run in the SDK-owned IO scope.
- A repository `Mutex` serializes refresh transactions.
- A `SupervisorJob` prevents one child failure from cancelling unrelated observers.
- `StateFlow` provides a current snapshot to each observer.
- The automatic scheduler uses `collectLatest`, so an offline transition cancels its online interval loop.
- Runtime identity checks stop callbacks from a disposed instance updating a newly initialized facade.

## Refresh lifecycle

```text
startup / reconnect / interval / manual refresh
                    │
                    ▼
             publish Refreshing
                    │
          known offline? ── yes ──► Failed, keep cache
                    │ no
                    ▼
              fetch remote list
                    │
       error / duplicate / bad value ──► Failed, keep cache
                    │ valid
                    ▼
         map with one fetch timestamp
                    │
                    ▼
       transactionally replace Room rows
                    │
                    ▼
       publish Succeeded + Room emission
```

The fake connectivity signal is an optimization, not proof that a request will work. Repository failures are always treated as recoverable and never erase a known-good cache.

## Persistence model

Room schema version 2 contains:

- `flags`: key, serialized value, type, source, update time, and optional rollout percentage.
- `targeting_rules`: ordered predicates keyed by flag key and rule position.

Targeting rows reference their flag with cascade deletion. A migration from version 1 adds rollout metadata and the targeting table without deleting existing flags. Exported schema JSON is committed for migration verification.

## Evaluation pipeline

The public accessor finds a flag by key, verifies its declared type, parses the serialized value, evaluates targeting and rollout eligibility for Boolean flags, and returns either the configured value or the caller's explicit default.

Targeting uses AND semantics. Missing required context fails closed. Rollout assignment hashes `flagKey:userId` with SHA-256 and maps an unsigned prefix into 10,000 buckets. The algorithm is deterministic and independent of process state.

## Cache policy

The oldest flag timestamp represents the configuration's age. A cache is `FRESH` before the refresh interval, `STALE` before expiration, `EXPIRED` at or beyond expiration, and `EMPTY` when it contains no flags. The current learning implementation continues serving even expired cached values when offline; caller defaults remain the final safety boundary.

## Extension points

The primary production seams are intentionally interface-backed:

- Replace `FakeRemoteConfigApi` with a Retrofit or Ktor adapter.
- Replace `FakeNetworkMonitor` with a `ConnectivityManager` implementation.
- Add WorkManager scheduling for process-independent refresh.
- Add authenticated request headers, response signatures, and schema validation.
- Add a supported dependency-injection factory for integrator tests.

These changes belong inside `internal`; the public `FlagKit` API should remain stable.

## Architectural tradeoffs

- A singleton is familiar for SDK consumers but makes multiple independent environments impossible without a future client-instance API.
- Room adds artifact weight but provides durable, structured, transactional configuration and migration testing.
- An in-process scheduler honors short configured intervals but does not run after process death.
- String serialization keeps transport and persistence simple, while typed accessors enforce safety at evaluation time.
- The fake backend makes behavior deterministic for learning, but is not a secure production service.
