# Agent handoff

State of the work on 30 November 2026, for an agent picking it up. It complements `.claude/CLAUDE.md` (rules, always loaded) and the four documents it lists; read those first. Update this file when the state below changes, and delete what no longer applies.

## Working with the maintainer

- The maintainer writes in French and expects answers in French. Everything committed (code, comments, docs, commit messages) stays in English.
- The maintainer decides; the agent proposes. For each choice of tool, dependency, version, format or security mechanism: give options and a recommendation, then wait for approval. When a decision is ambiguous, ask rather than guess.
- Work is delivered in lots. The maintainer says where to stop; stop there. Every lot ends with the lines of code per module and one line on what could be removed (see [Counting lines](#counting-lines)).
- Never commit to `main`, merge or push without being asked. The maintainer merges.
- Verify facts (versions, APIs, compatibility) against official sources before using them, and say where they come from.

## Repository and branches

- Remote: `origin`, a private GitHub repository (`arthurldtc/merel-app`), possibly temporary.
- `main`: only the initial commit (`0e15b82`, the documentation and design assets). Default branch on GitHub.
- `feature/foundations`: the 16 commits of the foundations, pushed, **not merged yet**. `main` is an ancestor, so the merge is a fast-forward. The maintainer merges.
- Continuous integration has **never run**: `.github/workflows/ci.yml` triggers on pull requests and pushes to `main`, and `main` does not contain it yet. The first run happens when the merge reaches `main`; fix anything Linux-specific it reveals (a missing checksum, the Android 37 platform on the runner) in a follow-up commit.
- Dependabot starts once `.github/dependabot.yml` is on `main`.

## Local environment (Windows)

- Android Studio 2026.2 is installed. No JDK on `PATH` and no `JAVA_HOME` or `ANDROID_HOME`: set them for every command line build.

  ```bash
  export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr" ANDROID_HOME="$LOCALAPPDATA/Android/Sdk"
  ./gradlew check
  ```

- The build JDK is JetBrains Runtime 25, pinned in `gradle/gradle-daemon-jvm.properties` (no download URL on purpose: the JDK is installed, never fetched).
- Commands that reach the network (Gradle, `curl`, `git push`) need the sandbox disabled in Claude Code.
- `org.gradle.configuration-cache=true` hides configuration-time warnings when the cache is reused. To prove "zero warnings", run `./gradlew --no-configuration-cache --warning-mode all check`.
- Git has `core.autocrlf=true` globally; `.gitattributes` forces LF in the repository. Gradle writes `gradle/verification-metadata.xml` with CRLF on Windows; Git normalises it on commit.
- gnu.org sometimes resets connections from this machine; retrying worked.

## What the foundations contain

| Area | Where | Notes |
| --- | --- | --- |
| Build | `settings.gradle.kts`, `gradle/libs.versions.toml`, `gradle/wrapper/` | Gradle 9.7.1, Kotlin 2.4.21, Android Gradle plugin 9.3.3, all pinned |
| Build logic | `buildSrc/` | `MerelBuild` (SDK levels, bytecode 17), `merel.core-module` and `merel.detekt` conventions, token generator, manifest privacy check. `buildSrc` was chosen over an included `build-logic` build so plugins resolve without classloader tricks |
| Core modules | `core/*` | Kotlin Multiplatform, Android target (plus JVM for `protocol`), explicit API, warnings as errors, host tests enabled. No code yet |
| App | `android/` | Compose, Material 3, flavors `play`, `fdroid`, `offline` (`applicationIdSuffix ".offline"`), `minSdk` 28, `compileSdk`/`targetSdk` 37 |
| Server | `server/` | Kotlin/JVM, depends on `core:protocol` only. Ktor is added at the first real need |
| Design tokens | `design/tokens.json` → `design/generated/` | `./gradlew generateDesignTokens` writes Compose values and the `bg` window color; `checkDesignTokens` (in `check`) fails if they drift |
| Theme | `android/src/main/kotlin/eu/merel/ui/theme/` | `MerelTheme`, Material 3 mapping (documented in `docs/design-system.md`), `MerelShapes`, Atkinson Hyperlegible Next in `android/src/main/assets/fonts/` with `OFL.txt` |
| Privacy | `android/src/main/AndroidManifest.xml`, `res/xml/` | No system backup, no device transfer; checked on every variant's merged manifest by `CheckManifestPrivacy` |
| Quality | `config/detekt/detekt.yml`, `gradle/verification-metadata.xml` | detekt 2.0.0-alpha.6 with ktlint (D13), Android Lint warnings as errors, SHA-256 of every downloaded artifact, Gradle deprecations fail the build |
| CI | `.github/workflows/ci.yml`, `.github/dependabot.yml` | `./gradlew check` on JetBrains Runtime 25, actions pinned by commit SHA, open source cache provider, no build scan |

Everything is described in more detail in `docs/project-architecture.md` (sections "Quality, continuous integration and reproducible builds" and "Design token pipeline").

## Decisions agreed in conversation and not recorded elsewhere

- **Version coupling:** Kotlin, the Android Gradle plugin and Gradle move together. Kotlin 2.4.21 is tested with the Android Gradle plugin up to 9.3.x and Gradle up to 9.7.x, which is why newer plugin and Gradle versions were not taken.
- **Kotlin 2.5:** not before it is released and Metro, Compose and detekt support it; done in a dedicated pull request.
- **detekt:** the fallback if the alpha blocks is ktlint plus Android Lint alone (D13). Any custom detekt rule needs the maintainer's approval. No case-by-case `@Suppress`.
- **Not added yet, on purpose:** `kotlin-test` and JUnit (with the first test), Metro and Ktor (at the first real need), the internet permission (only in `play` and `fdroid`, with `core/backup`).

## Pitfalls already met

- **detekt and `check`:** `check` only runs the plain `detekt` task, which has no type resolution, so rules such as forbidden `println` or `!!` would be skipped silently. `merel.detekt` adds the type-resolved tasks (`detektMain`, `detektMainAndroid`, `detektMainJvm`, the app's `detekt<Flavor>Debug`) to `check`.
- **Excluding files from detekt breaks type resolution:** with `design/generated/` excluded, detekt reported false "unreachable code" in `MerelTheme`. Generated code is now analysed and follows the rules; do not exclude source files from type-resolved tasks.
- **Generated code must stay detekt-clean:** ktlint requires `SCREAMING_SNAKE_CASE` for `const val` (`MerelMotion.DURATION_SHORT`), lines stay under 120 characters (the generator wraps KDoc), and `FontWeight.W700` avoids magic numbers.
- **Kotlin Multiplatform Android library plugin:** no product flavors or build types; `commonTest` needs `withHostTest {}` or Kotlin warns that it belongs to no compilation.
- **Android Gradle plugin 9:** Kotlin is built in; do not apply `org.jetbrains.kotlin.android`.
- **Google repository filter:** groups must match `com\.android(\..*)?`; the exact group `com.android` exists.
- **Dependency verification and other systems:** Gradle only records the `aapt2` artifact of the current system. Linux and macOS `aapt2` checksums were added by hand from Google's Maven repository, after checking their SHA-1. Repeat this after every Android Gradle plugin update (procedure in `docs/project-architecture.md`, "Handling a Dependabot pull request").
- **Manual checks:** the privacy check, the token sync check, dependency verification and every detekt rule were verified by deliberately breaking them, then restoring the file. Do the same when adding a check.

## Open items

**Before or right after the merge**
- The maintainer merges `feature/foundations` into `main` and pushes; watch the first CI run.
- Branch protection on `main` (depends on the GitHub plan for a private repository).
- History before the repository goes public: the commits `fix: remove section` and `fix: licence` have terse messages, and `d159e74` still contains the README section on AI assistance that was later removed. Rewriting needs a force push now that the branches are on GitHub; the maintainer has not decided.

**Not verified**
- The app has never been launched on a device or emulator: runtime font loading and the launch window color are untested.
- The fresh-clone build reused the local Gradle build cache.

**Not enforced by tooling**
- Hardcoded strings in Compose (`Text("…")`): Android Lint only covers XML. Review only, unless the maintainer approves a custom detekt rule.

**Documentation drift**
- `.claude/CLAUDE.md` still says "core modules never depend on Android"; the approved rule is that common code never depends on a platform and `androidMain` may use the Android SDK (see `docs/project-architecture.md`). Its layout block does not list `buildSrc/`, `config/` or `gradle/`.

**Checklists in `docs/project-architecture.md`**
- Device test before version 1: cross-platform transfer to iOS on Android 16 QPR2 and higher.
- Release: install the NDK at a pinned version so native libraries are stripped; reproducible build check and SBOM.

**Next phase**
- The technical prototype listed under "Next steps" in `docs/project-architecture.md`: SQLDelight with SQLCipher, the libsodium binding for Kotlin Multiplatform, Health Connect incremental reads (including /e/OS), passkey feasibility, a full backup and restore round trip.
- Open decisions in `docs/decision-register.md`: D11 (email address), certified host, payment without Google services, contributor agreement, audit provider.

## Counting lines

Lines of Kotlin code per module, without blank lines and comments, as reported at the end of each lot:

```bash
count() { git ls-files -- "$@" | grep -E '\.(kt|kts)$' | xargs -r cat | awk 'BEGIN{c=0;b=0} { l=$0; sub(/^[ \t]+/,"",l); if (b) { if (l ~ /\*\//) b=0; next } if (l=="") next; if (l ~ /^\/\//) next; if (l ~ /^\/\*/) { if (l !~ /\*\//) b=1; next } c++ } END{print c}'; }
for m in buildSrc core/protocol core/security core/data core/backup core/domain server android/src/debug design/generated; do printf '%-20s %s\n' "$m" "$(count $m)"; done
printf '%-20s %s\n' "android main" "$(count android/build.gradle.kts android/src/main)"
```

At the end of the foundations: `buildSrc` 431, `design/generated` 306, `android` main 239 (including its build script) and debug 143, `server` 17, core modules 3 to 13 each. Candidate for removal: the debug theme previews, once real components have their own previews.
