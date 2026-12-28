"""Read JVM class files, to check what a compiler wrote."""
from dataclasses import dataclass
import re
import struct

SYNTHETIC, VARARGS, BRIDGE, STATIC = 0x1000, 0x80, 0x40, 0x8

# How many bytes follow each instruction. The two switches and wide depend on what follows.
OPERANDS = [0] * 256
for codes, count in (((16, 18, *range(21, 26), *range(54, 59), 169, 188), 1),
                     ((17, 19, 20, 132, *range(153, 169), *range(178, 185), 187, 189, 192, 193, 198, 199), 2),
                     ((197,), 3), ((185, 186, 200, 201), 4)):
    for code in codes:
        OPERANDS[code] = count
TABLESWITCH, LOOKUPSWITCH, WIDE, IINC = 170, 171, 196, 132
BRANCHES = {*range(153, 169), 198, 199}
WIDE_BRANCHES = {200, 201}
GETSTATIC, PUTSTATIC = 178, 179
# Constants, reads of static fields and ors of ints, which a computed value of a static field may consist of.
PURE = {*range(2, 9), 16, 17, GETSTATIC, 128}
LAST = 201
# These name a constant, the first with one byte.
LDC, CONSTANTS = 18, {19, 20, *range(178, 188), 189, 192, 193, 197}
# What may follow wide.
WIDENED = {*range(21, 26), *range(54, 59), 169, IINC}


INVOKEVIRTUAL, INVOKESPECIAL, INVOKESTATIC, INVOKEINTERFACE, INVOKEDYNAMIC = CALLS = range(182, 187)
# These name a member of a class, or a method that is made for the call.
MEMBERS = range(GETSTATIC, INVOKEDYNAMIC + 1)


class Reader:
    def __init__(self, data):
        self.data, self.at = data, 0

    def u1(self):
        return self.number(">B")

    def u2(self):
        return self.number(">H")

    def u4(self):
        return self.number(">I")

    def number(self, form):
        value, = struct.unpack_from(form, self.data, self.at)
        self.at += struct.calcsize(form)
        return value

    def bytes(self, count):
        if self.at + count > len(self.data):
            raise ValueError("The class file ends too early")
        self.at += count
        return self.data[self.at - count:self.at]


class Annotated:
    """A class or a member, with attributes that refer to a pool."""

    @property
    def annotations(self):
        return annotations(self.attributes, self.pool)

    @property
    def signature(self):
        """With generic types, if it has any."""
        text = self.attributes.get("Signature")
        return self.pool[Reader(text).u2()] if text else None


@dataclass
class Member(Annotated):
    access: int
    name: str
    descriptor: str
    attributes: dict

    @property
    def code(self):
        if "Code" not in self.attributes:
            return None
        parameters = re.findall(r"\[*(?:L[^;]*;|[BCDFIJSZ])", self.descriptor.partition(")")[0])
        return Code(self.attributes["Code"], self.pool, len(parameters) + (not self.access & STATIC))


class ClassFile(Annotated):
    def __init__(self, data):
        r = Reader(data)
        if r.u4() != 0xCAFEBABE:
            raise ValueError("No class file")
        self.major = r.u4() & 0xFFFF
        self.pool = constants(r)
        self.access = r.u2()
        self.name, self.super = self.pool.class_name(r.u2()), self.pool.class_name(r.u2())
        self.interfaces = [self.pool.class_name(r.u2()) for _ in range(r.u2())]
        self.fields, self.methods = self.members(r), self.members(r)
        self.attributes = attributes(r, self.pool)
        if r.at != len(data):
            raise ValueError("The class file has more after its end")

    def members(self, r):
        found = []
        for _ in range(r.u2()):
            found.append(Member(r.u2(), self.pool[r.u2()], self.pool[r.u2()], attributes(r, self.pool)))
            found[-1].pool = self.pool
        return found

    def value(self, name):
        """The value of a static field: the constant that it has, or the instructions before the one that stores it, or None."""
        field = next((field for field in self.fields if field.name == name), None)
        if field is None:
            return None
        if "ConstantValue" in field.attributes:
            return self.pool[Reader(field.attributes["ConstantValue"]).u2()]
        code = next((method.code for method in self.methods if method.name == "<clinit>"), None)
        before = []
        for at, op, _ in code.instructions() if code else []:
            size = 1 + OPERANDS[op]
            text = code.code[at:at + size]
            if op in (GETSTATIC, PUTSTATIC):
                owner, names = self.pool[Reader(text[1:]).u2()]
                text = (op, self.pool.class_name(owner), self.pool[self.pool[names][0]])
                if text == (PUTSTATIC, self.name, name):
                    return before
            before = [*before, text] if op in PURE else []
        return None

    @property
    def source_map(self):
        text = self.attributes.get("SourceDebugExtension")
        return SourceMap(text.decode(errors="replace")) if text is not None else None


