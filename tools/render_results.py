#!/usr/bin/env python3
"""Render measured results from the CSV evidence into the markdown docs.

Numbers in README.md and docs/ are never typed by hand: they are injected between the
<!-- X --> / <!-- /X --> markers from benchmarks/results/*.csv and build/evidence/version-matrix.csv,
so a stale number is a diff, not a surprise.

Usage: python3 tools/render_results.py [--check]
"""
from __future__ import annotations

import argparse
import csv
import pathlib
import statistics
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent

SCENARIO_LABEL = {
    "config": ("Configuration only (`focusReport`)",
               "no compilation at all: settings evaluation, project configuration and task graph"),
    "noop": ("Up-to-date build (`jvmTest`, `jsNodeTest`)",
             "the same tasks with nothing to do: configuration plus up-to-date checking"),
    "cold": ("Cold compile (`jvmTest`, `jsNodeTest`)",
             "closure outputs deleted first, so both variants compile and test exactly the same modules"),
    "publish": ("Maven publish (`publishAllPublicationsToLocalStagingRepository`)",
                "the same module published to a fresh local file repository per run; both variants "
                "execute 13 tasks and write a byte-identical 80-file repository, verified by digest"),
}


def read(path: pathlib.Path) -> list[dict]:
    if not path.is_file():
        return []
    with path.open() as handle:
        return list(csv.DictReader(handle))


def stats(values: list[int]) -> tuple[int, int, int, int]:
    median = int(statistics.median(values))
    mad = int(statistics.median([abs(v - median) for v in values]))
    return median, min(values), max(values), mad


def fmt_ms(value: int) -> str:
    return "%.2f s" % (value / 1000.0) if value >= 1000 else "%d ms" % value


def bench_table(rows: list[dict]) -> str:
    ok = [r for r in rows if r.get("status") == "SUCCESSFUL"]
    if not ok:
        return "_No benchmark results found; run `python3 benchmarks/bench.py --scenario all`._"
    out = []
    for scenario in ("config", "noop", "cold", "publish"):
        title, note = SCENARIO_LABEL[scenario]
        full = [int(r["wall_ms"]) for r in ok if r["scenario"] == scenario and r["variant"] == "full"]
        focused = [int(r["wall_ms"]) for r in ok if r["scenario"] == scenario and r["variant"] == "focused"]
        if not full or not focused:
            continue
        fm, fmin, fmax, fmad = stats(full)
        cm, cmin, cmax, cmad = stats(focused)
        projects_full = max(int(r["included_projects"]) for r in ok if r["scenario"] == scenario and r["variant"] == "full")
        projects_focused = max(int(r["included_projects"]) for r in ok if r["scenario"] == scenario and r["variant"] == "focused")
        out.append("### %s\n" % title)
        out.append("%s\n" % note)
        out.append("| variant | projects configured | n | median | min | max | MAD |")
        out.append("| --- | --- | --- | --- | --- | --- | --- |")
        out.append("| full | %d | %d | **%s** | %s | %s | %s |"
                   % (projects_full, len(full), fmt_ms(fm), fmt_ms(fmin), fmt_ms(fmax), fmt_ms(fmad)))
        out.append("| focused | %d | %d | **%s** | %s | %s | %s |"
                   % (projects_focused, len(focused), fmt_ms(cm), fmt_ms(cmin), fmt_ms(cmax), fmt_ms(cmad)))
        out.append("")
        out.append("Median difference: %s less wall clock (%s -> %s).\n"
                   % (fmt_ms(fm - cm), fmt_ms(fm), fmt_ms(cm)))
    return "\n".join(out).rstrip()


def bench_summary(rows: list[dict]) -> str:
    ok = [r for r in rows if r.get("status") == "SUCCESSFUL"]
    if not ok:
        return ""
    out = ["| scenario | full build | focused build | projects configured |",
           "| --- | --- | --- | --- |"]
    for scenario in ("config", "noop", "cold", "publish"):
        full = [int(r["wall_ms"]) for r in ok if r["scenario"] == scenario and r["variant"] == "full"]
        focused = [int(r["wall_ms"]) for r in ok if r["scenario"] == scenario and r["variant"] == "focused"]
        if not full or not focused:
            continue
        pf = max(int(r["included_projects"]) for r in ok if r["scenario"] == scenario and r["variant"] == "focused")
        pfull = max(int(r["included_projects"]) for r in ok if r["scenario"] == scenario and r["variant"] == "full")
        out.append("| %s | %s | %s | %d -> %d |"
                   % (SCENARIO_LABEL[scenario][0], fmt_ms(int(statistics.median(full))),
                      fmt_ms(int(statistics.median(focused))), pfull, pf))
    out.append("")
    out.append("Median of 5 runs each, alternating full/focused pairs with the order reversed inside every "
               "pair, on one machine, build cache and configuration cache off. Raw per-run data: "
               "`benchmarks/results/runs.csv`. Full protocol and caveats: `docs/benchmarks.md`.")
    return "\n".join(out)


