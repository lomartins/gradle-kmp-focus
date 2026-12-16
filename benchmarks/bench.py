#!/usr/bin/env python3
"""Controlled full-vs-focused benchmark harness for gradle-kmp-focus.

Design (see docs/benchmarks.md):
  * one warm-up round per scenario, discarded;
  * variants run in alternating pairs and the order is reversed on odd pairs;
  * `n` measured runs per variant, default 5;
  * the Gradle daemon stays warm, the build cache stays off, `--offline` after priming;
  * every run records wall time, Gradle's own reported time, included project count and
    task outcome counts parsed from `--console=plain` output;
  * raw per-run rows go to CSV, the summary reports median, min, max and MAD.

Usage:
    python3 benchmarks/bench.py --scenario config --runs 5
    python3 benchmarks/bench.py --scenario all --runs 5 --out benchmarks/results
"""

from __future__ import annotations

import argparse
import hashlib
import csv
import os
import re
import shutil
import statistics
import subprocess
import sys
import time

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

FOCUS_LINE = re.compile(r"focus: mode=(\S+) source=(\S+) selectors=(\S+) requested=(\d+) included=(\d+) graph=(\d+)")
TASK_LINE = re.compile(r"^> Task (\S+)(?:\s+(UP-TO-DATE|FROM-CACHE|NO-SOURCE|SKIPPED))?\s*$")
BUILD_LINE = re.compile(r"^BUILD (SUCCESSFUL|FAILED) in (.+)$")
ACTIONABLE = re.compile(r"^(\d+) actionable tasks?: (.+)$")

# target feature used by every scenario; it has cross-feature dependencies in the shipped graph
TARGET = os.environ.get("FOCUS_BENCH_TARGET", "feature-100")


def module_build_dirs(paths):
    dirs = []
    for path in paths:
        relative = path.lstrip(":")
        if relative.startswith("feature-"):
            feature, kind = relative.rsplit("-", 1)
            dirs.append(os.path.join(REPO, "features", feature, kind, "build"))
        elif relative == "platform":
            dirs.append(os.path.join(REPO, "platform", "build"))
        elif relative == "platform-core":
            dirs.append(os.path.join(REPO, "platform", "core", "build"))
    return dirs


def read_projects_file():
    report = os.path.join(REPO, "build", "focus", "projects.txt")
    paths = []
    if os.path.isfile(report):
        for line in open(report, encoding="utf-8"):
            if line.startswith(":") or line.startswith("\t"):
                paths.append(line.split("\t")[0].strip())
    return [p for p in paths if p and p != ":"]


def run_gradle(args, log_path, env):
    command = [os.path.join(REPO, "gradlew"), "--console=plain"] + args
    start = time.monotonic()
    with open(log_path, "w", encoding="utf-8") as handle:
        completed = subprocess.run(command, cwd=REPO, env=env, stdout=handle,
                                   stderr=subprocess.STDOUT, text=True)
    wall_ms = int((time.monotonic() - start) * 1000)
    text = open(log_path, encoding="utf-8", errors="replace").read()
    outcome = {"executed": 0, "UP-TO-DATE": 0, "FROM-CACHE": 0, "NO-SOURCE": 0, "SKIPPED": 0}
    for line in text.splitlines():
        match = TASK_LINE.match(line.strip())
        if match:
            outcome[match.group(2) or "executed"] += 1
    focus = FOCUS_LINE.search(text)
    build = BUILD_LINE.search(text, re.M) or None
    for line in text.splitlines():
        build_match = BUILD_LINE.match(line.strip())
        if build_match:
            build = build_match
    return {
        "exit_code": completed.returncode,
        "wall_ms": wall_ms,
        "gradle_reported": build.group(2) if build else "",
        "status": build.group(1) if build else "UNKNOWN",
        "included_projects": int(focus.group(5)) if focus else -1,
        "graph_projects": int(focus.group(6)) if focus else -1,
        "mode_reported": focus.group(1) if focus else "",
        "tasks_executed": outcome["executed"],
        "tasks_up_to_date": outcome["UP-TO-DATE"],
        "tasks_no_source": outcome["NO-SOURCE"],
        "tasks_from_cache": outcome["FROM-CACHE"],
        "log": os.path.relpath(log_path, REPO),
    }


PUBLISH_TASK = "publishAllPublicationsToLocalStagingRepository"


