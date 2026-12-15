# Security

Questrova is an educational app, not a trusted assessment platform or a general-purpose Python sandbox.

Report suspected vulnerabilities privately to the repository maintainer through GitHub private vulnerability reporting if enabled, or request a private contact channel. Do not post tokens, account data, exploit details or credentials in public issues.

## Deployment responsibilities

- Use your own Firebase project and register the package and signing certificate.
- Deploy and test owner-only Firestore rules for the intended database. Never assume repository rules are live.
- Restrict API keys to appropriate APIs and applications where supported. Do not embed Gemini or service-account secrets in Android builds.
- Review App Check in monitoring mode before enforcing it; validate debug and distributed builds.
- Configure usage alerts and billing controls. Budget alerts are not hard spending caps.
- Keep signing keys, credentials and personal configuration out of public Git history.
- Review dependency advisories and asset redistribution rights.

XP, challenge completion and quiz scores are client-reported and may be manipulated by the authenticated owner. Rules restrict account boundaries, not correctness of client-reported learning outcomes. Do not use these values as authoritative credentials.

The upstream project passed 256 JVM tests,
five Android instrumentation tests and six Firestore
emulator tests.

Questrova passed 256 selected JVM regression tests
and manual Firebase integration checks.

An OSV audit of 175 extracted debug runtime
dependency coordinates returned zero known matches
on December 16, 2026.

App Check enforcement, comprehensive security
testing and release signing remain unverified.