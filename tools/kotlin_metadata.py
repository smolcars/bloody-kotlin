"""Reads the Kotlin metadata of a class file as text: metadata.proto and jvm_metadata.proto, with every number of a string or type followed.

What the tables below don't name is shown by its number, so that nothing is left out.
"""
from collections import Counter

from classfile import Reader

# A field's name and what it holds: a number, the number of a string or class, or another message. A type can also be
# given by its number in a table.
NUMBER, STRING, CLASS, BY_NUMBER, REQUIREMENT, PARAMETER = "number", "string", "class", "type by number", "requirement", "type parameter"
MESSAGES = {
    "Annotation": {1: ("class", CLASS), 2: ("argument", "Argument")},
    "Argument": {1: ("name", STRING), 2: ("value", "Value")},
    "Value": {1: ("type", NUMBER), 2: ("int", NUMBER), 3: ("float", NUMBER), 4: ("double", NUMBER), 5: ("string", STRING), 6: ("class", CLASS),
              7: ("entry", STRING), 8: ("annotation", "Annotation"), 9: ("element", "Value"), 10: ("flags", NUMBER), 11: ("dimensions", NUMBER)},
    "Type": {1: ("flags", NUMBER), 2: ("argument", "TypeArgument"), 3: ("nullable", NUMBER), 4: ("flexible", STRING), 5: ("upper", "Type"),
             6: ("class", CLASS), 7: ("parameter", PARAMETER), 8: ("upper", BY_NUMBER), 9: ("parameter", STRING), 10: ("outer", "Type"),
             11: ("outer", BY_NUMBER), 12: ("alias", CLASS), 13: ("abbreviated", "Type"), 14: ("abbreviated", BY_NUMBER),
             100: ("annotation", "Annotation"), 101: ("raw", NUMBER)},
    "TypeArgument": {1: ("projection", NUMBER), 2: ("type", "Type"), 3: ("type", BY_NUMBER)},
    "TypeParameter": {1: ("id", NUMBER), 2: ("name", STRING), 3: ("reified", NUMBER), 4: ("variance", NUMBER), 5: ("bound", "Type"),
                      6: ("bound", BY_NUMBER), 100: ("annotation", "Annotation")},
    "Class": {1: ("flags", NUMBER), 2: ("supertype", BY_NUMBER), 3: ("name", CLASS), 4: ("companion", STRING), 5: ("type parameter", "TypeParameter"),
              6: ("supertype", "Type"), 7: ("nested", STRING), 8: ("constructor", "Constructor"), 9: ("function", "Function"),
              10: ("property", "Property"), 11: ("alias", "TypeAlias"), 13: ("entry", "EnumEntry"), 16: ("sealed subclass", CLASS),
              17: ("underlying property", STRING), 18: ("underlying type", "Type"), 19: ("underlying type", BY_NUMBER),
              20: ("context receiver", "Type"), 21: ("context receiver", BY_NUMBER), 25: ("annotation", "Annotation"), 31: ("requirement", REQUIREMENT),
              101: ("module", STRING), 102: ("local property", "Property"), 103: ("anonymous object's origin", STRING), 104: ("jvm flags", NUMBER)},
    "Package": {3: ("function", "Function"), 4: ("property", "Property"), 5: ("alias", "TypeAlias"), 101: ("module", STRING),
                102: ("local property", "Property")},
    "Constructor": {1: ("flags", NUMBER), 2: ("parameter", "Parameter"), 3: ("annotation", "Annotation"), 31: ("requirement", REQUIREMENT), 100: ("signature", "Signature")},
    "Function": {1: ("old flags", NUMBER), 2: ("name", STRING), 3: ("result", "Type"), 4: ("type parameter", "TypeParameter"), 5: ("receiver", "Type"),
                 6: ("parameter", "Parameter"), 7: ("result", BY_NUMBER), 8: ("receiver", BY_NUMBER), 9: ("flags", NUMBER),
                 10: ("context receiver", "Type"), 11: ("context receiver", BY_NUMBER), 12: ("annotation", "Annotation"), 13: ("context parameter", "Parameter"),
                 14: ("companion receiver", "Type"), 15: ("companion receiver", BY_NUMBER), 31: ("requirement", REQUIREMENT),
                 32: ("contract", "Contract"), 34: ("receiver's annotation", "Annotation"), 100: ("signature", "Signature"), 101: ("lambda's origin", STRING)},
    "Property": {1: ("old flags", NUMBER), 2: ("name", STRING), 3: ("type", "Type"), 4: ("type parameter", "TypeParameter"), 5: ("receiver", "Type"),
                 6: ("setter's parameter", "Parameter"), 7: ("getter flags", NUMBER), 8: ("setter flags", NUMBER), 9: ("type", BY_NUMBER),
                 10: ("receiver", BY_NUMBER), 11: ("flags", NUMBER), 12: ("context receiver", "Type"), 13: ("context receiver", BY_NUMBER),
                 14: ("annotation", "Annotation"), 15: ("getter's annotation", "Annotation"), 16: ("setter's annotation", "Annotation"),
                 17: ("context parameter", "Parameter"), 18: ("companion receiver", "Type"), 19: ("companion receiver", BY_NUMBER),
                 31: ("requirement", REQUIREMENT), 33: ("receiver's annotation", "Annotation"), 34: ("field's annotation", "Annotation"),
                 35: ("delegate's annotation", "Annotation"), 40: ("getter's contract", "Contract"), 41: ("setter's contract", "Contract"),
                 100: ("signature", "PropertySignature"), 101: ("moved from the interface's companion", NUMBER)},
    "PropertySignature": {1: ("field", "Signature"), 2: ("synthetic method", "Signature"), 3: ("getter", "Signature"), 4: ("setter", "Signature"),
                          5: ("delegate method", "Signature")},
    "Signature": {1: ("name", STRING), 2: ("descriptor", STRING)},
    "Parameter": {1: ("flags", NUMBER), 2: ("name", STRING), 3: ("type", "Type"), 4: ("vararg", "Type"), 5: ("type", BY_NUMBER), 6: ("vararg", BY_NUMBER),
                  7: ("annotation", "Annotation"), 8: ("default", "Value"), 9: ("equality bound", "Type"), 10: ("equality bound", BY_NUMBER)},
    "TypeAlias": {1: ("flags", NUMBER), 2: ("name", STRING), 3: ("type parameter", "TypeParameter"), 4: ("underlying", "Type"), 5: ("underlying", BY_NUMBER),
                  6: ("expanded", "Type"), 7: ("expanded", BY_NUMBER), 8: ("annotation", "Annotation"), 31: ("requirement", REQUIREMENT)},
    "EnumEntry": {1: ("name", STRING), 2: ("annotation", "Annotation")},
    "Contract": {1: ("effect", "Effect")},
    "Effect": {1: ("type", NUMBER), 2: ("argument", "Expression"), 3: ("conclusion", "Expression"), 4: ("kind", NUMBER), 5: ("condition", NUMBER)},
    "Expression": {1: ("flags", NUMBER), 2: ("parameter", NUMBER), 3: ("constant", NUMBER), 4: ("type", "Type"), 5: ("type", BY_NUMBER),
                   6: ("and", "Expression"), 7: ("or", "Expression")},
    "Requirement": {1: ("version", NUMBER), 2: ("full version", NUMBER), 3: ("level", NUMBER), 4: ("error", NUMBER), 5: ("message", STRING), 6: ("kind", NUMBER)},
}
TYPES, REQUIREMENTS = 30, 32
# The fields that hold tables, which aren't shown but for what they are used for.
TABLES = {"Class": (TYPES, REQUIREMENTS), "Package": (TYPES, REQUIREMENTS), "Function": (TYPES,)}
# The fields with the type parameters that a declaration adds.
TYPE_PARAMETERS = {"Class": 5, "Function": 4, "Property": 4, "TypeAlias": 3}
# The parts of a class that have an order. That of its members doesn't matter.
ORDERED = {"supertype", "type parameter", "nested", "entry", "sealed subclass", "context receiver"}
PREDEFINED = [f"kotlin/{name}" for name in """Any Nothing Unit Throwable Number Byte Double Float Int Long Short Boolean Char CharSequence String
    Comparable Enum Array ByteArray DoubleArray FloatArray IntArray LongArray ShortArray BooleanArray CharArray Cloneable Annotation""".split()] + [
    f"kotlin/collections/{name}" for name in """Iterable MutableIterable Collection MutableCollection List MutableList Set MutableSet Map MutableMap
    Map.Entry MutableMap.MutableEntry Iterator MutableIterator ListIterator MutableListIterator""".split()]
