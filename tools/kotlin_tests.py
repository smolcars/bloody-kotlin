"""Read the tests of JetBrains' suites: their files and modules, their directives, the errors they expect, and how to compile them."""
from dataclasses import dataclass, field
import os
import re

ERRORS = "surrogateescape"

# The folders of compiler/testData/diagnostics with tests for the JVM.
SUITES = ("tests/", "testsWithStdLib/", "testsWithJvmBackend/", "testsWithAnyBackend/", "foreignAnnotationsTests/")
# Those whose tests always get the whole standard library.
WITH_STDLIB = ("testsWithStdLib/", "tests/unsignedTypes/", "tests/collectionLiterals/stdlibTypes/", "tests/jvm/", "tests/testsWithJava17/",
               "tests/testsWithJava21/")
# The language features that the tests of a folder of compiler/testData get.
FEATURES = (
    ("diagnostics/tests/crv/", "+UnnamedLocalVariables"),
    ("diagnostics/tests/crvFull/", "+UnnamedLocalVariables"),
    ("diagnostics/tests/crvFull/contracts/", "+AllowReturnsResultOfContract"),
    ("diagnostics/tests/contextSensitiveResolutionUsingExpectedType/", "+ContextSensitiveResolutionUsingExpectedType"),
    ("diagnostics/testsWithStdLib/properties/backingField/", "+ExplicitBackingFields"),
    ("diagnostics/tests/multiplatform/", "+MultiPlatformProjects"),
    ("diagnostics/tests/nestedTypeAliases/", "+NestedTypeAliases"),
    ("diagnostics/tests/collectionLiterals/", "+CollectionLiterals"),
    ("diagnostics/tests/strictEquals/enabled/", "+StrictEquals"),
    ("diagnostics/tests/richErrors/", "+RichErrors"),
)
# What a DIAGNOSTICS directive would say in every test of a folder.
DIAGNOSTICS = (
    ("diagnostics/tests/controlFlowAnalysis/", "+unused"),
    ("diagnostics/tests/extraCheckers/", "+unused"),
    ("diagnostics/tests/crv/", "+unused -UNUSED_VARIABLE"),
    ("diagnostics/tests/crvFull/", "+unused -UNUSED_VARIABLE"),
)
# Off unless a test says +unused.
OFF_BY_DEFAULT = ("UNUSED_VARIABLE", "UNUSED_PARAMETER", "UNUSED_ANONYMOUS_PARAMETER", "UNUSED_DESTRUCTURED_PARAMETER_ENTRY", "UNUSED_TYPEALIAS_PARAMETER",
                  "UNUSED_VALUE", "UNUSED_CHANGED_VALUE", "UNUSED_EXPRESSION", "UNUSED_LAMBDA_EXPRESSION")
# The features that our compiler can turn on and off. Kotlin 2.5 has them off or calls them experimental.
OUR_FEATURES = frozenset("""
    NameBasedDestructuring DeprecateNameMismatchInShortDestructuringWithParentheses EnableNameBasedDestructuringShortForm ExplicitContextArguments
    ContextSensitiveResolutionUsingExpectedType EagerLambdaAnalysis InferThrowableTypeParameterToUpperBound CompanionBlocks CompanionExtensions
    CollectionLiterals CollectionLiteralsBasedAnnotationResolution StrictEquals RichErrors ForbidParenthesizedLhsInAssignments MultiPlatformProjects
    FullValueClasses CallableReferencesToContextual ProhibitGenericQualifiersOnConstructorCalls LocalTypeAliases ForbidUselessTypeArgumentsIn26
    ReportEscapingCapturedVariable""".split())
