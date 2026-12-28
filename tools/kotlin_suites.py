"""Run JetBrains' box and diagnostics tests with our compiler and write what came out as reports.

A box test is compiled and its box() has to return "OK". A diagnostics test marks where Kotlin reports which error or warning, and the reports tell whether
we do as well. compare_kotlin.py compares the reports with the baseline.
"""
from collections import Counter
from concurrent.futures import ProcessPoolExecutor
from dataclasses import dataclass, field
import json
import multiprocessing
import os
from pathlib import Path
import re
import shutil
import signal
import subprocess
import tempfile
import threading
import zipfile

from kotlin_tests import ERRORS, File, facade, find_tests, severities, with_calls_of_members, without_markup

COMPILE_SECONDS, BOX_SECONDS = 120, 10

# Java annotations in the Kotlin repository, each after the tests that compile against them.
FOREIGN = (("foreignAnnotationsTests/tests/", "third-party/annotations"), ("foreignAnnotationsTests/java8Tests/", "third-party/java8-annotations"),
           ("foreignAnnotationsTests/java11Tests/", "third-party/java9-annotations"))
JAVA8 = FOREIGN[1][0]
# The JDK has these packages, but the small one doesn't that Kotlin's tests get without FULL_JDK.
NOT_IN_MOCK_JDK = ("java.util.function", "java.util.stream", "java.time")

# How the messages of the backend's errors start, each after the error's name if a test may switch it off.
BACKEND = (("CONFLICTING_JVM_DECLARATIONS", "platform declaration clash"), ("CONFLICTING_INHERITED_JVM_DECLARATIONS", "inherited platform declarations clash"),
           ("ACCIDENTAL_OVERRIDE", "accidental override"), ("DUPLICATE_CLASS_NAMES", "duplicate JVM class name"),
           ("PRIVATE_TYPE_USED_IN_NON_PRIVATE_INLINE_FUNCTION_ERROR", "private type '"), ("", "the JVM back end can't "),
           ("", "this annotation argument is not supported in a serializer's descriptor"))

# Kotlin's tests without WITH_STDLIB compile against a minimal library that isn't published. It has these packages of the standard library ...
MINIMAL_PACKAGES = frozenset("""
    kotlin kotlin/annotation kotlin/collections kotlin/coroutines kotlin/coroutines/intrinsics kotlin/internal kotlin/ranges kotlin/jvm
    kotlin/jvm/functions kotlin/jvm/internal kotlin/contracts kotlin/enums kotlin/concurrent/atomics""".split())
# ... and of the classes with top-level functions and properties only those whose public ones it all has, such as run, let and arrayOfNulls.
MINIMAL_FACADES = frozenset("""
    kotlin/ArrayIntrinsicsKt kotlin/ContextParametersKt__ContextKt kotlin/ContextParametersKt__ContextOfKt kotlin/StandardKt__StandardKt kotlin/ThrowsKt
    kotlin/TypeAliasesKt kotlin/collections/SlidingWindowKt kotlin/collections/TypeAliasesKt kotlin/concurrent/internal/AtomicIntrinsicsKt
    kotlin/contracts/ContractBuilderKt kotlin/coroutines/jvm/internal/Boxing kotlin/coroutines/jvm/internal/DebugMetadataKt
    kotlin/coroutines/jvm/internal/DebugProbesKt kotlin/coroutines/jvm/internal/GeneratedCodeMarkers kotlin/coroutines/jvm/internal/RunSuspendKt
    kotlin/coroutines/jvm/internal/SpillingKt kotlin/coroutines/jvm/internal/TailCallAsyncStackTraceEntryKt kotlin/enums/EnumEntriesJVMKt
    kotlin/enums/EnumEntriesKt kotlin/internal/ConstantsKt kotlin/internal/PlatformImplementationsKt kotlin/internal/ProgressionUtilKt
    kotlin/internal/SerializationUtilKt kotlin/internal/ThrowNoWhenBranchMatchedExceptionKt kotlin/internal/UProgressionUtilKt
    kotlin/jvm/internal/KTypeParameterBaseKt kotlin/jvm/internal/LocalVariableReferencesKt kotlin/jvm/internal/unsafe/MonitorKt""".split())
