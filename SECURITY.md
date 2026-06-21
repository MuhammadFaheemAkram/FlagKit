# Security Policy

## Supported versions

FlagKit is currently a pre-1.0 learning SDK. Security fixes are applied to the latest code on `main`; older commits and unmaintained forks are not supported.

| Version | Supported |
| --- | --- |
| Latest `main` / latest release | Yes |
| Older versions | No |

## Reporting a vulnerability

Please use GitHub's private vulnerability reporting feature for this repository. Include the affected component, reproduction steps or a minimal project, impact, and any suggested mitigation. Do not disclose the issue publicly until maintainers have completed triage and coordinated a fix.

If private reporting is unavailable, contact the maintainers through the private contact method on the repository profile and ask for a secure reporting channel. Do not include exploit details in that first message.

You should receive an acknowledgement within seven days. Timing for validation and remediation depends on severity and reproducibility; maintainers will share status and coordinate disclosure whenever possible.

## Scope notes

The bundled backend and network monitor are fakes. The demo API key is not authenticated, the fake payload is not encrypted or signed, and the project is not a hosted feature-flag service. A production deployment must add authenticated transport, TLS, key rotation, response integrity controls, privacy review, and a real connectivity implementation.
