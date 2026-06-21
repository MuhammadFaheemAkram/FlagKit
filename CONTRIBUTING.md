# Contributing to FlagKit

Thanks for helping improve FlagKit. This project values focused changes, explicit SDK contracts, deterministic tests, and documentation that explains tradeoffs as clearly as the code.

## Before you start

- Read the [Code of Conduct](CODE_OF_CONDUCT.md).
- Search existing issues before opening a duplicate.
- Use an issue to discuss substantial public API, persistence, rollout, or targeting changes before implementation.
- Never include real API keys, customer data, or vulnerability details in a public issue.

## Development setup

You need Android Studio or the Android SDK, JDK 17 or newer, and an emulator on API 24 or newer. Clone the repository, let Gradle resolve dependencies, then run:

```bash
./gradlew :flagkit:assembleDebug :sample-app:assembleDebug
./gradlew :flagkit:testDebugUnitTest
```

Run the Android suites with an emulator connected:

```bash
./gradlew :flagkit:connectedDebugAndroidTest
./gradlew :sample-app:connectedDebugAndroidTest
```

## Making changes

1. Create a focused branch from `main`.
2. Preserve the dependency direction: `sample-app` may depend on `flagkit`; the SDK must never depend on the sample.
3. Keep implementation types under `internal` unless they are intentionally part of the consumer contract.
4. Add tests at the narrowest useful layer, then add an integration test when behavior crosses Room, coroutines, or the public facade.
5. Update README, KDoc, architecture docs, and changelog entries when behavior or public APIs change.
6. Export and test a Room migration whenever the schema version changes.

Use Conventional Commit-style messages where practical, for example:

```text
feat(targeting): add custom string attributes
fix(cache): preserve flags after malformed response
docs(readme): clarify initialization lifecycle
```

## Quality gate

Before opening a pull request, run:

```bash
./gradlew \
  :flagkit:lintDebug \
  :flagkit:assembleDebug \
  :flagkit:testDebugUnitTest \
  :sample-app:lintDebug \
  :sample-app:assembleDebug \
  :sample-app:testDebugUnitTest
```

If the change touches Android integration or UI, also run both connected test tasks.

## Pull requests

Keep pull requests small enough to review as one idea. Complete the pull request template, describe compatibility and migration risks, include screenshots for sample UI changes, and identify any intentionally deferred work. All CI checks must pass before merge.

By contributing, you agree that your contributions are licensed under the repository's [Apache License 2.0](LICENSE).