API_VERSIONS = ("2.2", "2.3", "2.4", "2.5")
# Tests that say they stop before Kotlin writes classes, although 2.5.0 doesn't. Later versions of Kotlin corrected all but the last two, which crash its backend.
STALE = frozenset("""
    tests/callResolution/eagerLambdaAnalysis/propertyContextVsExtensionReceiver.kt
    tests/callResolution/eagerLambdaAnalysis/samAndLambda.kt
    tests/contextSensitiveResolutionUsingExpectedType/alignmentWithCollectionLiterals/boundsFromShallowDependencies.kt
    tests/contextSensitiveResolutionUsingExpectedType/alignmentWithCollectionLiterals/typeVariableExpectedType.kt
    tests/contextSensitiveResolutionUsingExpectedType/callArgumentPosition/bound.kt
    tests/contextSensitiveResolutionUsingExpectedType/callArgumentPosition/overload.kt
    tests/contextSensitiveResolutionUsingExpectedType/callArgumentPosition/shadowedByUnrelatedExtensionCompanionBlocksStarImport.kt
    tests/j+k/missingTypeOfParameterInFakeOverride_1.kt
    tests/testsWithJava17/jvmRecord/companionBlockMembers.kt
    testsWithStdLib/j+k/mutableMapFromSources.kt
    testsWithStdLib/versionOverloads/valueClassSecondaryConstructor.kt
    tests/nullableTypes/nullAssertOnTypeWithNullableUpperBound.kt
    tests/nullableTypes/safeCallOnTypeWithNullableUpperBound.kt""".split())
# The JDK that runs the suites.
OUR_JDK = 21
# Two diagnostics that decide how or whether a test runs.
INTERNAL = "JAVA_MODULE_DOES_NOT_EXPORT_PACKAGE"
IDE_ONLY = "IMPLICIT_PROPERTY_TYPE_MAKES_BEHAVIOR_ORDER_DEPENDANT_ERROR"

DIRECTIVE = re.compile(r"//\s*!?([A-Z][A-Z0-9_]+)(?:\s*:\s*(.*?))?\s*", re.ASCII)
MODULE = re.compile(r"([\w.-]+)\s*((?:\([^)]*\))*)", re.ASCII)
BOX = re.compile(r"^\s*fun\s+box\s*\(\s*\)", re.ASCII | re.MULTILINE)


@dataclass(eq=False)
class File:
    name: str
    text: str = ""

    @property
    def java(self):
        return self.name.endswith(".java")


@dataclass(eq=False)
class Module:
    name: str
    files: list
    declared: bool = False
    deps: list = field(default_factory=list)
    friends: list = field(default_factory=list)
    refines: list = field(default_factory=list)
    directives: dict = field(default_factory=dict)


@dataclass
class Mark:
    """A diagnostic that a test expects, with the code it is on."""
    file: str
    line: int
    name: str
    text: str = ""


def words(value):
    return [word for word in re.split(r"[, \t]", value) if word]


def only_comments(text):
    return all(not line or line.startswith("//") for line in map(str.strip, text.split("\n")))