# ClassMapperLite: the descriptor of a class that metadata means where it has none.
PRIMITIVES = dict(Boolean="Z", Char="C", Byte="B", Short="S", Int="I", Float="F", Long="J", Double="D")
DESCRIPTORS = {
    "kotlin/Unit": "V", "kotlin/Any": "Ljava/lang/Object;", "kotlin/Nothing": "Ljava/lang/Void;",
    "kotlin/Annotation": "Ljava/lang/annotation/Annotation;", "kotlin/collections/Iterable": "Ljava/lang/Iterable;",
    "kotlin/collections/MutableIterable": "Ljava/lang/Iterable;", "kotlin/collections/Map.Entry": "Ljava/util/Map$Entry;",
    "kotlin/collections/MutableMap.MutableEntry": "Ljava/util/Map$Entry;",
    **{f"kotlin/{name}": letter for name, letter in PRIMITIVES.items()},
    **{f"kotlin/{name}Array": f"[{letter}" for name, letter in PRIMITIVES.items()},
    **{f"kotlin/{name}": f"Ljava/lang/{name};" for name in ("String", "CharSequence", "Throwable", "Cloneable", "Number", "Comparable", "Enum")},
    **{f"kotlin/collections/{change}{name}": f"Ljava/util/{name};" for name in ("Iterator", "Collection", "List", "Set", "Map", "ListIterator")
       for change in ("", "Mutable")},
    **{f"kotlin/Function{count}": f"Lkotlin/jvm/functions/Function{count};" for count in range(23)},
}
KINDS = {1: "Class", 2: "Package", 3: "Function", 5: "Package"}


