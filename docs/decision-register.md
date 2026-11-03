# Technical decision register

This register records the structural technical choices of the project: the context, the options that were really considered, the choice made and why, and how costly it would be to reverse. It complements `architecture-and-threat-model.md` and `project-architecture.md`, which describe the result of these decisions.

**Criteria applied to every decision:** security and auditability; consistency with the promise of the project (open source, European sovereignty, verifiable trust); simplicity for a small team; cost; ease of reversing the choice later.

**Adding or changing a decision:** open a pull request that adds or updates an entry, with the options compared and the reasons for the choice. A decision is never changed silently in the code.

## Summary

| ID | Topic | Decision | Cost of reversing | Status |
| --- | --- | --- | --- | --- |
| D1 | Mobile approach | Kotlin Multiplatform, native user interfaces | Very high | Decided |
| D2 | Server | Kotlin with Ktor | Medium | Decided |
| D3 | Local database | SQLDelight with SQLCipher | High | Decided |
| D4 | Cryptography | libsodium | Very high | Decided |
| D5 | Licence | AGPL 3.0 for the whole repository | Near impossible to make more restrictive | Decided |
| D6 | Code hosting and CI | GitHub with GitHub Actions | Low | Decided |
| D7 | Dependency injection | Metro | Medium | Decided |
| D8 | Minimum Android version | Android 9 (API 28) | Low | Decided |
| D9 | Repository layout | Monorepo | Medium | Decided |
| D10 | Authentication | Password-derived secret, OPAQUE reassessed later | Medium | Decided |
| D11 | Email address | Optional, recommended | Low | Open |
| D12 | Authentication secret on the server | SHA-256 hash from the JDK, constant-time comparison | Low | Decided |
| D13 | Static analysis | detekt 2.0.0-alpha.6 with its ktlint rules, pinned; Android Lint | Low | Decided |

## D1 Mobile development approach

**Context:** the app ships on Android first, then on iOS. It has a security core that must be flawless and an interface that must feel native. This is the most structural decision: it sets the language, the tooling and what gets audited.

| Option | Principle | Advantages | Drawbacks |
| --- | --- | --- | --- |
| A. Kotlin Multiplatform with native UIs | Shared Kotlin core; Jetpack Compose on Android, SwiftUI on iOS | One security codebase; fully native interface on each system | Two interfaces to write and maintain; Swift required for iOS |
| B. Kotlin Multiplatform with Compose Multiplatform | Shared core and shared interface | One codebase for almost everything | On iOS the interface imitates the native look without fully matching it |
| C. Flutter | Dart; the engine draws its own interface on both systems | One codebase, very productive, large community | Interface does not feel like the system; Health Connect, Keystore and libsodium reached through third-party plugins; security core in an ecosystem less proven for this use |
| D. React Native | JavaScript or TypeScript driving native components | One codebase, huge ecosystem | Very large JavaScript dependency chain, hence a larger attack surface; harder F-Droid builds; same native access limits as Flutter |
| E. Two separate apps | Kotlin for Android, Swift for iOS, nothing shared | Purest native result | Two security cores, two audits, risk of inconsistency between platforms |

**Decision: option A.** The security-critical code (encryption, storage, backup) is written and audited once, and each platform gets a truly native interface, which matters for an app meant to serve as a system's default health app.

**Why not the others:** Flutter and React Native would place the most sensitive code in ecosystems where these building blocks depend on third-party plugins, and would give a less native interface on Android, the priority platform. Two separate apps would double the critical code and the audit. Option B stays possible later if maintaining two interfaces proves too costly, since the Android interface is written in Compose either way.

**Cost of reversing:** very high, close to a rewrite.

## D2 Server language and framework

**Context:** the server receives and returns encrypted backups and manages accounts and subscriptions. It is small and never decrypts anything, so raw performance matters little; simplicity and safety matter a lot.

| Option | Advantages | Drawbacks |
| --- | --- | --- |
| Kotlin with Ktor | Same language as the app; exchange formats shared directly; lightweight | Smaller server ecosystem than Java or Node |
| Kotlin with Spring Boot | Same language; the most widespread server framework in the Java world | Heavy and complex for a server of this size |
| Go | Simple, fast, single binary, widely used for infrastructure | A second language; exchange formats duplicated |
| Rust | Maximum memory safety and performance | Steep learning curve; a second, demanding language |
| TypeScript (Node.js) | Huge ecosystem | npm dependency chain known to be fragile; a second language |
| Python (FastAPI) | Easy to learn and read | A second language; looser typing, fewer compile-time guarantees |
| Hosted backend service (Firebase, Supabase) | Nothing to code on the server at first | Vendor dependency, often outside the EU; incompatible with certified health data hosting and with the sovereignty promise |