class Test:
    """One file of a suite. The root is the suite's folder in compiler/testData, and the path is from there."""

    def __init__(self, root, path, source, features, crashes=False):
        self.root, self.path, self.features = root, path, features
        self.crashes = crashes  # Kotlin's own frontend, as a .fail file says.
        self.directives, self.common, self.modules = {}, {}, []
        self._read(source)
        self.marked = {name for name in (INTERNAL, IDE_ONLY) if any(re.search(rf"(<!|, ){name}!>|<!{name},", file.text) for file in self.files)}
        self.has_markup = any("<!" in file.text for file in self.files)

    def _read(self, source):
        default = os.path.basename(self.path)
        module = file = None
        named, text = False, []

        def flush():
            if file:
                file.text = "".join(text)
            text.clear()

        def begin(name):
            nonlocal module, file, named
            flush()
            named, file = False, File(default)
            module = Module(name, [file])
            self.modules.append(module)

        for line in re.findall(r"[^\n]*\n|[^\n]+", source):
            found = DIRECTIVE.fullmatch(line.strip())
            name, value = (found[1], found[2] or "") if found else (None, None)
            if name == "MODULE":
                self.directives.setdefault(name, []).append(value)
                if spec := MODULE.match(value):
                    begin(spec[1])
                    module.declared = True
                    lists = [words(group) for group in spec[2].removeprefix("(").removesuffix(")").split(")(")] + [[], []]
                    module.deps, module.friends, module.refines = lists[:3]
                continue
            if name == "FILE":
                if not module:
                    begin("main")
                if len(module.files) == 1 and file.name == default and not named and not only_comments("".join(text)):
                    # The code before a module's first file belongs to that file.
                    file.name = value
                    text.append("\n")
                else:
                    flush()
                    file = File(value)
                    module.files.append(file)
                named = True
                continue
            if name:
                self.directives.setdefault(name, []).append(value)
                own = module.directives if module and "MODULE" in self.directives else self.common
                own.setdefault(name, []).append(value)
            if not module:
                begin("main")
            text.append(line)
        flush()
        fragments = {name for m in self.modules if m.refines for name in (m.name, *m.refines)}
        for m in self.modules:
            m.files = [f for f in m.files if not only_comments(f.text)]
            for f in m.files:
                if (fragments or m.declared) and f.name == default:
                    f.name = f"module_{m.name}_{default}"
        # A fragment may be empty.
        self.modules = [m for m in self.modules if m.files or m.name in fragments]

    @property
    def files(self):
        return [file for module in self.modules for file in module.files]

    @property
    def data_path(self):
        return self.root + self.path

    def has(self, name):
        return name in self.directives

    def values(self, name):
        return [word for value in self.directives.get(name, ()) for word in words(value)]

    def any_of(self, name, *values):
        return any(value in values for value in self.values(name))

    def of_module(self, module, name):
        """The module's own value of a directive, or the one that the test has for all modules."""
        for directives in (module.directives, self.common):
            if directives.get(name):
                return directives[name][-1].strip()
        return ""

    def module_has(self, module, name):
        return name in module.directives or name in self.common

    # The language features.

    def changes_nothing(self, setting):
        return setting[:1] in ("+", "-") and self.features.get(setting[1:]) == (setting[0] == "+")

    @staticmethod
    def ours(setting):
        return setting[:1] in ("+", "-") and setting[1:] in OUR_FEATURES

    @property
    def disabled_variant(self):
        return self.path.endswith(".disabled.kt")

    @property
    def toggled(self):
        return self.values("LANGUAGE_FEATURE_TOGGLED")

    @property
    def toggled_by_us(self):
        return bool(self.toggled) and all(name in OUR_FEATURES for name in self.toggled)

    def toggled_defaults(self):
        """The state of the toggled features without a flag: True or False if all have the same."""
        states = {self.features.get(name) for name in self.toggled}
        return states.pop() if len(states) == 1 else None

    @property
    def read_by_diagnostics(self):
        return not self.disabled_variant or self.toggled_by_us or bool(self.toggled) and self.toggled_defaults() is False

    def language_flags(self, module):
        settings = [feature for folder, feature in FEATURES if self.data_path.startswith(folder)]
        settings += [word for directives in (self.common, module.directives) for value in directives.get("LANGUAGE", ()) for word in words(value)]
        if self.toggled_by_us:
            settings += [("-" if self.disabled_variant else "+") + name for name in self.toggled]
        # The last setting of a feature counts.
        last = {setting[1:]: i for i, setting in enumerate(settings)}
        return [f"-XXLanguage:{setting}" for i, setting in enumerate(settings) if (len(setting) < 2 or last[setting[1:]] == i) and not self.changes_nothing(setting)]

    # The libraries.

    @property
    def with_stdlib(self):
        return any(map(self.has, ("WITH_STDLIB", "WITH_REFLECT", "WITH_COROUTINES"))) or self.path.startswith(WITH_STDLIB)

    @property
    def jdk(self):
        """The version of the real JDK that the test names, or 0."""
        for value in self.values("JDK_KIND"):
            if found := re.fullmatch(r"FULL_JDK_(\d+)", value, re.ASCII):
                return int(found[1])
        return 17 if self.path.startswith("tests/testsWithJava17/") else 0

    @property
    def full_jdk(self):
        return self.has("FULL_JDK") or 0 < self.jdk <= OUR_JDK

    @property
    def allows_kotlin_package(self):
        return self.has("ALLOW_KOTLIN_PACKAGE") or self.data_path.startswith("diagnostics/tests/withAllowedKotlinPackage/")

    # Why a suite leaves the test out. The baselines have these texts.

    def skipped(self):
        """Why neither suite runs the test, or an empty text."""
        backends = self.values("TARGET_BACKEND")
        if backends and not self.any_of("TARGET_BACKEND", "JVM", "JVM_IR"):
            return f"TARGET_BACKEND: {', '.join(backends)}"
        if self.any_of("DONT_TARGET_EXACT_BACKEND", "JVM", "JVM_IR"):
            return "DONT_TARGET_EXACT_BACKEND: JVM_IR"
        platforms = self.values("TARGET_PLATFORM")
        if platforms and "JVM" not in map(str.upper, platforms):
            return f"TARGET_PLATFORM: {', '.join(platforms)}"
        if not all(self.changes_nothing(setting) or self.ours(setting) for setting in self.values("LANGUAGE")):
            return "LANGUAGE"
        for folder, feature in FEATURES:
            if self.data_path.startswith(folder) and not self.changes_nothing(feature) and not self.ours(feature):
                return f"LANGUAGE {feature} (directory)"
        if self.data_path.startswith(("diagnostics/tests/jvm/javaDirect/", "codegen/box/javaDirect/")):
            return "-Xjava-direct"
        if not all(version in ("LATEST", *API_VERSIONS) for version in self.values("API_VERSION")):
            return "API_VERSION"
        for name in ("LANGUAGE_VERSION", "FREE_COMPILER_ARGS", "ASSERTIONS_MODE"):
            if self.has(name):
                return name
        if self.any_of("LAMBDAS", "CLASS"):
            return "LAMBDAS: CLASS"
        for file in self.files:
            if not file.name.endswith((".kt", ".java")):
                return f"other sources ({os.path.splitext(file.name)[1]})"
        return ""

    def skipped_by_box(self):
        if reason := self.skipped():
            return reason
        for name in ("IGNORE_BACKEND", "IGNORE_BACKEND_K2", *(["IGNORE_BACKEND_K2_MULTI_MODULE"] if len(self.modules) > 1 else [])):
            if self.any_of(name, "JVM", "JVM_IR", "ANY"):
                return f"{name}: JVM_IR"
        if not self.box_file():
            return "no box()"
        return "needs a JDK before 21" if self.path == "extensionFunctions/kt475.kt" else ""

    def skipped_by_diagnostics(self):
        if reason := self.skipped():
            return reason
        if self.has("IGNORE_FIR_DIAGNOSTICS"):
            return "IGNORE_FIR_DIAGNOSTICS"
        if self.toggled and not self.toggled_by_us and self.toggled_defaults() is not (not self.disabled_variant):
            # Of a test and its variant, the one runs whose features have the state that they have without a flag. Some markup holds for both states.
            if self.disabled_variant or not self.has("LANGUAGE_FEATURE_TOGGLED_IDENTICAL"):
                return "LANGUAGE_FEATURE_TOGGLED"
        releases = [self.of_module(module, "JDK_RELEASE") for module in self.modules]
        if self.has("JDK_KIND") and not self.full_jdk or self.jdk and any(r.isdecimal() and int(r) > self.jdk for r in releases):
            return "JDK_KIND"
        foreign = self.path.startswith("foreignAnnotationsTests/")
        if not foreign and any(os.path.basename(file.name) == "module-info.java" for file in self.files):
            return "Java modules (module-info.java)"
        if self.has("IDE_MODE") and IDE_ONLY in self.marked:
            return "IDE_MODE error"
        if foreign and self.has("ANNOTATIONS_PATH"):
            return "ANNOTATIONS_PATH"
        if (foreign and any("@UnderMigration" in file.text for file in self.files) and not self.has("JSR305_MIGRATION_REPORT")
                and any(level != "warn" for level in self.values("JSR305_GLOBAL_REPORT"))):
            # The command line takes the global level for these annotations too, but the test's markup doesn't.
            return "@UnderMigration"
        return "kotlinc crashes" if self.crashes and (not self.has_markup or self.path == "tests/classLiteral/typealiases.kt") else ""

    # What the tests expect.

    def box_file(self):
        """The file with fun box(), from the last module back."""
        return next((file for module in reversed(self.modules) for file in module.files if BOX.search(file.text)), None)

    def switched_off(self, marks):
        """The names of the diagnostics that the markup leaves out."""
        off = set(OFF_BY_DEFAULT)
        for setting in [word for folder, value in DIAGNOSTICS if self.data_path.startswith(folder) for word in value.split()] + self.values("DIAGNOSTICS"):
            if setting == "+unused":
                off.difference_update(OFF_BY_DEFAULT)
            elif setting[0] == "+":
                off.discard(setting[1:])
            elif setting[0] == "-":
                off.add(setting[1:])
        off -= {mark.name for mark in marks} & set(OFF_BY_DEFAULT)
        if self.has("DONT_WARN_ON_ERROR_SUPPRESSION"):
            off.add("ERROR_SUPPRESSION")
        if self.has("API_VERSION"):
            off.add("NEWER_VERSION_IN_SINCE_KOTLIN")
        return off

    def stops_early(self, severity):
        """Whether the test says that Kotlin stops before it writes classes, where that is right."""
        phase = self.values("RUN_PIPELINE_TILL")[:1]
        if not phase or phase[0] not in ("FRONTEND", "FIR2IR", "LOWERINGS") or self.path in STALE:
            return False
        if self.has("CHECK_TYPE") or self.has("CHECK_TYPE_WITH_EXACT"):
            # The helper files have errors.
            return False
        # Kotlin 2.5.0 doesn't check the phase of a toggled test. It is right if the test switches an error off, because that is there.
        return not self.has("LANGUAGE_FEATURE_TOGGLED") or any(
            value[0] == "-" and severity.get(value[1:]) != "warning" for value in self.values("DIAGNOSTICS"))

    def helpers(self):
        """The files of compiler/testData/diagnostics/helpers that the test uses."""
        for name, file in (("CHECK_TYPE", "types/checkType.kt"), ("CHECK_TYPE_WITH_EXACT", "types/checkTypeWithExact.kt"),
                           ("INFERENCE_HELPERS", "inference/inferenceUtils.kt"), ("WITH_COROUTINES", "coroutines/CoroutineHelpers.kt")):
            if self.has(name):
                yield file
        if self.has("WITH_COROUTINES"):
            if self.has("CHECK_STATE_MACHINE"):
                yield from ("coroutines/CoroutineUtil.kt", "coroutines/StateMachineChecker.kt")
            if self.has("CHECK_TAIL_CALL_OPTIMIZATION"):
                yield "coroutines/TailCallOptimizationChecker.kt"

    # The modules.

    def fragments(self, module):
        """The modules that are compiled together with this one: it and those that it refines, the most common one last."""
        found = [module]
        for m in found:
            for other in (o for name in m.refines for o in self.modules if o.name == name):
                if other not in found:
                    found.append(other)
        return found

    def refined(self):
        return {name for module in self.modules for name in module.refines}

    # The options of a module, in three parts because the runner adds more in between.

    def checker_flags(self, module):
        args = []
        extra = self.path.startswith("tests/extraCheckers/")
        if extra or self.module_has(module, "WITH_EXTRA_CHECKERS") or self.path.startswith("tests/controlFlowAnalysis/deadCode/"):
            args.append("-Wextra")
        if extra or self.module_has(module, "WITH_EXPERIMENTAL_CHECKERS"):
            args.append("-Xuse-fir-experimental-checkers")
        if names := self.values("UNSTABLE_CAPTURE"):
            args.append(f"-Xescaping-functions={','.join(names)}")
        return args

    def language_and_api_flags(self, module):
        args = [f"-opt-in={name}" for name in self.values("OPT_IN")]
        if mode := self.of_module(module, "JVM_DEFAULT_MODE"):
            args.append(f"-jvm-default={mode}")
        mode = "strict" if self.path.startswith("tests/testsWithExplicitApi/") else self.of_module(module, "EXPLICIT_API_MODE").lower()
        if mode:
            args.append(f"-Xexplicit-api={mode}")
        if self.path.startswith("tests/testsWithExplicitReturnTypes/"):
            args.append("-XXexplicit-return-types=strict")
        return args + self.language_flags(module)

    def other_flags(self, module):
        args = ["-Xallow-kotlin-package"] if self.allows_kotlin_package else []
        for name, flag in (("JSR305_GLOBAL_REPORT", "-Xjsr305="), ("JSR305_MIGRATION_REPORT", "-Xjsr305=under-migration:"), ("JSR305_SPECIAL_REPORT", "-Xjsr305=@"),
                           ("JSPECIFY_STATE", "-Xjspecify-annotations="), ("NULLABILITY_ANNOTATIONS", "-Xnullability-annotations=")):
            args += [flag + value for value in self.values(name)]
        version = self.of_module(module, "API_VERSION")
        if version not in ("", "LATEST"):
            args += ["-api-version", version]
        if self.module_has(module, "JVM_EXPOSE_BOXED"):
            args.append("-Xjvm-expose-boxed")
        mode = {"CHECKER": "check", "FULL": "full", "DISABLED": "disable"}.get(self.of_module(module, "RETURN_VALUE_CHECKER_MODE"))
        if not mode:
            mode = "check" if self.path.startswith("tests/crv/") else "full" if self.path.startswith("tests/crvFull/") else "disable"
        args.append(f"-Xreturn-value-checker={mode}")
        target = self.of_module(module, "JVM_TARGET")
        release = self.of_module(module, "JDK_RELEASE")
        # Only the JDK itself has its internals, not its list of what an earlier release had.
        if not release and 0 < self.jdk < OUR_JDK and target in ("", str(self.jdk)) and INTERNAL not in self.marked:
            release = str(self.jdk)
        if release:
            args.append(f"-Xjdk-release={release}")
            # The command line refuses another target together with a release.
            if target != release and not (target == "1.8" and release in ("6", "1.6", "7", "1.7", "8", "1.8")):
                target = ""
        return args + (["-jvm-target", target] if target else [])


