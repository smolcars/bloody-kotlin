"""What `compare_programs.py shapes` compares of the class files of two compilers.

Each function yields facts about one class, as what it is about and what is so.
"""
from collections import Counter
import re

import kotlin_metadata
from classfile import (BRIDGE, CALLS, GETSTATIC, INVOKEDYNAMIC, INVOKESPECIAL, INVOKESTATIC, INVOKEVIRTUAL, LOOKUPSWITCH, PUTSTATIC,
                       TABLESWITCH, Reader, annotations)

AASTORE, ANEWARRAY, CHECKCAST = 83, 189, 192
COROUTINES = {f"kotlin/coroutines/jvm/internal/{name}" for name in ("ContinuationImpl", "SuspendLambda", "RestrictedSuspendLambda")}


def constant(pool, index):
    value = pool[index]
    if isinstance(value, tuple):
        value = value[0]
        value = pool[value] if isinstance(value, int) else f"0x{value.hex()}"
    return value


def members(of):
    """The fields and methods, but not what a lambda's code is in, and an enum's $values, which our compiler inlines."""
    yield of.name, "is there"
    for field in of.fields:
        value = field.attributes.get("ConstantValue")
        yield f"{of.name} {field.name} {field.descriptor}", f"{field.access:#x}" + (f" = {constant(of.pool, Reader(value).u2())!r}" if value else "")
    for method in of.methods:
        if "$lambda$" not in method.name and method.name != "$values":
            yield f"{of.name} {method.name}{method.descriptor}", f"{method.access:#x}"


def signatures(of):
    yield of.name, of.signature
    for member in (*of.fields, *of.methods):
        yield f"{of.name} {member.name}{member.descriptor}", member.signature


def permitted(of):
    yield f"{of.name} version", of.major
    r = Reader(of.attributes.get("PermittedSubclasses", b"\0\0"))
    yield f"{of.name} permits", " ".join(of.pool.class_name(r.u2()) for _ in range(r.u2()))


def inner_classes(of):
    """The entry for each nested class whose name is somewhere in the class."""
    r, found = Reader(of.attributes.get("InnerClasses", b"\0\0")), {}
    for _ in range(r.u2()):
        name, outer, simple, access = of.pool.class_name(r.u2()), of.pool.class_name(r.u2()), r.u2(), r.u2()
        found[name] = f"{of.pool[simple]} in {outer}, {access:#x}" if outer else "local"
    texts = [text for text in of.pool.values() if isinstance(text, str)]
    for name in sorted({*found, *(name for text in texts for name in (text, *re.findall(r"L([^;<>()]+)[;<]", text)) if "$" in name)}):
        yield f"{of.name} names {name}", found.get(name, "without an entry")


def coroutines(of):
    """The classes of coroutines: their fields and what a debugger reads of them, but for the lines after suspension points."""
    if of.super not in COROUTINES:
        return
    yield of.name, f"extends {of.super}"
    for field in of.fields:
        yield f"{of.name} field {field.name}", f"{field.descriptor} {field.access:#x}"
    for name, value in dict(of.annotations).get("Lkotlin/coroutines/jvm/internal/DebugMetadata;", {}).items():
        if name != "nl":
            text = ",".join(str(int.from_bytes(v[0], "big")) if isinstance(v, tuple) else v for v in (value if isinstance(value, list) else [value]))
            yield f"{of.name} debug", f"{name}={text}"


def annotated(of):
    """The annotations with their values, those that a program can read and the others, and whether the metadata says that there are any."""
    for name, found in ((of.name, of), *((f"{of.name} {member.name}{member.descriptor}", member) for member in (*of.fields, *of.methods))):
        for kind in ("Visible", "Invisible"):
            these = [(type, values) for type, values in annotations(found.attributes, of.pool, (kind,), tags=True) if type != "Lkotlin/Metadata;"]
            if these:
                yield f"{name} {kind.lower()}", these
    flags = metadata_flags(of)
    if flags is not None:
        yield f"{of.name} says that it has annotations", bool(flags & 1)