def staged_fingerprint(directory):
    """(file count, digest) of a staged Maven repository, ignoring volatile maven-metadata
    timestamps, so the output of two publish runs can be compared exactly."""
    entries = []
    for root, _dirs, files in os.walk(directory):
        for name in sorted(files):
            path = os.path.join(root, name)
            rel = os.path.relpath(path, directory)
            if name.startswith("maven-metadata"):
                entries.append((rel, "skipped-volatile"))
                continue
            digest = hashlib.sha256()
            with open(path, "rb") as handle:
                for chunk in iter(lambda: handle.read(65536), b""):
                    digest.update(chunk)
            entries.append((rel, digest.hexdigest()))
    entries.sort()
    overall = hashlib.sha256(
        "\n".join("%s %s" % entry for entry in entries).encode("utf-8")).hexdigest()
    return len(entries), overall, entries


def scenario_commands(scenario, target):
    """Returns (full_args, focused_args, prepare) for a scenario."""
    focus_args = ["-Pfocus=" + target]
    if scenario == "config":
        return ["focusReport"], focus_args + ["focusReport"], None
    if scenario == "noop":
        task = [":%s-test:jvmTest" % target, ":%s-test:jsNodeTest" % target]
        return task, focus_args + task, None
    if scenario == "cold":
        task = [":%s-test:jvmTest" % target, ":%s-test:jsNodeTest" % target]
        return task, focus_args + task, "cold"
    if scenario == "publish":
        # The same single task, publishing the same module to a local file repository. The
        # staging directory is replaced per run by the caller, so the publish task is never
        # up to date and both variants do byte-identical work; the only difference left is
        # how many projects Gradle configured to get there.
        task = [":%s-api:%s" % (target, PUBLISH_TASK)]
        return task, focus_args + task, "publish"
    raise SystemExit("unknown scenario " + scenario)