UNSIGNED = re.compile(r"kotlin/(U(Byte|Short|Int|Long)[^/]*|UnsignedKt[^/]*|ranges/U.*|collections/unsigned/.*|collections/UArraySortingKt)")


# The minimal library.

def varint(data, at):
    value = shift = 0
    while True:
        value |= (data[at] & 127) << shift
        shift += 7
        at += 1
        if data[at - 1] < 128:
            return value, at


def message(data):
    """The fields of a protocol buffer message: number, value and all bytes. The value of a field that has bytes is those."""
    at = 0
    while at < len(data):
        start = at
        tag, at = varint(data, at)
        if tag & 7 == 2:
            size, at = varint(data, at)
            value, at = data[at:at + size], at + size
        elif tag & 7 == 0:
            value, at = varint(data, at)
        else:
            raise ValueError(f"Unexpected field type {tag & 7}")
        yield tag >> 3, value, data[start:at]


def string(number, data):
    assert len(data) < 1 << 14
    size = bytes([len(data)]) if len(data) < 128 else bytes([len(data) & 127 | 128, len(data) >> 7])
    return bytes([number << 3 | 2]) + size + data


def minimal_module(data):
    """A .kotlin_module file with only the facades of the minimal library. An import may name each package that it lists."""
    start = 4 * (int.from_bytes(data[:4], "big") + 2)
    out = [data[:start]]
    for number, value, whole in message(data[start:]):
        if number > 3:
            out.append(whole)
        if number != 1:
            continue
        fields = list(message(value))
        package = next(v for n, v, _ in fields if n == 1)
        names = [v for n, v, _ in fields if n == 2]
        # Which of the multi-file classes in field 4 each belongs to, from 1. None for the rest.
        ids = list(next((v for n, v, _ in fields if n == 3), b""))
        ids += [0] * (len(names) - len(ids))
        kept = [(name, i) for name, i in zip(names, ids) if (package.replace(b".", b"/") + b"/" + name).decode() in MINIMAL_FACADES]
        if kept:
            out.append(string(1, string(1, package) + b"".join(string(2, name) for name, _ in kept) + string(3, bytes(i for _, i in kept))
                              + b"".join(whole for n, _, whole in fields if n == 4)))
    return b"".join(out)


def in_minimal_library(name):
    """Whether it has this file of the standard library."""
    folder, _, file = name.rpartition("/")
    if not folder.startswith("kotlin"):
        return True
    if folder not in MINIMAL_PACKAGES and "/internal/" not in folder + "/":
        # It has kotlin.reflect only in its .kotlin_builtins.
        return folder == "kotlin/reflect" and not name.endswith(".class")
    name = name.removesuffix(".class")
    if not file.endswith(".class"):
        return True
    if UNSIGNED.fullmatch(name) or name in ("kotlin/Pair", "kotlin/Triple"):
        return False
    is_facade = re.search(r"Kt(__\w+)?$", name) or name == "kotlin/jvm/internal/CollectionToArray"
    return not is_facade or name in MINIMAL_FACADES or any(part.startswith(name + "__") for part in MINIMAL_FACADES)


def write_minimal_library(stdlib, out):
    with zipfile.ZipFile(stdlib) as full, zipfile.ZipFile(out, "w") as small:
        for name in full.namelist():
            if in_minimal_library(name):
                data = full.read(name)
                small.writestr(name, minimal_module(data) if name.endswith(".kotlin_module") else data)


# Tests that the frozen reports call accepted although our compiler fails after its checks. In any other test the report shows that.
FAILS_LATE = {"tests/enum/entries/javaEnumAdditionalCases.kt", "tests/jvm/casesFromMT/javaConstFieldFromKotlinTopLevel.kt",
              "tests/problems/javaClassWithEmptyAnnotationName.kt"}
