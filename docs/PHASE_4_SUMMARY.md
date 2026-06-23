# Phase 4 Summary — Rollouts and Targeting

## Phase Goal

Add deterministic staged rollouts and context-aware Boolean evaluation without weakening FlagKit's offline guarantees. Persist all evaluation metadata so the same user receives the same decision after process restarts and remote failures.

## What Was Implemented

- Added SHA-256 percentage bucketing across 10,000 stable buckets.
- Added 0–100 integer rollout configuration and validation.
- Added `EvaluationContext` with user ID, country, and app version.
- Added public targeting attributes, operators, and rules.
- Added country equality, dotted numeric version comparison, and user-ID suffix evaluation.
- Added an evaluation engine that combines targeting and rollout eligibility.
- Added `isEnabled` overloads for user IDs and full evaluation contexts.
- Extended fake remote flags with a 25% rollout and three targeting examples.
- Upgraded Room from schema v1 to v2 with a data-preserving migration.
- Added an ordered one-to-many targeting-rule table and rollout column.
- Updated the repository mapper and cache to persist evaluation metadata offline.
- Updated the Compose sample and dashboard shell with rollout and targeting examples.
- Added distribution, determinism, targeting, migration, persistence, and public SDK tests.

## SDK Concepts Demonstrated

- Deterministic bucketing keeps a user in the same rollout cohort without server-side assignments.
- Including the flag key in the hash isolates cohorts between experiments.
- A 10,000-bucket space provides one-basis-point resolution while exposing simple integer percentages.
- Contextual evaluation fails closed when required attributes are missing.
- Targeting and rollout are independent constraints that must both pass.
- Persisting rule metadata is necessary for genuinely offline contextual evaluation.
- Strict model validation rejects incompatible attribute/operator combinations early.

## Android Concepts Demonstrated

- Room one-to-many relations with `@Relation` and transactional reads.
- Foreign keys, cascade deletion, composite primary keys, and indexed child columns.
- Manual Room migration with exported schema validation.
- Migration instrumentation testing that preserves existing rows.
- Compose integration with contextual SDK evaluation.
- JVM distribution testing for deterministic algorithms.

## Flag Evaluation Flow

```text
FlagKit.isEnabled(key, context, default)
                    │
                    ▼
          find Boolean flag snapshot
                    │
          missing / malformed ──────────► default
                    │
                    ▼
          evaluate every targeting rule
                    │
             no match / missing ────────► default
                    │
                    ▼
       rollout configured? ── no ───────► typed value
                    │ yes
                    ▼
       require userId + stable SHA-256 bucket
                    │
             outside cohort ─────────────► default
                    │
                    ▼
                typed value
```

Room stores the rollout percentage on the flag and ordered targeting rules in a child table, so this flow works with remote or cached data.

## Important Files Added

- `flagkit/src/main/java/bitfuse/flagkit/sdk/model/EvaluationContext.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/model/TargetingRule.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/rollout/PercentageRolloutEvaluator.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/targeting/TargetingEvaluator.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/targeting/AppVersionComparator.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/evaluation/FlagEvaluationEngine.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/database/TargetingRuleEntity.kt`
- `flagkit/src/main/java/bitfuse/flagkit/sdk/internal/database/FlagWithRules.kt`
- `flagkit/schemas/bitfuse.flagkit.sdk.internal.database.FlagDatabase/2.json`
- `flagkit/src/androidTest/java/bitfuse/flagkit/sdk/internal/database/FlagDatabaseMigrationTest.kt`

## Important Classes Added

- `PercentageRolloutEvaluator` — stable cohort assignment.
- `EvaluationContext` — public contextual input.
- `TargetingRule` — validated predicate model.
- `TargetAttribute` — country, app version, and user ID vocabulary.
- `TargetingOperator` — equality, version threshold, and suffix operators.
- `TargetingEvaluator` — AND-based rule matching.
- `AppVersionComparator` — dotted numeric version comparison.
- `FlagEvaluationEngine` — targeting and rollout coordinator.
- `TargetingRuleEntity` — durable ordered rule storage.
- `FlagWithRules` — Room relational read model.

## Interview Notes

- Do not use platform-dependent `hashCode()` for rollout assignment; define and test a stable hash algorithm.
- Hash both flag key and user ID so separate rollouts do not accidentally share identical cohorts.
- Percentage rollouts need boundary guarantees: 0% always excludes and 100% always includes.
- Distribution tests complement deterministic tests; they detect severe bucketing bias without asserting exact random-looking membership.
- Version strings should not be compared lexicographically because `10.0` would sort before `2.0` as text.
- Missing targeting context is usually safer as a non-match than as an implicit wildcard.
- A normalized child table is more migration-friendly and queryable than delimiter-encoded rules.
- Room migrations must preserve cached flags because losing them would break the offline-first promise during an app upgrade.

## Learning Checklist

- [x] Assign the same user to a stable rollout bucket.
- [x] Verify 10%, 25%, 50%, and 100% behavior.
- [x] Target users by country.
- [x] Compare dotted numeric app versions.
- [x] Target a user-ID suffix.
- [x] Combine multiple targeting rules with AND semantics.
- [x] Combine targeting and rollout requirements.
- [x] Persist and reload ordered targeting rules.
- [x] Migrate the Room database without deleting cached flags.
- [x] Evaluate contextual flags through the public SDK API.
- [ ] Add live rollout diagnostics and network state to the dashboard.

## Future Improvements

- Add custom string, number, and Boolean attributes to `EvaluationContext`.
- Add OR groups and rule precedence while preserving deterministic behavior.
- Support semantic-version prerelease identifiers when product requirements need them.
- Add weighted multivariate variants for experimentation.
- Add an anonymous stable device identifier policy with explicit privacy documentation.
- Surface bucket, matched rules, and evaluation reasons in the Phase 5 debug dashboard.
