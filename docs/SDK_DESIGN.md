# SDK Design

## Design goals

FlagKit aims to provide a small, unsurprising Android API that is synchronous at the decision point, offline-first, observable, testable, and replaceable behind its public contract.

It is intentionally not a hosted control plane, analytics platform, production authentication system, or complete experimentation statistics engine. The backend and connectivity provider are fakes designed to make the Android SDK architecture visible.

## Public contract

Initialization and lifecycle:

```kotlin
FlagKit.initialize(context, config)
FlagKit.refresh()
FlagKit.clearCache()
FlagKit.shutdown()
```

Typed evaluation:

```kotlin
FlagKit.isEnabled("new_home_screen")
FlagKit.getString("home_theme", "classic")
FlagKit.getInt("feed_page_size", 20)
FlagKit.getDouble("discount_percentage", 0.0)
FlagKit.getValue("home_config")
```

Contextual Boolean evaluation:

```kotlin
FlagKit.isEnabled("new_checkout", userId = "user123")

FlagKit.isEnabled(
    key = "pk_home_banner",
    context = EvaluationContext(
        userId = "user123",
        country = "PK",
        appVersion = "2.1",
    ),
)
```

Observable state:

- `flags`
- `cacheStatus`
- `refreshState`
- `isOnline`
- `statistics`

All are read-only `StateFlow` values with a meaningful initial state.

## Configuration semantics

`FlagKitConfig` requires a non-blank API key, positive refresh and expiration durations, and a refresh interval no longer than cache expiration. The fake backend does not authenticate the key. `debugMode` is retained as a public configuration seam for future logging and diagnostic adapters; the sample dashboard is explicitly integrated by the host and does not depend on this switch.

## Defaults are part of the API

Caller defaults are required for non-Boolean typed accessors and optional for Boolean accessors. FlagKit returns the default when a flag is absent, has the wrong declared type, cannot be parsed, lacks targeting context, or excludes the user from its rollout.

This design keeps product behavior owned by application code. A remote configuration problem cannot invent a fallback policy or throw from a hot UI path.

## Synchronous evaluation, asynchronous hydration

Evaluation reads the latest in-memory map and returns immediately. Initialization begins observing Room and may start a refresh, but it does not block. Applications that need to distinguish “default before hydration” from a final evaluated value should observe `flags`, `cacheStatus`, or `refreshState` and render accordingly.

`refresh` and `clearCache` are also non-blocking. Their effects are reported through the public flows.

## Lifecycle and thread safety

Initialization and shutdown are synchronized. The current runtime and flag index are safely published, statistics use atomic `StateFlow.update`, and refreshes are serialized by a mutex. Accessors may be called from any thread, including the main thread, because they perform no blocking work.

Host applications should initialize from `Application.onCreate` before feature decisions are needed. Tests should call `shutdown` and delete the FlagKit database when isolation is required.

## Compatibility philosophy

- Public classes live under `api`, `model`, or the root SDK package.
- Internal implementation classes stay `internal`.
- New optional model fields should have defaults when source compatibility permits.
- Evaluation semantics and hashing behavior are compatibility contracts even when types do not change.
- Room schema changes require migrations and exported-schema tests.
- A future published artifact should add binary-compatibility validation before 1.0.

## Error handling

Expected remote, mapping, and storage refresh failures become `RefreshState.Failed`. Coroutine cancellation and fatal errors should not be converted into ordinary failures. A failed refresh leaves the previous database rows untouched.

Misuse is different from runtime failure: invalid configuration, blank context values, invalid rollout percentages, and incompatible targeting operators fail fast through model validation.

## Java interoperability

The facade exposes static-style methods through `@JvmStatic`, and public models are ordinary Kotlin data classes and enums. The current API is Kotlin-first: default arguments and `StateFlow` are most ergonomic from Kotlin. A production Java-focused release could add explicit overloads and listener adapters without changing evaluation internals.

## Future client API

A multi-instance `FlagKitClient` could support separate projects, test environments, or accounts while keeping the singleton as a default client. That evolution should preserve the same repository, evaluator, and observable-state boundaries.