# Errors of a declaration that ends in a syntax error. kotlinc reports them too, but JetBrains' tests don't, so no mark says so.
BEFORE_SYNTAX_ERRORS = {
    ("tests/incompleteCode/incompleteAssignment.kt", "incompleteAssignment.kt:12", "NO_RETURN_IN_FUNCTION_WITH_BLOCK_BODY"),
    ("tests/invalidAnnotation.kt", "invalidAnnotation.kt:8", "ABSTRACT_MEMBER_NOT_IMPLEMENTED"),
    ("tests/problems/invalidCode.kt", "e.kt:9", "FINAL_SUPERTYPE"),
    ("tests/problems/invalidCode.kt", "e.kt:9", "SUPERTYPE_NOT_INITIALIZED"),
}


# The programs that the runner talks to.

class JavacFailed(Exception):
    """The compiler of Java refused the sources, or broke."""


class Partner:
    """A process that answers a line with a line. It has a time limit for each."""

    def __init__(self, command, env):
        self.stderr = tempfile.TemporaryFile()
        self.process = subprocess.Popen(command, env=env, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=self.stderr, start_new_session=True)

    def kill(self):
        """End it with all programs that it started. One of those could keep the output open."""
        try:
            os.killpg(self.process.pid, signal.SIGKILL)
        except ProcessLookupError:
            pass

    def ask(self, line, seconds):
        """Return the answer, or None if there is none, and whether time ran out."""
        late = threading.Event()

        def stop():
            late.set()
            self.kill()

        timer = threading.Timer(seconds, stop)
        timer.start()
        try:
            self.process.stdin.write(line.encode(errors=ERRORS) + b"\n")
            self.process.stdin.flush()
            answer = self.process.stdout.readline()
        except BrokenPipeError:
            answer = b""
        finally:
            timer.cancel()
        return (answer.decode(errors=ERRORS) if answer.endswith(b"\n") else None), late.is_set()

    def close(self):
        """End it. Return its exit code and what it wrote about errors."""
        try:
            self.process.stdin.close()
        except BrokenPipeError:
            pass
        try:
            self.process.wait(10)
        except subprocess.TimeoutExpired:
            self.kill()
            self.process.wait()
        self.process.stdout.close()
        with self.stderr:
            self.stderr.seek(0)
            return self.process.returncode, self.stderr.read().decode(errors=ERRORS)


class Pool:
    """The compile server and the JVM of one worker. Each is started again when it has ended."""

    def __init__(self):
        self.partners = {}

    def ask(self, name, command, env, line, seconds):
        if name not in self.partners:
            self.partners[name] = Partner(command, env)
        answer, late = self.partners[name].ask(line, seconds)
        return answer, late, "" if answer else self.stop(name)[1]

    def stop(self, name):
        return self.partners.pop(name).close()

    def close(self):
        code = 0
        for name in list(self.partners):
            ended, said = self.stop(name)
            if name == "compiler" and ended:
                code = ended
                print(f"The compile server ended with {code}: {said}", flush=True)
        return code


# What came out.

@dataclass
class Found:
    """A diagnostic of our compiler."""
    file: str
    line: int
    severity: str
    name: str
    feature: str
    text: str


@dataclass
class Result:
    path: str
    category: str
    key: str = ""
    detail: str = ""
    # For a diagnostics test. Without the marks, their check doesn't make sense.
    marks: list = None
    errors: list = field(default_factory=list)
    warnings: list = field(default_factory=list)
    rows: dict = field(default_factory=dict)


@dataclass
class Compiled:
    ok: bool
    folders: list
    found: list
    problem: tuple = None  # The category and the text, if it isn't a diagnostic.


def one_line(text):
    return re.sub(r"[\t\r\n]", " ", re.sub(r"/0x[0-9a-f]+|@[0-9a-f]+\b", "", text))


