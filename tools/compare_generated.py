#!/usr/bin/env python3
"""Generate Kotlin from a seed and compare what both compilers accept and what the programs print.

It writes random statements about number literals, branches, `?:`, generic calls, overloads and
lambdas, which call the functions of tests/generated/Prelude.kt. It also writes trees of `if`,
`when`, `try`, `?:` and `!!` alone, for each way to use a value, and nests thirty kinds of call
deeply, since a compiler that checks an argument twice takes twice as long for each level.

The default run is the one CI makes. tests/generated/known.tsv lists its differences. A new one
fails, and so does one that is gone, until --update-known records it.

For a longer search raise --count and --trees or change --seed. About one statement in fifty differs already, so
give the compiler from before a change as --base: then a difference that it has too doesn't count.
Statements given as arguments run instead of generated ones.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import os
from pathlib import Path
import random
import re
import shutil
import subprocess
import tempfile
import time

from apps.artifacts import ROOT, verified_origin, workspace
from compare_cases import CaseRuntime, clean_output

PRELUDE = ROOT / "tests/generated/Prelude.kt"
KNOWN = ROOT / "tests/generated/known.tsv"
HEADER = "program\tjetbrains\tours"
BATCH = 50
REFUSED, CRASHED, SLOW = "refused", "crashed", "slow"
LEVELS, LIMIT = 22, 10  # A call checked twice at each level takes minutes.
COUNT, TREES = 3000, 400
END = 'print("\\n#end ")'  # The runner drops a line break at the end of the output.

VALUES = ("val int = 3; val intN: Int? = if (yes) 3 else null; val long = 7L; val longN: Long? = if (yes) 7L else null; "
          "val text = \"s\"; val textN: String? = if (yes) \"s\" else null; val short: Short = 9; val double = 2.5; "
          "val ulong = 8uL; val ints = listOf(4); val longs = listOf(5L); val map = mapOf(\"a\" to 6L)")
LITERALS = ["0", "1", "2", "-3", "1 + 2"]
OTHERS = ["long", "long", "longN", "int", "intN", "short", "double", "text", "textN", "null", "3000000000",
          "40000", "1u", "ulong", "2.5f", "'x'", "id(long)", "longs.first()", "ints.first()"]

# A % is an expression. The number is how often each comes up.
EXPRESSIONS = [
    (5, "if (yes) % else %"), (3, "if (on) % else %"), (2, "(if (yes) % else %)"), (1, "if (yes) { % } else { val x = %; x }"),
    (1, "if (yes) throw Exception() else %"), (2, "when { yes -> %; on -> %; else -> % }"), (1, "when (int) { 3 -> %; else -> % }"),
    (2, "try { % } catch (x: Exception) { % }"), (1, "try { error(text) } catch (x: Exception) { % }"),
    (3, "longN ?: %"), (1, "intN ?: %"), (1, "textN?.length ?: %"), (1, "longs.getOrNull(9) ?: %"), (1, "idn(%) ?: %"),
    (4, "id(%)"), (4, "log(%)"), (2, "pick(%, %)"), (1, "log2(%, %)"), (1, "larger(%, %)"), (1, "num(%)"), (1, "(longN or %)"),
    (2, "run { % }"), (1, "later { % }"), (1, "keyed(text) { % }"), (1, "either({ % }, { % })"), (1, "both(%, %) { x, _ -> x }"),
    (1, "chain({ % }) { it }"), (1, "with(text) { % }"), (1, "long.let { if (it > 9) it else % }"), (1, "longs.getOrElse(9) { % }"),
    (1, "map.getOrElse(\"z\") { % }"), (1, "runCatching { % }.getOrDefault(%)"), (1, "listOf(%, %)[1]"), (1, "box(%).value"),
    (1, "buildList { add(%) }[0]"), (1, "(%)"),
]
STATEMENTS = [
    (6, "a(%)"), (4, "b(%)"), (6, "c(%)"), (3, "d(%)"), (2, "f(%)"), (2, "g(%)"), (1, "h(%)"), (1, "h { % }"), (2, "k { % }"), (1, "k({ % })"),
    (2, "l(listOf(%))"), (1, "l(listOf(%, %))"), (2, "e(%, %)"), (1, "e(long, %)"), (1, "m(%) { % }"), (1, "n(%)"), (1, "n(%, %)"),
    (1, "byte(%)"), (1, "ulong(%)"), (1, "text.ext(%)"), (1, "p(Index()[%])"), (1, "p(Index() + (%))"), (3, "p(%)"),
    (2, "val x = %; p(x)"), (4, "val x: Long = %; p(x)"), (2, "val x: Long? = %; p(x)"), (1, "val x: Any = %; p(x)"),
    (1, "val x: Number = %; p(x)"), (1, "val x: Comparable<*> = %; p(x)"), (1, "val x: Short = %; p(x)"), (1, "val x: Double = %; p(x)"),
    (1, "val x: Int = %; p(x)"), (1, "val x: List<Long> = listOf(%, %); p(x)"), (1, "val x: List<Any> = listOf(%, %); p(x)"),
    (1, "val x: () -> Long = { % }; p(x())"), (1, "fun x(): Long { return % }; p(x())"), (1, "fun x(): Long = %; p(x())"),
    (1, "var x = long; x += %; p(x)"), (1, "var x = longN; x = %; p(x)"), (1, "p(long + (%))"), (1, "p((%) + 1)"), (1, "p(long == (%))"),
    (1, "p(long in (%)..9L)"), (1, "p(listOf(%, %))"), (1, "p(listOf(long, %))"), (1, "p(maxOf(%, %))"), (1, "p(maxOf(long, %))"),
    (1, "p(longs.map { if (yes) it else % })"), (1, "p(longs.sumOf { % })"), (1, "p(longs.fold(0L) { x, y -> % })"),
    (1, "p(mutableMapOf(\"a\" to 1L).getOrPut(\"b\") { % })"), (1, "p(box(long).put(%).value)"), (1, "p(generateSequence(1L) { % }.take(2).toList())"),
    (1, "p(longs.toMutableList().also { it.add(%) })"), (1, "p(longs.toMutableList().also { it += % })"), (1, "p(\"${%}\")"),
]

# A tree of branches. A & is one of three conditions, and each tree runs with every choice of them.
INPUTS = {"c": "Boolean", "d": "Boolean", "e": "Boolean", "l": "Long", "ln": "Long?", "i": "Int", "n": "Int?", "b": "Byte",
          "db": "Double", "s": "String", "sn": "String?", "a": "Any?"}
TREE_LEAVES = (["1"] * 6 + ["300"] * 4 + ["l"] * 3 + ["null"] * 3 + ["1u", "ln", "ln", "\"s\"", "\"s\"", "javaInts[0]", "javaInts[0]"] +
               ["-1", "1 + 2", "1L", "i", "n", "b", "db", "s", "sn", "a", "javaTexts[0]"])
BRANCHES = [
    (4, "if (&) % else %"), (4, "if (&) { % } else { % }"), (3, "if (&) % else (%)"), (2, "when { & -> %; & -> { % }; else -> % }"),
    (1, "when (&) { true -> %; false -> { % } }"), (2, "try { % } catch (_: Exception) { % }"), (1, "try { % } finally { s.length }"),
    (4, "(%) ?: (%)"), (3, "(%)!!"),
]
JUMPS = [(1, "return 5"), (1, "return \"r\""), (1, "throw Exception()"), (1, "try { % } finally { return 9 }")]
USES = [
    (3, "val x = %; return x"), (1, "val x: Any = %; return x"), (1, "val x: Any? = %; return x"), (1, "val x: Number = %; return x"),
    (1, "val x: Number? = %; return x"), (1, "val x: Long = %; return x"), (1, "val x: Long? = %; return x"), (1, "val x: Int = %; return x"),
    (1, "val x: Int? = %; return x"), (1, "val x: Comparable<*> = %; return x"), (1, "val x: Comparable<Int> = %; return x"),
    (1, "val x: () -> Any? = { % }; return x()"), (2, "return %"), (1, "return any(%)"), (1, "return comparable(%)"), (1, "return 1 + (%)"),
    (1, "return l + (%)"), (1, "return 1 < (%)"), (1, "return l >= (%)"), (1, "return (%) == 1"), (1, "var x: Any? = a; x = %; return x"),
    (1, "var x = 1; x += %; return x"), (2, "%; return 0"), (1, "if (d) { % } else { s.length }; return 0"), (1, "for (q in 1..2) { % }; return 0"),
    (1, "unit { % }; return 0"), (1, "run { % }; return 0"), (1, "return \"${%}\""), (1, "return listOf<Any?>(%)"), (1, "return (%).toString()"),
    (1, "val x = %"), (1, "val x: Int = %"), (1, "val x = %; val y = x; return y ?: 3"),
]

# Each nests its last field in itself, with # for the level. The first field declares what it calls.
NESTED = {
    "infix": ("infix fun <A, B> A.to(b: B): Pair<A, B> = Pair(this, b)", "1", "(# to %)"),
    "operator": ("operator fun java.math.BigInteger.plus(o: java.math.BigInteger): java.math.BigInteger = add(o)", "1.toBigInteger()", "(1.toBigInteger() + %)"),
    "own operator": ("class C\noperator fun C.plus(o: C): C = this", "C()", "(C() + %)"),
    "hidden infix": ("class C { fun and() = 1 }\ninfix fun C.and(o: C): C = this", "C()", "(C() and %)"),
    "extension beside kotlin's": ("fun Int.coerceAtLeast(x: Int, why: String = \"\"): Int = maxOf(this, x)", "1", "#.coerceAtLeast(%)"),
    "extension with a branch": ("fun Int.coerceAtLeast(x: Int, why: String = \"\"): Int = maxOf(this, x)", "1", "#.coerceAtLeast(if (# > 2) % else 3)"),
    "extension of a String": ("fun String.own(x: String): String = this", "\"a\"", "\"a\".own(%)"),
    "kotlin's extension": ("", "\"a\"", "\"a\".prependIndent(%)"),
    "extension that doesn't fit": ("fun String.prependIndent(x: Int): String = this", "\"a\"", "\"a\".prependIndent(%)"),
    "imported overload": ("import A.i\nimport B.i\nobject A { fun i(x: Int): Int = x }\nobject B { fun i(x: String): Int = 1 }", "1", "i(%)"),
    "enum function": ("enum class E { A; companion object { fun valueOf(x: Int): Int = x } }", "1", "E.valueOf(%)"),
    "property beside a function": ("object O { val g: (Int) -> Int = { it }; fun g(x: String): Int = 1 }", "1", "O.g(%)"),
    "variable beside a function": ("val g: (Int) -> Int = { it }\nfun g(x: String): Int = 1", "1", "g(%)"),
    "constructor beside a function": ("object O { class C(val x: C?); fun C(x: Int): C = C(null) }", "null", "O.C(%)"),
    "member overload": ("object O { fun f(x: Int): Int = 1; fun f(x: String): Int = 2 }", "1", "O.f(%)"),
    "overload": ("fun f(x: Int): Int = x\nfun f(x: String): Int = 1", "1", "f(%)"),
    "asserted": ("fun f(x: Int): Int = x\nfun f(x: String): Int = 1\nfun <T> g(x: T): T? = x", "1", "f(g(%)!!)"),
    "generic": ("fun <T> f(x: T): T = x", "1", "f(%)"),
    "generic pair": ("fun <T> f(x: T, y: T): T = x", "1", "f(#, %)"),
    "branch in an overload": ("val c = true\nfun f(x: Int): Int = x\nfun f(x: String): Int = 1", "1", "f(if (c) % else f(2))"),
    "branch in a generic call": ("val c = true\nfun <T> f(x: T): T = x", "1", "f(if (c) % else f(2))"),
    "branch in a branch": ("val c = true\nfun <T> f(x: T): T = x", "1", "if (c) f(#) else (%)"),
    "elvis": ("val n: Int? = null\nfun <T> f(x: T): T = x", "1", "f(n ?: %)"),
    "when": ("val c = true\nfun <T> f(x: T): T = x", "1", "f(when { c -> %; else -> f(2) })"),
    "try": ("fun <T> f(x: T): T = x", "1", "f(try { % } catch (e: Exception) { 2 })"),
    "lambda in a branch": ("val c = true\nfun f(x: (() -> Int)?): Int = 1\nfun f(x: String): Int = 1", "1", "f(if (c) { { % } } else null)"),
    "lambda": ("fun <T> f(x: () -> T): T = x()", "1", "f { % }"),
    "lambda for an overload": ("fun f(x: Int, y: () -> Int): Int = y()\nfun f(x: String, y: () -> Int): Int = 1", "1", "f(#) { % }"),
    "lambda beside a call": ("fun f(x: Int, y: () -> Int): List<Int> = listOf(x)\nfun f(x: List<Int>, y: () -> Int): List<Int> = x", "listOf(1)", "f(%.sortedBy { it }) { 1 }"),
    "chain": ("", "listOf(1)", "%.map { it }.filter { it > 0 }"),
}


def choose(rng, templates):
    return rng.choices([text for _, text in templates], [weight for weight, _ in templates])[0]


def fill(rng, template, leaves, depth, templates=EXPRESSIONS):
    head, *rest = template.split("%")
    return head + "".join(expression(rng, leaves, depth, templates) + part for part in rest)


def expression(rng, leaves, depth, templates):
    if depth == 0 or rng.random() < 0.2:
        return rng.choice(leaves)
    return fill(rng, choose(rng, templates), leaves, depth - 1, templates)


def generate(seed, count):
    """Different statements, most of them about literals beside one or two other types."""
    rng = random.Random(seed)
    found = {}
    while len(found) < count:
        leaves = LITERALS + rng.choices(OTHERS, k=rng.choice([1, 2, 4]))
        text = fill(rng, choose(rng, STATEMENTS), leaves, rng.choice([1, 2, 2, 3, 3, 4]))
        if len(text) <= 300:
            found[text] = None
    return list(found)


def generate_trees(seed, count):
    rng = random.Random(seed)
    found = {}
    while len(found) < count:
        templates = BRANCHES + (JUMPS if rng.random() < 0.3 else [])
        # Nothing is only a leaf here, since the other statements have those.
        branch = fill(rng, choose(rng, templates), TREE_LEAVES, rng.choice([0, 1, 1, 2, 2]), templates)
        text = choose(rng, USES).replace("%", branch)
        found[re.sub("&", lambda _: rng.choice("cde"), text)] = None
    return list(found)


def tree_statement(text):
    """Runs the body `text` of a function with INPUTS eight times, once for each c, d and e."""
    params = ", ".join(f"{name}: {type}" for name, type in INPUTS.items())
    values = ["m and 1 != 0", "m and 2 != 0", "m and 4 != 0", "7L", "longN", "3", "intN", "5", "2.5", "\"t\"", "textN", "textN"]
    return (f"fun tree({params}): Any? {{ {text} }}; "
            f"for (m in 0..7) p(try {{ tree({', '.join(values)}) }} catch (x: Exception) {{ x.javaClass.simpleName }})")


def nested(name):
    declarations, inner, template = NESTED[name]
    for level in range(LEVELS):
        inner = template.replace("#", str(level)).replace("%", inner)
    return f"{declarations}\nfun main() {{\nprintln({inner})\n{END}\n}}\n"


def program(prelude, statements):
    """One program that runs each statement in a class of its own, and the line of each."""
    lines = prelude.splitlines()
    places = {}
    for key, text in statements.items():
        lines.append(f"class T{key} {{ fun run(yes: Boolean) {{ {VALUES}; {text} }} }}")
        places[len(lines)] = key
    lines.append("fun main() {")
    for key in statements:
        lines.append(f'for (yes in listOf(true, false)) {{ print("\\n#{key} "); '
                     f"try {{ T{key}().run(yes) }} catch (e: Throwable) {{ print(e.javaClass.simpleName) }} }}")
    return "\n".join([*lines, END, "}", ""]), places


class Compilers:
    """Compile and run one file with a build of ours or, for None, with JetBrains' compiler."""

    def __init__(self, runtime):
        self.runtime = runtime
        self.stdlib = Path(os.environ["KOTLIN_HOME"]) / "lib/kotlin-stdlib.jar"

    def compile(self, binary, source, out):
        if binary is None:
            return self.runtime.compile_jetbrains(None, [source], source.parent, str(self.stdlib), out, extra=("-nowarn",))
        try:
            result = subprocess.run([str(a) for a in (binary, "-nowarn", "-jvm-target", "17", "-cp", self.stdlib, "-d", out, source)],
                                    stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, errors="replace", timeout=LIMIT)
        except subprocess.TimeoutExpired:
            return None, SLOW
        return result.returncode, clean_output(result.stdout)

    def run(self, out):
        return self.runtime.run_java(f"{out}{os.pathsep}{self.stdlib}", "MainKt")[1]

    def outcomes(self, binary, prelude, statements):
        """What each statement printed, or why it didn't compile."""
        found, left = {}, dict(statements)
        with tempfile.TemporaryDirectory(prefix=f"generated-{min(left)}-", dir=os.environ["TMPDIR"]) as scratch:
            source, out = Path(scratch) / "src/Main.kt", Path(scratch) / "out"
            source.parent.mkdir()
            while left:
                text, places = program(prelude, left)
                source.write_text(text)
                shutil.rmtree(out, ignore_errors=True)
                code, output = self.compile(binary, source, out)
                if code == 0:
                    break
                errors = {places.get(int(line)): message
                          for line, message in re.findall(r"Main\.kt:(\d+):\d+: (?!warning)(.*)", output if code == 1 else "")}
                if None in errors:
                    raise ValueError(f"{binary or 'JetBrains'} refused the prelude: {errors[None]}")
                if errors:
                    found.update({key: failure(REFUSED, message) for key, message in errors.items()})
                    left = {key: text for key, text in left.items() if key not in errors}
                    continue
                # Slow or a crash. Neither names a line, so look for the statement in each half.
                whole = SLOW if code is None else failure(CRASHED, output)
                keys, parts = list(left), {}
                if len(keys) > 1:
                    for half in (keys[:len(keys) // 2], keys[len(keys) // 2:]):
                        parts.update(self.outcomes(binary, prelude, {key: left[key] for key in half}))
                kinds = {key: short(parts.get(key, "")) for key in keys}
                if short(whole) not in kinds.values():
                    # Only the statements together do it. Tell it at the first that doesn't fail in another way.
                    parts[next((key for key in keys if kinds[key] not in (REFUSED, SLOW, CRASHED)), keys[0])] = whole
                return {**found, **parts}
            if left:
                printed = {key: [] for key in left}
                for part in re.sub(r"\n#end ?$", "", self.run(out)).split("\n#")[1:]:
                    key, _, rest = part.partition(" ")
                    printed[int(key)].append(one_line(rest))
                found.update({key: " | ".join(parts) if len(parts) == 2 else f"died: {parts}" for key, parts in printed.items()})
        return found

    def nested(self, binary, name):
        with tempfile.TemporaryDirectory(prefix=f"nested-{re.sub(r'[^a-z]+', '-', name)}-", dir=os.environ["TMPDIR"]) as scratch:
            source = Path(scratch) / "src/Main.kt"
            source.parent.mkdir()
            source.write_text(nested(name))
            code, output = self.compile(binary, source, Path(scratch) / "out")
            if code is None:
                return SLOW
            if code:
                return failure(REFUSED if code == 1 else CRASHED, output)
            printed = re.sub(r"\n#end ?$", "", self.run(Path(scratch) / "out"))
            return re.sub(r"@[0-9a-f]+", "@", one_line(printed))


def one_line(text):
    return text.replace("\\", "\\\\").replace("\n", "\\n").replace("\t", "\\t")


def failure(kind, message):
    """The tab tells it from what a program printed."""
    return f"{kind}:\t{message[:300]}"


def short(outcome):
    """The compilers word their errors differently, and a crash names temporary files, so only the kind counts."""
    return next((kind for kind in (REFUSED, CRASHED) if outcome.startswith(f"{kind}:\t")), outcome)


def read_known(path=KNOWN):
    header, *rows = path.read_text().splitlines()
    if header != HEADER or any(row.count("\t") != 2 for row in rows) or len({row.split("\t")[0] for row in rows}) != len(rows):
        raise ValueError("Invalid list of known differences")
    return {row.split("\t")[0]: tuple(row.split("\t")[1:]) for row in rows}


def differences(results):
    return {name: (short(a), short(b)) for name, (a, b, *_) in results.items() if short(a) != short(b)}


def judge(results, known):
    """Split the differences into new ones and known ones that are gone or have changed."""
    different = differences(results)
    new = [name for name, pair in different.items() if name not in known]
    changed = [name for name in results if name in known and different.get(name) != known[name]]
    return different, new, changed


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("statements", nargs="*", help="Statements to run instead of generated ones")
    parser.add_argument("--seed", type=int, default=1)
    parser.add_argument("--count", type=int, default=COUNT, help=f"Statements to generate (default: {COUNT})")
    parser.add_argument("--trees", type=int, default=TREES, help=f"Trees of branches to generate (default: {TREES})")
    parser.add_argument("--compiler", type=Path, help="Another build of our compiler")
    parser.add_argument("--base", type=Path, help="An older build. A difference that it has too doesn't count")
    parser.add_argument("--no-cache", action="store_true", help="Run JetBrains again without its cache")
    parser.add_argument("--update-known", action="store_true", help="Record the differences of this run as known")
    parser.add_argument("-j", "--jobs", type=int, default=4)
    args = parser.parse_args()
    if args.update_known and (args.base or args.compiler or args.statements or (args.seed, args.count, args.trees) != (1, COUNT, TREES)):
        parser.error("--update-known records the default run")
    binary = args.compiler
    if binary is None:
        binary = workspace() / "bin/bloody-kotlin"
        verified_origin(workspace())
    binaries = [None, binary, *([args.base] if args.base else [])]
    prelude = PRELUDE.read_text()
    named = {text: text for text in args.statements or generate(args.seed, args.count)}
    if not args.statements:
        named.update({f"tree: {text}": tree_statement(text) for text in generate_trees(args.seed, args.trees)})
    texts, statements = list(named), dict(enumerate(named.values()))
    keys = list(statements)
    batches = [{key: statements[key] for key in keys[i:i + BATCH]} for i in range(0, len(keys), BATCH)]
    names = [] if args.statements else list(NESTED)
    start = time.monotonic()
    with CaseRuntime(jobs=args.jobs, use_cache=not args.no_cache) as runtime, ThreadPoolExecutor(args.jobs) as pool:
        compilers = Compilers(runtime)
        batch_runs = [[pool.submit(compilers.outcomes, binary, prelude, batch) for binary in binaries] for batch in batches]
        nested_runs = {name: [pool.submit(compilers.nested, binary, name) for binary in binaries] for name in names}
        results = {}
        for batch, runs in zip(batches, batch_runs):
            results.update({texts[key]: tuple(run.result()[key] for run in runs) for key in batch})
        results.update({f"nested: {name}": tuple(run.result() for run in runs) for name, runs in nested_runs.items()})
    known = differences({name: (reference, base) for name, (reference, _, base) in results.items()}) if args.base else read_known()
    different, new, changed = judge(results, known)
    if args.base:
        changed = [name for name in changed if name in different]
    for name in list(results) if args.statements else new + changed:
        reference, blood, *_ = results[name]
        if name in different:
            kind = "new" if name in new else "changed" if name in changed else "known"
        else:
            kind = "gone" if name in changed else "same"
        print(f"{kind}: {name}\n  jetbrains {reference}\n  ours      {blood}")
    refused = sum(short(outcomes[0]) == REFUSED for outcomes in results.values())
    print(f"{len(results)} programs in {time.monotonic() - start:.0f} s, {refused} refused by JetBrains. "
          f"{len(different)} differ, {len(new)} of them new. {len(changed)} known ones changed.")
    if args.update_known:
        KNOWN.write_text("\n".join([HEADER, *("\t".join((name, *pair)) for name, pair in sorted(different.items()))]) + "\n")
    elif new or changed:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
