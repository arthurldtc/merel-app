# Project architecture

One repository, one language (Kotlin) from the app to the server, and a strict separation between a shared core, tested and audited once, and native user interfaces per platform. The security design is described in `architecture-and-threat-model.md`.

## Guiding principle: sobriety

We aim for the best ratio between amount of code and value delivered. No module, tool or dependency is added without a concrete, present problem to solve; we split when it becomes necessary, never in anticipation. The effort saved goes into the quality of the interface.

## Structural decisions

| Topic | Decision |
| --- | --- |
| Repository | Single monorepo |
| Mobile approach | Kotlin Multiplatform: shared core, native UIs (Jetpack Compose on Android, SwiftUI on iOS) |
| Server | Kotlin with Ktor; PostgreSQL, S3-compatible object storage, HDS-certified host in the EU |
| Local database | SQLDelight with SQLCipher |
| Cryptography | libsodium |
| Dependency injection | Metro |
| Code hosting and continuous integration | GitHub with GitHub Actions |
| Licence | AGPL 3.0 for the whole repository |
| Android build variants | `play`, `fdroid`, `offline` (Gradle product flavors) |
| Minimum Android version | Android 9 (API 28), the minimum required by Health Connect |

## Repository layout

```
merel/
├── core/                 Shared Kotlin Multiplatform core
│   ├── data/             Model, encrypted database, Health Connect / HealthKit import, aggregates
│   ├── security/         Keys, encryption (libsodium), recovery
│   ├── backup/           Backup and restore
│   ├── protocol/         Formats exchanged with the server (shared with server/)
│   └── domain/           Use cases, the entry point for UIs
├── android/              Android app: one module, one package per feature
├── ios/                  iOS app, later
├── server/               Backup server: one module
├── design/               tokens.json, assets and generated code (Compose, CSS, Swift)
├── web/                  Website
├── docs/                 Documentation and decision register
├── buildSrc/             Shared build settings, conventions, token generator and build checks
├── config/               Static analysis configuration (detekt)
└── gradle/               Gradle wrapper and version catalog (every version pinned)
```

## Modules and dependencies

```
android/   ios/ (later)                       server/
     \       /                                   │
    core/domain                                  │
         │                                       │
    core/backup                                  │
         │                                       │
    core/data                                    │
         │                                       │
  core/security          core/protocol <─────────┘
```

Each module depends only on modules in the layers below it:

| Module | Depends on |
| --- | --- |
| `core/protocol` | Nothing |
| `core/security` | Nothing |
| `core/data` | `core/security` |
| `core/backup` | `core/data`, `core/security`, `core/protocol` |
| `core/domain` | `core/data`, `core/security`, `core/backup`, `core/protocol` |
| `android/`, `ios/` | `core/domain` only |
| `server/` | `core/protocol` only |

UIs only talk to `core/domain`. The server only shares `core/protocol`, never the cryptography.

## Shared core

The core holds all logic that touches data and security; UIs only display and forward actions. It starts with five small modules, one of them tiny and dedicated to exchange formats: this guarantees the server never embeds the cryptography. Absolute rule: common code never depends on a platform, and no core module depends on a UI library. Platform source sets (`androidMain`, later `iosMain`) may use the platform SDK, for example the Keystore or Health Connect.

| Module | Responsibility | Specific rule |
| --- | --- | --- |
| `data` | Health types, encrypted database, Health Connect import (HealthKit later), precomputed aggregates | Incremental reads only; every migration tested against a database from the previous version |
| `security` | Master key, encryption, Argon2id, recovery key, passkey | The only module allowed to call libsodium; depends on nothing; official test vectors; no secret leaves it in plaintext |
| `backup` | Segments, versioned manifest, upload and restore | Rejects any manifest whose version went backwards |
| `protocol` | Server request and response formats | Shared with the server; depends on nothing; every change is backward compatible |
| `domain` | Use cases: dashboard, trends, export, manual entry | The single entry point from UIs into the core |

**Splitting rule:** a module is split only when it becomes hard to understand as a whole, or when another part needs a portion of it without the rest. Platform-specific parts (Keystore, Health Connect, HealthKit) are declared in common code and implemented per platform with the standard Kotlin Multiplatform `expect`/`actual` mechanism.

## Android app

