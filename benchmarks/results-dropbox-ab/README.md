# Evidence: Dropbox Focus 0.7.0 vs the native settings filter

Raw evidence for [`docs/dropbox-focus-comparison.md`](../../docs/dropbox-focus-comparison.md).

**This is a separate experiment from `benchmarks/results/`.** It ran on its own 514-project fixture
(the 515-project tree regenerated with `--android-features 0`, `:android-app` removed) on **Gradle
8.14.9**, because that is the newest Gradle both arms can run. Do not mix these rows with the
focused-vs-full tables in `README.md` and `docs/benchmarks.md`: different graph, different Gradle,
different question.

## Files

| file | what |
| --- | --- |
| `runs.csv` | raw timings, 80 rows, one per timed invocation or derived segment |
| `summary.csv` | median / min / max / range / MAD per cell, recomputed from `runs.csv` |
| `gradle9-compat.csv` | Gradle 9.8.1 pass/fail, not a timing comparison |
| `selection-parity.json` | the project set each arm included, and the closure derived from `graph/graph.tsv` |
| `task-parity.txt` | per-scenario comparison of the sorted `> Task ...` lists of run 1 |
| `test-output-parity.txt` | sha256 of the focused module's JUnit XML, both arms, all cold runs |
| `publish-output-parity.txt` | digest of each staged Maven repository, per arm per run |
| `publish-parity-detail.txt` | per-file explanation of every byte difference between the two staged repositories |

## What was redacted, and what was not

Every measured value is published unchanged: `wall_ms`, `gradle_reported`, `exit_code`, `status`
and all task-outcome counts are exactly as recorded.

Two columns of `runs.csv` were rewritten so the file is portable:

* `command` - the absolute Gradle launcher path became `gradle-8.14.9`, and
  `-p /<absolute>/fixture-dropbox` / `-p /<absolute>/fixture-native` became `-p <fixture-dropbox>` /
  `-p <fixture-native>`. Every flag and task name is unchanged.
* `log` - holds the log **file name** only. The full per-run Gradle logs are not published; they are
  host-local output that would add tens of megabytes and host paths to this repository.

`publish-parity-detail.txt` had the same two fixture roots replaced by `<fixture-dropbox>` and
`<fixture-native>`. No other file was modified.

`status=NOT-APPLICABLE` marks the five native `select/generate` rows: the native filter has no
generation step, so there is no command to time. No timed command failed.

## Recompute the published numbers from `runs.csv`

Nothing here is typed by hand into the report; every number in
`docs/dropbox-focus-comparison.md` is a cell of `summary.csv`, and `summary.csv` is reproduced by:

```python
import collections, csv, statistics

rows = list(csv.DictReader(open("benchmarks/results-dropbox-ab/runs.csv")))
assert len(rows) == 80
groups = collections.defaultdict(list)
for row in rows:
    if row["status"] == "SUCCESSFUL":
        groups[(row["scenario"], row["segment"], row["arm"])].append(int(row["wall_ms"]))

for key, values in sorted(groups.items()):
    median = int(statistics.median(values))
    mad = int(statistics.median([abs(v - median) for v in values]))
    print(key, "n=%d" % len(values), "median=%d" % median,
          "min=%d" % min(values), "max=%d" % max(values), "mad=%d" % mad)
```

Medians, not means: one native publish run took 8045 ms against a 746 ms minimum on a shared
machine. That row is kept in `runs.csv` rather than deleted, which is why the native publish MAD
(122 ms) is wider than the dropbox one (39 ms).
