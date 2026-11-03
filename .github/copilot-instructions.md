# Code review instructions, Merel

When reviewing a pull request, apply the checks below in order of priority. Be direct and specific: cite the exact line and explain why it is a problem. If something is correct, say nothing about it.

---

## 1. Security and privacy: flag everything

- Any cryptographic code outside `core/security`, or any direct libsodium call elsewhere. Single exception: on the server, hashing the derived authentication secret with the JDK's SHA-256 (decision D12).
- Any custom cryptography: own primitive, mode, padding, KDF or random source.
- Any comparison of secrets or MACs that is not constant time: libsodium's functions in `core/security`, `MessageDigest.isEqual` on the server. Flag any `==`, `equals` or `contentEquals` on a secret.
- Any secret, key, password or recovery word held in a `String`, or not wiped after use when the API allows it.
- Any health data, key, password, token or recovery word reaching a log, an exception message, a notification, a test fixture or an analytics call.
- Any encrypted blob without a format version or without associated data binding it to its context.
- Any decryption or verification error that is caught and ignored, retried silently or skipped. Crypto must fail closed.
- Any network call outside `core/backup` and the server, or any weakening of TLS or certificate pinning.
- Any tracking, analytics or crash reporting SDK, Firebase, or Google Play Services outside the `play` variant's billing code.
- Any hardcoded secret, signing key or credential.
- Any sensitive screen without `FLAG_SECURE`, or any change that lets the database or keys into Android system backup.
- Any change to `core/security`, `core/backup` or a data format without a matching update to `docs/architecture-and-threat-model.md`, or a stated reason.

## 2. Correctness

- Does the change do what the title and description say, and nothing more? Flag missing scope and unrelated changes.
- Any expected failure thrown as an exception instead of returned as a result type; any exception caught and ignored.
- Any format change (backup, manifest, protocol) without a version bump and a test proving old versions still read.
- Any database migration without a test migrating from the previous version.
- Any `!!`, unchecked cast, `GlobalScope`, or `runBlocking` outside tests.
- Any screen missing its loading, empty or error state.

## 3. Architecture and conventions

- A screen accessing the database, the crypto or the network instead of going through `core/domain`.
- A `core` module depending on Android, iOS or a UI library.
- `server/` depending on `core/security`.
- A new dependency, or one not pinned to an exact version.
- A hardcoded color, dimension, duration, font or string instead of `MerelTheme` tokens and string resources.
- A UI element rebuilt instead of using a design system component.
- A group color used without its group or topic name.
- French copy using "tu", or Title Case microcopy.
- Wording that diagnoses, interprets clinically or recommends a treatment.
- Missing accessibility: content description, 48 dp touch target, contrast, font scaling.

## 4. Sobriety and performance

- An abstraction, interface or module with a single real user and no platform or testing reason.
- Code added in anticipation of a future need.
- An unbounded query, a full re-scan of Health Connect, or a dashboard reading raw history instead of aggregates.
- Commented-out code or dead code.

## 5. Maintainability

- A magic number that should be a named constant.
- A public declaration in `core` without explicit type or KDoc.
- A `TODO` comment: it should be an issue.
- An error message that is not actionable, or that contains user data.

---

## What not to flag

- Style preferences not covered above.
- Formatting handled by the linter.
- Anything correct that follows these rules.

The goal is signal, not volume. Two real findings are worth more than ten marginal ones. Security findings are never marginal.