The Android app is a single module, organised in one package per feature following the design system navigation (Today, Topics, Settings, plus Backup and First launch). Splitting into separate modules will only be justified if build times or team size require it.

**Layers:**

- **Screens:** one package per feature; a feature never calls another directly, they communicate through navigation.
- **Theme:** token values generated from `design/tokens.json`; `MerelTheme` (package `eu.merel.ui.theme`), its mapping to the Material 3 `ColorScheme` and the design system components are written by hand on top of them. No screen defines its own color or size.
- **Assembly:** entry point, navigation and the dependency graph. Variants are Gradle product flavors: each can change the manifest (the `offline` flavor has no internet permission) and its own dependencies (billing only in `play`), and the graph wires the right pieces for each.

**Build variants:**

| Variant | Distribution | Network | Backup | Payment |
| --- | --- | --- | --- | --- |
| `play` | Play Store | Yes | Yes | Play Store billing |
| `fdroid` | F-Droid | Yes | Yes | Payment outside the store, method to be defined |
| `offline` | F-Droid | No internet permission | No | None |

**Points of attention:**

- No dependency on Google services in code shared by the variants: Play Store billing is isolated in the `play` variant only.
- Health data never appears in logs, including in debug builds.
- System widgets and shortcuts are planned from the start, so the app can serve as the default health app of a system.

## Backup server

The server stays deliberately small: it authenticates, enforces quotas, stores encrypted blocks and knows the subscription status. It never depends on `core/security`: it has nothing to decrypt.

- **Technology:** Kotlin with Ktor, which reuses `core/protocol` and keeps a single language.
- **Data:** PostgreSQL for accounts and quotas; S3-compatible object storage for encrypted segments and encrypted copies of the master key.
- **Deployment:** containers with an HDS-certified host in the EU, with no dependency on a host's proprietary service, so the host can be changed without rewriting anything.
- **Environments:** local development, staging and production strictly separated; no real data in staging.
- **Logging:** never any request content; IP addresses kept for the period set after legal review.
- **Self-hosting:** since the server is AGPL, advanced users can host their own.

## Design token pipeline

`design/tokens.json` is the single source of visual truth: no color, size or duration is written anywhere else in the code.

1. A design change is made only in `tokens.json`.
2. `./gradlew generateDesignTokens` produces the token values for Compose (colors, dimensions in dp, type sizes in sp, durations, easings, radii, shape parameters) in `design/generated/compose/`, and the `bg` color as Android resources in `design/generated/android-res/` for the window theme, so launch never flashes another color. CSS output for `web/` and the iOS export are added only when those targets exist.
3. Generated files are committed but never edited by hand.
4. `./gradlew check`, and therefore continuous integration, regenerates everything in memory and fails if the result differs from what is committed: the interface can never drift from the design system.
5. A static analysis rule flags any color or dimension hardcoded outside the theme package: importing `Color`, `dp`, `sp` or `em` is only allowed in `eu.merel.ui.theme`.

**Fonts:** system font for the interface; Atkinson Hyperlegible Next embedded for figures and titles (`android/src/main/assets/fonts/`, with its licence).

## Quality, continuous integration and reproducible builds

Every change goes through the same automated checks before it is merged. Engineering rigour has to be enforced by tooling, not only intended.

| Check | What it verifies | Blocking |
| --- | --- | --- |
| Core tests | Business logic, database migrations, backup format | Yes |
| Cryptographic test vectors | Results identical to published reference values | Yes |
| End-to-end backup test | Full backup then restore, identical data; on an emulator, before each release | Yes |
| Static analysis and formatting | Style, common errors, hardcoded design values | Yes |
| Dependency verification | Library checksums match the pinned list | Yes |
| Token sync | Generated files identical to `tokens.json` | Yes |
| Reproducible build | Two independent builds produce an identical file | Yes, for every published release |
| Software bill of materials (SBOM) | Published inventory of dependencies | No, published with each release |
| Health data in logs | No sensitive data in any log output | Yes |

**How the checks are enforced:** `./gradlew check` runs all of them, locally and in CI.