class Constants(dict):
    """Texts by their index. Everything else is a tuple of what it refers to."""

    def class_name(self, index):
        return self[self[index][0]] if index else None


def constants(r):
    pool, index, count = Constants(), 1, r.u2()
    while index < count:
        tag = r.u1()
        if tag == 1:
            pool[index] = r.bytes(r.u2()).decode(errors="surrogateescape")
        elif tag in (3, 4):
            pool[index] = (r.bytes(4),)
        elif tag in (5, 6):
            pool[index] = (r.bytes(8),)
            index += 1
        elif tag in (7, 8, 16, 19, 20):
            pool[index] = (r.u2(),)
        elif tag in (9, 10, 11, 12, 17, 18):
            pool[index] = (r.u2(), r.u2())
        elif tag == 15:
            pool[index] = (r.u1(), r.u2())
        else:
            raise ValueError(f"Constant {index} has the unknown tag {tag}")
        index += 1
    return pool


def attributes(r, pool):
    found = {}
    for _ in range(r.u2()):
        name = pool[r.u2()]
        content = r.bytes(r.u4())
        if name == "LineNumberTable":
            if len(content) != 2 + 4 * Reader(content).u2():
                raise ValueError("The line numbers have another length than they say")
            # These may come in several parts.
            found[name] = found.get(name, b"") + content[2:]
        elif name in found:
            raise ValueError(f"There are two attributes {name}")
        else:
            found[name] = content
    return found


def annotations(found, pool, kinds=("Visible", "Invisible"), tags=False):
    """The type of each annotation, visible at run time or not, with its values by name.

    A constant is what the pool has, after the letter for its type if there should be tags.
    """
    r = None

    def value():
        tag = chr(r.u1())
        if tag == "e":
            return pool[r.u2()], pool[r.u2()]
        if tag == "@":
            return annotation()
        if tag == "[":
            return [value() for _ in range(r.u2())]
        return (tag, pool[r.u2()]) if tags else pool[r.u2()]

    def annotation():
        return pool[r.u2()], {pool[r.u2()]: value() for _ in range(r.u2())}

    every = []
    for name in (f"Runtime{kind}Annotations" for kind in kinds):
        if name in found:
            r = Reader(found[name])
            every += [annotation() for _ in range(r.u2())]
    return every


@dataclass
class Instruction:
    op: int
    # The class of a member. For invokedynamic, which bootstrap method makes it.
    owner: object = None
    name: str = ""
    descriptor: str = ""
    # A constant, the name of a class, or the keys of a switch.
    value: object = None


