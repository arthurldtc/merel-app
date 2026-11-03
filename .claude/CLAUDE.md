# Merel, instructions for Claude Code

Claude Code loads this file at the start of every session. It holds the rules for all development work in this repository. Keep it short: details live in `docs/`, and this file points to them.

---

## What this project is

Merel is a mobile health and wellbeing app built around one promise: nobody but the user can read their health data. Data stays on the device, encrypted. An optional paid backup is end-to-end encrypted; the server only ever stores ciphertext it cannot read. The code is open source (AGPL 3.0) so the promise can be verified.

Two things make the product: verifiable security and an interface on par with the big players. Features are deliberately simple. Engineering effort goes to rigour and to visual quality, never to complexity.

The project is solo-operated and pre-MVP. The human makes every architectural, product and security decision. The agent proposes and implements; it never decides.

Read before any work:
- `docs/architecture-and-threat-model.md`: what we protect, against whom, and how
- `docs/project-architecture.md`: modules, dependencies, tooling
- `docs/decision-register.md`: every structural technical choice and why
- `docs/design-system.md`: tokens, components, usage rules

---

## Non-negotiables

- **Never decide on behalf of the human.** Any change to architecture, a data format, a security mechanism, a dependency or a public interface is proposed first and implemented only after approval.
- **Never make assumptions.** If anything is uncertain (an API, a file, a format, the intent of a task), verify it in the code, the docs or the official documentation of the library. Ask only when no tool can answer. Acting on a guess is never acceptable.
- **Never write cryptography.** Only `core/security` may call libsodium. No custom primitive, mode, padding, KDF or random source anywhere.
- **Never weaken a security property**, even temporarily or for debugging: no disabled certificate pinning, no plaintext copy of data or keys, no relaxed check behind a flag.
- **Never put health data, keys, passwords, recovery words or tokens** in logs, exceptions, crash output, analytics, notifications on the lock screen, test fixtures committed with real data, or commit messages.
- **Never add a dependency** without asking first. Every dependency must be justified, pinned to an exact version and verified.
- **Never add tracking or Google services.** No analytics SDK, no crash reporting service, no Firebase, no Google Play Services outside the `play` variant's billing code.
- **Never make a network call** outside `core/backup` and the server. The app works fully offline and without an account.
- **Never modify** `design/tokens.json` or any generated file without explicit instruction. Never hardcode a color, dimension, duration or font: use `MerelTheme` and its components.
- **Never commit secrets** (signing keys, API keys, server credentials), not even in test code.

---

## Sobriety: the best ratio of code to value

- Write the least code that fully and correctly solves the problem.
- No abstraction without at least two real, present users. No interface with a single implementation, unless it is a platform boundary (`expect`/`actual`) or needed to test.
- No module, layer or pattern added in anticipation. Split a module only when it becomes hard to understand as a whole, or when another part needs a portion of it without the rest.
- Prefer the standard library and the platform over a dependency.
- Delete dead code; never comment it out.
- If a change grows beyond what the task needs, stop and say so.
- Every lot ends with the number of lines of code per module and one line on what could be removed.

---

## Architecture rules

```
core/
  data/       health types, encrypted database, Health Connect / HealthKit import, aggregates
  security/   keys, encryption (libsodium), recovery
  backup/     segments, versioned manifest, backup and restore
  protocol/   formats exchanged with the server; depends on nothing
  domain/     use cases; the only entry point for UIs
android/      single module, one package per feature
server/       single module (Ktor); never depends on core/security
design/       tokens.json and generated code
docs/         documentation and decision register
```

- UIs talk only to `core/domain`. A screen never touches the database, the crypto or the network directly.
- `core` modules never depend on Android, iOS or a UI library. Platform code goes through `expect`/`actual`.
- `core/protocol` stays backward compatible. Any format change (backup, manifest, protocol) bumps its own format version and keeps reading old versions, with a test proving it.
- Dependency injection uses Metro, added at the first real need. Variants (`play`, `fdroid`, `offline`) are Gradle product flavors: they differ by manifest, flavor-specific dependencies and the pieces the dependency graph assembles, nothing else.

---

## Kotlin conventions

