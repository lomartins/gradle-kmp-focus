# Dropbox Focus 0.7.0 vs this repository's native settings filter

**English** · [Português (Brasil)](dropbox-focus-comparison.pt-BR.md)

> **Scope.** This is a paired A/B measured on **one machine, one graph, one Gradle version**, with
> `n = 5` samples per cell. It is a comparison of two focusing *mechanisms* on that fixture. It is
> not a benchmark of your build, and nothing here supports extrapolating to a different graph size.
>
> **This is not the repository's main benchmark.** `README.md` and
> [`benchmarks.md`](benchmarks.md) compare *focused vs full* on the 515-project tree on Gradle
> 9.8.1. This page compares *Dropbox Focus vs the native filter* on a separate 514-project fixture
> on Gradle 8.14.9. The two sets of numbers answer different questions and must not be mixed.
>
> Companion documents: [`research.md`](research.md) reaches conclusions about Dropbox Focus from
> **its source code and documentation, with no measurements**; this page is the measured half.
> Citation ids such as `[F-COLLECT]` resolve in [`sources.md`](sources.md).

Raw evidence: [`benchmarks/results-dropbox-ab/`](../benchmarks/results-dropbox-ab/)
([what it contains and what was redacted](../benchmarks/results-dropbox-ab/README.md)).

---

## 1. The measured result

Same source tree, same 514-project KMP graph, same Gradle 8.14.9 / KGP 2.5.0 / JDK 21, same focus
set, same tasks. Medians of 5 samples per cell after one discarded warm-up.

| phase | what it measures | Dropbox Focus 0.7.0 | native settings filter |
| --- | --- | --- | --- |
| (a) make or refresh a selection | the generation step | **9122 ms** | **no generation step exists** |
| (a) first task invocation after selecting | selection cost, not compilation | 778 ms | 861 ms |
| (a) end to end | generation + first invocation | **9849 ms** | **861 ms** |
| (b) repeat `--dry-run` | configuration + task graph | 714 ms | 723 ms |
| (b) repeat no-op build | same tasks, nothing to do | 758 ms | 752 ms |
| (c) cold compile + test of the closure | identical work | 2911 ms | 2938 ms |
| (c) offline Maven publish | identical work | 756 ms | 868 ms |
| (c) unfocused control, no selection | all 514 projects configured | 9035 ms | 9190 ms |

Read it as two separate statements.

**1. These measurements show no meaningful repeat-build difference.** Once a Dropbox selection
exists, both mechanisms put the same 5 projects into the build and Gradle runs the same task list.
Every repeat scenario lands within a few tens of milliseconds, inside the run-to-run spread of this
fixture. This is a statement about what these samples measured, not a claim that the two mechanisms
are equivalent in general: 5 samples on one graph cannot resolve differences below roughly 100 ms,
and they say nothing about graphs, hosts or workloads that were not run.

**2. Selecting and re-selecting is where the two differ, and the difference is large.** Dropbox
Focus must run a Gradle build that configures all 514 projects and walks every project's
configurations to write its settings file `[F-COLLECT]`: 9122 ms each time the focus set changes.
The native filter has no generation step; the selection is a Gradle property read at settings time,
so switching focus costs one build at the focused price (861 ms end to end here) instead of a
full-graph generation plus that build.

The practical consequence is about **how often the focus set changes**. A developer who focuses once
a week pays 9122 ms once a week and then sees build times this experiment cannot separate. A
developer, script or CI job that changes the selection per invocation pays it every time: 9849 ms
against 861 ms on this fixture. Whether that ratio holds on a larger graph was **not measured**, and
is not claimed here, although the generation step being a full-graph configuration (see the
unfocused control below) is a structural reason to expect it to track graph size.

One measured point in the plugin's favour on the repeat side: the native arm re-parses
`graph/graph.tsv` (514 rows) on every invocation, and on `--dry-run` the arms sit 9 ms apart
(714 ms vs 723 ms), which is inside this fixture's noise.

### Why the unfocused control matters

Configuring all 514 projects with no selection costs 9035 ms (dropbox arm) and 9190 ms (native
arm). Dropbox's generation step costs 9122 ms. That is what makes the (a) number interpretable:
on this fixture the generation step **is** a full-graph configuration plus a cheap write, which is
exactly what `CreateFocusSettingsTask.collectDependencies()` does by construction `[F-COLLECT]`. The
control also shows both arms pay the same price when nothing is focused, which is the cost both
mechanisms exist to avoid.