def metadata(of):
    """All that the Kotlin metadata says, part by part."""
    values = dict(of.annotations).get("Lkotlin/Metadata;")
    for name, text in kotlin_metadata.read(values) if values else ():
        yield f"{of.name} {name}", text


def metadata_flags(of):
    """The flags in the Kotlin metadata of a class, or None for a file."""
    values = dict(of.annotations).get("Lkotlin/Metadata;", {})
    if values.get("k", (b"",))[0] != b"\0\0\0\1":
        return None
    # What isn't written has its default value.
    return int(dict(kotlin_metadata.read(values)).get("flags", 6))


def bridges(of):
    """The bridges with the exceptions that they say they throw."""
    for method in of.methods:
        if method.access & BRIDGE:
            r = Reader(method.attributes.get("Exceptions", b"\0\0"))
            yield f"{of.name} {method.name}{method.descriptor}", "throws " + ",".join(of.pool.class_name(r.u2()) for _ in range(r.u2()))


def inlined(of):
    """The source map, and the locals that mark inlined code or that it declares. Others may have a range in more than one place."""
    text = of.attributes.get("SourceDebugExtension", b"").decode(errors="surrogateescape")
    for number, line in enumerate(text.rstrip("\n").split("\n")):
        if line:
            yield f"{of.name} smap {number:02}", line
    for method in of.methods:
        for name in method.code.local_names if method.code else []:
            if name.startswith("$i$") or "$iv" in name:
                yield f"{of.name}.{method.name} local", name


def local_names(of):
    for method in of.methods:
        yield f"{of.name}.{method.name}{method.descriptor}", sorted(method.code.local_names) if method.code else []


def inlined_functions(of):
    """How often the body of each inline function is in a method."""
    for method in of.methods:
        for name, count in Counter(name for name in method.code.local_names if name.startswith("$i$f$")).items() if method.code else ():
            yield f"{of.name}.{method.name} {name}", count


def tails(of):
    """The arguments of the calls of wrapContinuation, and whether a lambda checks its result before its states or in each.

    A variable of inlined code isn't listed: our copies don't keep quite the same ones in the same order. A lambda is only
    listed if it can be suspended. kotlinc's switch has a case for the label 0 too.
    """
    for method in of.methods:
        code, name = list(method.code.decoded()) if method.code else [], f"{of.name}.{method.name}"
        checks, before, states = 0, False, False
        for i, at in enumerate(code):
            if at.op == ANEWARRAY and at.value == "java/lang/Object" and i >= 5:
                *texts, line, _ = (c.value for c in code[i - 5:i])
                if not (all(isinstance(text, str) for text in texts) and isinstance(line, int)):
                    continue
                end = next((j for j in range(i, len(code)) if code[j].op == INVOKESTATIC and code[j].name == "wrapContinuation"), None)
                if end is None or code[end].owner != "kotlin/coroutines/jvm/internal/TailCallAsyncStackTraceEntryKt":
                    continue
                names = [c.value for c, store in zip(code[i + 1:end], code[i + 2:end + 1]) if isinstance(c.value, str) and store.op == AASTORE]
                names = " ".join(n for n in names if not (n.startswith("$i$") or n.endswith("$iv")))
                yield name, "wrap c={} m={} f={} l={} [{}]".format(*texts, line, names)
            elif at.op == INVOKESTATIC and (at.owner, at.name) == ("kotlin/ResultKt", "throwOnFailure"):
                checks += 1
            elif at.op == TABLESWITCH:
                states = any(key >= 1 for key in at.value)
                before = before or any(c.op == INVOKESTATIC and c.name == "throwOnFailure" for c in code[max(i - 4, 0):i])
        if method.name == "invokeSuspend" and checks and states:
            yield name, f"hoisted={str(before).lower()}"


