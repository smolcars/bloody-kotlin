"""Read JVM class files, to check what a compiler wrote."""
from dataclasses import dataclass
import re
import struct

SYNTHETIC, BRIDGE = 0x1000, 0x40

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


@dataclass
class Member:
    access: int
    name: str
    descriptor: str
    attributes: dict

    @property
    def code(self):
        return Code(self.attributes["Code"], self.pool) if "Code" in self.attributes else None


class ClassFile:
    def __init__(self, data):
        r = Reader(data)
        if r.u4() != 0xCAFEBABE:
            raise ValueError("No class file")
        r.u4()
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
        # Only the line numbers may come in several parts.
        found[name] = found[name] + content[2:] if name in found else content
    return found


class Code:
    def __init__(self, data, pool):
        r = Reader(data)
        r.u4()
        self.code = r.bytes(r.u4())
        r.bytes(8 * r.u2())
        self.attributes = attributes(r, pool)

    def lines(self):
        """The offsets where a line's code starts, with the line."""
        table = self.attributes.get("LineNumberTable", b"\0\0")
        return list(struct.iter_unpack(">HH", table[2:]))

    def instructions(self):
        """Yield the offset, the operation and, for a jump, the offsets that it can go to."""
        r = Reader(self.code)
        while r.at < len(self.code):
            start, op = r.at, r.u1()
            targets = []
            if op in BRANCHES:
                targets = [start + r.number(">h")]
            elif op in WIDE_BRANCHES:
                targets = [start + r.number(">i")]
            elif op in (TABLESWITCH, LOOKUPSWITCH):
                r.bytes(-r.at % 4)
                targets = [start + r.number(">i")]
                if op == TABLESWITCH:
                    low, high = r.number(">i"), r.number(">i")
                    targets += [start + r.number(">i") for _ in range(low, high + 1)]
                else:
                    for _ in range(r.u4()):
                        r.u4()
                        targets.append(start + r.number(">i"))
            elif op == WIDE:
                r.bytes(4 if r.u1() == IINC else 2)
            else:
                r.bytes(OPERANDS[op])
            yield start, op, targets

    def stacks(self):
        """How many values are on the stack, by the offsets that a jump can go to."""
        if "StackMapTable" not in self.attributes:
            return {}
        r, found, offset = Reader(self.attributes["StackMapTable"]), {}, -1

        def types(count):
            for _ in range(count):
                if r.u1() in (7, 8):
                    r.u2()

        for _ in range(r.u2()):
            kind, stack = r.u1(), 0
            if kind < 128:
                delta = kind % 64
            elif kind < 247:
                raise ValueError(f"Unknown stack map frame {kind}")
            else:
                delta = r.u2()
            if 64 <= kind <= 247:
                stack = 1
                types(1)
            elif 252 <= kind <= 254:
                types(kind - 251)
            elif kind == 255:
                types(r.u2())
                stack = r.u2()
                types(stack)
            offset += delta + 1
            found[offset] = stack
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
