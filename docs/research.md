# Filtering the Gradle project graph in `settings`: what Dropbox Focus actually does, what Gradle gives you natively, and what to adopt

> **Publisher's note (added when this document was published, not part of the original research).**
>
> This is a **desk-research document**: it reads first-party documentation, release notes and the
> Dropbox Focus source, and it draws conclusions from them. It contains **no measurements**. The
> version tables in Part 3 are *constraints read off vendor documentation*, and the candidate
> matrix in section 4.2 is a **suggested starting point to verify, not an experimental claim**.
>
> Two things were corrected in section 4.2 before publishing: the candidate matrix is now labelled
> as a suggestion, and a derivation that used AGP 9.5.0's Gradle floor while pinning AGP 9.3.1 was
> removed - AGP 9.5.0's requirements do not constrain AGP 9.3.1.
>
> For what was actually **executed and measured** in this repository - including a different and
> newer pinned set (Gradle 9.8.1, KGP 2.5.0, AGP 9.4.1, JDK 21) and a 13-arm version matrix with
> pass/fail per arm - see [`versions.md`](versions.md) and [`benchmarks.md`](benchmarks.md). Where
> the research and the executed results disagree, the executed results win.
>
> Citation keys such as `[G-DESC]` resolve in [`sources.md`](sources.md).


**Status:** desk research, complete. **Date of record:** 16 December 2026.
**Gradle documentation version read:** 9.9.4. **Focus revision read:** tag `0.7.0` (commit `67f0393`).
**Citations:** every bracketed id (e.g. `[F-COLLECT]`, `[G-IP-ALL]`) resolves to an entry in `SOURCES.md`,
with file and line number, tag, or documentation section.

> **Scope note.** This document reports only what is verifiable in primary sources: upstream source
> code at a named tag, first-party documentation at a named version, and public issue trackers. It
> contains **no measurements from this project's proof of concept**; no benchmark numbers, module
> counts, or timings are claimed for the accompanying repository, because those experiments have not
> been run at the time of writing. Third-party performance figures are attributed to whoever
> published them and are not restated as our own.

---

## 1. Executive summary

Nine findings, each traceable to a primary source:

1. **Focus is a settings plugin that swaps settings files behind a marker file.** It does not teach
   Gradle to configure fewer projects by itself; it generates a second, smaller settings script and
   points Gradle at it with a `.focus` marker read during `settingsEvaluated` `[F-PLUGIN]`.

2. **Generating a focus costs a full configuration, every time.** When any focus task is on the
   command line, the plugin deliberately applies the *complete* settings file `[F-PLUGIN]`, and the
   generator then calls `evaluationDependsOn()` on every reachable project and iterates all of its
   configurations `[F-COLLECT]`. The saving is realised on the *next* invocation, not this one.

3. **The closure is forward-only and includes test configurations.** `collectDependencies()` walks
   from the target project outward through `ProjectDependency` declarations in **every**
   configuration `[F-COLLECT]`. It never computes consumers (reverse dependencies). In repositories
   where most modules carry test dependencies on most others, this collapses to "almost everything",
   as one public report documents `[T-JB]`.