class Code:
    def __init__(self, data, pool, locals_before):
        """`locals_before` is how many locals have a value at the start, a long counted once."""
        r = Reader(data)
        self.pool, self.locals_before = pool, locals_before
        r.u4()
        self.code = r.bytes(r.u4())
        r.bytes(8 * r.u2())
        self.attributes = attributes(r, pool)
        if r.at != len(data):
            raise ValueError("The code has more after its end")

    def lines(self):
        """The offsets where a line's code starts, with the line."""
        return list(struct.iter_unpack(">HH", self.attributes.get("LineNumberTable", b"")))

    def constant(self, at, op):
        """The index of the constant that an instruction names, or None."""
        return self.code[at + 1] if op == LDC else Reader(self.code[at + 1:]).u2() if op in CONSTANTS else None

    def decoded(self):
        """Yield each instruction with what it names. A constant int or text is its value."""
        for at, op, _ in self.instructions():
            index, found = self.constant(at, op), Instruction(op)
            if op in MEMBERS:
                owner, names = self.pool[index]
                found.owner = owner if op == INVOKEDYNAMIC else self.pool.class_name(owner)
                found.name, found.descriptor = (self.pool[i] for i in self.pool[names])
            elif index is not None:
                value, = self.pool[index]
                found.value = self.pool[value] if isinstance(value, int) else int.from_bytes(value, "big", signed=True)
            elif 2 <= op <= 8:
                found.value = op - 3
            elif op in (16, 17):
                found.value = Reader(self.code[at + 1:]).number(">b" if op == 16 else ">h")
            elif op in (TABLESWITCH, LOOKUPSWITCH):
                r = Reader(self.code[at + 5 + -(at + 1) % 4:])
                first, last = r.number(">i"), r.number(">i") if op == TABLESWITCH else None
                if op == TABLESWITCH:
                    found.value = [*range(first, last + 1)]
                else:
                    found.value = [key for key, _ in struct.iter_unpack(">ii", r.bytes(8 * first))]
            yield found

    @property
    def local_names(self):
        """The names of the locals, as a debugger shows them."""
        table = self.attributes.get("LocalVariableTable", b"\0\0")
        return [self.pool[name] for _, _, name, _, _ in struct.iter_unpack(">5H", table[2:])]

    def constants(self):
        """The index of the constant of each instruction that names one."""
        return [self.constant(at, op) for at, op, _ in self.instructions() if op == LDC or op in CONSTANTS]

    def instructions(self):
        """Yield the offset, the operation and, for a jump, the offsets that it can go to."""
        r = Reader(self.code)
        while r.at < len(self.code):
            start, op = r.at, r.u1()
            targets = []
            if op > LAST:
                raise ValueError(f"Unknown instruction {op} at {start}")
            index = self.constant(start, op)
            if index is not None:
                if index not in self.pool:
                    raise ValueError(f"The instruction at {start} names the constant {index}, which isn't there")
            if op in BRANCHES:
                targets = [start + r.number(">h")]
            elif op in WIDE_BRANCHES:
                targets = [start + r.number(">i")]
            elif op in (TABLESWITCH, LOOKUPSWITCH):
                r.bytes(-r.at % 4)
                targets = [start + r.number(">i")]
                if op == TABLESWITCH:
                    low, high = r.number(">i"), r.number(">i")
                    if low > high:
                        raise ValueError(f"The switch at {start} goes from {low} to {high}")
                    targets += [start + r.number(">i") for _ in range(low, high + 1)]
                else:
                    for _ in range(r.u4()):
                        r.u4()
                        targets.append(start + r.number(">i"))
            elif op == WIDE:
                wide = r.u1()
                if wide not in WIDENED:
                    raise ValueError(f"The instruction {wide} at {start} can't be wide")
                r.bytes(4 if wide == IINC else 2)
            else:
                r.bytes(OPERANDS[op])
            yield start, op, targets

    def stacks(self):
        """How many values are on the stack, by the offsets that a jump can go to."""
        if "StackMapTable" not in self.attributes:
            return {}
        r, found, offset, count = Reader(self.attributes["StackMapTable"]), {}, -1, self.locals_before

        def types(number):
            for _ in range(number):
                tag = r.u1()
                if tag > 8:
                    raise ValueError(f"Unknown type {tag} in a stack map frame")
                if tag in (7, 8):
                    r.u2()
            return number

        for _ in range(r.u2()):
            kind, stack = r.u1(), 0
            if kind < 128:
                delta = kind % 64
            elif kind < 247:
                raise ValueError(f"Unknown stack map frame {kind}")
            else:
                delta = r.u2()
            if 64 <= kind <= 247:
                stack = types(1)
            elif 248 <= kind <= 250:
                count -= 251 - kind
                if count < 0:
                    raise ValueError("A stack map frame takes away more locals than there are")
            elif 252 <= kind <= 254:
                count += types(kind - 251)
            elif kind == 255:
                count = types(r.u2())
                stack = types(r.u2())
            offset += delta + 1
            found[offset] = stack
        if r.at != len(r.data):
            raise ValueError("The stack map has more after its end")
        return found