def fields(data):
    """The fields of a message: each number and its number or bytes."""
    r = Reader(data)
    while r.at < len(data):
        key = varint(r)
        wire = key & 7
        if wire not in (0, 1, 2, 5):
            raise ValueError(f"no field has the wire type {wire}")
        yield key >> 3, varint(r) if wire == 0 else r.bytes({1: 8, 5: 4}.get(wire) or varint(r))


def varint(r):
    value = shift = 0
    while True:
        byte = r.u1()
        value |= (byte & 127) << shift
        shift += 7
        if byte < 128:
            return value


def numbers(value):
    """A repeated number has a field for each, or one with all of them."""
    if isinstance(value, int):
        return [value]
    r, found = Reader(value), []
    while r.at < len(value):
        found.append(varint(r))
    return found


def strings(table, texts):
    """The names that a StringTableTypes message makes of the strings of a class file."""
    names, records = [], []
    for field, value in fields(table):
        if field == 1:
            records.append(list(fields(value)))
    for record in records:
        one = {field: value for field, value in record if field not in (4, 5)}
        part, replaced = ([n for field, value in record if field == wanted for n in numbers(value)] for wanted in (4, 5))
        for _ in range(one.get(1, 1)):
            text = texts[len(names)] if len(names) < len(texts) else ""
            if 6 in one:
                text = one[6].decode()
            elif 2 in one:
                text = PREDEFINED[one[2]]
            if part:
                text = text[part[0]:part[1]]
            if replaced:
                text = text.replace(chr(replaced[0]), chr(replaced[1]))
            if one.get(3):
                text = (text[1:-1] if one[3] == 2 else text).replace("$", ".")
            names.append(text)
    return names


