# Testing FlagKit

## Strategy

FlagKit uses a testing pyramid: pure behavior is verified on the JVM, Android persistence and the public runtime are verified on an emulator, and the sample dashboard is exercised through Compose semantics.

The suite favors deterministic seams: time, network state, remote APIs, coroutine dispatch, and in-memory caches are controllable in tests.

## JVM tests

Run:

```bash
./gradlew :flagkit:testDebugUnitTest
```

The JVM suite covers:

- configuration validation;
- fresh, stale, expired, and empty cache boundaries;
- typed parsing and caller defaults;
- targeting rules and version comparison;
- deterministic rollout boundaries and distribution;
- combined targeting and rollout eligibility;
- fake remote latency and failure;
- successful, failed, duplicate, and offline repository refreshes;
- automatic refresh scheduling and reconnection;
- network and statistics `StateFlow` behavior.

MockK isolates coroutine remote contracts. Turbine asserts ordered Flow emissions. `kotlinx-coroutines-test` controls virtual time for scheduler tests.

## SDK and Room instrumentation tests

With an emulator or device connected, run:

```bash
./gradlew :flagkit:connectedDebugAndroidTest
```

These tests verify:

- insert, update, read, observe, and clear DAO operations;
- Room cache mapping and targeting metadata persistence;
- migration from schema 1 to 2 without losing flags;
- public initialization and typed remote hydration;
- contextual evaluation through the full SDK;
- manual refresh and clear-cache state changes;
- public statistics and management actions.

Room tests use in-memory databases where appropriate. Migration tests use exported schemas and a real database file. Database executors are drained before close to avoid lifecycle races.

## Sample dashboard test

Run:

```bash
./gradlew :sample-app:connectedDebugAndroidTest
```

The Compose test initializes the real SDK, waits for fake remote hydration, verifies live diagnostics and enabled actions, clears the cache, and verifies the empty state. Stable semantics tags are used for SDK-specific nodes.

## Full local gate

```bash
./gradlew \
  :flagkit:lintDebug \
  :flagkit:assembleDebug \
  :flagkit:testDebugUnitTest \
  :flagkit:connectedDebugAndroidTest \
  :sample-app:lintDebug \
  :sample-app:assembleDebug \
  :sample-app:testDebugUnitTest \
  :sample-app:connectedDebugAndroidTest
```

The sample currently has no JVM-specific source tests, so its unit task may report `NO-SOURCE`; keeping it in the gate makes future additions automatic.

## CI

`.github/workflows/android-ci.yml` runs on pushes to `main` and pull requests. One job performs lint, builds, and JVM tests. A second job launches an API 35 emulator and runs both instrumentation suites. Gradle dependency caching is managed by the official Gradle action.

## Adding a feature safely

1. Test pure comparison or policy logic on the JVM.
2. Test repository state changes with fakes and Turbine.
3. Add Room tests for schema or transaction behavior.
4. Add a migration and migration test for every schema version change.
5. Add a public SDK integration test when behavior crosses the facade.
6. Add a Compose test only for sample UI behavior that represents the integration contract.

Avoid sleeps in tests. Prefer virtual time, controlled fake delays, or waiting on observable state with a bounded timeout.