---

## 2. Gradle 9: a separate pass/fail check, not a timing comparison

Run on Gradle 9.8.1, the version this repository's wrapper pins. Evidence:
[`gradle9-compat.csv`](../benchmarks/results-dropbox-ab/gradle9-compat.csv). These are single
pass/fail invocations; no Gradle 9 timings were taken for either arm.

| arm | command | result | detail |
| --- | --- | --- | --- |
| dropbox | `:feature-100-test:focus` | **fail** | `'org.gradle.api.Project org.gradle.api.artifacts.ProjectDependency.getDependencyProject()'` |
| dropbox | `:feature-100-test:jvmTest`, using a selection **generated on Gradle 8.14.9** | pass | `BUILD SUCCESSFUL`, 5 closure projects touched |
| native | `-Pfocus=:feature-100-test :feature-100-test:jvmTest` | pass | `focus: mode=focused source=-Pfocus selectors=:feature-100-test requested=1 included=5 graph=514` |

Focus 0.7.0 cannot *generate* a selection on Gradle 9 here: `collectDependencies()` calls
`ProjectDependency.getDependencyProject()`, removed in Gradle 9.0 `[F-COLLECT]` `[G-DEPPROJ]`. This
reproduces the upstream report `[F-ISSUE54]`, which is still open, as is the proposed fix
`[F-PR55]`.

A settings file generated earlier still *works* on Gradle 9, because that generated file is plain
`include` + `projectDir` Groovy looping over a CSV `[F-GEN]`. So on this fixture the selection step
is dead on Gradle 9 while a build from an already generated selection keeps running. On Gradle
8.14.9 the same generation task succeeds and Gradle prints that deprecated features were used,
making the build incompatible with Gradle 9.0.

---

## 3. What was held identical

Both arms are two clones of the **same** fixture tree. A recursive diff between them reports
differences in exactly the settings wiring and nothing else.

| held identical | value |
| --- | --- |
| source | this repository @ `90bbd5cfafa76c71430b0636d4ca10fec32e796d` |
| project graph | 514 projects, `tools/generate_graph.py --features 128 --android-features 0 --seed 20261216` |
| build logic | this repository's own `build-logic` included build, byte-identical in both arms |
| Gradle | 8.14.9, SHA-256 verified against `gradle/distributions.sha256` |
| Kotlin | KGP 2.5.0, KMP with JVM + JS(node) targets |
| AGP on the build-logic classpath | 8.13.2 (`focus.agpVersion`); no Android target is applied |
| JDK | OpenJDK 21, Kotlin JVM toolchain 21 |
| `gradle.properties` | identical file: `-Xmx6g`, `parallel=true`, `workers.max=4`, `caching=false`, `configuration-cache=false`, `daemon=true` |
| `GRADLE_USER_HOME` | experiment-local, shared by both arms, no global init scripts |
| focus set | forward closure of `:feature-100-test` = 5 projects |
| tasks | `:feature-100-test:jvmTest :feature-100-test:jsNodeTest`; publish scenario `:feature-100-api:publishAllPublicationsToLocalStagingRepository` |

| differs, by design | dropbox arm | native arm |
| --- | --- | --- |
| `settings.gradle.kts` | `plugins { id("com.dropbox.focus") version "0.7.0" }` | `plugins { id("dev.luisamartins.focus.settings") }` |
| include list | static `settings-all.gradle`, 514 `include` + `projectDir` pairs | derived from `graph/graph.tsv` at settings time |
| how a selection is expressed | `.focus` marker written by `:<module>:focus` | `-Pfocus=:<module>` |

### The comparator is the published artifact, unmodified