class Message:
    """What a message's numbers stand for."""

    def __init__(self, names, parameters=(), types=(), first_nullable=None, requirements=()):
        self.names, self.parameters, self.types, self.first_nullable, self.requirements = names, dict(parameters), types, first_nullable, requirements
        # The property whose signature this is in.
        self.property = b""

    def within(self, kind, data):
        """With the tables and type parameters of one message too."""
        parameters, types, first_nullable, requirements = dict(self.parameters), self.types, self.first_nullable, self.requirements
        for field, value in fields(data) if kind in TABLES or kind in TYPE_PARAMETERS else ():
            if field == TYPE_PARAMETERS.get(kind):
                parameter = dict(fields(value))
                parameters[parameter[1]] = self.names[parameter[2]]
            elif field not in TABLES.get(kind, ()):
                continue
            elif field == TYPES:
                table = list(fields(value))
                types, first_nullable = [v for f, v in table if f == 1], next((v for f, v in table if f == 2), None)
            else:
                requirements = [v for f, v in fields(value) if f == 1]
        inside = Message(self.names, parameters, types, first_nullable, requirements)
        inside.property = data if kind == "Property" else self.property
        return inside

    def parts(self, kind, data):
        """The name and text of each field of a message."""
        inside, signed = self.within(kind, data), False
        for field, value in fields(data):
            if field in TABLES.get(kind, ()):
                continue
            name, holds = MESSAGES[kind].get(field, (f"field {field}", NUMBER))
            if holds == "Signature":
                signed |= name == "signature"
                yield name, inside.signature(name if kind == "PropertySignature" else kind, data, value)
            elif holds in MESSAGES:
                yield name, inside.text(holds, value)
            elif isinstance(value, bytes) and (holds == NUMBER or field not in MESSAGES[kind]):
                yield name, value.hex()
            else:
                for number in numbers(value):
                    yield name, inside.numbered(holds, number)
        if kind in ("Constructor", "Function") and not signed:
            yield "signature", inside.signature(kind, data, b"")

    def signature(self, kind, data, value):
        """A JVM signature, with what it leaves out."""
        own = dict(fields(value))
        name, descriptor = (self.names[own[field]] if field in own else None for field in (1, 2))
        if kind == "field":
            has = {MESSAGES["Property"].get(field, ("", ""))[0]: (field, one) for field, one in fields(self.property)}
            field, one = has["type"]
            name, descriptor = name or self.names[has["name"][1]], descriptor or self.descriptor(MESSAGES["Property"][field][1], one)
        elif kind == "Constructor":
            name = name or "<init>"
        if descriptor is None and kind in ("Constructor", "Function"):
            taken = {"context parameter": [], "receiver": [], "parameter": []}
            result = "V"
            for field, one in fields(data):
                role, holds = MESSAGES[kind].get(field, ("", NUMBER))
                if role in taken:
                    taken[role].append(self.descriptor(holds, one))
                elif role == "result":
                    result = self.descriptor(holds, one)
            descriptor = f"({''.join(text for role in taken.values() for text in role)}){result}"
        return f"{name or ''}{descriptor or ''}"

    def descriptor(self, holds, value):
        """What a type or a parameter's type means in a JVM signature."""
        if holds == "Parameter":
            typed = {MESSAGES[holds][field]: one for field, one in fields(value) if field in (3, 5)}
            (_, holds), value = next(iter(typed.items()))
        name = dict(fields(self.types[value] if holds == BY_NUMBER else value)).get(6)
        # Without a class the signature has to be there.
        return "?" if name is None else DESCRIPTORS.get(self.names[name], f"L{self.names[name].replace('.', '$')};")

    def numbered(self, holds, number):
        if holds in (STRING, CLASS):
            return self.names[number]
        if holds == PARAMETER:
            # Those of a class around this one are only known by number.
            return self.parameters.get(number, str(number))
        if holds == BY_NUMBER:
            nullable = self.first_nullable is not None and number >= self.first_nullable
            return self.text("Type", self.types[number], ["nullable 1"] if nullable else [])
        if holds == REQUIREMENT:
            return self.text("Requirement", self.requirements[number])
        return str(number)

    def text(self, kind, data, more=()):
        """The parts by their names. Those with the same name stay in their order, which matters for arguments and parameters."""
        named = [*self.parts(kind, data), *(tuple(part.split(" ", 1)) for part in more)]
        return "(" + ", ".join(f"{name} {text}" for name, text in sorted(named, key=lambda part: part[0])) + ")"


def content(texts):
    """The bytes in the d1 argument, where each is a character after a first one that says so. A class file has a zero as two bytes."""
    text = "".join(texts).encode(errors="surrogateescape").replace(b"\xc0\x80", b"\0").decode()
    if text[:1] != "\0":
        raise ValueError("metadata with 7 bits in each character")
    return text[1:].encode("latin-1")


def read(annotation):
    """The name and text of each part of the metadata in the values of a @Metadata annotation, but for the format's version."""
    kind = int.from_bytes(annotation["k"][0], "big")
    yield "metadata", " ".join(f"{name}={[int.from_bytes(v[0], 'big') if isinstance(v, tuple) else v for v in (value if isinstance(value, list) else [value])]}"
                               for name, value in sorted(annotation.items()) if name not in ("d1", "d2", "mv"))
    if kind not in KINDS or not annotation.get("d1"):
        # The names of the classes with a facade's parts.
        yield "parts", " ".join(annotation.get("d1", []))
        return
    data = content(annotation["d1"])
    r = Reader(data)
    names = strings(r.bytes(varint(r)), annotation.get("d2", []))
    count = Counter()
    for name, text in Message(names).parts(KINDS[kind], data[r.at:]):
        count[name] += 1
        yield f"{name} {count[name]}" if kind == 1 and name in ORDERED else name, text
