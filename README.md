# gradle-kmp-focus

**English** · [Português (Brasil)](README.pt-BR.md)

Focused project loading for a large Kotlin Multiplatform Gradle build, using **only Gradle's public
`Settings` API** and no third-party focusing plugin.

> **Adopting this in a production monorepo?** Read
> [**`docs/production-adoption.md`**](docs/production-adoption.md): a phased, low-risk migration
> guide for an existing 500+ module KMP build, including what this proof of concept does *not*
> cover.

A monorepo pays for every subproject on every invocation. This repository is a working proof of
concept with **515 real, independently configured Gradle projects** (128 features x 4 modules, plus
a 2-module platform hub and a standalone Android app) where a developer can load only what they
need:

```bash
./gradlew -Pfocus=feature-100 :feature-100-test:jvmTest    # configures 6 of 515 projects
./gradlew jvmTest                                          # configures all 515
```

Both commands produce identical task paths and identical source-set layouts for the projects they
share. The focused one simply never includes the rest.

<!-- BENCHMARK_SUMMARY -->

| scenario | full build | focused build | projects configured |
| --- | --- | --- | --- |
| Configuration only (`focusReport`) | 6.87 s | 743 ms | 515 -> 6 |
| Up-to-date build (`jvmTest`, `jsNodeTest`) | 9.04 s | 1.17 s | 515 -> 6 |
| Cold compile (`jvmTest`, `jsNodeTest`) | 9.47 s | 2.74 s | 515 -> 6 |
| Maven publish (`publishAllPublicationsToLocalStagingRepository`) | 6.91 s | 860 ms | 515 -> 6 |

Median of 5 runs each, alternating full/focused pairs with the order reversed inside every pair, on one machine, build cache and configuration cache off. Raw per-run data: `benchmarks/results/runs.csv`. Full protocol and caveats: `docs/benchmarks.md`.

<!-- /BENCHMARK_SUMMARY -->