`com.dropbox.focus:focus:**0.7.0**`, jar sha256
`d8e9e362ee5f39946b9fc1b500e6ea211f79df94f64df3ddfc6f7994307c094f`, resolved from Maven Central
through the plugin marker `com.dropbox.focus:com.dropbox.focus.gradle.plugin:0.7.0`, which is the
highest version published for both coordinates `[F-MAVEN]`. Source:
<https://github.com/dropbox/focus> at tag
[`0.7.0`](https://github.com/dropbox/focus/tree/0.7.0) = commit `67f0393` `[F-TAG]`. Nothing in it
was patched. Its source was read at that tag to design the fixture glue and to explain the failures
below; upstream `main` was not used `[F-HEAD]`.

### Why the focus set is a single project's closure

Dropbox's `focus` task is registered per subproject and takes exactly one project, so the only
selection it can express is one project's forward closure `[F-PLUGIN]`. `:feature-100-test` was
chosen because its closure (`:feature-100-test`, `:feature-100-impl`, `:feature-100-api`,
`:platform`, `:platform-core`) is a 5-project set that still exercises real KMP compilation, two
targets and a real test task. The native filter was given the same single selector.

### Coverage, stated plainly

* 514 of this repository's 515 projects. The dropped one is `:android-app`, and the two
  Android-targeted features were regenerated as JVM+JS. **Why:** the Dropbox generation step
  configures the whole graph, so an Android target would have dragged AGP and an Android SDK into
  the single most important measurement, and into a version corner where AGP 8.13.2 and the AGP
  required by Gradle 9 do not overlap. Android focusing behaviour is therefore **not covered**.
* Gradle 8.14.9 only for the timings, because it is the newest Gradle both arms can run. Gradle 9
  appears only as the pass/fail table in §2.
* 5 measured samples per cell after one discarded warm-up. Enough to separate a 9 s effect from a
  0.01 s one; not enough to resolve differences below roughly 100 ms.
* One machine, one graph, one workload. No scaling factor is derivable from this.

---

## 4. Method and controls

* **Harness:** each timed invocation is a subprocess around the Gradle launcher; wall time is a
  monotonic clock around that call, so it includes JVM client start, daemon handoff and output.
* **Offline:** every timed run passes `--offline`. Dependencies, the Kotlin/JS node and yarn
  distributions and the Focus plugin itself were primed online once beforehand.
* **No build scan, no remote cache, no configuration cache, no global init scripts.**
  `org.gradle.caching=false`, `org.gradle.configuration-cache=false`, experiment-local
  `GRADLE_USER_HOME`. The configuration cache is off for both arms anyway, because
  `CreateFocusSettingsTask` declares itself incompatible with it `[F-CC]`; this also matches the
  settings used by this repository's own benchmarks.
* **Warm daemon** in every scenario; the daemon is never stopped mid-scenario.
* **Alternating order:** the pair order reverses on odd runs.
* **Settle run:** one untimed, identical invocation of the same arm immediately before each timed
  one. This was added after a first attempt showed a clean ~650 ms artefact: a single daemon serves
  both fixture directories, and the first build after the daemon switches project directory is
  consistently slower. Without the settle run every number depended on which arm ran before it. The
  settle run is identical work in both arms.
* **What is reset, per scenario** — "cold" is meaningless otherwise:

  | scenario | reset before each run |
  | --- | --- |
  | select | the arm's selection state only: dropbox `.focus` + `build/focus.settings.gradle` + `build/moduleToDirMap.csv`; native `local.focus.properties`. Build outputs are deliberately **kept**, so the segment measures selection and not recompilation. |
  | dryrun / noop | nothing |
  | cold | `build/` of all 5 closure projects, in both arms |
  | publish | a fresh empty file repository per run |
  | full | the dropbox `.focus` marker is removed so `settings-all.gradle` applies; native gets no `-Pfocus` |

  The dependency cache and the daemon are never reset, so no arm is ever timed while provisioning
  dependencies.
* **Statistics:** median, min, max and median absolute deviation over the successful runs of each
  cell. Medians because one native publish run took 8045 ms against a 746 ms minimum, almost
  certainly external load on a shared machine. That run is **kept** in `runs.csv` rather than
  deleted, and it is why the native publish MAD (122 ms) is wider than the dropbox one (39 ms).

### The one adaptation, and why it was necessary

Dropbox Focus writes `focus.settings.gradle` and `moduleToDirMap.csv` **into `<module>/build/`**
`[F-OUT]`. Deleting that directory, which is what any "cold build" means, destroys the file the
`.focus` marker points at, and the next build dies before settings are evaluated:

```
* What went wrong:
Could not read script '.../features/feature-100/test/build/focus.settings.gradle' as it does not exist.
```

That is the open upstream issue #23 `[F-ISSUE23]`, reproduced here. Without an adaptation the
Dropbox arm has no cold scenario at all.

The adaptation: the two generated files are moved aside and restored around the delete. They are
selection state, not compile output, and relocating them out of `build/` is the workaround the
upstream reporter themselves suggests `[F-ISSUE23]`. **The plugin is not modified.** Both the raw
failure and the adapted timings were recorded.

No other adaptation was needed. In particular the Focus traversal (`evaluationDependsOn` on every
project, then every configuration's `ProjectDependency`s) worked against KMP's generated
configurations without special handling on Gradle 8.14.9: it found exactly the right set.

---

## 5. Parity: the two arms really did the same thing

Four gates. Each gate proves a different thing, over a different number of samples, so they are not
interchangeable.

**Selected projects** — all 5 runs, both arms.
[`selection-parity.json`](../benchmarks/results-dropbox-ab/selection-parity.json): both arms include
exactly `:feature-100-api`, `:feature-100-impl`, `:feature-100-test`, `:platform`,
`:platform-core`. `same_selection=true`; `matches_graph_closure=true` (equal to the closure computed
independently from `graph/graph.tsv`); `dropbox_generated_set_matches=true` (Focus's own
`moduleToDirMap.csv` lists the same 5). The native arm's own log line confirms the scale:
`included=5 graph=514`.

**Task graph** — **run 1 of each scenario only**, recomputed from the retained logs.
[`task-parity.txt`](../benchmarks/results-dropbox-ab/task-parity.txt): identical sorted `> Task ...`
lists in every scenario, select 95/95, dryrun 7/7, noop 95/95, cold 95/95, publish 86/86, unfocused
control 2131/2131. What covers **all 5 runs** is weaker but still per-run: the executed and
up-to-date counts in `runs.csv` match cell by cell in both arms (cold: 45 executed, 23 up-to-date;
unfocused control: 6 executed, 2098 up-to-date). So "identical task list" is proven for run 1 and
"identical task counts" for all 5.

**Test results** — all 5 cold runs, both arms.
[`test-output-parity.txt`](../benchmarks/results-dropbox-ab/test-output-parity.txt): sha256 over the
focused module's JUnit XML with timestamps normalised gives the same digest
`d4730c9660e686674c45f7d8cfded76173885f7ed7ef031d3336eaede2700706` in all ten runs. The arms
produced the same passing tests, not just the same wall clock.

**Published artifacts** — all 5 publish runs, both arms, plus a per-file comparison of run 5.
[`publish-output-parity.txt`](../benchmarks/results-dropbox-ab/publish-output-parity.txt): 80 files
per run in both arms, byte-stable across all five runs **within** each arm, with a different digest
**between** the arms. That difference was chased down rather than waved away
([`publish-parity-detail.txt`](../benchmarks/results-dropbox-ab/publish-parity-detail.txt), run 5):

* 55 files byte-identical;
* 15 are `maven-metadata*` and its checksums, which embed a `lastUpdated` wall-clock timestamp;
* the remaining 10 all descend from one file, `feature-100-api-js-0.1.0.klib`. Unpacking it shows
  only `default/ir/strings.knt` and `default/manifest` differ, and `strings.knt` yields an identical
  string list once each arm's fixture path is normalised: Kotlin/JS embeds the **absolute source
  file path** in the IR string table, which shifts the length prefixes, which changes
  `serializedIrFileFingerprints` / `serializedKlibFingerprint` in the manifest, which changes the
  klib's checksums, which changes the `.module` metadata recording them;
* 0 unexplained.

So the publish comparison is a genuine tie on identical work, and the byte difference is an artefact
of the two clones living at different absolute paths, not of focusing. Note the asymmetry with the
test gate: byte-identical output across both arms is proven for the **JUnit XML in all runs**, while
for the staged Maven repository what is proven is byte-stability within each arm plus a fully
classified, path-derived difference between them.

---

## 6. Behaviour of the plugin, from its source and these runs

Not timing claims; what the released artifact does.

* `FocusPlugin` hooks `settingsEvaluated` and applies either the generated per-module settings file
  (when `.focus` exists and no `focus`/`clearFocus` task is on the command line) or the static
  all-projects settings file `[F-PLUGIN]`. The marker is detected by file existence, and the
  task-name check compares the last path segment of each requested task against a fixed set.
* `CreateFocusSettingsTask.collectDependencies()` calls `evaluationDependsOn` on each reached
  project and then reads **every** configuration's `ProjectDependency`s `[F-COLLECT]`. That is why
  the generation step costs a full-graph configuration, and it is the line that breaks on Gradle 9.
* The generated settings file hard-codes the **absolute** path of `moduleToDirMap.csv` `[F-GEN]`, so
  the generated artefacts are not relocatable between checkouts, and they do not survive `clean`
  `[F-OUT]` `[F-ISSUE23]`.
* `notCompatibleWithConfigurationCache(...)` is declared on the generation task `[F-CC]`, so a
  project using the configuration cache cannot generate a focus file with the cache on.
* On Gradle 8.14.9 the generation run prints the Gradle 9 incompatibility deprecation notice.

---

## 7. What was not run

* **Tooling API / IDE model request.** Not measured, in either arm. This repository's own probe
  builds a `GradleConnector` without pinning an installation or a Gradle user home, so it would have
  used each fixture's wrapper version and the global Gradle home, which this experiment was not
  allowed to touch. The `--dry-run` scenario is the closest proxy present, isolating configuration
  plus task-graph time, and there the arms are 9 ms apart. **No Android Studio or IntelliJ sync was
  measured.**
* **Android.** `:android-app` and the two Android-targeted features were regenerated as JVM+JS.
* **Gradle 9 timings.** Impossible for the Dropbox arm's selection step; recorded as pass/fail only.
* **Upstream Focus `main`.** Not used; only the released 0.7.0 artifact.
* **Multi-selector focus sets.** Dropbox Focus selects one project at a time, so a multi-selector
  comparison has no Dropbox arm to run. The native filter accepts several selectors; that path is
  **not** part of this comparison.
* **A second machine, a second graph size, or a second focus set.** None. Every number here is one
  host, one 514-project graph and one 5-project closure.
* **Configuration cache and build cache.** Off in both arms.

Nothing in this report is estimated. Every number comes from
[`runs.csv`](../benchmarks/results-dropbox-ab/runs.csv) or
[`gradle9-compat.csv`](../benchmarks/results-dropbox-ab/gradle9-compat.csv).

---

## 8. Full result tables

Every cell below is a row of
[`summary.csv`](../benchmarks/results-dropbox-ab/summary.csv), reproducible from `runs.csv` with the
snippet in [the evidence README](../benchmarks/results-dropbox-ab/README.md#recompute-the-published-numbers-from-runscsv).

### (a) first selection or switch

| segment | arm | n | median | min | max | MAD | tasks executed | up-to-date |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| generate | dropbox | 5 | **9122 ms** | 7920 ms | 9751 ms | 629 ms | 2 | 5 |
| generate *(no generation step exists)* | native | 5 | **0 ms** | 0 ms | 0 ms | 0 ms | 0 | 0 |
| first-invocation | dropbox | 5 | **778 ms** | 727 ms | 874 ms | 25 ms | 6 | 62 |
| first-invocation | native | 5 | **861 ms** | 795 ms | 875 ms | 14 ms | 6 | 62 |
| end-to-end | dropbox | 5 | **9849 ms** | 8698 ms | 10625 ms | 776 ms | 8 | 67 |
| end-to-end | native | 5 | **861 ms** | 795 ms | 875 ms | 14 ms | 6 | 62 |

The native `generate` row is a literal zero, not a measurement: there is nothing to generate, so
there was no command to time. Those five rows carry `status=NOT-APPLICABLE` in `runs.csv`. The 83 ms
by which the native arm loses `first-invocation` is **not** a per-invocation penalty: in that
scenario the dropbox arm had just run its `focus` task against the same project directory, so its
daemon was warmer. The cleaner read of per-invocation overhead is the `--dry-run` row below, where
the gap is 9 ms.

### (b) repeat invocation, `--dry-run` (configuration + task graph only)

| arm | n | median | min | max | MAD | tasks executed |
| --- | --- | --- | --- | --- | --- | --- |
| dropbox | 5 | **714 ms** | 710 ms | 744 ms | 4 ms | 0 |
| native | 5 | **723 ms** | 703 ms | 733 ms | 7 ms | 0 |

### (b) repeat invocation, same tasks, nothing to do

| arm | n | median | min | max | MAD | tasks executed | up-to-date |
| --- | --- | --- | --- | --- | --- | --- | --- |
| dropbox | 5 | **758 ms** | 732 ms | 811 ms | 16 ms | 6 | 62 |
| native | 5 | **752 ms** | 736 ms | 776 ms | 1 ms | 6 | 62 |

### (c) cold compile + test of the identical closure

| arm | n | median | min | max | MAD | tasks executed | up-to-date |
| --- | --- | --- | --- | --- | --- | --- | --- |
| dropbox | 5 | **2911 ms** | 2718 ms | 3145 ms | 181 ms | 45 | 23 |
| native | 5 | **2938 ms** | 2679 ms | 3110 ms | 172 ms | 45 | 23 |

### (c) identical offline Maven publish into a fresh repository

| arm | n | median | min | max | MAD | tasks executed | up-to-date |
| --- | --- | --- | --- | --- | --- | --- | --- |
| dropbox | 5 | **756 ms** | 717 ms | 972 ms | 39 ms | 14 | 54 |
| native | 5 | **868 ms** | 746 ms | 8045 ms | 122 ms | 14 | 54 |

The 8045 ms native maximum is a single outlier on a shared machine, retained in the raw data. The
minima (717 ms vs 746 ms) are the honest statement of this scenario.

### (c) unfocused control: no selection in either arm

| arm | n | median | min | max | MAD | tasks executed | up-to-date |
| --- | --- | --- | --- | --- | --- | --- | --- |
| dropbox | 5 | **9035 ms** | 8352 ms | 10098 ms | 655 ms | 6 | 2098 |
| native | 5 | **9190 ms** | 8492 ms | 9930 ms | 263 ms | 6 | 2098 |

---

## 9. Reproducing the fixture

This is the methodology recorded with the original run, reproduced here so the setup is auditable.
**It was not re-executed for this commit**, which only publishes the report and the evidence files;
the numbers above come from the recorded CSV, not from a fresh run.

```sh
# 0. isolated workspace; nothing here writes to your main checkout
mkdir -p /tmp/focus-ab && cd /tmp/focus-ab
git clone --depth 1 --branch 0.7.0 https://github.com/dropbox/focus.git focus-upstream   # source only

# 1. two clones of this repository, same commit, same generated 514-project graph
for d in fixture-native fixture-dropbox; do
  git clone https://github.com/lomartins/gradle-kmp-focus.git "$d"
  (cd "$d" && git checkout 90bbd5cfafa76c71430b0636d4ca10fec32e796d \
     && python3 tools/generate_graph.py --features 128 --android-features 0 --seed 20261216 \
     && rm -rf android-app \
     && printf '\nfocus.kgpVersion=2.5.0\nfocus.agpVersion=8.13.2\n' >> gradle.properties)
done

# 2. Gradle 8.14.9, checksum-verified against this repository's own list
mkdir -p dist gradle-home && cd dist
curl -sSLO https://services.gradle.org/distributions/gradle-8.14.9-bin.zip
grep gradle-8.14.9-bin.zip ../fixture-native/gradle/distributions.sha256 | sha256sum -c -
unzip -q gradle-8.14.9-bin.zip && cd ..

# 3. the only fixture glue: the Dropbox arm's settings wiring
#    - fixture-dropbox/settings-all.gradle: 514 `include` + `projectDir` pairs transcribed
#      from graph/graph.tsv
#    - fixture-dropbox/settings.gradle.kts: plugins { id("com.dropbox.focus") version "0.7.0" }
#      with focus { allSettingsFileName.set("settings-all.gradle") }
#    fixture-native keeps this repository's own settings plugin, unchanged.

# 4. prime dependencies online once; every timed run afterwards is --offline
export GRADLE_USER_HOME=/tmp/focus-ab/gradle-home
export GRADLE=/tmp/focus-ab/dist/gradle-8.14.9/bin/gradle
"$GRADLE" -p fixture-dropbox --console=plain :feature-100-test:jvmTest :feature-100-test:jsNodeTest
"$GRADLE" -p fixture-native  --console=plain -Pfocus=:feature-100-test \
  :feature-100-test:jvmTest :feature-100-test:jsNodeTest

# 5. then the paired A/B: for each scenario and run, reset only what §4 lists, execute one
#    untimed settle invocation of the same arm, then time the invocation with a monotonic clock,
#    alternating which arm goes first on odd runs. 5 timed samples per cell after one warm-up.
```

A note on the host used: Gradle was given `-Xmx6g`, so a memory-constrained container or cgroup will
OOM-kill the daemon mid-run. The recorded runs were launched outside such a limit, and no other
heavy build was allowed to overlap them.
