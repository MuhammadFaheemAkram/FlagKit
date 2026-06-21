# Changelog

All notable changes to FlagKit are documented here. The format is based on Keep a Changelog, and the project intends to follow Semantic Versioning once artifact publication begins.

## [Unreleased]

### Planned

- Maven publication and signed release automation.
- Production HTTP and Android connectivity adapters.
- Structured evaluation reasons and multivariate experiments.

## [0.1.0] - 2026-06-21

### Added

- Reusable Android library and Compose sample modules.
- Public initialization, lifecycle, typed accessor, refresh, and cache APIs.
- Boolean, String, Int, Double, and generic JSON-backed flag values.
- Room persistence, schema migration, reactive cache state, and atomic replacement.
- Fake remote configuration with latency and failure simulation.
- Offline-first refresh behavior with caller-owned defaults.
- Deterministic SHA-256 percentage rollouts over 10,000 buckets.
- Country, app-version, and user-ID suffix targeting.
- Network-aware startup, reconnection, and interval refresh scheduling.
- Public SDK statistics and live Compose debug dashboard.
- JVM, Turbine, Room, migration, SDK, and Compose instrumentation tests.
- Open-source governance, architecture documentation, and Android CI workflow.