> **How does this compare to [Dropbox Focus](https://github.com/dropbox/focus)?** A separate paired
> A/B against the published `com.dropbox.focus:focus:0.7.0` is in
> [**`docs/dropbox-focus-comparison.md`**](docs/dropbox-focus-comparison.md): no meaningful
> repeat-build difference on that fixture, a 9122 ms generation step every time the focus set
> changes, and Focus 0.7.0 unable to generate a selection on Gradle 9. Different graph (514
> projects) and different Gradle (8.14.9) from the table above, so the two sets of numbers are not
> comparable.

## What it actually is

* `build-logic/` - a `Plugin<Settings>` that includes only the requested projects and their
  dependency closure, plus the per-module plugin that declares Kotlin targets and dependencies.
  About 700 lines of Kotlin, no external focusing library.
* `graph/graph.tsv` - the single source of truth for project paths, directories, platforms and
  dependency edges, consumed both by the settings plugin and by the module plugin, so the included
  set and the declared dependencies can never drift apart.
* `tools/generate_graph.py` - deterministic generator for the 515-project tree, with a `--check`
  mode that reproduces every file byte for byte.
* `benchmarks/`, `scripts/`, `tooling/`, `verification/` - the measurement and proof harness.

Read `docs/design.md` for how the filtering works, `docs/limitations.md` for what it costs, and
`docs/production-adoption.md` for how to introduce it into an existing monorepo.

## Quick start

Requirements: JDK 17 or newer (JDK 21 was used here). Nothing else; the wrapper fetches a
checksum-pinned Gradle 9.8.1.

```bash
# 1. the tree is checked in, but you can regenerate it deterministically
python3 tools/generate_graph.py --features 128 --android-features 2
python3 tools/generate_graph.py --features 128 --android-features 2 --check   # byte-for-byte

# 2. see what a selection resolves to, without building anything
./gradlew -Pfocus=feature-100 focusReport
cat build/focus/projects.txt

# 3. run the real multiplatform tests of one feature, JVM and JS
./gradlew -Pfocus=feature-100 :feature-100-test:jvmTest :feature-100-test:jsNodeTest

# 4. the graph is validated, including cycles and build-script drift
./gradlew graphValidate

# 5. the focusing logic itself has unit tests
./gradlew --project-dir build-logic test
```

## Selecting what to load

| Input | Precedence | Example |
| --- | --- | --- |
| `-Pfocus=` | highest | `./gradlew -Pfocus=feature-100,feature-007:api build` |
| `GRADLE_KMP_FOCUS` env | middle | `GRADLE_KMP_FOCUS=feature-100 ./gradlew build` |
| `local.focus.properties` (git-ignored) | lowest | `focus=feature-100` |
| nothing set | - | full build |

The git-ignored file exists because an IDE sync passes no command line properties: it is how the
same selection is reproduced inside IntelliJ or Android Studio.

Selector forms: `feature-100` (whole feature), `feature-100:impl` (one module), `:platform-core`
(Gradle path), `all` (explicit full build). `-Pfocus.scopes=api,impl` narrows feature-wide
selectors. Every selection pulls in the full transitive dependency closure, across features.

Anything ambiguous or unknown **fails the build** rather than guessing:

```
$ ./gradlew -Pfocus=feature-999 focusReport
> focus: unknown selector 'feature-999' (source: -Pfocus); did you mean: feature-099, feature-009?

$ ./gradlew -Pfocus=feature-100:widget focusReport
> focus: unknown module kind 'widget' in selector 'feature-100:widget'; known kinds: api, impl, test, sample, platform, app

$ ./gradlew -Pfocus.scopes=api focusReport
> focus: focus.scopes was set without a focus selection
```

## What is proven here, and how

Every claim below has a script that reproduces it and a log under `build/evidence/`.

| Claim | How it is proven | Command |
| --- | --- | --- |
| Projects outside the closure are never configured | the number of configured projects is printed by the build itself | `./gradlew -Pfocus=feature-100 focusReport` |
| Their build scripts are never even read | an unrelated script is poisoned with `error(...)`: full build fails, focused build passes, file restored and re-verified against the generator | `scripts/poison_check.sh` |
| The selection semantics are fail-closed | 33 unit tests over malformed selectors, unknown kinds, cycles, dangling and self edges, duplicate paths and directories | `./gradlew --project-dir build-logic test` |
| Real multiplatform code, two tested targets | `expect`/`actual` resolved per target; JVM and JS (Node) tests both run, Android `actual` verified on a device | `./gradlew -Pfocus=feature-100 :feature-100-test:jvmTest :feature-100-test:jsNodeTest` |
| The whole graph really builds | 128 `jvmTest` tasks, 1802 actionable tasks, all 515 projects configured | `./gradlew jvmTest` |
| Publishing works, and a leaf alone is not enough | the leaf is published to a local file repo, then a separate consumer build fails on the missing `api` dependency and passes once the closure is staged | `scripts/publish_check.sh` |
| An Android APK built from the focused closure runs on a device | assembled, installed on a dedicated emulator, launched, and the Android `actual` implementations read back from logcat | `ANDROID_SERIAL=... scripts/android_check.sh` |
| It works across Gradle versions | 8.14.9, 9.6.0, 9.8.1 and 9.9.4, and two KGP versions | `scripts/version_matrix.sh` |
| The generated tree is reproducible | `--check` compares every generated file byte for byte and flags unexpected files | `python3 tools/generate_graph.py --features 128 --android-features 2 --check` |

### Publishing: one leaf is not a release

`scripts/publish_check.sh` publishes `:feature-100-api` to a local *file* repository (nothing is
uploaded anywhere) and then resolves it from a **separate consumer build** that knows nothing about
the producer:

* staging only the leaf: the consumer fails with
  `Could not find dev.luisamartins.focus:platform:0.1.0` - the `api` edge is in the published POM
  and Gradle Module Metadata, but the dependency itself was never staged;
* staging the focused closure: the consumer compiles and its test asserts that the transitive
  `platform@jvm` and `platform-core@jvm` values arrived.

The published Gradle Module Metadata carries the real target variants
(`jvmApiElements`, `jsApiElements`, ...), so the root module resolves per platform.

<!-- TOOLING_SUMMARY -->

## IDE sync, measured as a Tooling API proxy

What is measured is a Tooling API model fetch, which is what an IDE does when it syncs; it is **not** a full Android Studio sync, so treat it as a proxy.

| model | selection source | projects in model | n | median | min | max | MAD |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GradleProject` | none (full build) | 516 | 5 | **8.29 s** | 8.25 s | 8.49 s | 20 ms |
| `GradleProject` | `-Pfocus=` command line | 7 | 5 | **364 ms** | 362 ms | 392 ms | 2 ms |
| `GradleProject` | `local.focus.properties`, no command line | 7 | 5 | **367 ms** | 333 ms | 404 ms | 9 ms |
| `IdeaProject` | none (full build) | 516 | 5 | **8.21 s** | 8.07 s | 8.42 s | 15 ms |
| `IdeaProject` | `-Pfocus=` command line | 7 | 5 | **378 ms** | 361 ms | 427 ms | 17 ms |
| `IdeaProject` | `local.focus.properties`, no command line | 7 | 5 | **362 ms** | 360 ms | 433 ms | 2 ms |

<!-- /TOOLING_SUMMARY -->

## Versions

Three different things get run together in most write-ups about focused builds. They are kept
apart here, and only the third one is a measurement.

### 1. API floor: what the mechanism itself needs

The focusing mechanism uses only non-incubating public API. `Settings.include(String)` and
`ProjectDescriptor.setProjectDir(File)` have been there since Gradle 0.x/1.x; the newest thing it
touches is `Settings.getProviders()` (Gradle 6.8), used to read the selection in a
configuration-cache-correct way. **Nothing in the focusing logic is what constrains the version
range** - the Kotlin and Android plugins layered on top are.

### 2. Vendor-declared compatibility: what JetBrains and Google promise

KGP 2.5.0 declares Gradle 8.14-9.8.1 and AGP 8.8.2-9.4.1; AGP 9.4 itself requires Gradle 9.6.0+,
Build Tools 36.0.0 and JDK 17+. Intersecting those gives **Gradle 9.6.0-9.8.1 + KGP 2.5.0 +
AGP 9.4.1 + JDK 17+** for a multiplatform project that also targets Android. This repository pins
**Gradle 9.8.1**, the top of that window, rather than the newest release: at the time of writing the
newest Gradle (9.9.4) is above KGP 2.5.0's declared maximum, and the newest AGP (9.5.3) is above it
too. These are *vendor claims read off documentation*, not results. Tables and citations:
`docs/versions.md`.

### 3. Tested combinations: what was actually executed here

Each cell below is a real run on the 515-project graph, recorded in
`benchmarks/results/version-matrix.csv` by `scripts/version_matrix.sh`. Arms that were not run say so
rather than being inferred from a neighbouring arm.

<!-- VERSION_MATRIX_SUMMARY -->

| Gradle | KGP | AGP | focused JVM + JS tests | focused configuration | focused Android APK |
| --- | --- | --- | --- | --- | --- |
| 8.14.9 | 2.5.0 | 8.13.2 | pass | pass | not run |
| 9.6.0 | 2.4.21 | 9.3.1 | pass | pass | not run |
| 9.6.0 | 2.5.0 | 9.4.1 | pass | pass | pass |
| 9.8.1 | 2.5.0 | 9.4.1 | pass | pass | pass |
| 9.9.4 | 2.5.0 | 9.4.1 | pass | pass | pass |

<!-- /VERSION_MATRIX_SUMMARY -->

## Where the design came from

Before any code was written, the prior art and the first-party surface were researched from primary
sources: Dropbox Focus's actual implementation, the Gradle userguide and release notes, and the
Kotlin/AGP compatibility tables. That document is published as-is:

* [`docs/research.md`](docs/research.md) - what Dropbox Focus actually does, what Gradle offers
  natively (Configuration on Demand, Isolated Projects, task selectors), the API floor, and the
  adoption path. **Desk research: it contains no measurements**, and its candidate version matrix
  is a suggestion to verify, not an experimental claim.
* [`docs/sources.md`](docs/sources.md) - the citation keys used throughout it.

Where that research and the measured results in this repository disagree, the measured results win,
and `docs/versions.md` is the authority on what was actually executed.

## Roadmap

What is shipped and verified in this repository, and what is deliberately still open. Everything in
the first list has raw evidence committed under `benchmarks/results/` or reproducible through a
script in `scripts/`; nothing in the second list is claimed anywhere in these docs.

**Shipped**

- [x] Focused project loading through a `Plugin<Settings>` on public Gradle API, no third-party plugin
- [x] 515 independently configured projects from a deterministic generator with a byte-for-byte `--check`
- [x] Single source of truth (`graph/graph.tsv`) shared by the settings plugin and the dependency declarations
- [x] Selection via `-Pfocus`, environment variable, and a git-ignored `local.focus.properties` for IDE sync
- [x] Fail-closed semantics for unknown selectors, unknown kinds, cycles and dangling edges (33 unit tests)
- [x] Proof that excluded build scripts are never read (poisoned script fails the full build, passes focused)
- [x] Real multiplatform code with JVM and Kotlin/JS (Node) tests
- [x] Android `actual` implementations verified running on a device, APK built from the focused closure
- [x] Publishing **correctness** to a local file repository: leaf-only repo fails an independent consumer, staged closure passes
- [x] Publishing **timing**, paired and output-verified: both variants execute 13 tasks and write a byte-identical 80-file repository
- [x] Benchmarks with n=5 alternating reversed pairs: configuration, up-to-date, cold compile, publish
- [x] IDE sync measured as a Tooling API model fetch, explicitly labelled a proxy
- [x] Version matrix over Gradle 8.14.9 / 9.6.0 / 9.8.1 / 9.9.4 and two KGP versions, per-arm pass/fail

**Open**

- [ ] **End-to-end Android Studio sync.** The IDE numbers here are a Tooling API model fetch. A real
      Studio sync, including indexing, has not been measured, and the proxy must not be read as one.
- [ ] **Configuration cache and Isolated Projects.** Both are switched off for the measurements. How
      focusing interacts with them, in particular whether per-selection configuration cache entries
      erase the benefit for a developer who switches selections often, is unmeasured.
- [ ] **Apple targets.** Only JVM, JS and Android are exercised; `iosArm64` and friends need macOS
      and are out of scope for this machine.

## Honest limits

Focusing removes projects from the build, so aggregate tasks become partial and CI must run
unfocused. The build cache and configuration cache were switched **off** for the measurements. The
IDE numbers are a Tooling API proxy, not an Android Studio sync. 515 tiny modules are not a real
app. See `docs/limitations.md` for the full list.

## Layout

```
build-logic/            the settings plugin, the module plugins, and their unit tests
graph/graph.tsv         single source of truth for the project graph
tools/generate_graph.py deterministic generator (--check reproduces byte for byte)
features/, platform/    the 514 generated multiplatform modules
android-app/            standalone Android sample application
tooling/                Tooling API probe (IDE sync proxy)
verification/consumer/  external consumer used to verify published artifacts
benchmarks/             harness, raw per-run CSVs and summaries
scripts/                poison, publish, android, version-matrix and IDE-proxy checks
docs/                   research + sources, design, benchmarks, versions, android, limitations,
                        production adoption guide
```

## License

MIT, Copyright (c) 2026 Luisa Martins. See `LICENSE`.
