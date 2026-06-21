# Cache Policy

## Why cache flags?

Mobile applications start with unreliable or absent connectivity. Persisting configuration lets FlagKit make decisions before a remote response, survive process restarts, and preserve known-good behavior when refresh fails.

Room is FlagKit's local source of truth. The public in-memory snapshot is hydrated from Room, not directly from the remote API.

## Cache states

FlagKit evaluates age from the oldest stored flag timestamp so a partially old configuration cannot appear newer than its least-recently-updated member.

| State | Condition | Meaning |
| --- | --- | --- |
| `EMPTY` | No flags | No persisted configuration |
| `FRESH` | Age is less than refresh interval | No startup refresh required |
| `STALE` | Age reached refresh interval but not expiration | Serve and recommend refresh |
| `EXPIRED` | Age reached expiration | Beyond desired lifetime |

If the device clock moves backward, negative age is coerced to zero.

For the default configuration, flags become stale after 60 minutes and expired after 24 hours. Configuration validation ensures the refresh interval cannot be longer than expiration.

## Offline fallback policy

The current implementation serves cached flags even when they are `EXPIRED`. This is an explicit availability-first choice for the learning SDK: a known prior configuration is usually safer than changing every decision because the device cannot connect.

The fallback chain is:

```text
valid cached configured value
            │ unavailable / invalid / ineligible
            ▼
caller-provided default
```

A production product may choose a stricter expired-cache policy for particular flags. That policy should be explicit, tested, and separated from mere freshness reporting.

## Refresh behavior

- Startup refreshes when the cache is `EMPTY`, `STALE`, or `EXPIRED`.
- Manual refresh is available through `FlagKit.refresh()`.
- Reconnection triggers a refresh when the cache is not fresh.
- Interval refresh runs while the SDK process is alive and network state is online.
- A known offline state fails without calling the remote API.
- Any failed refresh leaves existing Room rows untouched.

## Atomic replacement

The fake backend returns a full configuration snapshot. The repository checks duplicate keys and maps the entire payload before Room performs a transactional clear-and-insert. Observers do not receive a partially refreshed set.

Flags and their targeting rules are replaced together. A successful response with an empty list intentionally clears the cache; an exception or invalid payload does not.

## Clear-cache semantics

`FlagKit.clearCache()` is asynchronous and local-only. Room emits an empty list, public flags become empty, cache status becomes `EMPTY`, and typed accessors return caller defaults. Clearing does not immediately fetch remote configuration; call `refresh` separately if that is desired.

## Time and observation

Room flows emit when stored data changes. Time passing alone does not trigger a database emission, so `getCacheStatus` performs point-in-time evaluation when the scheduler makes a refresh decision. A future production monitor could publish time-driven status transitions if UI requires exact boundary updates without another event.

## WorkManager tradeoff

The current coroutine scheduler runs only while the process and SDK runtime are alive. WorkManager is the appropriate extension for process-independent background refresh, but periodic work has a platform minimum interval and operating-system scheduling is inexact. An adapter should preserve repository policy while documenting those constraints.