class SourceMap:
    """Which lines of which files a class's line numbers stand for, as JSR 45 describes it and kotlinc writes it."""

    def __init__(self, text):
        self.ranges, calls = [], {}
        stratum = section = None
        lines = text.splitlines()
        if lines[:1] != ["SMAP"]:
            raise ValueError("The source map doesn't start with SMAP")
        for line in lines[3:]:
            if line.startswith("*"):
                section = line
                if line.startswith("*S "):
                    stratum = line[3:].strip()
            elif section == "*L" and stratum in ("Kotlin", "KotlinDebug"):
                m = re.fullmatch(r"(\d+)(?:#\d+)?(?:,(\d+))?:(\d+)(?:,(\d+))?", line)
                if not m:
                    raise ValueError(f"The source map has the unknown range {line}")
                if stratum == "Kotlin":
                    self.ranges.append((int(m[3]), int(m[4] or m[2] or 1)))
                else:
                    calls[int(m[3])] = int(m[1])
        if not self.ranges:
            raise ValueError("The source map has no lines of Kotlin code")
        # Each with its first line, how many it has and, for inlined code, the line of the call.
        self.ranges = [(first, count, calls.get(first, 0)) for first, count in self.ranges]

    @property
    def own_lines(self):
        """The first range has the lines of the class's own file."""
        return self.ranges[0][1]

    def covers(self, line):
        """Whether a line after the file's own ones stands for inlined code, for a call in the file if the map has it."""
        for first, count, call in self.ranges[1:]:
            if first <= line < first + count:
                return call <= self.own_lines
        return False


def class_problems(data):
    """What is wrong with the line numbers and the loops of a class."""
    of, problems = ClassFile(data), []
    smap = of.source_map
    # The continuation of a suspend function, not a class of the source that extends ContinuationImpl
    is_continuation = of.super == "kotlin/coroutines/jvm/internal/ContinuationImpl" and any(f.name == "result" and f.access & SYNTHETIC for f in of.fields)
    for method in of.methods:
        code, name = method.code, f"{of.name}.{method.name}{method.descriptor}"
        if code is None:
            continue
        lines = code.lines()
        for offset, line in lines:
            if offset >= len(code.code) or line == 0:
                problems.append(f"{name}: line {line} starts at {offset}, and the code has {len(code.code)} bytes")
            if smap and line > smap.own_lines and not smap.covers(line):
                problems.append(f"{name}: line {line} isn't in the source map")
        # Classes copied from the standard library for inlined calls keep its code. As kotlinc's, a static initializer that only
        # creates $$delegatedProperties has no lines, nor do wrappers for Java's interfaces, the getters of Compose's lambdas and
        # the continuations of suspend functions, which never have any.
        holder = "ComposableSingletons$" in of.name and (method.name == "<init>" or method.name.startswith("getLambda$"))
        if not (lines or is_continuation or method.access & (SYNTHETIC | BRIDGE) or "$$inlined$" in of.name or "$sam$" in of.name or holder or method.name == "<clinit>"):
            problems.append(f"{name} has no line numbers")
        if lines and is_continuation:
            problems.append(f"{name} has line numbers, but is a continuation's")
        stacks = code.stacks()
        # HotSpot only compiles a loop while it runs if the stack is empty where it starts.
        for target in sorted({t for offset, _, targets in code.instructions() for t in targets if t <= offset and stacks.get(t)}):
            problems.append(f"{name}: the loop at {target} starts with {stacks[target]} values on the stack")
    return problems
