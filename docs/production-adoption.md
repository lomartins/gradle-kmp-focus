# Production adoption guide

How to take the focusing mechanism in this repository and introduce it into a large, existing Kotlin
Multiplatform monorepo without a flag day, without a second project graph, and without claiming
results you have not measured.

**English** · [Português (Brasil)](production-adoption.pt-BR.md)

The target shape assumed throughout: 500 or more Gradle subprojects, features split into `api`,
`impl`, `test` and `sample` modules, convention plugins already living in an included build, and a
`settings.gradle(.kts)` that is either a long list of `include(...)` calls, a loop over directories,
or Dropbox Focus.

Read [`docs/design.md`](design.md) first for how the mechanism works, and
[`docs/limitations.md`](limitations.md) for what it costs. This guide is the migration path, not a
second description of the design.

**Contents**

1. [What this guide claims, and what it does not](#1-what-this-guide-claims-and-what-it-does-not)
2. [What the proof of concept actually does](#2-what-the-proof-of-concept-actually-does)
3. [What the PoC does not do, and your migration must](#3-what-the-poc-does-not-do-and-your-migration-must)
4. [Phase 0: an honest baseline](#4-phase-0-an-honest-baseline)
5. [Phase 1: choose one source of truth](#5-phase-1-choose-one-source-of-truth)
6. [Phase 2: inventory and compare before you flip anything](#6-phase-2-inventory-and-compare-before-you-flip-anything)
7. [Phase 3: wire the plugin inert, default full](#7-phase-3-wire-the-plugin-inert-default-full)
8. [Phase 4: enable selection for one team](#8-phase-4-enable-selection-for-one-team)
9. [Pitfalls that bite in a real monorepo](#9-pitfalls-that-bite-in-a-real-monorepo)
10. [Diagnostics](#10-diagnostics)
11. [Publishing and consumer parity](#11-publishing-and-consumer-parity)
12. [CI: shadow first, gates always](#12-ci-shadow-first-gates-always)
13. [Metrics that survive review](#13-metrics-that-survive-review)
14. [Promotion and rollback](#14-promotion-and-rollback)
15. [Versions: three different questions](#15-versions-three-different-questions)
16. [Keep it minimal](#16-keep-it-minimal)
17. [Sources](#17-sources)

---

## 1. What this guide claims, and what it does not

**Claims.** The mechanism in this repository is small, uses only long-standing public Gradle
`Settings` API, and is reproducible: every number in the README has a script and a committed log.
The migration below is ordered so that each phase is independently valuable and independently
abandonable, and so that no phase changes developer behaviour before a measurement and a diff have
agreed.

**Does not claim.**

* **No promised production gains.** The measurements in [`docs/benchmarks.md`](benchmarks.md) are
  one machine, one synthetic graph of 515 deliberately cheap modules, build cache and configuration
  cache off. They are not a multiplier to apply to your app. Your own numbers come from
  [§13](#13-metrics-that-survive-review).
* **No Android Studio sync claim.** What was measured is a Tooling API model fetch, labelled a proxy
  in [`docs/benchmarks.md`](benchmarks.md). End-to-end Studio sync, including indexing, is on the
  open roadmap in the [README](../README.md), unmeasured.
* **No configuration cache or Isolated Projects claim.** Both were off for every measurement. How
  focusing interacts with per-selection configuration cache entries is unmeasured
  ([`docs/limitations.md`](limitations.md)).
* **No Apple target claim.** Only JVM, Kotlin/JS (Node) and Android were exercised.
* **Focusing is not a security or authorization control.** Excluding a project from the build model
  hides it from *this invocation*, nothing more. It does not restrict access to source, does not
  enforce ownership, and must never be cited as an isolation boundary between teams. The only
  security-adjacent properties claimed anywhere here are supply-chain pinning
  ([`docs/versions.md`](versions.md), "Third-party distribution and support exception").

---

## 2. What the proof of concept actually does

### 2.1 The whole mechanism

[`FocusSettingsPlugin`](../build-logic/src/main/kotlin/dev/luisamartins/focus/settings/FocusSettingsPlugin.kt)
is a `Plugin<Settings>`. It loads a declared graph, resolves the selection, and then does exactly
two things per selected project:

```kotlin
resolution.projects.forEach { node ->
    settings.include(node.path)
    val descriptor = settings.project(node.path)
    descriptor.projectDir = File(rootDir, node.relativeDir)
}
```

`Settings.include(String)` takes **project paths, not file paths**, infers a directory from the path
relative to `rootDir`, and creates intermediate projects if they are absent; the directory is then
overridden through `ProjectDescriptor.setProjectDir(File)` `[G-INCLUDE]` `[G-DESC]`. Projects that
are not included are never configured, so Gradle never locates, compiles or evaluates their build
scripts. That is proven, not inferred, by
[`scripts/poison_check.sh`](../scripts/poison_check.sh): an unrelated module's build script is given
an `error(...)`, the full build fails, the focused build passes, and the file is restored and
re-verified against the generator.

The selection is read with `Settings.getProviders()` (Gradle 6.8), which is what keeps it
configuration-cache correct; see [`docs/versions.md`](versions.md) for the API floor.

### 2.2 Precedence and modes, as implemented

From [`FocusInput`](../build-logic/src/main/kotlin/dev/luisamartins/focus/graph/FocusInput.kt), the
first non-null of:

| Rank | Input | Constant | Note |
| --- | --- | --- | --- |
| 1 | Gradle property `focus` | `FocusInput.PROPERTY` | `-Pfocus=`, **and** `gradle.properties`, `org.gradle.project.focus`, `ORG_GRADLE_PROJECT_focus` `[G-GRADLEPROP]` |
| 2 | Environment `GRADLE_KMP_FOCUS` | `FocusInput.ENVIRONMENT` | for CI jobs and shells |
| 3 | `local.focus.properties`, key `focus` | `FocusInput.LOCAL_FILE` | git-ignored; the only input an IDE sync can supply |
| 4 | nothing set | | **full build** |

Modes, precisely:

* **default full.** No selection anywhere means every project in the graph is included, and
  `FocusResolution.mode` reports `full`.
* **explicit full override.** `-Pfocus=all` expands to every project in the graph
  (`ProjectGraph.expand`, `if (selector == "all")`). Membership equals the default, but the reported
  mode is `focused` and the source is recorded, which is what you want in a log when someone has
  pinned a selection in `gradle.properties` and then overridden it back to everything.
* **focused.** Any other selector set resolves to the transitive closure of the requested projects.

Selector forms, all from `ProjectGraph.expand`:

| Form | Example | Resolves to |
| --- | --- | --- |
| feature | `feature-100` | every module of that feature, narrowed by `focus.scopes` if set |
| feature + kind | `feature-100:impl` | exactly that module; **`focus.scopes` is ignored for this form** |
| project path | `:platform-core` | that one project |
| `all` | `all` | every project in the graph |

`-Pfocus.scopes=api,impl` only narrows the bare-feature form. That asymmetry is in the code, not a
documentation simplification: when a selector contains `:`, the kind filter is replaced by the
single kind named in the selector.

Every selection pulls the **full transitive forward closure** (`ProjectGraph.closure`, breadth
first, deterministic order). Focusing `feature-100` in the shipped graph yields 6 of 515 projects
(`:feature-100-api`, `-impl`, `-sample`, `-test`, `:platform`, `:platform-core`); `focusReport`
prints 7 because it counts the root project.

### 2.3 Fail-closed surface

Nothing degrades silently into "build everything" or "build nothing". The build fails on: an unknown
selector (with a did-you-mean list), an unknown module kind, a malformed `feature:kind:extra`, an
empty entry in a selector list, a selection that matches a feature but no module of the requested
kind, `focus.scopes` without a selection, an unknown scope, duplicate project paths, two projects
sharing a directory, a dangling edge, a self edge, a dependency cycle (iterative DFS, cycle
printed), and an Android module depending on a module that does not target Android. 33 unit tests in
[`build-logic/src/test`](../build-logic/src/test/kotlin/dev/luisamartins/focus/graph/ProjectGraphTest.kt)
cover these.

`GraphException` exists specifically so that a broken graph file is a build failure, not a quiet
fallback.

---

## 3. What the PoC does not do, and your migration must

This is the part to read before estimating the work. The PoC is a generated tree; your monorepo is
not.

| Concern | In the PoC | In your migration |
| --- | --- | --- |
| Graph authoring | `tools/generate_graph.py` writes `graph/graph.tsv` from scratch | the graph must be **derived from your existing build** and kept in step with it ([§5](#5-phase-1-choose-one-source-of-truth), [§6](#6-phase-2-inventory-and-compare-before-you-flip-anything)) |
| Module build scripts | every script is exactly `plugins { id("dev.luisamartins.focus.kmp-module") }`, and [`graphValidate`](../build-logic/src/main/kotlin/dev/luisamartins/focus/root/FocusRootPlugin.kt) **fails if a script declares anything else** | real modules have real scripts; that specific check must be dropped or replaced ([§7.5](#75-graphvalidate-is-poc-shaped)) |
| Dependency declaration | declared once in the graph, applied by `KmpModulePlugin` | you probably keep declarations in build scripts and use the graph only for membership; then drift control is a *test*, not a structural guarantee |
| Project layout | flat paths, hand-mapped directories, no implicit intermediate projects | nested paths, hybrid root/leaf directories, `includeFlat`, custom mappings ([§7.2](#72-registering-paths-directories-parents-and-custom-mappings)) |
| Non-dependency requirements | none exist | substitutions, test fixtures, lint/baseline modules, install-only app modules ([§7.3](#73-non-dependency-requirements-and-direct-internal-edges)) |
| Cross-project configuration | the root plugin touches only the root; no convention plugin walks the tree | convention plugins and root scripts that reach across projects are the single biggest source of breakage ([§9.2](#92-cross-project-configuration-in-convention-plugins)) |
| Variants | single-variant KMP modules, no flavours | build types, product flavours, test fixtures, `androidHostTest` / `androidDeviceTest` ([§8.4](#84-source-sets-and-variants)) |
| Reverse dependencies | not modelled at all | CI affected-module selection needs them, and focusing does not provide them ([§12.4](#124-reverse-dependencies-are-a-separate-problem)) |
| Publishing | one local file repository, nothing uploaded | real coordinates, staging repositories, release order ([§11](#11-publishing-and-consumer-parity)) |
| Configuration cache / Isolated Projects | off | you will want both; interaction unmeasured here |

---

## 4. Phase 0: an honest baseline

Do not compare a filtered build against an untuned one. Before touching `settings.gradle.kts`:

1. Apply the standard large-project tuning first: `org.gradle.parallel`, `org.gradle.caching`,
   `org.gradle.tooling.parallel`, tuned `org.gradle.jvmargs`, and the configuration cache
   `[A-LARGE]`. If a plain tuning pass gives you most of the win, stop here; that is a cheaper
   outcome than a graph migration.
2. Record the baseline with `gradle-profiler`, using `idea-sync` / `studio-sync` scenario blocks and
   `--measure-config-time` for the configuration component `[P-SYNC]` `[P-MEASURE]`.
3. Record the three numbers you will be judged on later, per scenario: wall clock, Gradle's own
   reported duration, and **the number of configured projects**. The third one is what makes a later
   comparison honest, because a faster run that did less work must be visible as such.
4. Write the baseline down in the repository, not in a spreadsheet nobody can find.

Gradle's own `--configure-on-demand` is worth a measurement in the same pass: it is incubating, it
always configures the root project, and it pulls in projects reached through project dependencies
and task-path dependencies `[G-COD]`. If it is enough for your build, you have avoided this whole
migration.

---

## 5. Phase 1: choose one source of truth

### 5.1 Two permanent graphs is the failure mode

The mechanism needs, at settings time, a mapping from project path to directory plus enough
dependency information to compute a forward closure. There are only three honest places that can
live, and **exactly one of them may be permanent**:

| Option | Source of truth | What it costs | When to pick it |
| --- | --- | --- | --- |
| **A. Derive** | your existing `settings.gradle.kts` and build scripts stay authoritative; a generator writes the graph file as a build artefact, regenerated and verified in CI | a generator plus a drift gate; the graph is never hand-edited | the default choice for a large existing monorepo |
| **B. Declare** | the graph file is authoritative for *membership and directories*; dependencies stay in build scripts | the graph becomes a review surface; drift between graph edges and real dependencies must be tested | when `settings.gradle.kts` is already generated or loop-based |
| **C. Unify** | the graph is authoritative for membership *and* dependency declarations, as in this PoC | the most invasive; every module script must be rewritten to take its dependencies from the graph | greenfield, or a monorepo already generating its build scripts |

Pick one and write the decision down. The anti-pattern to avoid is keeping a hand-maintained
`settings.gradle.kts` *and* a hand-maintained graph file: two permanent graphs drift, and the drift
surfaces as "my module disappeared" on someone else's machine.

Note that the PoC takes option C, which is why its `graphValidate` is so strict. If you take option
A or B, you inherit the settings plugin and the resolution logic, not that validation task's
assumptions.

### 5.2 The minimum the graph must carry

For membership only (options A and B) each record needs:

* the Gradle project path, exactly as `include` would receive it;
* the project directory, relative to the root;
* the forward edges to other projects in the build.

Everything else in [`graph/graph.tsv`](../graph/graph.tsv) (kind, platforms, feature group) exists to
serve the PoC's selector grammar and its module plugin. Keep what your selectors need and drop the
rest. TSV is not required; a file format is required. See [§16](#16-keep-it-minimal).

### 5.3 Migrating from Dropbox Focus specifically

If you are on `com.dropbox.focus` today, three mechanical facts decide the migration shape, all
established from its source in [`docs/research.md`](research.md) §2:

* **Its graph is derived at full cost.** `CreateFocusSettingsTask.collectDependencies()` calls
  `evaluationDependsOn(project.path)` per node and scans **all** configurations of every reachable
  project `[F-COLLECT]`. Any invocation whose task names end in `focus`, `createFocusSettings` or
  `clearFocus` deliberately loads the full settings file `[F-PLUGIN]`. So focusing costs a full
  configuration, and only later invocations are cheap.
* **Its state lives in `build/`.** The generated settings file defaults into the module's build
  directory, so a `clean` or a Rebuild deletes the file the `.focus` marker points at
  `[F-OUT]` `[F-ISSUE23]`. Your replacement must keep selection state out of any task output
  directory.
* **It is on Gradle 8.** It calls `ProjectDependency.getDependencyProject()`, removed in Gradle 9.0.0
  `[F-COLLECT]` `[G-DEPPROJ]` `[G-PD]`; the tracking issue and its fix PR have both been open since
  2025-09-05 `[F-ISSUE54]` `[F-PR55]`.

Practical consequence for the migration: Focus's own task output is a legitimate **seed** for your
graph (it already knows the closure) but a terrible **source of truth** (it is derived, it lives in
`build/`, and on Gradle 9 it does not run). Generate the graph once from it or from your settings
file, then move the authority to option A or B and delete the plugin in the same change that stops
reading `.focus`.

Because Focus scans all configurations without filtering, its closures are often much larger than a
compile closure; one public report puts a best case at ~200 projects and typical cases at 600 or
more `[T-JB]`. Expect your first derived closures to be smaller, and treat that difference as
something to explain in [§6](#6-phase-2-inventory-and-compare-before-you-flip-anything), not as a
free win.

---

## 6. Phase 2: inventory and compare before you flip anything

This phase changes nothing a developer sees. Its only output is a diff and a decision.

### 6.1 Capture the current full membership and edges

From the unmodified build, with no focusing in place:

```bash
# illustrative production equivalent; names will differ in your build
./gradlew -q projects --all > /tmp/baseline-projects.txt
./gradlew -q :module:dependencies --configuration compileClasspath > /tmp/baseline-edges.txt
```

Two cautions that matter more than the exact commands:

* **Declared edges and resolved edges are not the same graph.** Gradle's own deprecation note for the
  API Focus relies on says plainly that "inspecting only the declared `ProjectDependency`s may miss
  transitive or substituted project dependencies", and points at the full `ResolutionResult` as the
  way to discover the real set `[G-DEPPROJ]`. A resolution is far too expensive for a settings-time
  filter, so the honest position is: your graph is a *declaration* graph, and the parity gates in
  [§12.3](#123-the-gate-suite) are what catch the difference.
* **Scan the configurations you actually care about.** Focus scans every configuration, which is how
  test fixtures drag in the world `[F-COLLECT]`. Decide explicitly which configurations contribute
  edges, and record the decision next to the graph.

### 6.2 Produce the candidate graph and diff both sides

Compare two things, separately, and gate on both:

1. **Membership.** The set of project paths in the candidate graph must equal the set from
   `projects --all`, with no additions and no omissions. Compare directories too; a project whose
   `projectDir` is wrong will configure, and then fail in a way that points nowhere near the graph.
2. **Edges.** For each project, the candidate edge set versus the declared project dependencies.
   Classify every difference before proceeding:
   * *missing edge* (real dependency absent from the graph): will produce an under-sized closure and
     a "project not found" or unresolved-reference failure under focus. Must be zero.
   * *extra edge* (graph edge with no real dependency): only wastes configuration. Tolerable in
     small numbers; record them, because they are where measured gains quietly go.
   * *substituted or dynamic edge*: not visible in declarations `[G-DEPPROJ]`. Model it explicitly
     ([§7.3](#73-non-dependency-requirements-and-direct-internal-edges)).

A worked diff from this repository, for one feature, using the real graph records:

```
:feature-100-api     features/feature-100/api     api     jvm,js  feature-100  api@:platform
:feature-100-impl    features/feature-100/impl    impl    jvm,js  feature-100  api@:feature-100-api
:feature-100-sample  features/feature-100/sample  sample  jvm,js  feature-100  implementation@:feature-100-impl
:feature-100-test    features/feature-100/test    test    jvm,js  feature-100  testImplementation@:feature-100-api,testImplementation@:feature-100-impl
:platform            platform                     platform jvm,js,android platform api@:platform-core
:platform-core       platform/core                platform jvm,js,android platform
```

Reading it as a reviewer would: `impl` depends on its own `api` with `api` scope, the feature `api`
depends on the `:platform` hub, and the hub re-exports `:platform-core` through an `api` edge. So
the closure of `feature-100` is 6 projects, and the only way to get a seventh is to add an edge.
`feature-007-impl` shows the cross-feature case: `implementation@:feature-002-api` and
`implementation@:feature-005-api`, so focusing `feature-007` pulls two other features' `api` modules
and nothing of their `impl`. If your production diff cannot be read that way in a pull request, the
graph is too clever.

### 6.3 Gate the diff, then stop

Phase 2 ends with a CI job that regenerates the candidate graph and fails on any membership
difference or any missing edge. Nothing else changes yet. If that job is red for a week, the graph
is not ready and no developer has been affected.

---

## 7. Phase 3: wire the plugin inert, default full

### 7.1 Where the plugin goes

Apply the settings plugin from an included build, the same way this repository does
([`settings.gradle.kts`](../settings.gradle.kts)):

```kotlin
pluginManagement {
    includeBuild("build-logic")
    repositories { gradlePluginPortal(); mavenCentral(); google() }
}

plugins {
    id("dev.luisamartins.focus.settings")
}
```

Keep **one** `settings.gradle(.kts)` at the standard location. There is a one-to-one correspondence
between a `Settings` instance and the settings file `[G-SETTINGS-ONE]`, and the escape hatches are
gone: `-c` / `--settings-file` and `-b` / `--build-file` were deprecated in Gradle 7 along with
`StartParameter.setSettingsFile` `[G-NOC]` `[G-NOC8]`. Gradle's own deprecation note recommends
property-driven conditional logic in settings for exactly this Maven-profile-like use case
`[G-NOC]`, which is what a selection property is.

With no selection set anywhere, the plugin includes the whole graph. That is the inert state: the
build behaves as before, but every invocation now logs the mode, source, selector list and project
counts, which is your first real diagnostic.

### 7.2 Registering paths, directories, parents and custom mappings

Three things go wrong here in real repositories.

**Nested paths materialise parents.** `include(":a:b")` creates `:a` if it is absent `[G-INCLUDE]`.
An implicitly created parent has a directory derived from the path and no build script, which is
usually harmless and occasionally not: it appears in `allprojects`, it is in the Tooling API model,
and it changes your configured-project count. Two ways out, both legitimate:

* keep production paths as they are, accept the implicit parents, and count them in your metrics;
* flatten paths and map directories explicitly, as the PoC does (`:feature-100-api` living in
  `features/feature-100/api`), so the included project count equals graph records plus the root
  ([`docs/design.md`](design.md), "Hybrid root/leaf directories").

**Hybrid root/leaf directories.** `platform/` in this repository is both a project and the parent
directory of `platform/core`. That works because each record carries its own directory and the
plugin sets it explicitly. If you have the same shape, make sure the parent record appears in the
graph rather than being materialised implicitly, otherwise selecting only the child silently gives
you a parent project that nobody declared.

**Custom mappings.** Any project whose directory does not follow from its path needs its own record;
there is no inference to rely on. `Settings.includeFlat` exists for non-hierarchical layouts if you
prefer it `[G-FLAT]`, but mixing `includeFlat` with explicit `projectDir` assignment in one build is
harder to review than one uniform mapping.

Validate all of this mechanically, not by reading: the PoC's `graphValidate` fails when a record's
directory is missing, and when two records share a directory.

### 7.3 Non-dependency requirements and direct internal edges

Some projects must be in the build even though no project dependency points at them. Common cases:

* a module pulled in by `dependencySubstitution` or a composite-build substitution, which never
  appears as a declared `ProjectDependency` `[G-DEPPROJ]`;
* test fixtures or shared test utilities consumed through a configuration your scan excluded;
* lint, baseline or codegen modules referenced by task wiring rather than by a dependency;
* an application module needed so that an `install*` task exists, while nothing depends on it.

Model these as **explicit edges in the graph**, with a scope that says so. The PoC's scopes are
`api`, `implementation` and `testImplementation`
([`DependencyScope`](../build-logic/src/main/kotlin/dev/luisamartins/focus/graph/ProjectGraph.kt));
adding a fourth, inert scope that affects closure membership but declares no dependency is a
small change in one enum and one `when` block, and it is far better than a hand-maintained "always
include these" list sitting outside the graph. Whatever you choose, there must be exactly one place
a reviewer looks to answer "why is this project in my build".

### 7.4 Never configure projects to discover the graph

This is the rule that separates the approach here from Focus. Do not call `evaluationDependsOn`, do
not iterate `project.configurations` at settings time, and do not add
`gradle.rootProject { subprojects { ... } }` to compute membership. Focus does all three
`[F-COLLECT]` `[F-PLUGIN]`, which is why focusing there costs a full configuration, why the task is
marked `notCompatibleWithConfigurationCache` `[F-CC]`, and why its Isolated Projects feature request
names the `subprojects { }` call as the blocker `[F-ISSUE44]`.

Read a file. Resolve a closure. Call `include`. Settings-time decisions belong in settings, where
Isolated Projects treats the resulting data as immutable `[G-IP-IMMUTABLE]`.

### 7.5 `graphValidate` is PoC-shaped

[`GraphValidateTask`](../build-logic/src/main/kotlin/dev/luisamartins/focus/root/FocusRootPlugin.kt)
checks four things: the graph file is in canonical generated form, every record has a directory,
every record has a `build.gradle.kts`, and that build script contains **nothing but the shared
module plugin**. The first three transfer to production unchanged. The fourth is specific to a
generated tree and will fail on every real module; drop it, or replace it with a check you actually
want (for example: the script applies one of your approved convention plugins).

Do not drop the canonical-form check. It is what stops hand edits from accumulating in a file that
is supposed to be generated.

**Known defect at the published commit.** On an unmodified checkout of `90bbd5c`, `./gradlew
graphValidate` fails with exactly one problem, "graph file is not in canonical form". The cause is a
header mismatch, not graph drift: `tools/generate_graph.py` writes a seventh comment line
(`# invocation: --features 128 --android-features 2 --seed 20261216`) that
`ProjectGraph.Companion.HEADER` does not contain, so `graph.serialize()` can never equal the file it
was parsed from. The 515 records themselves are canonical, sorted by project path, and every other
check in the task (directory present, build script present and expected, source root present) runs
and passes. If you copy this task, make the serialized header the single definition of the header,
or exclude comment lines from the comparison; and run the task once on a clean checkout before you
make it a CI gate.

---

## 8. Phase 4: enable selection for one team

Only now does anyone's workflow change, and only for volunteers.

### 8.1 Command line

PoC commands, runnable in this repository exactly as written:

```bash
./gradlew -Pfocus=feature-100 focusReport
cat build/focus/projects.txt
./gradlew -Pfocus=feature-100 :feature-100-test:jvmTest :feature-100-test:jsNodeTest
./gradlew -Pfocus=feature-100,feature-007:api build
./gradlew -Pfocus=all focusReport
./gradlew graphValidate
./gradlew --project-dir build-logic test
```

The focus-report, `all`, default-full, `graphValidate` and `build-logic test` commands above were
re-executed on this commit while this guide was written; `graphValidate` currently fails on the
canonical-form check described in [§7.5](#75-graphvalidate-is-poc-shaped), which is a defect in the
generated header, not a graph problem. The compile-and-test commands are the README's and were
verified in the original delivery, not re-run here.

Production equivalents are the same shapes with your own paths and task names; the property name is
`FocusInput.PROPERTY`, so if you rename it, rename it in that one constant.

Note what `gradleProperty` resolves `[G-GRADLEPROP]`: `-P` on the command line, system properties
prefixed `org.gradle.project.`, environment variables prefixed `ORG_GRADLE_PROJECT_`, then
`gradle.properties` in the Gradle User Home, the build root, and the Gradle installation directory.
It does **not** read subproject `gradle.properties` or dynamically set project properties. The
useful consequence is that a CI job can set `ORG_GRADLE_PROJECT_focus`; the dangerous one is in
[§9.4](#94-gradleproperties-shadowing-the-selection).

### 8.2 IDE

An IDE sync passes no `-P` arguments, so the selection has to come from a file or the environment.
That is the entire reason `local.focus.properties` exists; it is git-ignored, and the `ide-file`
benchmark arm passes no command line argument at all
([`docs/benchmarks.md`](benchmarks.md), "IDE sync proxy").

```properties
# local.focus.properties, git-ignored, at the build root
focus=feature-100
```

Three things to tell your developers, in writing:

* the same selection is reproducible on the command line with `-Pfocus=`, which is what makes a bug
  report actionable;
* the file must stay out of version control and out of any `build/` directory, which is the lesson
  from Focus's generated settings file being deleted by `clean` `[F-OUT]` `[F-ISSUE23]`;
* what is measured here is a Tooling API model fetch, not a Studio sync. IntelliJ's own "unload
  modules" is a different, IDE-local mechanism with different trade-offs, and it is explicitly not
  shared through version control `[I-UNLOAD]`.

### 8.3 Targeted tasks and aggregate tasks

An unqualified task name is a *selector*: it runs that task in the invocation project and its
subprojects `[G-CLI-SEL]` `[G-TASKSEL]`. Under a focused build the set of subprojects is smaller, so
`./gradlew test` means something narrower than the developer expects. Consequences, from
[`docs/limitations.md`](limitations.md):

* aggregate tasks become partial, so CI must not run focused;
* anything walking `allprojects` or `subprojects` sees the subset, which includes coverage
  aggregation, dependency reports and release verification;
* a task path outside the closure fails with "project not found", which is correct and fail-closed,
  but is not the error message developers associate with "I forgot to widen my selection".

Mitigation that costs nothing: the lifecycle log line
(`focus: mode=... source=... selectors=... included=... graph=...`) is printed on every invocation.
Teach people to read it before filing a bug, and quote it in your issue template.

### 8.4 Source sets and variants

Focusing selects **projects**, not variants, source sets or configurations. Build types, product
flavours and test fixtures are untouched; what changes is which projects exist in the model
([`docs/research.md`](research.md) §2.5). Two practical notes for KMP:

* source-set layout is identical in both modes for the projects the two modes share, which is what
  makes switching modes cheap for IDE state;
* for Android KMP library modules, `com.android.kotlin.multiplatform.library` is single-variant by
  design, with `androidMain` / `androidHostTest` / `androidDeviceTest` and explicit test opt-in
  `[A-KMP-PLUGIN]` `[A-KMP-MIGRATE]`, which removes most of the variant question from this
  migration. Keep the sample application in a separate `com.android.application` module.

Enable the Android target only on the modules that need it; AGP's supported Gradle window is
narrower than Kotlin's ([`docs/limitations.md`](limitations.md), [`docs/versions.md`](versions.md)).

---

## 9. Pitfalls that bite in a real monorepo

### 9.1 Type-safe project accessors

Type-safe project accessors are an incubating feature enabled with
`enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")` in the settings file; accessors are derived
from project paths (`:commons:utils:some:lib` becomes `projects.commons.utils.some.lib`), and
Gradle's own documentation states that "incorrectly specified projects in Kotlin DSL scripts trigger
compilation errors" `[G-TYPESAFE]`. Since the accessors come from the build's project paths, a
script that references a project excluded by the current selection has nothing to resolve against,
and the failure arrives as a script compilation error rather than as a focus diagnostic.

This repository does **not** enable the feature preview, so the interaction is not exercised by any
test here; treat the paragraph above as a documented mechanism to verify in your own shadow phase,
not as a measured result. Mitigations, cheapest first:

1. Put the check in the shadow job: build a representative focused selection and confirm the scripts
   compile. This is a one-line addition to the gate suite and tells you the truth about your own
   build.
2. Keep cross-feature references pointing at projects that are always in the closure (a `platform`
   hub, as here) so the accessor set a script needs is implied by its own dependencies.
3. If a script must reference a project it does not depend on, that is a non-dependency requirement:
   model it as an edge ([§7.3](#73-non-dependency-requirements-and-direct-internal-edges)) so the
   accessor exists whenever the script does.
4. As a last resort, use `project(":path")` notation in the few scripts that need it; it fails at
   execution rather than compilation, which some teams find easier to diagnose.

### 9.2 Cross-project configuration in convention plugins

This is the biggest practical risk, and the one the PoC cannot show you, because its root plugin
touches only the root project and asserts so.

Any build logic that reaches across the project tree, typically
`allprojects { }` / `subprojects { }` in the root script or inside a convention plugin, interacts
badly with a changing project set: it either silently applies to fewer projects than before (quiet
behaviour change) or references a project that is not in the model (hard failure). Focus's own
upstream issue "after running `:project:focus` unrelated projects fail to configure" has been open
since 2023 with eight comments and no reproducer, and the plausible mechanism given its source is
exactly this pattern; the plugin itself uses `gradle.rootProject { subprojects { ... } }`
`[F-ISSUE37]` `[F-PLUGIN]`.

Mitigations, in order of value:

1. **Inventory the reaches before Phase 4.** Grep for `allprojects`, `subprojects`,
   `project(":` , `rootProject.project`, `evaluationDependsOn` and `findProject` across the build
   logic and the root script. The count is your real migration backlog.
2. **Convert each one to per-project convention plugins.** Google's large-project guidance already
   recommends `pluginManagement { includeBuild("build-logic") }` with typed binary convention
   plugins `[A-LARGE]`, and Gradle 9 deprecates implicit property and method lookup in parent
   projects as "fundamentally incompatible with Isolated Projects" `[G-IP-PARENT]`. So this work is
   not focus-specific; it is the same work Isolated Projects requires, which makes it easy to fund.
3. **Make the remaining reaches fail loudly.** `findProject(":x") ?: error(...)` beats a silent null.
4. **Gate it.** A focused build of a representative selection, in CI, catches the regression the
   day someone adds a new `subprojects { }`.

### 9.3 Reports and verification that walk the whole build

Coverage aggregation, dependency locking verification, license reports and release checks must run
unfocused. Do not try to make them selection-aware; run them in the full-mode CI job that you are
keeping anyway ([§12.1](#121-ci-must-not-run-focused)).

### 9.4 `gradle.properties` shadowing the selection

Because the selection is a Gradle property, a `focus=` line committed to the build root
`gradle.properties`, or exported as `ORG_GRADLE_PROJECT_focus` in a shell profile, pins a selection
for everyone who inherits it `[G-GRADLEPROP]`. The symptom is "CI is green but my colleague's build
skips half the repo", and it is invisible unless you read the log line.

Mitigations: never commit `focus=` to a tracked properties file; add a CI assertion that the
committed `gradle.properties` contains no selection key; and rely on the printed
`source=` field, which names exactly which input won (`-Pfocus`, `env GRADLE_KMP_FOCUS`,
`local.focus.properties` or `default`).

### 9.5 Graph staleness and caching

[`GraphLoader`](../build-logic/src/main/kotlin/dev/luisamartins/focus/graph/GraphLoader.kt) caches
the parsed graph keyed by absolute path, last-modified stamp and length, so an edited graph is never
served stale within a daemon. Two things follow for production: a graph written by a task into a
build directory would be an input whose identity changes under you (another reason the graph is not
a task output), and any tool that rewrites the graph with an unchanged length and timestamp, such as
an aggressive checkout, is the one case that can fool the key. Generating the graph in CI and
committing it, or verifying it with `--check`, removes the question.

The PoC also supports `-Pfocus.graph=<relative path>` for pointing at an alternative graph file,
which is how a migration can run the old and the candidate graph side by side without branching.

---

## 10. Diagnostics

What the mechanism gives you out of the box, and what to ask for first when a developer reports
something odd:

| Signal | Where it comes from | What it answers |
| --- | --- | --- |
| `focus: mode=... source=... selectors=... requested=... included=... graph=...` | `FocusSettingsPlugin`, every invocation | which input won, and how many projects were included out of how many declared |
| `build/focus/projects.txt` | `focusReport`; mode, source, selectors, requested set, graph file, counts, then every included project with its directory | the exact membership, as a file you can diff |
| `graphValidate` failure list | `GraphValidateTask`, all problems at once | drift between the graph and the working tree |
| fail-closed selector messages | `ProjectGraph.expand`, with a did-you-mean list | typos, wrong kind, selectors that match nothing |
| `focus: project :x applies ... but is not declared in <graph>` | `KmpModulePlugin` | a module that exists on disk but not in the graph |

Two conventions worth adopting: require the `focus:` log line in every bug report, and make
`focusReport` output an artefact of the shadow CI job so that a membership regression is a diff, not
an argument.

---

## 11. Publishing and consumer parity

### 11.1 What the PoC proved

[`scripts/publish_check.sh`](../scripts/publish_check.sh) publishes to a local **file** repository;
nothing is uploaded anywhere, and no credentials exist in this repository. It proves four things in
order:

1. staging only `:feature-100-api` produces a repository whose Gradle Module Metadata carries the
   real target variants (`jvmApiElements`, `jsApiElements`, ...);
2. a **separate consumer build** ([`verification/consumer`](../verification/consumer)) that knows
   nothing about the producer fails against that leaf-only repository with
   `Could not find dev.luisamartins.focus:platform:0.1.0`, because the `api` edge is in the metadata
   but the dependency was never staged;
3. staging the focused closure makes the same consumer compile and pass, with the transitive
   `platform@jvm` and `platform-core@jvm` values asserted;
4. separately, the paired `publish` benchmark shows both variants executing the same 13 tasks and
   writing a byte-identical 80-file repository, verified by digest
   ([`docs/benchmarks.md`](benchmarks.md)).

That is the whole claim: **a focused publish is correct for what it stages, and a leaf alone is not
a release.**

### 11.2 Staging parity in your own build

Reproduce the same two-sided check before any focused invocation is allowed to publish anything:

```bash
# PoC, exactly as shipped
scripts/publish_check.sh feature-100

# illustrative production equivalent
./gradlew -Pfocus=<selection> -PstagingDir=build/staging-closure publishAllPublicationsToStagingRepository
./gradlew --project-dir verification/consumer -PstagingRepo=<abs path> -Pcoordinates=<group:artifact:version> test
```

The consumer must be an independent build resolving from the staged repository only, with no
`includeBuild` and no project dependency back into the producer. A consumer inside the same build
proves nothing, because it resolves project dependencies instead of published metadata.

### 11.3 Missing or unpublished siblings and transitives

Three distinct failure modes, worth naming separately because they produce different errors:

* **Unstaged transitive.** The POM and module metadata reference a coordinate that is not in the
  staging repository. Caught by §11.2 case 2; the fix is to stage the closure, not to prune metadata.
* **Unpublished KMP targets.** A Kotlin Multiplatform library publishes one Maven publication per
  target plus an umbrella root publication (`kotlinMultiplatform`) that references them. Publishing
  only the root writes a `*.module` file describing the target-specific publications "but the
  targets themselves remain unpublished" `[K-PUB]`. Under a focused selection you can produce exactly
  that if the selection includes the module but your task selector does not cover its target
  publications: use `publishAllPublicationsTo<Repo>` or `publishToMavenLocal` `[K-PUB]`.
* **Android artefacts.** "By default, no artifacts of an Android library are published"; Android
  needs explicit configuration `[K-PUBANDROID]`.

Host requirements belong in the same conversation: Kotlin/Native cross-compiles `.klib` artefacts
from any host, but a Mac is required when there are cinterop dependencies, CocoaPods integration, or
final Apple binaries to build or test, and **all artifacts should be published from a single host to
avoid duplicate publications** `[K-HOST]`. Nothing on Apple targets was exercised in this
repository.

### 11.4 Coordinates and release order

A focused publish stages a subset, so coordinates and ordering become your problem:

* **Version alignment.** Every module in the closure must be published at a version the consumer can
  resolve together. In the PoC, group and version come from one place
  (`KmpModulePlugin.GROUP` / `VERSION`, overridable with `-Pfocus.version`); in production, keep the
  equivalent single source and never let a focused publish invent a version the full release does
  not know about.
* **Order.** Publish the closure, not the leaf, and publish dependencies before dependants within a
  staging repository. The two-sided check in §11.2 makes a wrong order a test failure rather than a
  consumer incident.
* **The full release stays authoritative.** Until the shadow phase in
  [§12](#12-ci-shadow-first-gates-always) has shown parity for a full release cycle, a focused
  publish is a *staging* convenience and the unfocused release pipeline remains the thing that ships.
  Do not swap them on the strength of a green consumer test.

No production credentials, no live deployment and no remote repository are involved anywhere in this
guide. Everything above runs against a local file repository.

---

## 12. CI: shadow first, gates always

### 12.1 CI must not run focused

State it as a rule, with the reason: focusing removes projects, so aggregate tasks become partial
([`docs/limitations.md`](limitations.md)). The full-mode job stays exactly as it is, and remains the
merge gate, for the entire migration.

### 12.2 The shadow job

Add a second, non-blocking job that runs focused selections in parallel with the real one. It should:

* pick a small set of representative selections (one leaf, one feature, one cross-feature, one
  `all`), set through `ORG_GRADLE_PROJECT_focus` or the environment variable;
* publish `build/focus/projects.txt` and the `focus:` log line as artefacts;
* run the gate suite below;
* report, never block.

Promote it to blocking only when it has been green for a defined period on real traffic.

### 12.3 The gate suite

Eight gates. Each one exists because its absence produces a specific incident.

| # | Gate | What it catches | PoC analogue |
| --- | --- | --- | --- |
| 1 | **Membership and edge drift** | the graph no longer matches the build | `graphValidate`, plus the §6.2 diff |
| 2 | **Unknown selections fail** | a typo silently widening or narrowing a build | `-Pfocus=feature-999`, `-Pfocus=feature-100:widget`, `-Pfocus.scopes` without a selection |
| 3 | **Missing edges** | an under-sized closure | focused build of a selection whose closure must contain a known sibling; assert it appears in `projects.txt` |
| 4 | **Positive parity** | focused and full disagreeing on the same work | same tasks both modes, identical task paths and outcomes, identical outputs where comparable |
| 5 | **Negative isolation** | excluded scripts being evaluated after all | [`scripts/poison_check.sh`](../scripts/poison_check.sh) |
| 6 | **KMP hosts, targets and clean consumer** | a publication that cannot be consumed | [`scripts/publish_check.sh`](../scripts/publish_check.sh) plus [`verification/consumer`](../verification/consumer) |
| 7 | **No publishing from a focused invocation** | a partial release reaching a real repository | assert the release pipeline's selection source is `default` |
| 8 | **Graph is fail-closed** | a corrupt graph degrading into "build everything" | the 33 unit tests in `build-logic/src/test` |

Gate 4 deserves one sentence of precision: parity means the same task paths with the same outcomes
and the same outputs, not the same duration. The publish benchmark is the model to copy, because it
fingerprints the produced repository and refuses to report a timing when the digests diverge
([`docs/benchmarks.md`](benchmarks.md)).

### 12.4 Reverse dependencies are a separate problem

The closure is **forward only**. If `:feature-007-impl` is focused, modules that depend on it are
not in the build, and no task that would need them exists. That is correct for "build this feature"
and wrong for "check I did not break anyone"; the mechanism does not address it, and Focus does not
either, because nothing in it computes reverse edges `[F-COLLECT]`
([`docs/research.md`](research.md) §2.4).

Pick one of two answers and write it down:

* **CI runs unfocused.** Reverse-dependency safety comes from the full build on every merge. This is
  the default, and it costs nothing new.
* **CI computes reverse closure from the same graph.** If you want affected-module CI, invert the
  edge list you already have; the graph file is the right input because it is declarative and cheap
  to read. Then remember the caveat that declared edges can miss substituted or dynamic ones
  `[G-DEPPROJ]`, so an affected-module job built on them needs a periodic full run to stay honest.

Either way, a developer's focused build is not evidence that consumers still compile.

---

## 13. Metrics that survive review

Copy the protocol in [`docs/benchmarks.md`](benchmarks.md) rather than inventing one, because its
controls are what make the numbers arguable:

* an experiment-local `GRADLE_USER_HOME`, no global init scripts, no build scan, no remote cache;
* pinned Gradle, KGP and JDK;
* dependencies primed once, then every timed run `--offline`;
* one discarded warm-up round per scenario and variant;
* variants in **alternating pairs with the order reversed inside each pair**, so machine drift
  cannot favour one side;
* `n = 5` measured runs per variant per scenario, reported as median with MAD, plus min and max;
* every run records wall clock, Gradle's reported duration, **the number of configured projects**
  and task outcome counts, so a faster run that did less work is visible as such.

Two rules on top of that:

1. **Same tasks, both arms.** If the arms run different task sets, you are measuring scope, not
   focusing. State the task list in the results table.
2. **Report sample size, spread and scope with every number.** A median without `n` and MAD is not a
   measurement, and a number without the configured-project count cannot be checked.

Scenarios worth having: configuration only, up-to-date, cold compile of a fixed module set,
publish, and the IDE proxy. For the IDE, be explicit that a Tooling API model fetch is a proxy; if
you want a real sync number, `gradle-profiler` has `idea-sync` and `studio-sync` scenario blocks and
supports IntelliJ IDEA 2026.1+ and Android Studio Quail (2026.1)+ `[P-SYNC]`.

---

## 14. Promotion and rollback

### 14.1 Promotion ladder

| Step | What changes | Exit criterion |
| --- | --- | --- |
| 0 | nothing; baseline recorded | tuned baseline committed ([§4](#4-phase-0-an-honest-baseline)) |
| 1 | graph generated, not consumed | membership diff clean, zero missing edges, for a defined period |
| 2 | settings plugin applied, default full | full-mode CI unchanged and green; log line present |
| 3 | one team opts in locally | gate suite green; no increase in build-related reports from that team |
| 4 | shadow CI job added, non-blocking | green on real traffic for a defined period |
| 5 | focused selections documented for everyone, still opt-in | measured numbers published with `n`, MAD and configured-project counts |
| 6 | shadow job promoted to blocking | all eight gates enforced |

A focused publish is never on this ladder as a replacement for the release pipeline
([§11.4](#114-coordinates-and-release-order)).

### 14.2 Rollback

Three levels, cheapest first:

```bash
# 1. one developer, one build: stop selecting
rm -f local.focus.properties
unset GRADLE_KMP_FOCUS
./gradlew focusReport            # expect: mode=full, source=default, included == graph
```

```bash
# 2. one developer who wants an explicit full build without deleting state
./gradlew -Pfocus=all focusReport   # expect: included == graph, source=-Pfocus
```

3. **The whole migration.** Revert the `plugins { id("...focus.settings") }` line in
   `settings.gradle.kts` back to the previous include mechanism. This only works if the previous
   mechanism is still in version control, which is why Phase 3 should not delete the old
   `settings.gradle.kts` contents; keep them until step 6 of the ladder.

The first two levels are exercised in this repository: the default-full path is what every unfocused
command in the README does, and `-Pfocus=all` is a code path with a unit test. Level 3 is a revert of
one commit and is not exercised here; spell it out in your own runbook and test it once, on a branch,
before you need it.

### 14.3 Full mode cannot undo a broken graph migration

Be very clear about this with your team, because it is the one place where "just turn it off" is
wrong.

Switching to full mode removes the *selection*. It does not restore the *graph*. Once the settings
plugin is the thing that calls `include`, full mode means "every record in the graph file", so if the
migration dropped a project, mis-mapped a directory, or lost an edge, the full build is wrong in
exactly the same way the focused build was, just larger. The symptoms are a missing project, a
project configured against the wrong directory, or an unresolved project dependency, and none of
them improve by unsetting a property.

The real undo for a graph defect is one of: fix the graph record and re-run `graphValidate`; point
at a known-good graph with `-Pfocus.graph=`; or revert to the previous include mechanism as in level
3 above. Phase 2's membership diff exists so that this situation is caught before any developer
depends on it.

---

## 15. Versions: three different questions

Keep these apart in your own documentation, exactly as [`docs/versions.md`](versions.md) does; most
write-ups about focused builds blur them.

1. **API floor.** What the mechanism itself needs: `Plugin<Settings>`, `Settings.include(String)`,
   `ProjectDescriptor.setProjectDir(File)` and `Settings.getProviders()`. Nothing is `@Incubating`,
   so the focusing logic is not what constrains your version range.
2. **Vendor-declared support.** What JetBrains and Google promise for KGP and AGP, read off their
   tables. These are claims, not results. The intersection for a KMP project that also targets
   Android is narrower than "latest of everything", which is why this repository pins Gradle 9.8.1
   rather than the newest release.
3. **Tested combinations.** What was actually executed, per arm, with arms that were not run saying
   so. [`docs/versions.md`](versions.md) is the authority; the version matrix table in the
   [README](../README.md) is generated from
   `benchmarks/results/version-matrix.csv` by [`scripts/version_matrix.sh`](../scripts/version_matrix.sh).

When you report your own adoption, use the same three headings. A reviewer's first question will be
"which of these is this number", and the three-way split answers it before it is asked.

---

## 16. Keep it minimal

The temptation in this migration is to build a framework. Resist it; the mechanism is about 700
lines of Kotlin, and that is a feature.

**Do not require:**

* **TSV.** The PoC uses a tab-separated file because it is diffable and trivially parseable. A
  properties file, a JSON file, or your existing generated settings file are all fine. What matters
  is that it is checked in, reviewable in a pull request, and read without configuring projects.
* **A selector DSL.** The PoC grammar (`feature`, `feature:kind`, `:path`, `all`) exists because its
  modules are uniform. Start with project paths only; add a grammar when someone asks twice.
* **A plugin to own the graph.** If option A in [§5.1](#51-two-permanent-graphs-is-the-failure-mode)
  fits, the graph is a generated artefact and the only logic you own is the settings-time filter.
* **Variant or configuration awareness.** Focusing selects projects. Everything else stays where it
  is.
* **An abstraction over Gradle's API.** Two calls, `include` and `setProjectDir`, with a closure
  computation in between. If your version is much bigger than that, the extra size is your own
  policy, and should be reviewable as such.

**Do require:** one source of truth, a fail-closed resolver, a drift gate, a membership diff before
the first flip, and the log line on every invocation.

---

## 17. Sources

Relative links in this document point at files in this repository; they are the primary evidence.

* [`docs/design.md`](design.md): how the filtering works.
* [`docs/limitations.md`](limitations.md): what it costs, and the non-goals. Read before promising
  anything.
* [`docs/benchmarks.md`](benchmarks.md): measurement protocol, controls, scenarios and results.
* [`docs/versions.md`](versions.md): API floor, vendor-declared ranges and the arms actually
  executed, kept apart.
* [`docs/android.md`](android.md): the Android sample, its dedicated emulator and what was verified
  on it.
* [`docs/research.md`](research.md): desk research into Dropbox Focus, Gradle's native options and
  the adoption path. **No measurements.**
* [`docs/sources.md`](sources.md): the citation keys used in this document and in `research.md`,
  with the primary URL or source file for each.

Citation keys used above resolve in [`docs/sources.md`](sources.md): `[A-KMP-MIGRATE]`,
`[A-KMP-PLUGIN]`, `[A-LARGE]`, `[F-CC]`, `[F-COLLECT]`, `[F-ISSUE23]`, `[F-ISSUE37]`,
`[F-ISSUE44]`, `[F-ISSUE54]`, `[F-OUT]`, `[F-PLUGIN]`, `[F-PR55]`, `[G-CLI-SEL]`, `[G-COD]`,
`[G-DEPPROJ]`, `[G-DESC]`, `[G-FLAT]`, `[G-GRADLEPROP]`, `[G-INCLUDE]`, `[G-IP-IMMUTABLE]`,
`[G-IP-PARENT]`, `[G-NOC]`, `[G-NOC8]`, `[G-PD]`, `[G-SETTINGS-ONE]`, `[G-TASKSEL]`, `[I-UNLOAD]`,
`[K-HOST]`, `[K-PUB]`, `[K-PUBANDROID]`, `[P-MEASURE]`, `[P-SYNC]`, `[T-GRAB]`, `[T-JB]`.

One key is introduced by this document and is not in `research.md`:

| Id | What | Where |
|---|---|---|
| G-TYPESAFE | Type-safe project accessors are "an incubating feature which must be enabled explicitly" via `enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")` in the settings file; "Project accessors are based on project paths", `:commons:utils:some:lib` becomes `projects.commons.utils.some.lib`, kebab-case and snake-case convert to camel case; "incorrectly specified projects in Kotlin DSL scripts trigger compilation errors" | `userguide/declaring_dependencies_basics.md` §"Type-safe project dependencies", Gradle 9.9.4, read 16 December 2026 |
