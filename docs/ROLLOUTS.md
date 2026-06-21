# Percentage Rollouts

## Why roll out gradually?

A percentage rollout limits exposure while a team observes crashes, latency, conversion, support signals, and unexpected interactions. A deployment can reach every device while the new behavior is released to 10%, then 25%, 50%, and 100% of eligible users.

## Stable hashing

FlagKit computes rollout membership locally:

```text
input = flagKey + ":" + userId
digest = SHA-256(input encoded as UTF-8)
prefix = first four digest bytes interpreted as unsigned
bucket = prefix modulo 10,000
included = bucket < percentage × 100
```

Ten thousand buckets provide one-basis-point internal resolution while the public model accepts integer percentages from 0 through 100.

The flag key is part of the input so two experiments do not automatically assign identical cohorts. UTF-8, SHA-256, unsigned byte handling, and bucket count are explicit compatibility details; changing any of them would reshuffle users.

## Deterministic behavior

The algorithm has no random state and needs no server-side assignment table. For the same flag key, user ID, percentage, and algorithm version, a user gets the same result after restarts and across devices.

```kotlin
FlagKit.isEnabled(
    key = "new_checkout",
    userId = "user123",
)
```

Use a stable user identifier. Session IDs, mutable profile fields, and values that differ across devices cause users to move between cohorts. Identifier use should be covered by the host application's privacy policy.

## Boundaries

- 0% always excludes.
- 100% always includes.
- A rollout-constrained Boolean flag without a user ID fails closed to the caller default.
- Invalid percentages are rejected when the model is created.

Increasing a percentage preserves the previously included prefix of buckets. Decreasing it removes the highest included buckets first. This monotonic behavior supports staged deployment without reshuffling users already in the lower cohort.

## Combining rollout and targeting

When a flag has targeting rules and a rollout percentage, both constraints must pass:

```text
all targeting rules match
          AND
user bucket is inside rollout
          │
          ▼
 return configured Boolean value
```

A “25% rollout for PK users” therefore means 25% of users who also satisfy the PK rule, assuming identifiers are reasonably distributed.

## Safe deployment sequence

1. Ship both application paths with a safe default.
2. Verify internal or tightly targeted users.
3. Enable a small percentage.
4. Observe product and reliability metrics.
5. Increase gradually when evidence supports it.
6. Roll back by lowering the percentage or disabling the value.
7. At 100% and after a stabilization period, remove the flag and old path.

FlagKit demonstrates cohort selection but does not collect experiment outcomes. A production experimentation system must define exposure logging, analysis units, guardrail metrics, and statistical methods separately.

## Testing

The rollout suite verifies exact determinism, 0% and 100% boundaries, representative 10%, 25%, and 50% distribution, separation between flag keys, and evaluation behavior when context is missing.