def tooling_table(rows: list[dict]) -> str:
    if not rows:
        return "_No Tooling API results found; run `scripts/ide_sync_proxy.sh`._"
    out = ["| model | selection source | projects in model | n | median | min | max | MAD |",
           "| --- | --- | --- | --- | --- | --- | --- | --- |"]
    source = {"full": "none (full build)", "focused": "`-Pfocus=` command line",
              "ide-file": "`local.focus.properties`, no command line"}
    for model in sorted({r["model"] for r in rows}):
        for label in ("full", "focused", "ide-file"):
            values = [int(r["wall_ms"]) for r in rows if r["model"] == model and r["label"] == label]
            if not values:
                continue
            projects = max(int(r["projects"]) for r in rows if r["model"] == model and r["label"] == label)
            median, low, high, mad = stats(values)
            out.append("| `%s` | %s | %d | %d | **%s** | %s | %s | %s |"
                       % (model, source[label], projects, len(values),
                          fmt_ms(median), fmt_ms(low), fmt_ms(high), fmt_ms(mad)))
    return "\n".join(out)


def matrix_table(rows: list[dict]) -> str:
    if not rows:
        return "_No version matrix results found; run `scripts/version_matrix.sh`._"
    scenarios = ["focused-jvm-js", "focused-config", "focused-android"]
    arms: dict[tuple[str, str, str], dict[str, str]] = {}
    for row in rows:
        arms.setdefault((row["gradle"], row["kgp"], row["agp"]), {})[row["scenario"]] = row["status"]
    out = ["| Gradle | KGP | AGP | focused JVM + JS tests | focused configuration | focused Android APK |",
           "| --- | --- | --- | --- | --- | --- |"]
    for (gradle, kgp, agp), results in sorted(arms.items(), key=lambda item: item[0]):
        cells = []
        for scenario in scenarios:
            status = results.get(scenario)
            cells.append({"pass": "pass", "fail": "**fail**", None: "not run"}.get(status, status))
        out.append("| %s | %s | %s | %s | %s | %s |" % (gradle, kgp, agp, cells[0], cells[1], cells[2]))
    return "\n".join(out)


def inject(path: pathlib.Path, marker: str, body: str) -> bool:
    text = path.read_text()
    start, end = "<!-- %s -->" % marker, "<!-- /%s -->" % marker
    block = start + "\n\n" + body + "\n\n" + end
    if start in text and end in text:
        head = text[: text.index(start)]
        tail = text[text.index(end) + len(end):]
        new = head + block + tail
    elif start in text:
        new = text.replace(start, block)
    else:
        return False
    if new == text:
        return False
    path.write_text(new)
    return True


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="fail if any document is out of date")
    args = parser.parse_args()

    runs = read(ROOT / "benchmarks" / "results" / "runs.csv")
    tooling = read(ROOT / "benchmarks" / "results" / "tooling.csv")
    matrix = (read(ROOT / "benchmarks" / "results" / "version-matrix.csv")
              or read(ROOT / "build" / "evidence" / "version-matrix.csv"))

    targets = [
        (ROOT / "README.md", "BENCHMARK_SUMMARY", bench_summary(runs)),
        (ROOT / "README.md", "TOOLING_SUMMARY", "## IDE sync, measured as a Tooling API proxy\n\n"
         "What is measured is a Tooling API model fetch, which is what an IDE does when it syncs; it is "
         "**not** a full Android Studio sync, so treat it as a proxy.\n\n" + tooling_table(tooling)),
        (ROOT / "README.md", "VERSION_MATRIX_SUMMARY", matrix_table(matrix)),
        (ROOT / "docs" / "benchmarks.md", "BENCHMARK_RESULTS", bench_table(runs)),
        (ROOT / "docs" / "benchmarks.md", "TOOLING_RESULTS", tooling_table(tooling)),
        (ROOT / "docs" / "versions.md", "VERSION_MATRIX_RESULTS", matrix_table(matrix)),
    ]

    stale = []
    for path, marker, body in targets:
        if not path.is_file():
            continue
        if args.check:
            before = path.read_text()
            inject(path, marker, body)
            if path.read_text() != before:
                stale.append("%s:%s" % (path.name, marker))
                path.write_text(before)
        elif inject(path, marker, body):
            print("updated %s (%s)" % (path.relative_to(ROOT), marker))

    if stale:
        print("stale, re-run tools/render_results.py: " + ", ".join(stale), file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
