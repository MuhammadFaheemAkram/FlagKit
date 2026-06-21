# Feature Flags

## What is a feature flag?

A feature flag is a named runtime decision that separates shipping code from releasing behavior. The application contains both paths, and configuration selects which path or value to use.

Feature flags matter because they let teams reduce deployment risk, release gradually, disable problematic behavior without waiting for a store update, personalize experiences, and tune operational values independently from the app binary.

## Common use cases

- Release a redesigned screen to a small cohort.
- Keep unfinished code disabled in production.
- Disable a risky checkout path during an incident.
- Change page size, discount, copy, or theme without a new build.
- Enable an experience only for a country or app version.
- Run a controlled product experiment.

Flags are not a substitute for authorization. Security and entitlement checks must remain enforced by trusted systems.

## Supported types

| Type | Example | Accessor |
| --- | --- | --- |
| Boolean | `new_home_screen = true` | `isEnabled` |
| String | `home_theme = modern` | `getString` |
| Int | `feed_page_size = 30` | `getInt` |
| Double | `discount_percentage = 15.5` | `getDouble` |
| JSON | `home_config = {...}` | `getValue` |

JSON is stored as a string payload in `FeatureFlag`; FlagKit does not impose a JSON parser or schema on host applications in version 0.1.0.

## Safe evaluation

Every decision should have an application-owned fallback:

```kotlin
val pageSize = FlagKit.getInt(
    key = "feed_page_size",
    defaultValue = 20,
)
```

FlagKit returns the default for a missing key, wrong type, malformed value, failed targeting rule, or excluded rollout cohort. This makes behavior explicit in code review and safe during startup or network failure.

## Boolean rollout example

```kotlin
val checkoutEnabled = FlagKit.isEnabled(
    key = "new_checkout",
    userId = account.id,
    defaultValue = false,
)
```

The user ID is necessary when the flag has percentage rollout metadata. Use a stable, privacy-reviewed identifier; changing it changes cohort assignment.

## Contextual targeting example

```kotlin
val enabled = FlagKit.isEnabled(
    key = "pk_home_banner",
    context = EvaluationContext(
        userId = account.id,
        country = profile.countryCode,
        appVersion = BuildConfig.VERSION_NAME,
    ),
)
```

All configured rules must match. Missing required attributes return the caller default.

## Flag lifecycle

Each flag should have an owner, purpose, safe default, rollout plan, observability plan, and removal date. After a release becomes permanent, delete the obsolete branch and configuration. Long-lived forgotten flags create combinatorial test paths and make the application harder to reason about.

A healthy lifecycle is:

```text
propose → implement both paths → test disabled/enabled → gradual release
        → monitor → fully enable or roll back → remove flag and dead path
```

## Naming guidance

Use descriptive lowercase snake-case keys such as `new_checkout` or `feed_page_size`. Avoid embedding a temporary percentage or environment in the key. A key is an API contract between configuration and application code; renaming it without coordinating both sides behaves like deleting one flag and creating another.

## Operational cautions

- Test both default and configured paths.
- Never assume remote configuration is available at cold start.
- Avoid placing secrets in flag values; cached flags are local app data.
- Monitor impact before widening a rollout.
- Prefer kill switches with conservative defaults for risky functionality.
- Document interactions when multiple flags affect the same feature.

See [ROLLOUTS.md](ROLLOUTS.md), [TARGETING.md](TARGETING.md), and [CACHE_POLICY.md](CACHE_POLICY.md) for evaluation details.