def language_features(kotlin):
    """Whether each language feature is on in Kotlin 2.5 without a flag."""
    source = (kotlin / "core/language.version-settings/src/org/jetbrains/kotlin/config/LanguageVersionSettings.kt").read_text()
    latest = re.search(r"val LATEST_STABLE\s*=\s*KOTLIN_(\d+)_(\d+)", source)
    entries = source[source.index("enum class LanguageFeature("):].split("\n    ;", 1)[0]
    found = re.findall(r"^    ([A-Z]\w*)\(\s*(?:sinceVersion\s*=\s*)?(?:KOTLIN_(\d+)_(\d+)|(null))\b", entries, re.MULTILINE)
    if not found:
        raise ValueError("Found no language features")
    return {name: not never and (int(major), int(minor)) <= (int(latest[1]), int(latest[2])) for name, major, minor, never in found}


def severities(kotlin):
    """The severity of each diagnostic by its name."""
    found = {}

    def add(name, severity):
        found[name] = severity
        if severity == "deprecation":
            # The markup says which of the two it is.
            found.update({f"{name}_ERROR": "error", f"{name}_WARNING": "warning"})

    for file in ("compiler/fir/checkers/gen/org/jetbrains/kotlin/fir/analysis/diagnostics/FirErrors.kt",
                 "compiler/fir/checkers/checkers.jvm/gen/org/jetbrains/kotlin/fir/analysis/diagnostics/jvm/FirJvmErrors.kt",
                 "compiler/fir/raw-fir/raw-fir.common/gen/org/jetbrains/kotlin/fir/builder/FirSyntaxErrors.kt",
                 "compiler/ir/backend.jvm/src/org/jetbrains/kotlin/backend/jvm/JvmBackendErrors.kt",
                 "compiler/ir/backend.common/src/org/jetbrains/kotlin/backend/common/CommonBackendErrors.kt"):
        source = (kotlin / file).read_text()
        for deprecation, name, severity in re.findall(r'KtDiagnosticFactory(ForDeprecation)?\d*\(\s*"([A-Z0-9_]+)",\s*(\w+)', source):
            if deprecation or severity in ("ERROR", "WARNING"):
                add(name, "deprecation" if deprecation else severity.lower())
        for name, severity in re.findall(r"val ([A-Z0-9_]+) by (error|warning|deprecationError|info)\d*", source):
            if severity != "info":
                add(name, "deprecation" if severity == "deprecationError" else severity)
    return found