- **Compiler:** every Kotlin warning is an error; explicit API mode in `core`.
- **Static analysis and formatting:** detekt with its ktlint rules (decision D13), configured in `config/detekt/detekt.yml`. It runs with type resolution on library code and on the app's debug variants, and analyses the build logic in `buildSrc`. It enforces the licence header, no `!!`, no `TODO`, no magic numbers, no `GlobalScope` or `runBlocking`, no `lateinit`, and no logging API at all (`println`, `android.util.Log`, `java.util.logging`), so health data cannot reach a log. Generated code follows the same rules.
- **Android Lint:** every warning is an error, in the app and in the core modules.
- **Manifest privacy:** every variant's merged manifest keeps app data out of system backup and device transfer, and the `offline` variant has no internet permission.
- **Dependency verification:** `gradle/verification-metadata.xml` holds the SHA-256 of every artifact the build downloads, plugins included; any other file stops the build.
- **Gradle deprecations:** they fail the build (`org.gradle.warning.mode=fail`). This may only be relaxed temporarily, when a deprecation inside the Android Gradle plugin or Kotlin blocks an upgrade, with the reason in the commit and an issue to restore it.

**Where checks run:** GitHub Actions (`.github/workflows/ci.yml`) runs `./gradlew check` on every pull request and every push to `main`, with every action pinned to a commit; the emulator tests run before each release; F-Droid rebuilds every published release itself. Dependabot proposes updates to the actions and the Gradle dependencies as pull requests; a Gradle update also needs its new checksums verified and committed. No dedicated CI server as long as this is enough.

**Handling a Dependabot pull request:**

- GitHub Actions update: check that the new commit SHA is the one of the announced release tag, then review as usual.
- Gradle update: its CI run fails until the checksums are updated. On the Dependabot branch:
  1. Read the release notes of the update.
  2. Run `./gradlew --write-verification-metadata sha256 check assemble`.
  3. Read the diff of `gradle/verification-metadata.xml`: only the updated library and its new dependencies may change. A changed checksum for a version already listed means the file differs from the one verified before: stop and investigate.
  4. If the Android Gradle plugin changed, add the `aapt2` checksums for the other systems by hand: Gradle only records the artifact of the current system. Download them from Google's Maven repository and compare their SHA-1 with the published one.
  5. Commit the file on the branch and let CI run.

**Build JDK:** JDK 25, JetBrains Runtime (the one bundled with Android Studio), on every machine. It is pinned in `gradle/gradle-daemon-jvm.properties`, which Gradle and Android Studio both enforce, and continuous integration installs the same major version and vendor. Different JDKs locally and in CI would undermine reproducible builds.

**Device test checklist, before version 1:**

- [ ] Android 16 QPR2 and higher: no app data leaves through cross-platform transfer to iOS.

**Release checklist:**

- [ ] Install the Android NDK at a pinned version, so release builds strip native libraries instead of packaging them as they are.

**Working rules:** no merge without review; any change to `core/security` or `core/backup` requires a dedicated, careful review and updates the threat model document when needed.

## Conventions

- **Package naming:** `eu.merel.*`, consistent with `eu.merel.ui.theme` already used by the design system. Application ID: `eu.merel.health`.
- **Licence:** AGPL 3.0 for the whole repository. Every Kotlin and Gradle file starts with the SPDX header `AGPL-3.0-only`, checked by static analysis; the `LICENSE` file at the root covers every other file. The Merel name and logo are not covered by the licence and remain protected (see `TRADEMARKS.md`).
- **Versions:** semantic versioning; the backup format carries its own version, independent of the app version.
- **Commit messages:** Conventional Commits (type, scope, description), which allows generating release notes.
- **Architecture decisions:** each structural choice is recorded in `docs/decision-register.md`, with the options compared and the reasons.
- **Language:** code, comments and technical documentation in English; user interface in French and English from version 1.

## Next steps

Before building the product, a two-to-three-week technical prototype must resolve the uncertainties that could challenge this architecture:

- [ ] SQLDelight with SQLCipher in the shared core: effective encryption and performance on an entry-level device.
- [ ] libsodium binding for Kotlin Multiplatform: maturity, maintenance, compatibility with reproducible builds.
- [ ] Health Connect: incremental reads and real limits on access to history.
- [ ] Health Connect on /e/OS: check that versions based on Android 14 and later ship the Health Connect module.
- [ ] Passkey as an unlock method: support across password managers.
- [ ] A complete round trip: import, encrypted database, backup to a test server, restore on a second device.