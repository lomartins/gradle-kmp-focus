# Limitations and non-goals

Honest list of what this approach does *not* give you.

## It changes what the build sees

Focusing removes projects from the build. Consequences:

* **Aggregate tasks become partial.** `./gradlew test` under a focus selection runs the tests of
  the included projects only. That is the point, but it means CI must not run focused.
* **Anything that walks `allprojects` or `subprojects` sees the subset.** Coverage aggregation,
  dependency reports, and release verification tasks must run unfocused.
* **A task path outside the closure fails** with "project not found". That is intentional
  (fail-closed), but it is a different error message than developers may expect.

## Build cache and incremental state

* Local build cache entries are keyed by inputs, not by project set, so focused and unfocused
  builds can share cache entries for the same module. The benchmarks here were run with the build
  cache **off** so the measurements do not depend on cache state.
* Configuration cache is also off in `gradle.properties`. A focused and an unfocused invocation
  have different settings inputs, so they get different configuration cache entries; the cache
  works, but each selection pays its own first-time configuration cost. Measuring the interaction
  of focusing with the configuration cache is out of scope for this repository.

## Gradle Isolated Projects

Isolated Projects attacks the same cost from the other side: it keeps all projects but isolates
and caches their configuration. It is still incubating. The two are not mutually exclusive, but
this repository does not evaluate them together, and no claim is made about which wins.

## IDE

The selection can be read from `local.focus.properties`, which is how an IDE sync picks it up
without command line arguments. What is *measured* here is a Tooling API model fetch
(`tooling/`), explicitly labelled a proxy. No IntelliJ or Android Studio sync was driven end to
end, so nothing is claimed about indexing time or editor responsiveness.

## Scale of the demonstration

515 projects with four small source files each is not a real app. The modules are deliberately
cheap, which *understates* the benefit of skipping them in the compile-heavy scenarios and
isolates the configuration cost. A real monorepo has heavier plugins per module (annotation
processors, Compose, lint, test fixtures), where configuration-time savings are usually larger.

## Android

* The Android target is only enabled on the modules that need it (`--android-features`), because
  AGP's supported Gradle window is narrower than Kotlin's. See `docs/versions.md`.
* The Android sample was installed on a dedicated, freshly created emulator
  (`focus-poc-avd`, API 36, `aosp_atd` x86_64) inside an experiment-local SDK. No other device
  was touched, and only the sample package was installed.
* No iOS/native targets. The second tested target is Kotlin/JS (Node), and Android is the third.
  Apple targets need macOS and are out of scope.