def find_tests(kotlin, mode):
    """The tests of a suite, in the order of its folders."""
    root = {"box": "codegen/box/", "diagnostics": "diagnostics/"}[mode]
    folder, features = kotlin / "compiler/testData" / root, language_features(kotlin)
    tests = []
    for file in sorted(folder.rglob("*.kt"), key=lambda file: [part.encode() for part in file.relative_to(folder).parts]):
        path = file.relative_to(folder).as_posix()
        if mode == "diagnostics" and (not path.startswith(SUITES) or re.search(r"\.(ll|latestLV|reversed|partialBody)\.kt$", path)):
            continue
        test = Test(root, path, file.read_bytes().decode(errors=ERRORS), features, file.with_suffix(".fail").exists())
        if mode == "box" or test.read_by_diagnostics:
            tests.append(test)
    return tests


# The markup.

ARGUMENTS = r'\((?:[^()"\n]|"(?:\\.|[^"\\])*"|\([^()\n]*\))*\)'
TAG = re.compile(rf"<!( *[A-Z][A-Z0-9_]*(?:\{{[^}}]*\}})?(?:{ARGUMENTS})? *(?:, *[A-Z][A-Z0-9_]*(?:\{{[^}}]*\}})?(?:{ARGUMENTS})? *)*)!>")
NAME = re.compile(rf"([A-Z][A-Z0-9_]*)(\{{[^}}]*\}})?(?:{ARGUMENTS})?")