def instructions(describe):
    """A function that yields what `describe` says about the instructions of each method, in order."""
    def facts(of):
        for method in of.methods:
            if method.code:
                yield f"{of.name}.{method.name}{method.descriptor}", "; ".join(filter(None, (describe(of, at) for at in method.code.decoded())))
    return facts


def switch(of, at):
    """Also what a $WhenMappings class maps, and which of its arrays is read."""
    mapping = str(at.owner).endswith("$WhenMappings")
    if at.op in (TABLESWITCH, LOOKUPSWITCH):
        return f"tableswitch {at.value[0]}..{at.value[-1]}" if at.op == TABLESWITCH else f"lookupswitch {at.value}"
    if at.op == GETSTATIC and mapping:
        return f"mapping {at.owner}.{at.name}"
    if at.op == GETSTATIC and at.descriptor == f"L{at.owner};" and not at.owner.startswith("java/") and of.name.endswith("$WhenMappings"):
        return f"entry {at.name}"
    return f"store {at.name}" if at.op == PUTSTATIC and mapping else None


def switches(of):
    yield from instructions(switch)(of)
    if of.name.endswith("$WhenMappings"):
        # One that only one of the compilers writes is a difference too, unlike such a method.
        for about, fact in (*members(of), *inner_classes(of), (of.name, f"{of.access:#x}")):
            yield "mappings", f"{about} {fact}"


def concatenation(of, at):
    if at.op == INVOKEDYNAMIC:
        r = Reader(of.attributes["BootstrapMethods"])
        methods = [(r.u2(), [r.u2() for _ in range(r.u2())]) for _ in range(r.u2())]
        handle, arguments = methods[at.owner]
        if of.pool.class_name(of.pool[of.pool[handle][1]][0]) == "java/lang/invoke/StringConcatFactory":
            texts = [str(constant(of.pool, i)) for i in arguments]
            return f"indy {at.name}{at.descriptor} {[f'{t[:60]}…({len(t)})' if len(t) > 60 else t for t in texts]}"
    if at.op in (INVOKEVIRTUAL, INVOKESPECIAL) and at.owner == "java/lang/StringBuilder":
        return f"sb.{at.name}{at.descriptor}"
    if at.op == INVOKESTATIC and (at.owner, at.name) == ("java/lang/String", "valueOf"):
        return f"valueOf{at.descriptor}"
    if at.op == INVOKEVIRTUAL and (at.owner, at.name) == ("java/lang/String", "concat"):
        return "concat"
    return f"{at.owner}.toString-impl" if at.op == INVOKESTATIC and at.name == "toString-impl" else None


COMPARISONS = {198: "null?", 199: "null?", 165: "acmp", 166: "acmp", 159: "icmp", 160: "icmp", 148: "lcmp"}


def comparison(of, at):
    """The calls that compare value classes, and what boxes, unboxes or compares beside them."""
    if at.op in CALLS:
        if (at.owner, at.name) == ("java/util/Objects", "equals") or at.name == "areEqual":
            # Our Objects.equals is kotlinc's Intrinsics.areEqual.
            return "areEqual"
        if at.name.startswith("equals"):
            return f"{at.owner}.{at.name}{at.descriptor}"
        return f"{at.owner}.{at.name}" if at.name in ("box-impl", "unbox-impl", "constructor-impl") else None
    return COMPARISONS.get(at.op)


def iteration(of, at):
    """What a loop that only counts doesn't need."""
    needless = at.name.startswith("getIndices") or at.name in ("iterator", "hasNext", "reversed", "step") or str(at.owner).endswith("Iterator")
    return f"{at.owner}.{at.name}" if at.op in CALLS and (needless or str(at.owner).startswith("kotlin/ranges/")) else None


def cast(of, at):
    return at.value if at.op == CHECKCAST else None


def own_use(of, at):
    """What it uses of its own class and of the one around it."""
    return f"{at.owner}.{at.name}" if at.owner in (of.name, of.name.rpartition("$")[0]) else None