4. **Focus 0.7.0 does not run on Gradle 9.** It calls `ProjectDependency.dependencyProject`
   `[F-COLLECT]`, which Gradle deprecated and removed in 9.0.0 `[G-DEPPROJ]`; the method is absent
   from the 9.9.4 interface `[G-PD]`. The matching upstream bug (#54, with the exact
   `NoSuchMethodError`-style failure text) and its fix PR (#55) have both been open since September
   2025 `[F-ISSUE54]` `[F-PR55]`. The last functional commit upstream is from October 2024
   `[F-HEAD]`; the latest published artifact remains 0.7.0 `[F-MAVEN]`.

5. **Gradle removed the escape hatch Focus works around.** `-c` / `--settings-file` was deprecated in
   Gradle 7 and is gone; a build has exactly one settings file at a standard location
   `[G-NOC]` `[G-SETTINGS-ONE]`. Gradle's own upgrade guidance for this use case is, verbatim, to
   "consider using system properties with conditional logic" in the settings script `[G-NOC]`. A
   conditional `include` driven by a Gradle property is therefore the first-party-endorsed shape —
   but it is **composition of public API, not a Gradle feature called `focus`**. Gradle ships no
   built-in focus/filtering feature, and nothing in this document should be read as claiming it does.

6. **Isolated Projects is not a substitute, and the docs say so explicitly.** "All projects always
   get configured, and Configuration on Demand has no effect" `[G-IP-ALL]`; the Configuration on
   Demand flag is *ignored* under IP `[G-IP-COD]`; and the FAQ states that IP performance "is only
   affected by the number of projects and the cost of configuring them" `[G-IP-FAQ]`. IP makes
   configuring N projects faster and safer; graph filtering changes N. They compose.

7. **The configuration cache does not help IDE sync yet.** "IDE imports and syncs do not yet use the
   Configuration Cache" `[G-CC]`, and without IP there is no cache hit for model-building
   invocations at all `[G-IP-SYNC]`. For the IDE-sync workload that motivated Focus, reducing the
   project count is still the only lever that removes the work rather than parallelising it.

8. **A workable version floor is older than expected, and the practical ceiling is set by KGP, not
   Gradle.** Reading a selection property inside `settings` needs `Settings.getProviders()`
   (Gradle 6.8) `[G-PROVIDERS]` and `ProviderFactory.gradleProperty` (6.2) `[G-GRADLEPROP]`;
   `include` and `ProjectDescriptor.setProjectDir` are effectively as old as Gradle itself
   `[G-INCLUDE]` `[G-DESC]`. For a Kotlin Multiplatform demo the binding constraint is the KMP
   compatibility table: KGP 2.4.20 supports Gradle 7.6.3-9.7.0 and AGP 8.5.2-9.3.1 `[K-MATRIX]`,
   while AGP 9.5.0 already requires Gradle >= 9.6.0 `[A-AGP95]`.

9. **"Deprecated `androidTarget`" is a half-truth that must not be repeated carelessly.** Kotlin
   2.3.0 introduced that deprecation warning and Kotlin **2.3.10 reverted it** `[K-ANDROIDTARGET]`.
   What *is* unambiguous is that using `com.android.library` for a KMP Android target relies on AGP
   APIs that require opt-in from AGP 9.0 and are expected to be removed in AGP 10.0 `[A-KMP-LEGACY]`.

**Recommendation in one line:** adopt settings-time filtering as a small, auditable, first-party-API
mechanism *in addition to* the configuration cache and Isolated Projects — not as a replacement for
either, and not as a reimplementation of Focus's semantics, whose forward-only all-configurations
closure is the specific thing field reports identify as the failure mode `[T-JB]` `[T-GRAB]`.

---

## 2. Part 1 — What Dropbox Focus actually does

All line numbers are from tag `0.7.0`, commit `67f0393` `[F-TAG]`.

### 2.1 Mechanism

`FocusPlugin` implements `Plugin<Settings>` and does all of its work inside a single
`gradle.settingsEvaluated {}` callback (`FocusPlugin.kt:54`) `[F-PLUGIN]`:

```kotlin
gradle.settingsEvaluated {
  val requestingFocusTask = startParameter.taskNames
    .map { it.substringAfterLast(":") }
    .any { it in TASK_NAMES }                       // focus, createFocusSettings, clearFocus

  val focusFile = rootDir.resolve(extension.focusFileName.get())
  if (!requestingFocusTask && focusFile.exists()) {
    apply(from = rootDir.resolve(focusFile.readText()))   // the generated, narrow settings
  } else {
    apply(from = extension.allSettingsFileName)           // the complete settings
  }
  …
}
```

The contract this imposes on the consuming repository is that **`settings.gradle` must no longer
contain the `include` statements**. They move to `settings-all.gradle`, and `settings.gradle` keeps
only the plugin application plus any project that must always be present `[F-README]`. The root
`.focus` file contains a single relative path to the generated settings script, and should be
git-ignored `[F-README]` `[F-MARK]`.

Three tasks are registered, two of them per subproject, from inside `gradle.rootProject { subprojects { … } }`
(`FocusPlugin.kt:66-80`) `[F-PLUGIN]`:

| Task | Scope | What it does |
|---|---|---|
| `createFocusSettings` | every subproject | computes the closure and writes `build/focus.settings.gradle` + `build/moduleToDirMap.csv` `[F-GEN]` `[F-OUT]` |
| `focus` | every subproject | depends on the above; writes the relative path into the root `.focus` marker `[F-MARK]` |
| `clearFocus` | root project | deletes the marker `[F-CLEAR]` |

### 2.2 Exact commands

From the README `[F-README]`:

```shell
./gradlew :sample:app2:focus     # focus on a module (then click Sync in the IDE)
./gradlew :sample:lib2b:focus    # re-focus deeper
./gradlew clearFocus             # back to the whole project
```

Setup is `plugins { id("com.dropbox.focus") version "…" }` inside `settings.gradle`, with
`mavenCentral()` added to `pluginManagement.repositories` because the plugin is published to Maven
Central rather than only the plugin portal `[F-README]` `[F-MAVEN]`. Configuration is two properties,
`allSettingsFileName` (default `settings-all.gradle`) and `focusFileName` (default `.focus`)
`[F-README]`.

### 2.3 Graph generation versus a normal focused run — the asymmetry that matters

This is the single most important mechanical fact about Focus, and it is easy to miss from the
README. The `requestingFocusTask` check at `FocusPlugin.kt:55-57` means that **any invocation whose
task names end in `focus`, `createFocusSettings` or `clearFocus` deliberately loads the full settings
file** `[F-PLUGIN]`. On top of that, the generator is not a cheap graph read:

```kotlin
private fun Project.collectDependencies(): Set<Project> {       // CreateFocusSettingsTask.kt:63-79
  val result = mutableSetOf<Project>()
  fun addDependent(project: Project) {
    val configuredProject = this.evaluationDependsOn(project.path)   // forces configuration
    if (result.add(configuredProject)) {
      configuredProject.configurations.forEach { config ->           // ALL configurations
        config.dependencies
          .filterIsInstance<ProjectDependency>()
          .map { it.dependencyProject }                             // removed in Gradle 9
          .forEach(::addDependent)
      }
    }
  }
  addDependent(this)
  return result
}
```

So the cost profile is: **focus generation = full project configuration + a forced evaluation and
full configuration-container scan of every reachable project**, and only subsequent invocations are
cheap. Grab's engineering team independently arrived at the same reading and named it as one of
their three reasons for not adopting the plugin as-is: "focusing on a module requires running a
Gradle task … which itself goes through Gradle's configuration phase and adds a noticeable delay
before a developer can even start an IDE sync" `[T-GRAB]`. Their fix was to pre-compute and persist
the graph so that focusing becomes a file lookup, and to route `include` calls through a
`focusInclude` function in settings `[T-GRAB]` — which is architecturally the approach this project
proposes, arrived at independently.

The task is also marked `outputs.upToDateWhen { false }` (`:21`), `@DisableCachingByDefault` (`:11`),
and `notCompatibleWithConfigurationCache("This reads configurations from the project at action-time.")`
(`:86`) `[F-CC]`. An attempt to make it configuration-cache compatible was merged and then reverted
upstream within two weeks `[F-CCREVERT]`. Focus's own generation step is therefore structurally
excluded from the fastest Gradle execution mode, which Gradle has called the preferred mode since
9.0.0 and will enable by default in Gradle 10 `[G-CC]`.

### 2.4 Forward versus reverse dependencies — checked, not assumed

The traversal above starts at the focused project and follows `ProjectDependency` declarations
*outward from* it. There is no reverse edge computation anywhere in the plugin; `CreateFocusSettingsTask`
is the only place dependencies are read `[F-COLLECT]`, and the public API surface confirms no other
entry point exists (the api dump exposes only the two output file properties).

Two consequences follow, and both are observable rather than inferred:

- **Consumers are excluded by construction.** If `:feature:a:impl` is focused, modules that depend on
  it are not in the generated settings file. Any task that would need them is simply not in the
  model. That is correct for "build this feature", and wrong for "check I did not break anyone",
  which is a selection-policy question the plugin does not address.
- **Test configurations are included, because *all* configurations are scanned.** `config.dependencies`
  is read for every configuration without filtering by name or role `[F-COLLECT]`. In a repository
  where test fixtures fan out widely, this is what produces the pathological result reported publicly:
  "For best cases, focus plugin is able to reduce the number of projects to ~200 but the most
  practical cases will bring at least 600 projects. So it does not provide any benefit" `[T-JB]`.

Gradle's own deprecation note for the API Focus relies on adds a third, orthogonal correctness
caveat: "Inspecting only the declared `ProjectDependency`s may miss transitive or substituted project
dependencies" `[G-DEPPROJ]`. Declaration-scanning and resolution are not the same graph; dependency
substitution rules and composite-build substitutions can introduce project edges that never appear
as a declared `ProjectDependency`. Gradle's recommended replacement for discovering the real set is
to inspect the full `ResolutionResult` `[G-DEPPROJ]` — which costs a resolution, and so is not a
drop-in for a cheap settings-time filter either. **Any filtering design, ours included, must state
which graph it uses and what it can miss.**

### 2.5 IDE persistence, variants, test configuration, and caveats

- **The generated settings file lives in the module's `build/` directory** by default
  (`FocusSubExtension.kt:15-21`) `[F-OUT]`. A `clean` or Android Studio *Rebuild* therefore deletes
  the file that `.focus` points at, leaving a dangling marker and a broken build. This is upstream
  issue #23, open since April 2022; the reporter's workaround is to relocate the generated file out
  of `build/` `[F-ISSUE23]`. **Design lesson: the selection state and any generated settings artefact
  must live outside any task output directory.**
- **The marker is machine-local by intent** and is meant to be git-ignored `[F-README]`, which is
  right, but it also means the mechanism cannot be reproduced from a clean checkout without a
  documented, non-ignored way to express the same selection — the reason the proposal here uses a
  Gradle property as the primary input and treats any local file as an optional convenience.
- **Variants and test configurations are not modelled at all.** Focus selects *projects*, not
  variants, source sets, or configurations. Android build types and product flavours are untouched;
  what changes is only which projects exist in the build model. Note that under the new Android KMP
  library plugin this question partly dissolves, because that plugin is single-variant by design
  `[A-KMP-PLUGIN]`.
- **Unrelated projects can still be configured.** Upstream issue #37 ("After running `:project:focus`
  unrelated projects fail to configure") has been open since July 2023 with eight comments and no
  minimal reproducer `[F-ISSUE37]`. The plausible mechanism, given the implementation, is build logic
  in the root project or a convention plugin that reaches across the project tree; the plugin's own
  `gradle.rootProject { subprojects { … } }` block is exactly that pattern `[F-PLUGIN]`.
- **Isolated Projects compatibility is an open feature request, not a property of the plugin.** Issue
  #44 names `FocusPlugin.kt` line 71 — the `subprojects { }` call — as the blocker `[F-ISSUE44]`. The
  Gradle issue it links, gradle/gradle#22514, has since been closed `[G-22514]`, but the plugin side
  has not moved.

### 2.6 Release, support status, and the Gradle 9 wall

| Fact | Value | Source |
|---|---|---|
| Latest tag / release | `0.7.0`, 2024-10-17 | `[F-TAG]` |
| Latest Maven Central artifact | `com.dropbox.focus:focus:0.7.0` | `[F-MAVEN]` |
| GitHub Releases | none published | `[F-MAVEN]` |
| Last functional commit | 2024-10-17; the only later commit (2026-06-26) migrates CI secrets | `[F-HEAD]` |
| Declared Gradle support | "Adds support for Gradle 8.x" (0.6.0, 2024-06-06); wrapper pinned at Gradle 8.8 | `[F-CHANGELOG]` `[F-BUILD]` |
| Gradle 9 | **Broken.** Uses `ProjectDependency.getDependencyProject()`, removed in Gradle 9.0.0 | `[F-COLLECT]` `[G-DEPPROJ]` `[G-PD]` |
| Tracking issue | #54, open since 2025-09-05, zero comments; fix PR #55 open since the same day | `[F-ISSUE54]` `[F-PR55]` |
| Open issues at time of writing | 9, including Project Isolation (#44), cross-configuration leakage (#37), `clean` destroying the generated settings (#23) | `[F-ISSUE44]` `[F-ISSUE37]` `[F-ISSUE23]` |
| Build constraints of the plugin itself | Kotlin `apiVersion`/`languageVersion` 1.5, `jvmTarget` 1.8, Java toolchain 11, `compileOnly(gradleApi())` | `[F-BUILD]` |

**How its mechanism differs from the approach proposed here, stated precisely.** Focus computes the
closure *from the configured build* and persists it as a *generated settings script* selected by a
*marker file*; selection is therefore (a) derived at full cost, (b) stored in a build output
directory, (c) opaque to review, and (d) expressed outside any Gradle property. A settings-time
filter instead reads the selection from a Gradle property via `Settings.providers.gradleProperty`
`[G-PROVIDERS]` `[G-GRADLEPROP]`, consults a declared edge list that is checked into version control
and reviewable in a pull request, and calls `Settings.include` for the selected closure only
`[G-INCLUDE]`. No project outside the selection is ever included, so no build script outside the
selection is located, compiled, or evaluated — on the *first* invocation, not the second. The trade
is explicit: the edge list is now an input that can drift from the build scripts, and must be
validated. That is a deliberate, testable trade, not a free win.

---

## 3. Part 2 — The first-party surface, verified

### 3.1 The settings script is the only graph entry point

"There is a one-to-one correspondence between a `Settings` instance and a `settings.gradle` settings
file. Before Gradle assembles the projects for a build, it creates a `Settings` instance and executes
the settings file against it" `[G-SETTINGS-ONE]`. There is no second entry point and, since Gradle 8,
no way to point the CLI at a different one: `-c` / `--settings-file` and `-b` / `--build-file` were
deprecated in Gradle 7 along with `StartParameter.setSettingsFile` `[G-NOC]` `[G-NOC8]`.

The replacement Gradle recommends for exactly the profile-style use case is worth quoting because it
is the strongest first-party endorsement available for the approach here `[G-NOC]`:

> Please use standard locations for settings and build files: settings file in the root of the build,
> build file in the root of each subproject. For the use case where custom settings or build files
> are used to model different behavior (similar to Maven profiles), consider using **system
> properties with conditional logic**.

Gradle then shows an `if (System.getProperty("profile") == "custom")` branch "in either settings or
build file" `[G-NOC]`. Conditional logic in `settings` is supported and expected. **It is still not a
feature named "focus", and Gradle provides no built-in project-filtering mode.**

### 3.2 `include` and `projectDir`

`Settings.include(String…)` takes **project paths, not file paths**, `:`-separated; the last segment
becomes the project name; the directory is derived from the path relative to `rootDir`; intermediate
projects are created implicitly. The directory can be overridden afterwards via
`ProjectDescriptor.setProjectDir(File)` `[G-INCLUDE]` `[G-DESC]`. `include` produces a
`ProjectDescriptor` — "the configuration required to create and evaluate a `Project`" `[G-DESC]` —
which is why a project that is never included never gets a descriptor, never gets a build file
resolved, and never gets evaluated.

Two details matter for a hybrid root/leaf layout:

- Including `:a:b` implicitly creates `:a` with directory `$rootDir/a` if it does not already exist
  `[G-INCLUDE]`. A filter that includes only leaves still materialises their ancestors.
- The `include` javadoc's own third example is filesystem auto-discovery,
  `file('subprojects').eachDir { include dir.name; project(":${dir.name}").projectDir = dir }`
  `[G-INCLUDE]`. This is the common pattern in large repositories and the one that a declared edge
  list removes: with an explicit list there is **no directory walk at all**, which is a different and
  stronger property than "configuration is faster".

### 3.3 `Settings.providers` and `gradleProperty`

`Settings.getProviders()` returns a `ProviderFactory` and exists **since Gradle 6.8** `[G-PROVIDERS]`.
`ProviderFactory.gradleProperty(String)` exists **since Gradle 6.2** `[G-GRADLEPROP]`, with a
documented resolution order: `-P` on the command line, then `org.gradle.project.*` system properties,
then `ORG_GRADLE_PROJECT_*` environment variables, then `gradle.properties` in Gradle User Home, then
in the build root, then in the Gradle installation `[G-GRADLEPROP]`.

Three operational consequences:

1. **`-Pfocus=…`, `-Dorg.gradle.project.focus=…` and `ORG_GRADLE_PROJECT_focus=…` are all equivalent
   inputs**, by specification. That covers CLI, IDE run configurations, and CI uniformly, and it
   gives an environment-variable route for reproducing an IDE selection without a local file.
2. **Per-subproject `gradle.properties` files are explicitly excluded**, as are extra properties and
   anything set dynamically on a `Project` `[G-GRADLEPROP]`. Selection is a build-level input; a
   subproject cannot change it.
3. **Reading it as a `Provider` is the configuration-cache-correct form.** The configuration cache
   tracks properties and environment variables read during configuration as build configuration
   inputs, and settings scripts and `apply from:` scripts are themselves inputs `[G-CC]`. A change to
   the selection therefore invalidates the entry, which is the behaviour you want.

`Settings.getLayout()` is **`@Incubating` since 8.5** `[G-LAYOUT]`; prefer the long-stable
`settingsDir` / `rootDir` for a plugin that claims a wide support range.

### 3.4 Task selectors

Gradle's own term. `gradle :subproject:taskName` is a qualified path; "You can also run a task for
*all* subprojects using a task *selector* that consists of only the task name" `[G-CLI-SEL]`. The
Tooling API models the same thing as `TaskSelector`, since 1.12, defined as "a `Launchable` that uses
task name to select tasks executed from a given project **and its sub-projects**" `[G-TASKSEL]`.
`-x` / `--exclude-task` and `-p` / `--project-dir` are the other relevant native options
`[G-CLI-SEL]`.

The relevance to filtering: an unqualified selector such as `./gradlew check` expands over the whole
included tree. With a filtered graph the *same command* means a different, smaller thing. That is
simultaneously the feature and the hazard, and it is why the selection must be fail-closed and
visible in build output — a developer who believes they ran the full `check` and did not is strictly
worse off than one who waited. Gradle 9.7.0 added `-x` support to Isolated Projects runs, so the
exclusion route is now usable under IP too `[G-IP-STATUS]`.

### 3.5 Configuration on Demand

Incubating `[G-COD]`. In this mode: the root project is always configured; the project in the
invocation directory is configured when no tasks are given; project dependencies pull in the relevant
projects; and task-path dependencies do the same `[G-COD]`. Enabled by `--configure-on-demand` or
`org.gradle.configureondemand=true` `[G-COD]`.

Important limits for this problem:

- It still **reads and evaluates the settings file in full**, so every project is still discovered and
  every `projectDir` still resolved. It avoids configuring projects, not declaring them.
- It is documented to work well only for *decoupled* projects — no cross-project build script
  references, no dynamic mutation of other projects' configuration during execution `[G-COD]`.
- It is **ignored entirely when Isolated Projects is enabled** `[G-IP-COD]` `[G-IP-DIAG]`, and Gradle
  9 deprecated two task types specifically because their implementation "is fundamentally
  incompatible with Isolated Projects and Configure on Demand" `[G-IP-PARENT]`.

So Configuration on Demand is the closest thing Gradle has to native avoidance, and it is on a
trajectory of being superseded rather than extended.

### 3.6 Configuration cache

Caches the configuration result and skips the configuration phase entirely on a hit `[G-CC]`. It is
the preferred execution mode since Gradle 9.0.0 and will be on by default in Gradle 10 `[G-CC]`.
Build configuration inputs include `GRADLE_USER_HOME`, the daemon JVM, init scripts, `buildSrc` and
included build logic, "Build and Settings scripts, including included scripts (`apply from: foo.gradle`)",
version catalogs and `gradle.properties` files, and the contents of any file read at configuration
time `[G-CC]`.

The decisive limitation for the Focus use case is stated in the limitations box: **"IDE imports and
syncs do not yet use the Configuration Cache"** `[G-CC]`, reinforced from the IP page: without IP "it
is not possible to get a 'Configuration Cache hit' for IDE sync because Configuration Cache does not
currently support model building invocations" `[G-IP-SYNC]`. The workload Focus was built for is the
one the configuration cache does not yet cover.

Note also that Focus's own generated settings file reads a CSV from disk at configuration time
`[F-GEN]`, which under the configuration cache becomes a tracked configuration input `[G-CC]` — and
its generator task is explicitly marked incompatible `[F-CC]`.

### 3.7 Isolated Projects — status and specific behaviour

**Release status.** Incubating. Promoted from *experimental* to *incubating* in **Gradle 9.7.0**,
which also made `org.gradle.isolated-projects` the preferred property name and deprecated the
`.unsafe` spelling, added a `--isolated-projects` / `--no-isolated-projects` CLI option, changed the
default to failing on the first violation, and added a temporarily-ignore mode `[G-IP-STATUS]`
`[G-IP-RENAME]`. Still incubating at 9.9.4; "APIs and behavior may still change" `[G-IP-STATUS]`.

**All-project behaviour, verbatim.** For both task-running and model-building invocations: "In the
current implementation, all projects are always configured; there is no project configuration
avoidance yet, whether by skipping unneeded projects or by using cached results" `[G-IP-ALL]`. Listed
as a current limitation: "All projects always get configured, and Configuration on Demand has no
effect" `[G-IP-ALL]`. And in the FAQ, answering whether a complex dependency graph limits the
benefit: "No… The performance is only affected by the number of projects and the cost of configuring
them. All projects are always configured regardless of how they depend on each other" `[G-IP-FAQ]`.

**Tooling API / IDE sync behaviour.** With IP enabled the full tooling model can be cached and
returned immediately on later invocations when inputs have not changed `[G-IP-SYNC]`. Parallel model
building happens automatically with IP in Android Studio Electric Eel (2022.1.1)+ and IntelliJ IDEA
2026.1.1+; earlier IDEA needs the `Enable parallel Gradle model fetching` checkbox; enabling parallel
model building *without* IP "can be unsafe" `[G-IP-SYNC]`. But Gradle **9.3.0 disabled tooling model
caching** because "it currently has known correctness problems" `[G-IP-STATUS]`, and model caching
remains local-only with no user-home or remote sharing `[G-IP-ALL]`.

**Other limitations that bear on a >500-project monorepo** `[G-IP-ALL]`: a subproject cannot begin
configuring until all its parents are done, which caps parallelism by hierarchy shape; the
configuration phase may need more memory to hold more parallel work; changes to *any* included build
invalidate *all* cached results; and a `gradle.lifecycle.beforeProject` callback registered in
settings cannot directly apply a lazily-resolved plugin.

**Interaction rules.** The configuration cache is enabled automatically under IP, and "It is an error
to enable Isolated Projects and explicitly disable Configuration Cache" `[G-IP-CC]`. Parallel
configuration caching is enabled automatically under IP, without the separate opt-in `[G-IP-CC]`.
Make a build configuration-cache compatible *first* `[G-IP-CC]`.

**Constraint model, which is what a settings plugin must respect.** Project-scope logic may not
observe or mutate another project's mutable state, the owner build's mutable state, another build's
state, or a build object captured into project scope `[G-IP-IMMUTABLE]`. Crucially for this design:
"Immutable project state includes data that was configured during settings evaluation and finalized
before any project configuration has begun", and the immutable set explicitly includes `path`,
`name`, `projectDir`, `buildFile`, `rootDir`, and hierarchy navigation `[G-IP-IMMUTABLE]`. Deciding
the project set in `settings` therefore lands entirely inside the state IP treats as immutable — the
filtering mechanism is on the right side of the constraint by construction. Conversely, Focus's
`gradle.rootProject { subprojects { … } }` is exactly the cross-project pattern IP forbids, which is
what upstream issue #44 reports `[F-ISSUE44]` `[F-PLUGIN]`.

### 3.8 Composite builds and the settings entry point

`Settings.includeBuild(Object)` and `includeBuild(Object, Action)` have existed since Gradle 3.1
`[G-INCLUDEBUILD]`. Composite builds are the natural "contrary option" to project filtering: instead
of hiding projects, publish or substitute whole builds. Two verified caveats:

- Under IP, "Changes to included builds invalidate all cached results, even unrelated ones"
  `[G-IP-ALL]`, so a build-logic composite is a global invalidation point.
- Google's own large-project guidance nonetheless recommends `pluginManagement { includeBuild("build-logic") }`
  precisely so that `Settings` plugins can be used and class loading centralised `[A-LARGE]`.
- Focus has an open issue about included builds not being available at the point it runs
  (#39) `[F-ISSUE44]` context notwithstanding; and Gradle's own `getDependencyProject` replacement
  note warns the `project(path)` substitute "will not fetch project instances from different builds"
  `[G-DEPPROJ]`. Cross-build project graphs are a known soft spot for any declaration-scanning design.

### 3.9 Partial IDE import

Gradle has no "import a subset" protocol; what exists is on the IDE side. IntelliJ IDEA's **Unload
modules** lets a developer set modules aside: the IDE ignores them in search, refactoring and
compilation, does not index them, the IDE analyses dependencies and unloads dependents too, and
critically "When you unload modules, you do it locally — the information about unloaded modules is not
shared through version control" `[I-UNLOAD]`.

This is a genuine alternative and must be compared honestly (§6), but it is an *IDE-side* filter: the
Gradle sync that produced the model still configured every project. It reduces indexing and
compilation scope, not configuration scope.

### 3.10 The distinction that must not be blurred

Three different things are routinely conflated in discussions of this problem. Stating them
separately is the core contribution of this research:

| Property | What it means | Mechanism that provides it |
|---|---|---|
| **No filesystem scan** | The build never walks directories to discover projects | An explicit or filtered `include` list, instead of the `eachDir` discovery pattern the `include` javadoc itself shows `[G-INCLUDE]` |
| **No project configuration** | A project's build script is never located, compiled or evaluated; its plugins never apply | Not including the project at all; partially, Configuration on Demand `[G-COD]` |
| **Faster configuration** | The same work happens, but in parallel or not at all on a cache hit | Isolated Projects (parallel) `[G-IP-ALL]`; configuration cache (skipped on hit) `[G-CC]` |

Isolated Projects and the configuration cache deliver the third and say explicitly that they do not
deliver the second `[G-IP-ALL]` `[G-IP-FAQ]`. Only changing the included set delivers the first two.
This is why the honest framing is **complementary**, and why any claim that IP "makes focusing
obsolete" is contradicted by Gradle's own documentation.

---

## 4. Part 3 — API floor and practical version matrix

### 4.1 Earliest public API that supports the design

| Capability | Public API | Available since |
|---|---|---|
| Declare projects | `Settings.include(String…)` | effectively Gradle 0.x; `ProjectDescriptor` documented "Since: 0.7" `[G-DESC]` |
| Relocate a project directory | `ProjectDescriptor.setProjectDir(File)` | same `[G-INCLUDE]` `[G-DESC]` |
| Read a selection property in settings | `Settings.getProviders()` | **Gradle 6.8** `[G-PROVIDERS]` |
| Property/env/system-property resolution | `ProviderFactory.gradleProperty` (6.2), `systemProperty` / `environmentVariable` (6.1), `gradlePropertiesPrefixedBy` (8.0) | `[G-GRADLEPROP]` `[G-ENVPROP]` |
| Composite entry point | `Settings.includeBuild` | **Gradle 3.1** `[G-INCLUDEBUILD]` |
| Flat layouts | `Settings.includeFlat(Iterable)` | 7.4 (the varargs form is older; a 7.1-7.3 deprecation was rolled back) `[G-FLAT]` |

**Floor: Gradle 6.8**, set by `Settings.getProviders()`. Below that the same thing is still possible
through the settings script's dynamic Gradle properties `[G-SETTINGS-ONE]`, but not through a typed
provider inside a plugin, and not in a configuration-cache-correct way. Avoid `Settings.getLayout()`
(incubating, 8.5) in anything claiming a wide range `[G-LAYOUT]`.

### 4.2 Wrapper / KGP / AGP / Java matrix

Composed from three first-party tables. **Read the rows as constraints to intersect, not as a
recommendation to take the newest of each.**

| Axis | Constraint | Source |
|---|---|---|
| JVM running Gradle | 17-27 for Gradle 9.x; Java 8-16 only up to Gradle 8.14.x; wrapper/Tooling API/TestKit clients stay JVM 8 compatible | `[G-JAVA]` |
| Gradle <-> embedded Kotlin | Gradle 9.9.0 embeds Kotlin 2.4.21, language version 2.2 | `[G-KOTLIN]` |
| KGP 2.4.20 | Gradle **7.6.3-9.7.0**, AGP **8.5.2-9.3.1**, Xcode 26.4 | `[K-MATRIX]` |
| KGP 2.4.0-2.4.10 | Gradle 7.6.3-9.5.0, AGP 8.5.2-9.1.0 | `[K-MATRIX]` |
| KGP 2.3.20-2.3.21 | Gradle 7.6.3-9.3.0, AGP 8.2.2-9.0.0 | `[K-MATRIX]` |
| KGP 2.2.0-2.2.10 | Gradle 7.6.3-8.14, AGP 7.3.1-8.10.0 | `[K-MATRIX]` |
| AGP 9.5.0 (Oct 2026) | Gradle min **and** default 9.6.0; JDK min/default 17; max API 37 | `[A-AGP95]` |
| AGP 9.0.0 | January 2026; new Variant API/DSL stable, legacy deprecated behind opt-in | `[A-ROADMAP]` |
| AGP 10.0 | timeline TBD, "depends on Gradle 10"; removes legacy `BaseVariant` and the `android.newDsl` / `android.builtInKotlin` opt-outs | `[A-ROADMAP]` |
| Android KMP library plugin | AGP >= **8.10.0**, KGP >= **2.0.0** | `[A-KMP-PLUGIN]` |

**A candidate intersection**, for a KMP project that wants an Android target and a current Gradle:
**Gradle 9.6.0-9.7.0, KGP 2.4.20, AGP 9.3.1, JDK 17.** This is a *suggested starting point to
verify*, not a measured result, and the bounds come from different places: KGP 2.4.20 caps AGP at
9.3.1 and Gradle at 9.7.0 `[K-MATRIX]`, while the 9.6.0 lower bound here is a deliberate choice, not
a requirement of AGP 9.3.1 - AGP 9.5.0's Gradle floor `[A-AGP95]` says nothing about what AGP 9.3.1
needs, and pinning AGP 9.3.1 would permit a lower Gradle. The overlap is narrow and asymmetric
either way, and taking "latest of everything" lands outside every supported range. A pure-JVM KMP build has a far wider window (Gradle 7.6.3-9.7.0 on KGP 2.4.20), which is a
reason to keep the Android target a separately-gated part of any demonstration.

### 4.3 Android KMP library plugin versus legacy `androidTarget`

**What is certain.** `com.android.kotlin.multiplatform.library` is "the officially supported tool for
adding an Android target to a Kotlin Multiplatform library module" `[A-KMP-PLUGIN]`, and using
`com.android.library` for that purpose "depends on Android Gradle Plugin APIs that are deprecated and
require opt-in in Android Gradle plugin 9.0 and higher (Q4 2025)", expected to be removed in AGP 10.0
`[A-KMP-LEGACY]`.

**What is commonly misstated.** The KGP deprecation of the *name* `androidTarget` was introduced in
Kotlin 2.3.0 and **reverted in Kotlin 2.3.10** `[K-ANDROIDTARGET]`. JetBrains' own guidance is: "If
you need more time to migrate to the `android` block, use Kotlin 2.3.10 with AGP 8.x, where the
warning doesn't appear" `[K-ANDROIDTARGET]`. The earlier cycle — warning on `android` in 1.9.0, error
in 2.1.0, removal of the `android` target DSL in 2.2.0 — is a different change about a different name
`[K-ANDROIDTARGET]`. Write "legacy, on an AGP removal path" and cite AGP; do not write "deprecated"
and cite Kotlin.

**Behavioural differences that change how a demo must be written** `[A-KMP-PLUGIN]` `[A-KMP-MIGRATE]`:

- Single variant: no build types, no product flavours. If variants are needed, the documented
  workaround is a separate standalone `com.android.library` module consumed from `androidMain`.
- No top-level `android {}` extension; configuration lives in `kotlin { android { … } }`.
- Unit **and** device tests are **disabled by default**; opt in with `withHostTestBuilder {}.configure {}`
  and `withDeviceTestBuilder { sourceSetTreeName = "test" }`.
- Java compilation disabled by default; opt in with `withJava()`.
- No `BuildConfig`, no data/view binding, no `externalNativeBuild`.
- Source directories are `src/androidMain`, `src/androidHostTest`, `src/androidDeviceTest` — **not**
  `src/main`, `src/test`, `src/androidTest`. Custom directories go through `androidComponents` and
  `addStaticSourceDirectory`, which *adds* where the legacy `setSrcDirs` *replaces*.
- CI matrices collapse: `testDebugUnitTest` + `testReleaseUnitTest` become a single
  `testAndroidHostTest` `[K-PUBANDROID]`.

An **Android application** is out of scope for this plugin by design; a sample app stays on
`com.android.application` as a separate module `[A-KMP-PLUGIN]`. Separately: `withJava()` on the JVM
target is being phased out, since from Kotlin 2.1.20 the Java source sets are created by default
`[K-WITHJAVA]`.

### 4.4 KMP publishing: variants and host limitations

**Publication shape** `[K-PUB]`. One Maven publication per target (`test:lib-jvm:1.0`,
`test:lib-iosarm64:1.0`) plus an umbrella root publication `kotlinMultiplatform` (`test:lib:1.0`).
"Each target-specific publication is independent." The root publication "serves as an entry point
that references all target-specific publications" and carries the metadata and expected coordinates.

**The contrast that a selective-publishing demonstration turns on** `[K-PUB]`: publishing only the
root with `publishKotlinMultiplatformPublicationToMavenLocal` "publishes a `*.module` file with
information about the target-specific publications, but the targets themselves remain unpublished".
A consumer resolving that coordinate gets metadata pointing at artifacts that are not there. The
umbrella tasks `publishAllPublicationsTo<MavenRepositoryName>` and `publishToMavenLocal` exist
precisely to publish the set atomically. This is the real, documented difference between "publish one
leaf" and "stage the required closure", and it needs no invented example.

**Android** publishes nothing by default and needs explicit configuration `[K-PUBANDROID]`.

**Host limitations** `[K-HOST]`. Kotlin/Native cross-compiles, so any host can produce the needed
`.klib` artifacts. A Mac is still required when: the library or a dependent module has **cinterop**
dependencies; **CocoaPods** integration is configured; or final Apple binaries must be **built or
tested**. And: "To avoid duplicating publications in the repository, publish all artifacts from a
single host" — Maven Central forbids duplicates and fails the publication.

The practical consequence for a Linux-hosted demonstration: a `commonMain` + `jvm` + Android (or JS)
target set is fully publishable locally; adding Apple targets introduces a host dependency that is
not a bug to be worked around but a documented platform constraint. The `.kar` single-archive
publication format is **Experimental** for publishing (consumption is general) and should not be
load-bearing in a reference project `[K-KAR]`.

### 4.5 IDE sync benchmark labels

Use the current `gradle-profiler` vocabulary `[P-SYNC]`:

| Current | Deprecated alias |
|---|---|
| `studio-sync` scenario block | `android-studio-sync` |
| `idea-sync` scenario block | — |
| `ide-jvm-args` (default `["-Xms256m","-Xmx4096m"]`) | `studio-jvm-args` |
| `clear-ide-cache-before` (scenario level) | `clear-android-studio-cache-before` |

Required: `--studio-install-dir` or `--idea-install-dir`, plus the sandbox options to isolate from a
developer's own IDE instance `[P-SYNC]`. Supported IDEs: **IntelliJ IDEA 2026.1+** and **Android
Studio Quail (2026.1)+**; the profiler installs a lightweight plugin that drives the sync lifecycle
`[P-SYNC]`. Android Studio projects need a `local.properties` with `sdk.dir` `[P-SYNC]`.

Worth flagging to anyone copying examples: Google's large-projects guide still shows the deprecated
`android-studio-sync` / `studio-jvm-args` names `[A-LARGE]`, so a scenario file copied from there
will emit deprecation warnings.

For configuration-phase attribution rather than wall clock, use `--measure-config-time` and
`--measure-build-op <FQCN>[:cumulative_time|wall_clock_time|time_to_last_inclusive|time_to_first_exclusive]`;
`--benchmark` emits `benchmark.{html,csv,json}` with per-iteration samples and
mean/min/P25/median/P75/max/stddev `[P-MEASURE]`. That JSON is the right artefact to check in as
evidence, because it is parseable and carries dispersion rather than a single number.

**On reporting other people's numbers.** Dropbox published a single figure: IDE sync for their UI
Components Playground sample app dropping from 1 minute to 15 seconds, in a monorepo of "almost 600
projects" `[F-BLOG]`. Grab published, for their own reimplementation over ~2,000 modules and 11M
lines, sync falling from more than 35 minutes to "under 1 minute (depending on module size)" and IDE
memory from 10 GB to 2 GB `[T-GRAB]`. These are useful as motivation and must always be attributed
and labelled as not independently reproduced. They are not evidence about any other repository, and
in particular the ~600-project figure Dropbox cites `[F-BLOG]` is the same order as the ~600-project
repository where another team measured **no benefit at all** `[T-JB]` — the difference being the
shape of the test-dependency graph, not the project count. A widely-repeated "2 minutes to 20
seconds" figure does **not** appear in the Dropbox post and is not used in this document.

---

## 5. Part 4 — What first-party guidance actually recommends

Google's current "Best practices for very large projects" recommends, in order: tuned
`org.gradle.jvmargs`; `org.gradle.caching=true`; `org.gradle.parallel=true`;
`org.gradle.tooling.parallel=true` for parallel model building at sync; `org.gradle.configuration-cache=true`
and `org.gradle.configuration-cache.parallel=true`; `org.gradle.configuration-cache.read-only=true`
on ephemeral CI; Isolated Projects (`org.gradle.unsafe.isolated-projects=true` below Gradle 9.7,
`org.gradle.isolated-projects=true` from 9.7); `pluginManagement { includeBuild("build-logic") }`; and
typed binary convention plugins in preference to precompiled script plugins `[A-LARGE]`.

**It does not recommend reducing the number of included projects anywhere.** That absence is itself a
finding, and it should be reported rather than glossed: the first-party position is that the
configuration phase should be made fast and safe, not smaller. Any project proposing filtering is
proposing something outside current first-party guidance, and should say so plainly while explaining
why the gap exists — namely that IDE sync is excluded from the configuration cache `[G-CC]`
`[G-IP-SYNC]` and that IP explicitly does not avoid configuring projects `[G-IP-ALL]` `[G-IP-FAQ]`.

A cheap, zero-risk prerequisite worth separating out: `org.gradle.tooling.parallel=true` enables
parallel Tooling API actions and "can improve the performance of scenarios like IDE sync" `[A-LARGE]`.
Any comparison that omits it is measuring an unnecessarily slow baseline.

---

## 6. Part 5 — The strongest contrary options, compared

| Option | What it removes | Honest strengths | Honest weaknesses | Verdict |
|---|---|---|---|---|
| **Do nothing but tune** (CC + `--parallel` + `tooling.parallel` + build cache + convention plugins) | nothing from the graph | Entirely first-party, zero new concepts, matches Google's guidance `[A-LARGE]`; no correctness surface | Does not help IDE sync, which is excluded from the configuration cache `[G-CC]` `[G-IP-SYNC]`; cost still scales with project count | **Mandatory baseline.** Must be in place before filtering is measured, or the comparison is dishonest. |
| **Isolated Projects** | nothing from the graph | Parallel configuration and parallel build-script compilation; caches the full tooling model for sync; constraints make parallel model building safe `[G-IP-SYNC]` `[G-IP-FAQ]` | Incubating `[G-IP-STATUS]`; all projects still configured `[G-IP-ALL]`; parallelism capped by hierarchy depth; included-build changes invalidate everything; model caching disabled in 9.3.0 for correctness and local-only `[G-IP-STATUS]` `[G-IP-ALL]`; requires a full CC migration first `[G-IP-CC]` | **Complementary, adopt in parallel.** Cannot replace filtering; filtering reduces exactly the quantity IP's performance depends on `[G-IP-FAQ]`. |
| **Configuration on Demand** | project *configuration* for unneeded projects | Native, one flag, no custom code `[G-COD]` | Incubating; still evaluates the whole settings file; requires decoupled projects; **ignored under IP** `[G-IP-COD]`; on a superseded trajectory `[G-IP-PARENT]` | **Measure, do not build on.** Free to try; cannot be combined with the IP direction. |
| **IDE-side unload modules** | IDE indexing and compilation scope | Zero build changes; ships in the IDE; dependency-aware `[I-UNLOAD]` | Local-only and not shareable through VCS `[I-UNLOAD]`; Gradle sync still configured every project; manual; no CI or publishing story | **Genuine partial answer for IDE responsiveness only.** Should be named as the no-code alternative; does not address configuration time. |
| **Composite builds / publish-and-consume** | whole builds from the graph | Oldest stable API here (3.1) `[G-INCLUDEBUILD]`; real isolation; Google recommends it for build logic `[A-LARGE]` | Changes to any included build invalidate all IP cached results `[G-IP-ALL]`; needs real publishing infrastructure and version management; cross-build project references are a known soft spot `[G-DEPPROJ]` | **Right answer at a different granularity.** Best for build logic and for genuinely separable products; too heavy as a per-feature developer workflow. |
| **Dropbox Focus as-is** | projects outside a forward closure | Proven in production at ~600 projects by its author `[F-BLOG]`; small, readable | **Broken on Gradle 9** `[F-ISSUE54]` `[G-DEPPROJ]`; generation pays full configuration `[F-PLUGIN]` `[F-COLLECT]`; CC-incompatible by declaration `[F-CC]`; IP-incompatible by construction `[F-ISSUE44]`; generated settings destroyed by `clean` `[F-ISSUE23]`; all-configurations closure degenerates in test-heavy repos `[T-JB]`; unmaintained since Oct 2024 `[F-HEAD]` | **Not adoptable today.** Not because the idea is wrong, but because this implementation does not run on current Gradle and has no maintainer response to the issue. |
| **Settings-time filtering over a declared graph** (this proposal) | filesystem scan **and** project configuration, from the first invocation | Public API only, floor Gradle 6.8 `[G-PROVIDERS]`; selection is a build-level property resolvable via `-P`, system property or env var `[G-GRADLEPROP]`; decision happens in settings, inside IP's immutable state `[G-IP-IMMUTABLE]`; the edge list is reviewable in a pull request; the same property-in-settings shape is in production elsewhere `[T-GRAB]` and is what Gradle's own upgrade note recommends `[G-NOC]` | The declared edge list is a second source of truth that can drift from build scripts and **must be validated**; a filtered unqualified task selector silently means less `[G-CLI-SEL]`; declaration-based graphs can miss substituted edges `[G-DEPPROJ]`; IDE-wide operations ("Find Usages", cross-module refactoring) only cover the focused set, so developers must sometimes widen the selection or do a full sync `[T-GRAB]`; still outside current first-party guidance `[A-LARGE]` | **Adopt, with fail-closed selection and drift validation as non-negotiable parts of the design.** |

---

## 7. Part 6 — Actionable adoption path

Ordered so that each step is independently valuable and independently abandonable.

**Step 0 — Establish the honest baseline.** Turn on the configuration cache, build cache,
`org.gradle.parallel`, `org.gradle.tooling.parallel` and tuned `jvmargs` per Google's guidance
`[A-LARGE]`. Benchmark with `gradle-profiler` using `studio-sync` / `idea-sync` blocks and
`--measure-config-time` `[P-SYNC]` `[P-MEASURE]`. **Do not compare a filtered build against an
untuned one.**

**Step 1 — Fix the entry point, not the CLI.** Keep one `settings.gradle(.kts)` at the standard
location `[G-SETTINGS-ONE]`. Do not reintroduce alternate settings files; `-c` is gone `[G-NOC]`.
Read the selection with `settings.providers.gradleProperty("<name>")` so `-P`, `org.gradle.project.*`
and `ORG_GRADLE_PROJECT_*` all work `[G-PROVIDERS]` `[G-GRADLEPROP]`, which is also what makes an IDE
selection reproducible on the command line without a git-ignored marker file. This is not a novel
guess: Grab's production implementation began as exactly `./gradlew build -Pmodules-to-sync=":app,:payment"`
read inside `settings` `[T-GRAB]`, and Gradle's own deprecation note points at property-driven
conditional logic in settings as the supported replacement for custom settings files `[G-NOC]`.

**Step 2 — Make the project graph a reviewable artefact.** A checked-in edge list consulted by
`settings` and, where possible, by the dependency declarations themselves. Where a single source is
not achievable, ship a validation task that fails on drift. This is the step that converts Focus's
"derive the graph at full cost, every time" `[F-COLLECT]` into "read a reviewed file", which is the
same conclusion Grab reached independently `[T-GRAB]`. Be explicit in the documentation that
declaration-level graphs can miss substituted or transitive project edges `[G-DEPPROJ]`.

**Step 3 — Fail closed, loudly.** An unknown or malformed selection must fail the build, never
silently fall back to "everything" or "nothing". Every invocation under a non-empty selection should
print the active selection and the resulting project count, because an unqualified task selector now
means something narrower than the developer may assume `[G-CLI-SEL]`. Treat cycles and hybrid
root/leaf directory layouts as test cases, remembering that including `:a:b` implicitly materialises
`:a` `[G-INCLUDE]`.

**Step 4 — Keep state out of `build/`.** Focus's generated settings file defaults into the module's
build directory and is destroyed by `clean`, leaving a dangling marker `[F-OUT]` `[F-ISSUE23]`. Any
cached selection must live outside task output directories.

**Step 5 — Adopt Isolated Projects alongside, not instead.** Make the build configuration-cache
compatible first `[G-IP-CC]`, then enable `org.gradle.isolated-projects` (the stable name from 9.7.0;
`.unsafe` below that) `[G-IP-STATUS]` `[A-LARGE]`, using Diagnostics mode during migration to collect
violations sequentially `[G-IP-DIAG]`. Keep settings-time decisions in settings, where IP treats the
resulting data as immutable `[G-IP-IMMUTABLE]`. Expect the two mechanisms to multiply: IP configures
the remaining projects in parallel, filtering reduces how many remain `[G-IP-FAQ]`.

**Step 6 — Pin a supported version cell and say which cells were actually exercised.** For a KMP
project with an Android target: Gradle 9.6.0-9.7.0, KGP 2.4.20, AGP 9.3.1, JDK 17 `[K-MATRIX]`
`[A-AGP95]` `[G-JAVA]`. Use `com.android.kotlin.multiplatform.library` for KMP library modules
(AGP >= 8.10.0, KGP >= 2.0.0) with `androidMain` / `androidHostTest` / `androidDeviceTest` layout and
explicit test opt-in, and a separate `com.android.application` module for the sample app
`[A-KMP-PLUGIN]` `[A-KMP-MIGRATE]`. Distinguish in writing between the supported range and the cells
tested.

**Step 7 — Demonstrate the publishing contract honestly.** Show the documented difference between
publishing the `kotlinMultiplatform` root alone — which yields a `*.module` descriptor whose targets
are absent `[K-PUB]` — and publishing the closure with `publishAllPublicationsTo<Repo>` /
`publishToMavenLocal` `[K-PUB]`. Keep targets to `jvm` plus Android or JS on a Linux host; document
that cinterop, CocoaPods and final Apple binaries require a Mac, and that duplicate publications must
be avoided by publishing from one host `[K-HOST]`.

**Step 8 — Do not overclaim.** Specifically: do not call settings-time filtering a built-in Gradle
`focus` feature; do not describe Isolated Projects as providing configuration avoidance; do not
describe `androidTarget` as deprecated without the 2.3.10 reversal; and do not reuse Dropbox's or
Grab's numbers as if they were measurements of this build.

---

## 8. Part 7 — Known limitations of this research

- **No measurements.** Nothing here is benchmarked by us. All performance statements are either
  quoted from first-party documentation about mechanism, or attributed third-party reports.
- **Focus was read, not run.** The Gradle 9 incompatibility is established from the removed API
  `[G-DEPPROJ]` `[G-PD]`, the call site `[F-COLLECT]`, and an upstream bug report quoting the runtime
  failure `[F-ISSUE54]` — a strong chain, but not an execution we performed. Issue #37's
  "unrelated projects fail to configure" `[F-ISSUE37]` has no public reproducer and the mechanism
  suggested in §2.5 is inference from the source, flagged as such.
- **Documentation is a moving target.** Isolated Projects is incubating and changed behaviour in
  9.2.0, 9.3.0, 9.4.0, 9.6.0 and 9.7.0 `[G-IP-STATUS]`; AGP 10.0 has no date `[A-ROADMAP]`. Re-verify
  the §4.2 matrix before publishing.
- **Firecrawl was unavailable** for this run (quota exhausted); all retrieval used git, the GitHub
  REST API and direct HTTP against first-party documentation. No private or proprietary source was
  consulted, and no query contained private data.