def without_markup(source, file=""):
    """Take <!NAME!>code<!> out of a source. Return the code, which keeps its lines, and the marks."""
    out, marks, opened = [], [], []
    size, line, at = 0, 1, 0

    def copy(text):
        nonlocal size, line
        out.append(text)
        size += len(text)
        line += text.count("\n")

    while (found := source.find("<!", at)) >= 0:
        copy(source[at:found])
        if source.startswith("<!>", found):
            if opened:
                start, names = opened.pop()
                text = "".join(out)[start:]
                for mark in names:
                    mark.text = text
            at = found + 3
        elif tag := TAG.match(source, found):
            # {METADATA} is for a compile of the common modules alone.
            names = [Mark(file, line, name) for name, qualifier in NAME.findall(tag[1]) if qualifier != "{METADATA}"]
            marks += names
            opened.append((size, names))
            at = tag.end()
        else:
            copy("<!")
            at = found + 2
    copy(source[at:])
    return "".join(out), marks


def with_calls_of_members(source):
    """Without the whole standard library, x.hashCode() of a nullable x is an error. The one we compile with has an extension for it, so call another one."""
    used = set()

    def replace(found):
        used.add(found[2])
        return f"{found[1]}kcNonNull_{found[2]}{found[3]}"

    source = re.sub(r"(<![^!>]*\bUNSAFE_CALL\b[^!>]*!>\.<!>|<![^!>]*\bSMARTCAST_IMPOSSIBLE\b[^!>]*!>[\w.]+<!>\.)(hashCode|toString)(\(\))", replace, source, flags=re.ASCII)
    source = re.sub(r"(::<![^!>]*\bUNSAFE_CALLABLE_REFERENCE\b[^!>]*!>)(hashCode|toString)(<!>)", replace, source, flags=re.ASCII)
    for name, kind in (("hashCode", "Int"), ("toString", "String")):
        if name in used:
            source += f"\nprivate fun Any.kcNonNull_{name}(): {kind} = {name}()\n"
    return source


def facade(file):
    """The class of a file's top-level functions."""
    if found := re.search(r'@file\s*:\s*JvmName\s*\(\s*"([^"]+)"', file.text):
        name = found[1]
    else:
        base = os.path.basename(file.name).removesuffix(".kt")
        name = "".join(c if c.isalpha() or c.isdigit() or c in "_$" else "_" for c in base)
        name = (base[0].upper() if base[0].isalpha() else base[0] if base[0] in "_$" else "_" + base[0]) + name[1:] + "Kt"
    package = re.search(r"^\s*package\s+([\w.]+)", file.text, re.ASCII | re.MULTILINE)
    return f"{package[1]}.{name}" if package else name
