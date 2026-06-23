# Phase 5 Summary — Dashboard and SDK Management

## Phase Goal

Make FlagKit observable and manageable at runtime. Add network-aware refresh behavior, public SDK statistics, and a functional debug dashboard without compromising the Room-backed offline-first evaluation path.

## What Was Implemented

- Added a `NetworkMonitor` abstraction backed by a controllable `FakeNetworkMonitor`.
- Added a connectivity guard that prevents remote fetches while offline.
- Preserved cached flags and published a failed refresh state for offline refresh attempts.
- Added an in-process coroutine scheduler for startup, reconnection, and interval refreshes.
- Connected automatic refresh frequency to `FlagKitConfig.refreshIntervalMinutes`.
- Added public `isOnline` and `statistics` `StateFlow` diagnostics.
- Added counts for flags, evaluations, successful and failed refreshes, and cache clears.
- Added initialization and last-successful-refresh timestamps.
- Replaced the placeholder sample dashboard with a live Compose dashboard.
- Added refresh and clear-cache actions with state-aware button availability.
- Displayed every flag's value, type, source, timestamp, rollout, and targeting rules.
- Added JVM, Turbine, SDK instrumentation, Room, and Compose dashboard tests.
- Hardened Room instrumentation teardown so asynchronous transactions finish before close.

## SDK Concepts Demonstrated

- A network abstraction keeps connectivity policy independent from Android platform APIs.
- Offline-first refresh skips remote work while retaining Room as the source of truth.
- SDK diagnostics are immutable snapshots exposed through read-only `StateFlow`.
- Management actions remain non-blocking and publish their outcomes through observable state.
- Automatic refresh is lifecycle-owned and stops when the SDK shuts down.
- The refresh scheduler reacts to connectivity rather than polling while offline.
- Debug tooling consumes public SDK APIs, proving that host applications can build equivalent diagnostics.

## Android Concepts Demonstrated

- Coroutine supervision for long-lived SDK work.
- `collectLatest` cancellation when network state changes.
- `StateFlow` for connectivity, statistics, flags, cache, and refresh state.
- Compose state collection and recomposition from SDK flows.
- Compose semantics tags and instrumentation assertions.
- Turbine testing for network and state transitions.
- Room executor lifecycle coordination in instrumentation teardown.

## Flag Evaluation Flow

```text
Host calls a typed FlagKit accessor
                 │
                 ▼
       evaluation counter increments
                 │
                 ▼
      in-memory Room-backed snapshot
                 │
       targeting + rollout checks
                 │
                 ▼
       typed value or caller default

NetworkMonitor ──► AutoRefreshScheduler ──► Repository
       │                    │                    │
    offline          pause interval work       Room cache remains usable
    online           startup/reconnect/interval fetch
                                               │
                                               ▼
                                  flags + status + statistics flows
                                               │
                                               ▼
                                      Compose debug dashboard
```

Evaluation remains synchronous because it reads the latest in-memory snapshot. Network and persistence work stay asynchronous and cannot block the accessor call.

## Important Files Added

- `flagkit/src/main/java/bitfuse/flagkit/sdk/model/FlagKitStatistics.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/monitor/NetworkMonitor.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/monitor/FakeNetworkMonitor.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/scheduler/AutoRefreshScheduler.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/runtime/StatisticsTracker.kt`
- `sample-app/src/main/java/bitfuse/flagkit/sample/ui/DebugDashboard.kt`
- `sample-app/src/androidTest/java/bitfuse/flagkit/sample/ui/DebugDashboardTest.kt`
- `flagkit/src/test/java/bitfuse/flagkit/sdk/internal/monitor/FakeNetworkMonitorTest.kt`
- `flagkit/src/test/java/bitfuse/flagkit/sdk/internal/scheduler/AutoRefreshSchedulerTest.kt`
- `flagkit/src/test/java/bitfuse/flagkit/sdk/internal/runtime/StatisticsTrackerTest.kt`

## Important Classes Added

- `NetworkMonitor` — connectivity stream contract.
- `FakeNetworkMonitor` — deterministic fake connectivity source.
- `AutoRefreshScheduler` — online-only startup, reconnection, and interval orchestration.
- `FlagKitStatistics` — immutable public diagnostics snapshot.
- `StatisticsTracker` — internal atomic statistics publisher.
- `DebugDashboard` — Compose diagnostics and management surface.

## Interview Notes

- Connectivity should be an injected policy boundary, not a direct platform check scattered through repository code.
- A network callback only indicates likely connectivity; a production repository must still treat fetch failures as normal.
- `StateFlow` is a good diagnostics API because it always has a current value and supports both Compose and coroutine consumers.
- Refresh scheduling and refresh execution are separate concerns: the scheduler decides when, while the repository owns atomic fetch-and-cache behavior.
- `collectLatest` naturally cancels an online interval loop when connectivity changes.
- WorkManager is useful for process-independent refresh, but periodic work has platform constraints and should not silently change the SDK's configured semantics.
- Counters belong around the public API boundary when the requirement is SDK usage, rather than deep inside individual evaluators.
- Instrumentation tests must account for asynchronous database executors before closing an in-memory Room database.

## Learning Checklist

- [x] Expose network status as a flow.
- [x] Serve cached flags when offline.
- [x] Avoid remote calls during known offline periods.
- [x] Refresh when connectivity returns.
- [x] Refresh at the configured interval while online.
- [x] Stop automatic work during SDK shutdown.
- [x] Track SDK evaluations and management actions.
- [x] Display live flag and cache diagnostics in Compose.
- [x] Trigger refresh and cache clearing from the dashboard.
- [x] Test network, scheduler, statistics, repository, SDK, Room, and Compose behavior.
- [ ] Add a production Android connectivity implementation.

## Future Improvements

- Implement a `ConnectivityManager`-backed `NetworkMonitor`.
- Add a WorkManager adapter for process-independent background refresh.
- Expose structured evaluation reasons, matched rules, and rollout bucket values.
- Record refresh latency and last failure details.
- Add an opt-in diagnostic event listener for logging and observability platforms.
- Add dashboard filtering, sorting, search, and flag detail navigation.
- Make SDK dependencies injectable through a supported testing factory.
- Persist selected statistics if cross-process or cross-session metrics become a product requirement.
