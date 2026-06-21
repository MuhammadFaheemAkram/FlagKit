# User Targeting

## Purpose

Targeting evaluates a flag against known user or application context. It supports controlled availability, compatibility gates, regional experiences, and personalization without baking those decisions directly into UI code.

Targeting is not authorization. A client-side rule and its cached configuration can be inspected or modified on a compromised device. Sensitive access control must be enforced by a trusted backend.

## Evaluation context

```kotlin
val context = EvaluationContext(
    userId = "customer125",
    country = "PK",
    appVersion = "2.3.1",
)
```

Context values are optional because each flag needs different attributes. Supplied values must be non-blank.

## Supported rules

| Attribute | Operator | Example | Behavior |
| --- | --- | --- | --- |
| `COUNTRY` | `EQUALS` | `PK` | Case-insensitive equality |
| `APP_VERSION` | `EQUALS` | `2.0` | Exact string equality |
| `APP_VERSION` | `VERSION_GREATER_THAN_OR_EQUAL` | `2.0` | Dotted numeric comparison |
| `USER_ID` | `EQUALS` | `customer125` | Case-sensitive equality |
| `USER_ID` | `ENDS_WITH` | `5` | Case-sensitive suffix match |

The model rejects invalid operator combinations such as version comparison on a country.

## Rule semantics

All rules attached to a flag use AND semantics:

```text
country = PK
AND appVersion >= 2.0
AND userId ends with 5
```

An empty rule list matches everyone. If rules exist but the evaluation context or a required attribute is missing, targeting fails closed and the accessor returns its caller default.

## Version comparison

FlagKit compares dotted numeric components rather than raw strings. Missing components behave like zero, so `2.0` equals `2.0.0`, and `10.0` is correctly greater than `2.0`.

This is deliberately narrower than full Semantic Versioning. Prerelease labels such as `2.0-beta` are not a supported production contract and should be normalized before use or added through a future semver-aware comparator.

## Public evaluation example

```kotlin
val showBanner = FlagKit.isEnabled(
    key = "pk_home_banner",
    context = EvaluationContext(
        country = profile.countryCode,
        appVersion = BuildConfig.VERSION_NAME,
    ),
    defaultValue = false,
)
```

If the flag also has rollout metadata, context must include a user ID and both targeting and rollout must pass.

## Persistence and offline behavior

Rules are stored in an ordered Room child table with a foreign key to their flag. Successful refreshes replace flags and rules in one transaction. Contextual decisions therefore continue working after process restart or while offline.

## Privacy and data quality

- Pass only attributes required for evaluation.
- Avoid raw sensitive personal data.
- Normalize country and version sources consistently.
- Use stable, documented user identifiers for rollout behavior.
- Treat missing or untrusted attributes conservatively.
- Do not log full evaluation context by default.

## Future rule model

A production system may add custom typed attributes, numeric comparisons, set membership, OR groups, ordered clauses, prerequisites, segment references, and evaluation reasons. Every addition needs explicit missing-value behavior, persistence representation, validation, and deterministic tests.