**Decision: Kotlin with Ktor.** A single language across the project is a major advantage for a small team, and sharing `core/protocol` between app and server removes a whole class of bugs (client and server no longer agreeing on a format).

**Why not the others:** Go would be a strong choice for a team that already masters it. Spring Boot is oversized. Rust and Python bring nothing decisive here. Hosted backend services contradict the promise.

**Cost of reversing:** medium. The server is small and its formats are documented; a rewrite remains feasible.

## D3 Encrypted local database

**Context:** the app keeps its own encrypted copy of health data on the phone, for long history and backup. The database tool must work in the shared core, on Android then iOS, with full encryption of the database file.

| Option | Advantages | Drawbacks |
| --- | --- | --- |
| SQLDelight with SQLCipher | Queries written in SQL, Kotlin code generated from them; multiplatform; SQLCipher used in production on Android and iOS | SQL written by hand; iOS setup somewhat technical |
| Room with SQLCipher | Official Android tool, well documented, multiplatform since 2025 | SQLCipher encryption on iOS through Room is not officially supported at the time of writing |
| No own database (Health Connect only) | Simplest | No backup possible, limited history, data readable by every other authorised app |
| Custom encrypted files | Full control | Reinventing a database, with risks of errors and slowness |

**Decision: SQLDelight with SQLCipher.** It is the proven combination for an encrypted database shared between Android and iOS, and plain SQL is easy for an auditor to read.

**Why not the others:** Room would be the natural choice for an Android-only app but would block encryption on iOS. Health Connect alone makes encrypted backup impossible. Custom files contradict the principle of never reinventing a critical building block.

**Cost of reversing:** high once users are installed, since their data would have to be migrated. To be confirmed by the prototype.

## D4 Cryptographic library

**Context:** end-to-end encryption relies on a library providing the primitives (authenticated encryption, password-based key derivation). We never write these primitives ourselves; we choose the one we trust.

| Option | Advantages | Drawbacks |
| --- | --- | --- |
| libsodium | Open source reference, widely used and analysed; simple API that limits mistakes; provides everything needed (XChaCha20-Poly1305, Argon2id); same library on Android, iOS and server | Written in C: requires a Kotlin Multiplatform binding, maintained by the community |
| Google Tink | Designed to limit misuse, well maintained on Android | No Kotlin Multiplatform version; weaker iOS support; two integrations to maintain |
| Platform cryptography (Android, then Apple) | No extra dependency | No Argon2id or XChaCha20 as standard; two different implementations to keep consistent and audit |
| Bouncy Castle | Very complete, long established | Built for Java, not usable as is on iOS; large; low-level API prone to mistakes |

**Decision: libsodium.** It matches exactly the primitives chosen in the threat model, it is the same everywhere, and auditors know it well.

**Why not the others:** Tink and platform cryptography would mean two different code paths for Android and iOS. Bouncy Castle does not exist on iOS.

**Risk to clear:** the quality of the Kotlin binding. If the existing one is not suitable, the fallback is a minimal binding of our own, limited to the few functions we use. This is one of the goals of the prototype.

**Cost of reversing:** very high after launch, because the backup format depends on it.

## D5 Code licence

**Context:** the licence defines what others may do with our published code. It protects both trust (anyone can verify) and the project (nobody can take our work and close it).

| Option | What it requires from others | Advantages | Drawbacks |
| --- | --- | --- | --- |
| MIT or Apache 2.0 (permissive) | Almost nothing beyond keeping the attribution | Maximum adoption, no friction for contributors or partners | Anyone can take the code, close it and sell it |
| MPL 2.0 (weak copyleft) | Share changes to our files, not the rest of their product | Good balance for a reusable library | Partial protection: our work can end up in a closed product |
| GPL 3.0 (strong copyleft) | Any distributed version reusing our code must be published under the GPL | Nobody can redistribute the app in closed form | Does not cover a modified server offered online without being distributed |
| AGPL 3.0 (network copyleft) | As GPL, plus: anyone running a modified version as an online service must publish its code | Closes the last gap: our server cannot be taken, improved in secret and sold as a service | Some large companies avoid the AGPL, which can limit some collaborations |

**Decision: AGPL 3.0 for the whole repository, app included.** This is the model followed by Signal, whose app and server are both AGPL. For a mobile app, AGPL and GPL have almost the same effect; one licence for the whole repository is simpler to explain and to check. The Merel name and logo are not covered by the licence and are protected separately as trademarks.

**Why not the others:** permissive licences would let anyone turn the project into a closed product, which contradicts its promise. MPL only protects half of it.

**Related open question, to settle before the first external contribution:** whether contributors are asked to grant certain rights (contributor licence agreement) or only to certify their contribution (Developer Certificate of Origin).