class Suite:
    """One of the two suites with what all its tests need."""

    def __init__(self, mode, compiler, kotlin, lib, work, env, fixtures):
        self.mode, self.compiler, self.kotlin, self.lib, self.work, self.env, self.fixtures = mode, compiler, kotlin, lib, work, env, fixtures
        self.data = kotlin / "compiler/testData"
        self.stdlib, self.reflect, self.annotations, self.jvm_annotations = (
            str(lib / name) for name in ("kotlin-stdlib.jar", "kotlin-reflect.jar", "annotations-13.0.jar", "kotlin-annotations-jvm.jar"))
        self.libraries = [self.stdlib, str(lib / "kotlin-test.jar")]
        self.minimal, self.mock_jdk, self.runner = (str(work / name) for name in ("minimal-stdlib.jar", "mock-jdk.jar", "runner"))
        self.foreign = {}

    def prepare(self):
        """Write the libraries that aren't published and find the tests."""
        self.work.mkdir()
        if self.mode == "box":
            self.javac(self.runner, [], [self.fixtures / "bench/conformance/BoxRunner.java"])
        else:
            self.severity = severities(self.kotlin)
            write_minimal_library(self.stdlib, self.minimal)
            name = "java/lang/Deprecated.class"
            with zipfile.ZipFile(self.kotlin / "third-party/mockJDKs/mockJDK/jre/lib/rt.jar") as full, zipfile.ZipFile(self.mock_jdk, "w") as small:
                small.writestr(name, full.read(name))
            self.compile_annotations()
        self.tests = find_tests(self.kotlin, self.mode)

    def compile_annotations(self):
        path = []
        for name, source in (("jsr305", self.kotlin / "third-party/jsr305"), ("stubs", self.fixtures / "bench/conformance/stubs"),
                             ("jsr305-test", self.data / "diagnostics/helpers/jsr305_test_annotations")):
            if name == "jsr305-test":
                path.append(self.jvm_annotations)
            path.append(self.javac_folder(name, source, path))
        for tests, source in FOREIGN:
            self.foreign[tests] = [self.javac_folder(os.path.basename(source), self.kotlin / source, path), *path]

    def javac_folder(self, name, source, path):
        out = str(self.work / "foreign" / name)
        self.javac(out, path, sorted(source.rglob("*.java")))
        return out

    # Java.

    def javac(self, out, path, sources):
        os.makedirs(out, exist_ok=True)
        sources = list(map(str, sources))
        args = ["javac", "-d", out, "-nowarn", "-proc:none"]
        if any(os.path.basename(source) == "module-info.java" for source in sources):
            modules = [entry for entry in path if os.path.exists(f"{entry}/module-info.class")]
            args += ["--module-path", os.pathsep.join(modules)] if modules else []
            path = [entry for entry in path if entry not in modules]
        args += ["-cp", os.pathsep.join(path)] if path else []

        def run(*more):
            done = subprocess.run([*args, *more, *sources], env=self.env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, timeout=COMPILE_SECONDS)
            return done.returncode, done.stdout.decode(errors=ERRORS)

        code, said = run()
        if code and (module := re.search(r"package exists in another module: ([\w.]+)", said)) and (root := source_root(sources)):
            # A class of one of the JDK's packages, as java.util.Date, compiles only as a patch of its module.
            code, said = run("--patch-module", f"{module[1]}={root}")
        if code:
            raise JavacFailed(said)

    def without_jdk_classes(self, out):
        """Kotlin finds the small JDK's classes before those of a library. Ours finds a library's first, so they have to go."""
        for top in ("java", "javax"):
            for file in Path(out, top).rglob("*.class"):
                if ".".join(file.parent.relative_to(out).parts) not in NOT_IN_MOCK_JDK:
                    file.unlink()

    # Kotlin.

    def compile(self, test, folder, pool):
        """Compile the modules of a test one after the other, each against those before that it names."""
        box = self.mode == "box"
        helpers = [File(f"helpers/{name}", (self.data / "diagnostics/helpers" / name).read_bytes().decode(errors=ERRORS)) for name in test.helpers()]
        refined, outs, found = test.refined(), {}, []
        last = max((i for i, module in enumerate(test.modules) if module.name not in refined), default=0)
        for i, module in enumerate(test.modules):
            if module.name in refined:
                # Those that refine it compile it, too.
                outs.setdefault(module.name, "")
                continue
            source, out = f"{folder}/m{i}/src", f"{folder}/m{i}/out"
            os.makedirs(out)
            fragments = test.fragments(module)
            # The most common fragment has the helpers.
            files = [(fragment, file) for fragment in fragments for file in fragment.files] + [(fragments[-1], file) for file in helpers]
            names, java, sources = {}, [], []
            for fragment, file in files:
                path = os.path.normpath(f"{source}/{'' if fragment is module else f'_{fragment.name}/'}{file.name}")
                os.makedirs(os.path.dirname(path), exist_ok=True)
                Path(path).write_bytes(file.text.encode(errors=ERRORS))
                names[path] = file.name
                if file.java:
                    java.append(path)
                else:
                    sources.append((fragment, path))
            deps, friends = [], []
            for fragment in fragments:
                deps += [outs.get(name) for name in fragment.deps + fragment.friends]
                friends += [outs[name] for name in fragment.friends if outs.get(name)]
            path = self.libraries_of(test) + list(dict.fromkeys(filter(None, deps)))
            outs.setdefault(module.name, out)
            outs_of_kotlin = [out] if sources else []
            if sources:
                args = self.arguments(test, module, fragments, sources, java, source, out, path, friends)
                answer, late, said = pool.ask("compiler", [self.compiler, "-serve"], self.env, json.dumps(args, ensure_ascii=False), COMPILE_SECONDS)
                if not answer:
                    return Compiled(False, [], [], ("crash", "timed out" if late else said))
                answer = json.loads(answer)
                ended, said = pool.stop("compiler") if answer.get("exit") else (0, "")
                now = diagnostics(answer["out"], names)
                found += now
                if ended:
                    return Compiled(False, [], found, ("crash", f"the server ended with {ended}: {said}"))
                if not answer["code"] and any(d.severity == "error" for d in now):
                    return Compiled(False, [], found, ("crash", "an error, but no exit code"))
                if answer["code"]:
                    crash = re.search(r"^(?:kc: internal compiler error|fatal error): .*|^.*: code generation failed: (?:there is no (?:element|part) |a list can't have ).*", answer["out"], re.MULTILINE)
                    if crash:
                        return Compiled(False, [], found, ("crash", crash[0]))
                    if not any(d.severity == "error" for d in now):
                        return Compiled(False, [], found, ("codegen error", answer["out"].strip().rpartition("\n")[2] or f"exit code {answer['code']} without a message"))
                    return Compiled(False, [], found)
            if java and (i < last or box):
                try:
                    self.javac(out, path + outs_of_kotlin, java)
                except JavacFailed as error:
                    if i < last or ".java:" not in str(error):
                        raise
                    # The test's own Java code calls something that isn't there.
                    return Compiled(False, [], found, ("linkage error", str(error)))
                if not sources and i < last and not test.full_jdk:
                    self.without_jdk_classes(out)
        return Compiled(True, [f"{folder}/m{i}/out" for i, module in enumerate(test.modules) if module.name not in refined], found)

    def libraries_of(self, test):
        if self.mode == "box":
            path = [self.annotations, *self.libraries]
        else:
            tests = next((tests for tests, _ in FOREIGN if test.path.startswith(tests)), JAVA8 if test.has("ENABLE_FOREIGN_ANNOTATIONS") else None)
            # Some of these have @NotNull of org.jetbrains.annotations as a type annotation. They have to come before the usual one.
            path = [*self.foreign.get(tests, ()), *([] if test.full_jdk else [self.mock_jdk]), self.annotations,
                    *(self.libraries if test.with_stdlib else [self.minimal]),
                    *([self.jvm_annotations] if test.has("WITH_KOTLIN_JVM_ANNOTATIONS") else [])]
        return path + ([self.reflect] if test.has("WITH_REFLECT") else [])

    def arguments(self, test, module, fragments, sources, java, source, out, path, friends):
        def of_fragments():
            return ["-Xfragment-sources=" + ",".join(f"{fragment.name}:{file}" for fragment, file in sources)]

        args = ["-d", out, "-module-name", module.name]
        if len(fragments) > 1:
            args += ["-Xmulti-platform", f"-Xfragments={','.join(f.name for f in fragments)}",
                     f"-Xfragment-refines={','.join(f'{f.name}:{name}' for f in fragments for name in f.refines)}"]
            args += ["-XXlenient-mode"] if test.has("LENIENT_MODE") else []
            args += of_fragments()
        args += ["-cp", os.pathsep.join(path), "-features", "-j", "1"]
        args += test.checker_flags(module) if self.mode == "diagnostics" else []
        args += [f"-friend-paths={','.join(friends)}"] if friends else []
        args += test.language_and_api_flags(module)
        args += [] if test.has("ENABLE_EXPECT_ACTUAL_CLASSES_WARNING") else ["-Xexpect-actual-classes"]
        multiplatform = "-XXLanguage:+MultiPlatformProjects" in args
        if len(fragments) == 1 and multiplatform:
            # No other fragment refines it, so its expect declarations need no actual ones.
            args += [f"-Xfragments={module.name}", *of_fragments()]
        if test.has("SEPARATE_KMP_COMPILATION") and (multiplatform or len(fragments) > 1):
            args.append("-Xseparate-kmp-compilation")
        args += test.other_flags(module)
        if java:
            # Kotlin finds a class of these folders only in the file that has its name. A folder with a module-info.java is a module.
            roots = [os.path.dirname(file) for file in java if os.path.basename(file) == "module-info.java"]
            args.append(f"-Xjava-source-roots={','.join(roots or [source])}")
        return args + [file for _, file in sources]

    # The verdict.

    def run_one(self, i, test, pool):
        reason = test.skipped_by_box() if self.mode == "box" else test.skipped_by_diagnostics()
        if reason:
            return Result(test.path, "skip", reason)
        folder = str(self.work / str(i))
        try:
            return (self.run_box if self.mode == "box" else self.run_diagnostics)(test, folder, pool)
        except JavacFailed as error:
            return Result(test.path, "codegen error", "harness error", str(error))
        finally:
            shutil.rmtree(folder, ignore_errors=True)

    def run_box(self, test, folder, pool):
        for file in test.files:
            # Some are templates for each backend, and some have marks.
            file.text = file.text.replace("OPTIONAL_JVM_INLINE_ANNOTATION", "@JvmInline").replace("BACKEND_UNDER_TEST", '"JVM"')
            file.text, _ = without_markup(file.text)
        done = self.compile(test, folder, pool)
        if not done.ok:
            errors = [d for d in done.found if d.severity == "error"]
            error = unsupported(errors) or next(iter(errors), None)
            category, text = done.problem or ("parse/unsupported" if unsupported([error]) else "check error", f"{error.file}:{error.line}: {error.text}")
            return Result(test.path, category, detail=text)
        reflect = test.has("WITH_REFLECT")
        command = ["java", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-cp", self.runner, "BoxRunner", os.pathsep.join(self.libraries), self.reflect, str(BOX_SECONDS)]
        line = "\t".join(["x", str(int(reflect)), facade(test.box_file()), os.pathsep.join(reversed(done.folders))])
        answer, late, said = pool.ask("java", command, self.env, line, BOX_SECONDS + 30)
        _, status, detail = answer.rstrip("\n").split("\t", 2) if answer else ("", "TIMEOUT" if late else "DIED", said)
        if status == "TIMEOUT":
            pool.stop("java")
        category = {"OK": "pass", "FAIL": "wrong result", "NOBOX": "linkage error", "LINKAGE": "linkage error", "VERIFY": "VerifyError",
                    "EXCEPTION": "exception"}.get(status, "timeout")
        return Result(test.path, category, "" if category == "pass" else status, detail)

    def run_diagnostics(self, test, folder, pool):
        marks, lines = [], {}
        for file in test.files:
            if not test.with_stdlib and file.name.endswith(".kt"):
                file.text = with_calls_of_members(file.text)
            file.text, found = without_markup(file.text, file.name)
            lines[file.name] = file.text.split("\n")
            marks += found
        expected = [mark for mark in marks if self.severity.get(mark.name) == "error"]
        invalid = bool(expected) or test.stops_early(self.severity)
        done = self.compile(test, folder, pool)
        if done.problem and done.problem[0] == "crash":
            return Result(test.path, *done.problem)
        off = test.switched_off(marks)
        result = Result(test.path, "", marks=marks, warnings=[d for d in done.found if d.severity == "warning"])
        errors = [d for d in done.found if d.severity == "error"]
        if missing := unsupported(errors):
            return Result(test.path, "parse/unsupported", missing.feature or "checker", f"{missing.file}:{missing.line}: {missing.text}")
        # The helpers have names that only the tests' own setup allows.
        errors = [d for d in errors if not (d.text.startswith("names _, __, ___") and d.file.startswith("helpers/")
                                               or d.text.startswith("names _, __, ___, ..., can be used only in back-ticks") and test.has("CHECK_TYPE"))]
        hidden = tuple(start for name, start in BACKEND if name and f"-{name}" in test.values("DIAGNOSTICS"))
        result.errors = [d for d in errors if not (hidden and d.text.startswith(hidden))]
        # Kotlin refuses the test for an error too that the test switches off.
        rejected = bool(result.errors) or invalid and bool(errors)
        hit = {(d.file, d.line) for d in result.errors}
        if invalid and rejected:
            result.category = "rejects invalid"
            result.key = "on an expected line" if any((mark.file, mark.line) in hit for mark in expected or marks) else "elsewhere"
        elif rejected:
            result.category, d = "rejects valid", result.errors[0]
            result.key, result.detail = d.name, f"{d.file}:{d.line}: {d.text}"
        elif invalid:
            result.category = "accepts invalid"
            result.key = "; ".join(dict.fromkeys(mark.name for mark in expected)) or "(no error marked)"
        else:
            result.category = "accepts valid"
        if done.problem and test.path not in FAILS_LATE:
            result.detail = done.problem[1]
        self.add_rows(test, result, expected, invalid, off, lines)
        return result

    def add_rows(self, test, result, expected, invalid, off, lines):
        """The rows of a test in the reports about single diagnostics."""
        rows = {name: [] for name in ("marks", "missed", "misnamed", "missed-warnings", "errors", "warnings")}
        named = {(d.file, d.line, d.name) for d in result.errors}
        warned = {(d.file, d.line, d.name) for d in result.warnings}
        hit = {(d.file, d.line) for d in result.errors}
        for mark in result.marks:
            severity, at = self.severity.get(mark.name, "-"), f"{mark.file}:{mark.line}"
            place = (mark.file, mark.line, mark.name)
            found = place in warned if severity == "warning" else place[:2] in hit
            cause = ""
            if not found and severity in ("error", "warning"):
                cause = "accepted" if result.category == "accepts invalid" and severity == "error" else (
                    "environment" if severity == "error" and only_ours(test, mark, lines[mark.file]) else "missing-check")
                rows["missed" if severity == "error" else "missed-warnings"].append((test.path, at, mark.name, cause))
            rows["marks"].append((test.path, result.category, at, mark.name, severity, "hit" if found else "miss", *([cause] if cause else [])))
            if severity == "error" and place not in named:
                names = sorted({d.name or "-" for d in result.errors if (d.file, d.line) == place[:2]})
                rows["misnamed"].append((test.path, at, mark.name, ",".join(names) or "missed"))
        marked = {(mark.file, mark.line) for mark in result.marks}
        # Where Kotlin's frontend finds nothing, its backend may refuse the test, and no mark can say so.
        phase = (test.values("RUN_PIPELINE_TILL") or [""])[0]
        backend = not expected and (invalid or phase in ("FIR2IR", "LOWERINGS"))
        for d in result.errors:
            known = (test.path, f"{d.file}:{d.line}", d.name) in BEFORE_SYNTAX_ERRORS
            if (d.file, d.line) not in marked and d.name not in off and not known and not (backend and (not d.name or d.text.startswith(tuple(start for _, start in BACKEND)))):
                rows["errors"].append((test.path, result.category, f"{d.file}:{d.line}", d.name or "-", re.sub(r"[\t\n]", " ", d.text)))
        for d in result.warnings:
            if (d.file, d.line, d.name) not in {(m.file, m.line, m.name) for m in result.marks} and not {d.name, "warnings"} & off and not d.file.startswith("helpers/"):
                rows["warnings"].append((test.path, result.category, f"{d.file}:{d.line}", d.name, re.sub(r"[\t\n]", " ", d.text)))
        result.rows = rows


def unsupported(errors):
    """The first error that says that our compiler lacks something."""
    return next((d for d in errors if d.feature or not d.name and "not supported" in d.text), None)


def only_ours(test, mark, lines):
    """Whether we find a name only because we compile against the whole JDK."""
    if test.full_jdk:
        return False
    if mark.name == "UNRESOLVED_IMPORT":
        words = lines[mark.line - 1].strip().removeprefix("import ").split()[0].split(".")
        return mark.text in words and ".".join(words[:words.index(mark.text) + 1]) in NOT_IN_MOCK_JDK
    return mark.name == "UNRESOLVED_REFERENCE" and mark.text == "parameters"


def diagnostics(said, names):
    """Read the lines that -features makes the compiler print."""
    found = []
    for line in said.split("\n"):
        parts = line.split("\t", 5)
        if len(parts) == 6 and parts[2] in ("error", "warning"):
            path, at, severity, name, feature, text = parts
            found.append(Found(names.get(path, os.path.basename(path)), int(at.split(":")[0] or 0), severity, name, feature, text))
    return found


def source_root(sources):
    """The folder that the packages of all sources start from, or an empty text."""
    roots = set()
    for source in sources:
        package = re.search(r"^\s*package\s+([\w.]+)\s*;", Path(source).read_bytes().decode(errors=ERRORS), re.MULTILINE)
        folder, end = os.path.dirname(source), "/" + package[1].replace(".", "/") if package else ""
        if not folder.endswith(end):
            return ""
        roots.add(folder.removesuffix(end))
    return roots.pop() if len(roots) == 1 else ""


# The workers.

def start_worker(suite, counter):
    global work
    work = suite, counter


def run_tests(_):
    """Take one test after the other until none is left."""
    suite, counter = work
    pool, results = Pool(), []
    try:
        while True:
            with counter.get_lock():
                i = counter.value
                counter.value += 1
            if i >= len(suite.tests):
                break
            results.append(suite.run_one(i, suite.tests[i], pool))
            suite.tests[i] = None
    finally:
        code = pool.close()
    if code:
        raise ValueError(f"A compile server ended with {code}")
    return results


def run(mode, compiler, kotlin, lib, work, env, fixtures, jobs):
    """Run a suite and return its results in the order of its folders."""
    suite = Suite(mode, str(compiler), Path(kotlin), Path(lib), Path(work), env, Path(fixtures))
    suite.prepare()
    order = {test.path: i for i, test in enumerate(suite.tests)}
    counter = multiprocessing.Value("q", 0)
    with ProcessPoolExecutor(jobs, initializer=start_worker, initargs=(suite, counter)) as workers:
        results = [result for part in workers.map(run_tests, range(jobs)) for result in part]
    if len(results) != len(order):
        raise ValueError(f"{len(order)} tests, but {len(results)} results")
    return sorted(results, key=lambda result: order[result.path])


def write_reports(results, mode, out, details):
    """Write the reports. The details are the names of the diagnostics suite's further ones, each after the end of its file's name."""
    def write(name, header, rows):
        text = "".join("\t".join(row) + "\n" for row in ([header] if header else []) + rows)
        (out / name).write_bytes(text.encode(errors=ERRORS))

    rows = [(r.path, r.category, one_line(r.key), one_line(r.detail)) for r in results]
    write(f"{mode}.tsv", ("path", "category", "key", "detail"), sorted(rows, key=lambda row: row[0].encode()))
    if mode == "diagnostics":
        for name, end in details.items():
            header = {"missed": "cause", "missed-warnings": "cause", "misnamed": "kc"}.get(name)
            rows = [row for result in results for row in result.rows.get(name, ())]
            if header:
                rows = sorted(rows, key=lambda row: "\t".join(row).encode(errors=ERRORS)) or [("",)]
            write(f"diagnostics-{end}.tsv", header and ("path", "file:line", "name", header), rows)
    return Counter(result.category for result in results)
