# Roadmap

FlagKit 0.1.0 is a complete architecture showcase with a fake backend. Future work is organized by capability rather than promised release date.

## Completed foundation

- [x] Reusable Android library and Compose sample.
- [x] Typed flags and safe caller defaults.
- [x] Room-backed offline persistence and schema migration.
- [x] Fake remote configuration and atomic refresh pipeline.
- [x] Deterministic percentage rollouts.
- [x] Country, version, and user-ID targeting.
- [x] Network-aware in-process refresh scheduling.
- [x] SDK statistics and debug dashboard.
- [x] JVM, Flow, Room, migration, SDK, and Compose tests.
- [x] Open-source policies, technical documentation, and CI.

## Production adapters

- [ ] Retrofit or Ktor remote API with authentication and timeouts.
- [ ] `ConnectivityManager`-backed network monitor.
- [ ] WorkManager-backed process-independent refresh.
- [ ] Response signing, integrity validation, and key rotation guidance.
- [ ] Dependency-injection hooks and a supported test client factory.

## Evaluation capabilities

- [ ] Custom typed attributes and reusable segments.
- [ ] OR groups, ordered clauses, prerequisites, and evaluation reasons.
- [ ] Semantic Versioning prerelease support.
- [ ] Multivariate and weighted variants.
- [ ] Consistent anonymous-device identifier policy.
- [ ] Exposure events and experimentation analytics contracts.

## Developer experience

- [ ] Maven Central publication with sources and documentation artifacts.
- [ ] Binary compatibility validation and API dumps.
- [ ] Dokka API reference.
- [ ] Dashboard search, filters, details, and bucket explanations.
- [ ] Structured logging and diagnostic event listeners.
- [ ] Java-friendly overloads and listener adapters.

## Reliability and security

- [ ] Retry with jittered exponential backoff and rate limiting.
- [ ] Configurable expired-cache policies.
- [ ] Refresh latency, error categories, and health telemetry.
- [ ] Payload size limits and JSON schema validation.
- [ ] Process and multi-process behavior tests.
- [ ] Dependency review, CodeQL, and signed release provenance.

## Design principles for roadmap work

New features should preserve synchronous non-blocking evaluation, deterministic decisions, explicit fallbacks, offline behavior, migration safety, and a small public API. Additions that weaken those guarantees need an explicit design proposal and compatibility plan.