**Cost of reversing:** what has been published under a free licence stays free. Only future versions can change licence, and only if all rights to the code are held.

## D6 Code hosting and continuous integration

**Context:** the forge hosts the code, its history, issues and continuous integration (machines that build and test automatically). It is also the public face of the project for the community.

| Option | Operator | Advantages | Drawbacks |
| --- | --- | --- | --- |
| Codeberg | Non-profit association, Germany | European, consistent with the sovereignty promise; free for free software | Limited compute for Android continuous integration; less visibility |
| GitLab.com | US company | Very complete continuous integration | Free open source programme reserved for non-profit projects; limited free compute minutes; hosted outside the EU |
| GitHub | Microsoft | Maximum visibility; free and capable continuous integration for public projects; most developers already have an account | Less consistent with the sovereignty promise; criticised in the privacy community |
| Self-hosted Forgejo or GitLab | The project, on a European server | Full control | One more server to maintain and secure; low visibility |

**Decision: GitHub with GitHub Actions to start.** Visibility and free, capable continuous integration outweigh the other criteria at this stage. Moving to a free European forge will be reconsidered later if the need is confirmed.

**Why not the others:** Codeberg would require running our own continuous integration server for Android builds, a maintenance burden too early. GitLab.com combines the drawbacks of a US host and a paid tier for us. Self-hosting is unnecessary overhead at the start.

**Cost of reversing:** low. Code and history move in one command; only integrations need reconfiguring. Reproducible builds and F-Droid, which rebuilds every release from source, make the published app verifiable whatever the forge.

## D7 Dependency injection

**Context:** a central assembler provides each part of the code with what it needs (database, server connection, encryption) instead of each part building it. This allows replacing the real server with a fake one in tests, and assembling different pieces per variant (Play Store, F-Droid, offline).

| Option | Principle | Advantages | Drawbacks |
| --- | --- | --- | --- |
| Koin | Assembly described in a small readable DSL, resolved at runtime | Easiest to learn; multiplatform; widely used | An assembly error only shows at runtime, not at compile time (dedicated tests can catch it) |
| kotlin-inject | Assembly checked and generated at compile time | If it compiles, the assembly is correct; multiplatform | More concepts to learn; smaller community |
| Metro | Same principle as kotlin-inject, built as a Kotlin compiler plugin, released in 2025 | Compile-time verification, fast | Young; fewer learning resources |
| Hilt (Dagger) | Google's standard on Android, checked at compile time | Very well documented for Android | Not multiplatform: excluded for the shared core |
| Manual wiring | No library, assembly by hand | Zero dependency, nothing hidden | Becomes tedious as the project grows |

**Decision: Metro.** Compile-time verification fits a project that aims for rigour: an incorrect assembly cannot reach a build, let alone a user. The cost is a slightly steeper start.

**Why not the others:** Koin is easier but moves assembly errors to runtime. kotlin-inject offers the same guarantee with a less integrated approach. Hilt is excluded by multiplatform. Manual wiring suits a prototype, not the full app.

**Cost of reversing:** medium. Changing tool touches many files, but mechanically.

## D8 Minimum Android version

**Context:** the oldest Android version the app installs on.

| Option | Effect |
| --- | --- |
| Android 9 | Technical minimum for Health Connect; covers phones kept for many years, a core audience |
| Android 10 to 12 | Slightly fewer special cases, at the cost of excluding phones |
| Android 14 | Health Connect built into the system everywhere, but a large part of the installed base excluded |

**Decision: Android 9 (API 28).** Going lower is impossible because of Health Connect; going higher would exclude precisely the users who keep their phone for years.

**Cost of reversing:** low.

## D9 Repository layout

**Context:** keep all the code (shared core, Android app, server, design system, website) in one repository, or split it.

| Option | Advantages | Drawbacks |
| --- | --- | --- |
| Monorepo | A change touching app and server is made, tested and reviewed once; a single place to audit | Larger repository; everything is visible to everyone |
| Several repositories | Clean separation, per-repository access rights | Versions to synchronise by hand between app and server, a classic source of bugs |

**Decision: monorepo.** With a small team and a backup format shared between app and server, it is clearly simpler and safer.

**Cost of reversing:** medium; splitting a repository later is possible while keeping history.

## D10 Authentication

**Context:** how the app proves to the server that it acts for the right user, without ever sending the password.

| Option | Advantages | Drawbacks |
| --- | --- | --- |
| Password-derived secret | Well understood method, used by established password managers; simple to audit | If the server is compromised, an attacker can try to guess weak passwords offline, which Argon2id makes costly |
| OPAQUE | The server never learns anything exploitable about the password | Recent protocol; Kotlin libraries still young |
| SRP | Older protocol of the same family as OPAQUE | Older design, less recommended today |