def summarize(values):
    if not values:
        return {}
    median = statistics.median(values)
    mad = statistics.median([abs(v - median) for v in values])
    return {"n": len(values), "median_ms": int(median), "min_ms": min(values),
            "max_ms": max(values), "mad_ms": int(mad)}


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--scenario", default="config",
                        choices=["config", "noop", "cold", "publish", "all"])
    parser.add_argument("--runs", type=int, default=5)
    parser.add_argument("--target", default=TARGET)
    parser.add_argument("--out", default=os.path.join(REPO, "benchmarks", "results"))
    parser.add_argument("--offline", action="store_true", default=True)
    parser.add_argument("--online", dest="offline", action="store_false")
    args = parser.parse_args(argv)

    scenarios = (["config", "noop", "cold", "publish"]
                 if args.scenario == "all" else [args.scenario])
    os.makedirs(args.out, exist_ok=True)
    logs = os.path.join(args.out, "logs")
    os.makedirs(logs, exist_ok=True)

    env = dict(os.environ)
    env.pop("GRADLE_KMP_FOCUS", None)
    env.pop("GRADLE_KMP_FOCUS_SCOPES", None)

    rows = []
    for scenario in scenarios:
        full_args, focused_args, prepare_mode = scenario_commands(scenario, args.target)
        prepare = None
        if prepare_mode == "cold":
            # Fixed, identical workload for both variants: the build outputs of the focused
            # closure are deleted before every run, so each run recompiles exactly the same
            # modules and the only difference left is how many projects were configured.
            run_gradle(["-Pfocus=" + args.target, "focusReport"],
                       os.path.join(logs, "%s-closure-probe.log" % scenario), env)
            closure_dirs = module_build_dirs(read_projects_file())
            if not closure_dirs:
                raise SystemExit("could not determine the focused closure for scenario " + scenario)
            print("cold scenario clears %d module build directories per run" % len(closure_dirs))

            def prepare(dirs=tuple(closure_dirs)):
                for directory in dirs:
                    shutil.rmtree(directory, ignore_errors=True)
        if args.offline:
            full_args = full_args + ["--offline"]
            focused_args = focused_args + ["--offline"]

        # For the publish scenario every run gets its own empty file repository, so no run can
        # be up to date because of a previous one and both variants write the same artifacts
        # from scratch. The fingerprints are compared afterwards.
        staged = {}

        def with_staging(variant_args, variant, label):
            if prepare_mode != "publish":
                return variant_args, None
            rel = os.path.join("build", "staging-bench", "%s-%s" % (variant, label))
            target_dir = os.path.join(REPO, rel)
            shutil.rmtree(target_dir, ignore_errors=True)
            os.makedirs(target_dir, exist_ok=True)
            return variant_args + ["-Pfocus.stagingDir=" + rel], target_dir

        # warm-up round, discarded: fills the daemon, Kotlin caches and node/yarn setup
        for variant, variant_args in (("full", full_args), ("focused", focused_args)):
            if prepare:
                prepare()
            warm_args, _ = with_staging(variant_args, variant, "warmup")
            run_gradle(warm_args, os.path.join(logs, "%s-%s-warmup.log" % (scenario, variant)), env)

        for index in range(args.runs):
            pair = [("full", full_args), ("focused", focused_args)]
            if index % 2 == 1:
                pair.reverse()
            for variant, variant_args in pair:
                if prepare:
                    prepare()
                run_args, staging_dir = with_staging(variant_args, variant, str(index + 1))
                log_path = os.path.join(logs, "%s-%s-%d.log" % (scenario, variant, index + 1))
                result = run_gradle(run_args, log_path, env)
                if staging_dir:
                    count, digest, entries = staged_fingerprint(staging_dir)
                    staged.setdefault(variant, []).append((count, digest, entries))
                result.update({"scenario": scenario, "variant": variant, "run": index + 1,
                               "order": pair.index((variant, variant_args)),
                               "command": " ".join(run_args)})
                rows.append(result)
                print("%-7s %-7s run %d: %s %6d ms  tasks_exec=%d included=%d"
                      % (scenario, variant, index + 1, result["status"], result["wall_ms"],
                         result["tasks_executed"], result["included_projects"]))
                if result["exit_code"] != 0:
                    print("  !! non-zero exit, see " + result["log"])

        if prepare_mode == "publish" and staged.get("full") and staged.get("focused"):
            full_counts = {item[1] for item in staged["full"]}
            focused_counts = {item[1] for item in staged["focused"]}
            parity_path = os.path.join(args.out, "publish-output-parity.txt")
            with open(parity_path, "w", encoding="utf-8") as handle:
                handle.write("# Does the focused publish write exactly what the full publish writes?\n")
                handle.write("# sha256 over (relative path, file sha256) for every staged file;\n")
                handle.write("# maven-metadata*.xml is excluded because it embeds a timestamp.\n\n")
                for variant in ("full", "focused"):
                    for run_index, (count, digest, _entries) in enumerate(staged[variant], start=1):
                        handle.write("%-8s run %d: %3d files  %s\n" % (variant, run_index, count, digest))
                identical = full_counts == focused_counts and len(full_counts) == 1
                handle.write("\nidentical output: %s\n" % ("yes" if identical else "NO"))
                if not identical:
                    handle.write("full digests   : %s\nfocused digests: %s\n"
                                 % (sorted(full_counts), sorted(focused_counts)))
                else:
                    handle.write("files per run  : %d\n" % staged["full"][0][0])
                    handle.write("\nstaged files:\n")
                    for rel, digest in staged["full"][0][2]:
                        handle.write("  %s  %s\n" % (digest[:16], rel))
            print("publish output parity: %s -> %s"
                  % ("identical" if identical else "DIFFERENT", os.path.relpath(parity_path, REPO)))
            if not identical:
                print("  !! the two variants did not publish the same bytes; the timing is not comparable")

    csv_path = os.path.join(args.out, "runs.csv")
    fieldnames = ["scenario", "variant", "run", "order", "command", "status", "exit_code",
                  "wall_ms", "gradle_reported", "mode_reported", "included_projects",
                  "graph_projects", "tasks_executed", "tasks_up_to_date", "tasks_no_source",
                  "tasks_from_cache", "log"]
    write_header = not os.path.isfile(csv_path)
    with open(csv_path, "a", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=fieldnames)
        if write_header:
            writer.writeheader()
        writer.writerows(rows)

    print("\nsummary (wall clock, successful runs only)")
    print("%-8s %-8s %4s %10s %10s %10s %8s %8s" %
          ("scenario", "variant", "n", "median_ms", "min_ms", "max_ms", "mad_ms", "tasks"))
    summary_rows = []
    for scenario in scenarios:
        for variant in ("full", "focused"):
            selected = [r for r in rows
                        if r["scenario"] == scenario and r["variant"] == variant and r["exit_code"] == 0]
            stats = summarize([r["wall_ms"] for r in selected])
            if not stats:
                continue
            tasks = statistics.median([r["tasks_executed"] for r in selected])
            print("%-8s %-8s %4d %10d %10d %10d %8d %8d" %
                  (scenario, variant, stats["n"], stats["median_ms"], stats["min_ms"],
                   stats["max_ms"], stats["mad_ms"], int(tasks)))
            summary_rows.append(dict(scenario=scenario, variant=variant, tasks_executed_median=int(tasks),
                                     included_projects=selected[0]["included_projects"], **stats))
    summary_path = os.path.join(args.out, "summary.csv")
    write_header = not os.path.isfile(summary_path)
    with open(summary_path, "a", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=list(summary_rows[0].keys()) if summary_rows else ["scenario"])
        if write_header and summary_rows:
            writer.writeheader()
        writer.writerows(summary_rows)
    print("\nraw rows: " + csv_path)
    print("summary : " + summary_path)
    return 0 if all(r["exit_code"] == 0 for r in rows) else 1


if __name__ == "__main__":
    sys.exit(main())
