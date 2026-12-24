"""Check compile coverage independently of Gradle's exit status."""
from collections import Counter
from pathlib import Path


def index(events, kind, key="task"):
    found = {}
    for event in events:
        if event["kind"] == kind:
            value = event[key]
            if value in found:
                raise ValueError(f"duplicate {kind} for {value}")
            found[value] = event
    return found


def inspect(events, root, compiler_hash, reference, allow_empty=False, exit_code=0, empty_suites=()):
    graph = index(events, "compile")
    suites = index(events, "suite")
    ended = index(events, "end")
    tasks = index(events, "sources")
    binaries = index(events, "compiled", "output")
    if any(e["kind"] == "fallback" for e in events):
        raise ValueError("Gradle compiler fallback")
    if any(e["kind"] == "runnerFailure" for e in events):
        raise ValueError("test runner failed")
    verification = [sorted(e["tasks"]) for e in events if e["kind"] == "verification"]
    failed = sorted(t for t in suites if ended.get(t, {}).get("failed"))
    if exit_code or verification or failed:
        if exit_code != 1 or not failed or verification != [failed]:
            raise ValueError("Gradle failed outside of test verification")
    if graph.keys() | suites.keys() != ended.keys():
        raise ValueError("incomplete task graph")
    if not tasks.keys() <= graph.keys():
        raise ValueError("unexpected compile task")
    modules = {}
    for task in graph:
        end = ended[task]
        if end["failed"]:
            raise ValueError(f"compile failed for {task}")
        if end["skipped"] == "NO-SOURCE" and task not in tasks:
            continue
        if task not in tasks or end["skipped"]:
            raise ValueError(f"did not run {task}")
        inputs = tasks[task]
        files = inputs["files"]
        if not files:
            continue
        invocation = binaries.pop(inputs["output"], None)
        if not invocation or invocation["sha256"] != compiler_hash:
            raise ValueError(f"wrong or missing compiler for {task}")
        if not reference and invocation.get("fresh") is not True:
            raise ValueError(f"no evidence of fresh output for {task}")
        if reference and (invocation["version"] != "2.5.0" or invocation["task"] != task):
            raise ValueError(f"wrong reference for {task}")
        # Multiplatform options such as -Xfragment-sources also end in .kt.
        # Every real source must still be passed as a positional argument.
        positional = [arg for arg in invocation["files"] if not arg.startswith("-")]
        if positional != files:
            raise ValueError(f"compiler did not receive the expected Kotlin sources for {task}")
        modules[task] = [str(Path(f).relative_to(root)) for f in files]
    if binaries or not modules:
        raise ValueError("unexpected or missing compiler invocations")
    tests, assertions = [], []
    for event in events:
        if event["kind"] == "test":
            if event["task"] not in suites or event["status"] not in ("SUCCESS", "SKIPPED", "FAILURE"):
                raise ValueError("unexpected test result")
            tests.append([event[k] for k in ("task", "className", "name", "status")])
            if event["status"] == "FAILURE":
                if not event.get("assertion"):
                    raise ValueError("failed test without an assertion")
                assertions.append(tests[-1][:-1] + [event["assertion"]])
    if not tests and not allow_empty:
        raise ValueError("no test results")
    if set(empty_suites) - suites.keys():
        raise ValueError("missing expected empty task")
    for task in suites:
        end = ended[task]
        count = sum(row[0] == task for row in tests)
        if task in empty_suites:
            if count or end["skipped"] or end["failed"]:
                raise ValueError(f"expected a successful empty test task for {task}")
            continue
        if end["skipped"] == "NO-SOURCE" and not count:
            continue
        if not count or end["skipped"]:
            raise ValueError(f"missing test results for {task}")
        if end["failed"] and not any(row[0] == task and row[-1] == "FAILURE" for row in tests):
            raise ValueError(f"test runner failed for {task}")
    return dict(modules=modules, suites=sorted(suites), tests=sorted(tests),
                assertions=sorted(assertions))


def compare(baseline, current):
    if any(baseline.get(key) != current.get(key) for key in ("app", "revision", "variant")):
        raise ValueError("Reference app, revision or variant differs")
    if baseline.get("apks", {}).keys() != current.get("apks", {}).keys():
        raise ValueError("APK splits changed")
    if baseline.get("environment") != current.get("environment"):
        raise ValueError("build environment or available tasks changed")
    if baseline["modules"] != current["modules"]:
        raise ValueError("Kotlin modules or sources changed")
    if baseline["suites"] != current["suites"]:
        raise ValueError("unit-test tasks changed")
    before = Counter(map(tuple, baseline["tests"]))
    after = Counter(map(tuple, current["tests"]))
    if Counter(x[:-1] for x in before.elements()) != Counter(x[:-1] for x in after.elements()):
        raise ValueError("test inventory changed")
    regressions = sum(n for row, n in (after - before).items() if row[-1] != "SUCCESS")
    if regressions:
        raise ValueError(f"{regressions} new failing or skipped tests")
    if Counter(map(tuple, current.get("assertions", []))) - Counter(map(tuple, baseline.get("assertions", []))):
        raise ValueError("failing assertion changed")