- Explicit API mode in `core`: everything is `internal` unless it must be public; public declarations have explicit types and KDoc.
- No `!!`. No `lateinit` except where a framework requires it. No `Any` or unchecked casts.
- Data classes are immutable (`val`, read-only collections).
- Expected failures are values (sealed result types), not exceptions. Exceptions are for programming errors. Never catch and ignore.
- Structured concurrency only: no `GlobalScope`, no `runBlocking` outside tests and `main`. Dispatchers are injected, never hardcoded.
- Named constants for every meaningful number: `const val ARGON2_MEMORY_KIB = 65_536`, never a bare literal.
- No `TODO` in committed code: implement it or open an issue.
- Code, identifiers and comments in English.

## Security rules for code

- Secrets live in `ByteArray`, never in `String`, and are wiped after use when the API allows it.
- Compare secrets and MACs only in constant time: libsodium's functions in `core/security`; on the server, `MessageDigest.isEqual` from the JDK (decision D12). Never `==`, `equals` or `contentEquals` on secrets.
- The server's only cryptography is hashing the derived authentication secret with the JDK's SHA-256 (D12). Any other cryptography on the server needs approval and a decision register entry.
- Every encrypted blob carries a format version and uses authenticated encryption with associated data that binds it to its context (purpose, version, identifier).
- Crypto failures fail closed: a decryption or verification error stops the operation and is reported, never retried silently or skipped.
- Every crypto function is covered by official test vectors and by round-trip and tampering tests.
- Sensitive screens set `FLAG_SECURE`. The database and keys are excluded from Android system backup.
- When a change touches `core/security`, `core/backup` or a data format, update `docs/architecture-and-threat-model.md` in the same change, or state why it is not affected.

## Data rules

- Queries live in SQLDelight `.sq` files only. Every list query is bounded (time window or limit).
- Read Health Connect incrementally (change tokens); never re-scan everything on startup.
- Dashboards and trends read precomputed aggregates, never raw history.
- Every schema migration ships with a test that migrates a database from the previous version.

## Interface rules

Read `docs/design-system.md` before building any UI.
- Use `MerelTheme` and the documented components (Button, PrivacyIndicator, GroupMarker, MetricCard, BarChart, SegmentedControl, NavigationBar, OptionRow, TextField, RecoveryKey). Never rebuild one from scratch.
- A group color is never used alone: always with the group or topic name.
- Copy uses the formal "vous" in French and sentence case in both languages. Every string is a resource, in French and English.
- Wellbeing only: no wording that diagnoses, interprets clinically or recommends a treatment.
- Accessibility is required: content descriptions, 48 dp touch targets, TalkBack order, light and dark themes, font scaling up to 200 %.
- Every screen handles its loading, empty and error states.
- Every component has a Compose preview in light and dark.

---

## Self-review before every commit

- [ ] `./gradlew check` passes: build, tests, lint and static analysis with zero warnings
- [ ] Generated design files are in sync with `tokens.json`
- [ ] No health data, secret or key in any log, error message or test fixture
- [ ] No hardcoded color, dimension or string
- [ ] No new dependency, or the human approved it and it is pinned
- [ ] No unbounded query, no `!!`, no `TODO`
- [ ] Formats and migrations: backward compatibility tested
- [ ] Affected `docs/` updated in the same change, or none affected
- [ ] The diff contains nothing beyond what the task needs

---

## Git workflow

- Never commit to `main`. Work on `feature/<short-description>` (or `feature/issue-<n>-<short-description>` once issues exist).
- Never merge, rebase shared history or force-push without the human asking.
- Conventional Commits: `feat(scope): …`, `fix(scope): …`, `refactor`, `docs`, `test`, `chore`. Scopes: `data`, `security`, `backup`, `protocol`, `domain`, `android`, `server`, `design`, `docs`.
- The repository will be public: messages describe what changed and why, for the product. No internal context.
- AI assistance is assumed; the README does not mention it. A `Co-Authored-By` line is acceptable. Never include links to claude.ai sessions in commits, pull requests or release notes; remove any such link a tool adds.

---

## When uncertain

Stop, verify against the source of truth (the code, the docs, the library's official documentation), then ask if still unclear. For security, data formats and dependencies, always ask before implementing. A short question costs less than a wrong implementation.