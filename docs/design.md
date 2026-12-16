# Design

## The problem

A Kotlin Multiplatform monorepo with several hundred subprojects pays for every subproject on every
invocation: Gradle evaluates each `build.gradle.kts`, every plugin runs its configuration code, and
an IDE sync builds a model for all of them. Dropbox's `focus` plugin solved this by rewriting
`settings.gradle` to a generated subset. This repository does the same job with nothing but Gradle's
own public `Settings` API, so there is no third-party focusing plugin to keep alive.

## Where the filtering happens

`FocusSettingsPlugin` is a `Plugin<Settings>`, applied from `settings.gradle.kts` through an
included build:

```kotlin
pluginManagement { includeBuild("build-logic") }
plugins { id("dev.luisamartins.focus.settings") }
```

It runs before any project is configured and uses exactly two pieces of public API:

* `Settings.include(String)`
* `ProjectDescriptor.setProjectDir(File)`

Projects outside the requested closure are never included, so Gradle never reads their build
scripts. `scripts/poison_check.sh` proves this by inserting `error(...)` into an unrelated module's
build script: the full build fails, the focused build passes, and the file is restored afterwards.

## One source of truth for the graph

`graph/graph.tsv` is the only place project paths, directories, platforms and dependency edges are
written down. It is consumed twice:

| Consumer | Stage | What it uses |
| --- | --- | --- |
| `FocusSettingsPlugin` | settings | paths + directories, to decide what to include |
| `KmpModulePlugin` | project configuration | platforms + edges, to declare Kotlin targets and dependencies |

A generated module's build script therefore contains only:

```kotlin
plugins {
    id("dev.luisamartins.focus.kmp-module")
}
```

There is no second list to keep in sync, which removes the classic failure mode of generated
settings files: a module that is included but whose dependencies were declared somewhere else.
`./gradlew graphValidate` additionally refuses drift: it checks that every graph entry has a
directory, a `commonMain` source root and a build script that declares nothing but the shared
plugin, and that the graph file is still in canonical (generated) form.

Dependency scopes are part of the graph, not of the scripts: `api`, `implementation` and
`testImplementation` map onto the matching Kotlin source-set dependency functions. Feature `impl`
modules depend on their own `api` with `api` and on other features' `api` modules with
`implementation`, so cross-feature types stay private to the implementation.

## Selection

```
-Pfocus=<selector>[,<selector>...]      # one or more selectors
-Pfocus.scopes=api,impl                 # optional: narrow feature-wide selectors
```

Selector forms:

| Form | Example | Meaning |
| --- | --- | --- |
| feature | `feature-100` | every module of that feature |
| feature + kind | `feature-100:impl` | one module |
| project path | `:platform-core` | one project, by Gradle path |
| `all` | `all` | explicit full build |
| *unset* | | full build (the default) |

Selection is also read from the environment variable `GRADLE_KMP_FOCUS` and from the git-ignored
file `local.focus.properties`, in that order of decreasing precedence. The file is how an IDE sync
is reproduced: IntelliJ and Android Studio do not pass `-P` arguments, so the selection has to live
somewhere the sync will pick up. Identical task paths and source-set layouts are produced in both
modes, so switching mode does not invalidate IDE state beyond the project set itself.

## Fail-closed behaviour

Every error path fails the build instead of silently widening or narrowing the selection:

* unknown selector, unknown module kind, malformed `feature:kind:extra`, empty entry in a list;
* `focus.scopes` given without a selection;
* a selector that matches a feature but no module of the requested kind;
* graph problems: duplicate paths, two projects sharing a directory, dangling or self edges,
  dependency cycles (iterative DFS, cycle printed), an Android module depending on a module that
  does not target Android.

`build-logic/src/test` covers all of these as unit tests; they run with
`./gradlew --project-dir build-logic test`.

## Transitive closure

Focusing a module includes its whole dependency closure, across features and scopes. In the shipped
graph every feature `api` depends on the `:platform` hub, which re-exports `:platform-core` through
an `api` edge, and feature `impl` modules depend on other features' `api` modules. Focusing
`feature-100` therefore includes 7 projects out of 515, including the cross-feature and hub
dependencies, and nothing else.

## Hybrid root/leaf directories

`platform/` is both a project and the parent directory of `platform/core`, and project paths are
deliberately flat (`:feature-100-api` lives in `features/feature-100/api`) so Gradle never
materialises implicit intermediate projects. This keeps the included project count exactly equal to
the number of graph entries plus the root, which is what makes the measurements comparable.