**Decision: password-derived secret for version 1; OPAQUE to be reassessed once mature libraries are available.** The authentication secret is derived separately from the encryption key, so the server can never decrypt anything, even while observing a sign-in.

**Cost of reversing:** medium; migrating to OPAQUE can happen progressively, at each user's next sign-in.

## D11 Email address (open)

**Context:** whether to ask for an email address when creating a backup account. Important reminder: an email address can never be used to recover data after a forgotten password, since we cannot read the data.

| Option | Advantages | Drawbacks |
| --- | --- | --- |
| Mandatory | Receipts, security alerts (restore on a new phone), service information, abuse prevention | Extra personal data linking an identity to the use of a health app |
| Optional | Consistent with minimisation; the user chooses | Some users will not receive security alerts |
| None | Maximum minimisation | No way to inform a user of an incident or an important change |

**Leaning: optional, strongly suggested when subscribing**, with a clear explanation of what it is used for. To be decided before the beta.

## D12 Authentication secret on the server

**Context:** to sign in, the app sends the authentication secret derived from the password (D10). The server must check it without keeping anything that would let someone else sign in if its account database leaked. The server never depends on `core/security` and has no reason to embed a cryptographic library.

| Option | Advantages | Drawbacks |
| --- | --- | --- |
| Store the secret as received | Simplest | A leaked account database lets anyone sign in as any user, download their encrypted copies and delete their backups |
| SHA-256 hash from the JDK, compared with `MessageDigest.isEqual` | Standard primitive already in the JDK, no dependency; the stored value is useless for signing in; the comparison time does not depend on the contents | Adds no work factor against password guessing |
| Slow hash on the server (Argon2id, bcrypt) | Adds a work factor to each guess | Needs a cryptographic library on the server; CPU cost on every sign-in |
| HMAC with a server-side key | A leaked database alone does not even allow guessing | A server secret to store, protect and rotate |

**Decision: SHA-256 hash from the JDK, compared in constant time with `MessageDigest.isEqual`.** The secret is the output of Argon2id computed on the device, so every password guess already costs one Argon2id computation: a slow hash on the server would add little. A plain hash is enough to make the stored value useless for signing in, with no dependency and no cryptographic library on the server.

**Why not the others:** storing the secret as received turns a database leak into account takeover. A slow hash or an HMAC would bring a cryptographic library or a secret key to manage onto a server designed to hold neither.

**Cost of reversing:** low. The server receives the secret at each sign-in and can store a new form of it then.

## D13 Static analysis

**Context:** the project rules (no `!!`, no `TODO`, no logging, licence header, no hardcoded design values, named constants) must be enforced by tooling, with zero warnings. Kotlin 2.4 is used, and static analysis must understand it.

| Option | Advantages | Drawbacks |
| --- | --- | --- |
| detekt 2.0.0-alpha.6 with its ktlint rules | Covers the project rules by configuration alone, formatting included, in one tool; analyses Kotlin 2.4 | Pre-release version |
| detekt 1.23.8 (latest stable) | Stable | Built with Kotlin 2.0.21: Kotlin 2.4 is outside its supported range |
| ktlint and Android Lint only | Stable tools | Formatting only: no rule for `!!`, magic numbers, forbidden calls or the licence header |
| Custom rules | Exactly what we need | Code to write and maintain |

**Decision: detekt 2.0.0-alpha.6 with its ktlint rules, pinned exactly, alongside Android Lint.** A pre-release is acceptable here because detekt is a build tool only: it reads the source code and is never shipped in the app or the server, so a defect can at worst produce a wrong finding or a failed build, never affect users or their data. Its checksums are verified like every other dependency.

**Why not the others:** detekt 1.23.8 does not support the Kotlin version in use. ktlint alone would leave most project rules unenforced. Custom rules are code to maintain; any custom rule needs explicit approval.

**Fallback:** if the alpha blocks the build, ktlint and Android Lint alone, and the uncovered rules go back to review.

**Cost of reversing:** low. The configuration lives in `config/detekt/detekt.yml` and one build convention.

## Decisions to be made later

These decisions do not block the start. They will be documented the same way, with options compared, when they come up.

| Decision | When | Options to compare |
| --- | --- | --- |
| iOS release timing | Start of the iOS app | After the Android release, depending on demand |
| Certified health data host (HDS) | Before the backup server goes live | OVHcloud, Scaleway, other certified European hosts |
| Payment without Google services for the F-Droid build | Before paid backup on F-Droid | European and international payment providers, lifetime licence |
| Contributor agreement | Before the first external contribution | Contributor licence agreement, Developer Certificate of Origin, none |
| IP address retention period | With legal counsel | Based on legal advice |
| Security audit provider | Before version 1 | European firms specialised in applied cryptography |
