# Benchmark method

Everything below is measured on one machine with one workload. The numbers describe *this* graph;
they are not a multiplier to apply to a production app.

## Controls

* experiment-local `GRADLE_USER_HOME`, no global init scripts, no build scan, no remote cache;
* `org.gradle.caching=false`, `org.gradle.configuration-cache=false`, `org.gradle.workers.max=4`;
* pinned Gradle, KGP and JDK (see `docs/versions.md`);
* dependencies primed once, then every timed run uses `--offline`;
* warm daemon: one warm-up round per scenario and variant is executed and discarded;
* variants run in alternating pairs, and the order inside the pair is reversed on odd runs, so a
  systematic drift in machine state cannot favour one variant;
* `n = 5` measured runs per variant per scenario;
* every run records wall clock, Gradle's own reported duration, the number of configured projects
  and task outcome counts (`executed`, `UP-TO-DATE`, `NO-SOURCE`, `FROM-CACHE`) parsed from
  `--console=plain` output, so a faster run that did less work is visible as such.

## Scenarios

| Scenario | Command | What it isolates |
| --- | --- | --- |
| `config` | `focusReport` | configuration cost only: settings, project configuration, task graph |
| `cold` | `:feature-100-test:jvmTest :feature-100-test:jsNodeTest`, closure outputs deleted first | identical compile + test work, different configuration cost |
| `noop` | the same tasks, everything up to date | up-to-date checking across the configured set |

In `cold`, the build directories cleared before each run are the same fixed set in both variants
(the focused closure), so both variants compile and test exactly the same modules. Installation and
assembly are not mixed into these timings; Android install timing is reported separately in
`docs/android.md` or explicitly marked as not timed.

## The publish scenario, and why it is a fair comparison

`scripts/publish_check.sh` proves the publishing *contract* and deliberately reports no timing. The
`publish` benchmark scenario is the separate, paired measurement:

* both variants run **the same single task**, `:feature-100-api:publishAllPublicationsToLocalStagingRepository`;
* every run publishes into **its own empty file repository** (`-Pfocus.stagingDir=...`), so no run is
  up to date because of an earlier one and neither variant can benefit from leftover state;
* `--offline`, so nothing is fetched from the network;
* after each run the staged repository is fingerprinted: sha256 over `(relative path, file sha256)`
  for every file, excluding `maven-metadata*.xml`, which embeds a wall-clock timestamp.

All ten runs of the last measurement produced the same digest over the same 80 files, and both
variants executed 13 tasks, which is what makes the wall-clock difference attributable to project
configuration rather than to different work. The evidence is
`benchmarks/results/publish-output-parity.txt`; if the digests ever diverge the harness prints that
the timing is not comparable.

## Results

<!-- BENCHMARK_RESULTS -->

### Configuration only (`focusReport`)

no compilation at all: settings evaluation, project configuration and task graph

| variant | projects configured | n | median | min | max | MAD |
| --- | --- | --- | --- | --- | --- | --- |
| full | 515 | 5 | **6.87 s** | 6.60 s | 7.09 s | 109 ms |
| focused | 6 | 5 | **743 ms** | 729 ms | 802 ms | 14 ms |

Median difference: 6.13 s less wall clock (6.87 s -> 743 ms).

### Up-to-date build (`jvmTest`, `jsNodeTest`)

the same tasks with nothing to do: configuration plus up-to-date checking

| variant | projects configured | n | median | min | max | MAD |
| --- | --- | --- | --- | --- | --- | --- |
| full | 515 | 5 | **9.04 s** | 7.56 s | 9.49 s | 456 ms |
| focused | 6 | 5 | **1.17 s** | 834 ms | 1.21 s | 45 ms |

Median difference: 7.87 s less wall clock (9.04 s -> 1.17 s).

### Cold compile (`jvmTest`, `jsNodeTest`)

closure outputs deleted first, so both variants compile and test exactly the same modules

| variant | projects configured | n | median | min | max | MAD |
| --- | --- | --- | --- | --- | --- | --- |
| full | 515 | 5 | **9.47 s** | 8.97 s | 9.79 s | 240 ms |
| focused | 6 | 5 | **2.74 s** | 2.56 s | 2.77 s | 28 ms |

Median difference: 6.74 s less wall clock (9.47 s -> 2.74 s).

### Maven publish (`publishAllPublicationsToLocalStagingRepository`)

the same module published to a fresh local file repository per run; both variants execute 13 tasks and write a byte-identical 80-file repository, verified by digest

| variant | projects configured | n | median | min | max | MAD |
| --- | --- | --- | --- | --- | --- | --- |
| full | 515 | 5 | **6.91 s** | 6.58 s | 8.09 s | 249 ms |
| focused | 6 | 5 | **860 ms** | 825 ms | 904 ms | 29 ms |

Median difference: 6.05 s less wall clock (6.91 s -> 860 ms).

<!-- /BENCHMARK_RESULTS -->

## IDE sync proxy

`tooling/` is a small Tooling API client that asks the daemon for the `GradleProject` and
`IdeaProject` models, the same models an IDE requests. It is labelled a **proxy**: it does not
drive IntelliJ or Android Studio, and it excludes indexing and everything else an IDE does after
the model arrives. Do not read it as an end-to-end sync measurement.

The `ide-file` arm passes **no command line argument at all**: the selection comes from the
git-ignored `local.focus.properties`, which is the path an IDE would take.

<!-- TOOLING_RESULTS -->

| model | selection source | projects in model | n | median | min | max | MAD |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GradleProject` | none (full build) | 516 | 5 | **8.29 s** | 8.25 s | 8.49 s | 20 ms |
| `GradleProject` | `-Pfocus=` command line | 7 | 5 | **364 ms** | 362 ms | 392 ms | 2 ms |
| `GradleProject` | `local.focus.properties`, no command line | 7 | 5 | **367 ms** | 333 ms | 404 ms | 9 ms |
| `IdeaProject` | none (full build) | 516 | 5 | **8.21 s** | 8.07 s | 8.42 s | 15 ms |
| `IdeaProject` | `-Pfocus=` command line | 7 | 5 | **378 ms** | 361 ms | 427 ms | 17 ms |
| `IdeaProject` | `local.focus.properties`, no command line | 7 | 5 | **362 ms** | 360 ms | 433 ms | 2 ms |

<!-- /TOOLING_RESULTS -->

## Reproducing

```bash
export JAVA_HOME=/path/to/jdk21
export GRADLE_USER_HOME="$PWD/.gradle-experiment"
./gradlew -Pfocus=feature-100 :feature-100-test:jvmTest :feature-100-test:jsNodeTest   # prime
python3 benchmarks/bench.py --scenario all --runs 5 --out benchmarks/results
./gradlew --project-dir tooling installDist
tooling/build/install/focus-tooling-probe/bin/focus-tooling-probe "$PWD" 5 full
tooling/build/install/focus-tooling-probe/bin/focus-tooling-probe "$PWD" 5 focused -Pfocus=feature-100
scripts/ide_sync_proxy.sh 5 feature-100     # all three arms, including the local.focus.properties one
python3 tools/render_results.py             # inject the CSVs into README.md and docs/
```

Raw per-run rows land in `benchmarks/results/runs.csv`, the aggregate in
`benchmarks/results/summary.csv`, and the full logs of every run in `benchmarks/results/logs/`.
