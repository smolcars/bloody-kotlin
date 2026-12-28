import unittest

import kotlin_metadata


def field(number, value):
    """A field of a message, with a number or bytes."""
    return varint(number << 3) + varint(value) if isinstance(value, int) else varint(number << 3 | 2) + varint(len(value)) + value


def varint(value):
    return bytes([value]) if value < 128 else bytes([value & 127 | 128]) + varint(value >> 7)


def package(names, *messages):
    """A @Metadata annotation of a file, whose strings are as they are."""
    data = field(1, field(1, len(names)))
    data = varint(len(data)) + data + b"".join(messages)
    return {"k": (b"\0\0\0\2",), "mv": [(b"\0\0\0\1",)], "d1": ["\0" + data.decode("latin-1")], "d2": names}


def parts(*arguments):
    return [part for part in kotlin_metadata.read(package(*arguments)) if part[0] != "metadata"]


class Metadata(unittest.TestCase):
    INT, STRING = field(6, 0), field(6, 1)

    def test_types_by_number_are_as_those_written_out(self):
        names, table = ["kotlin/Int", "f", "p", "()V", "T"], field(30, field(1, self.INT) + field(1, self.INT) + field(2, 1))
        written = parts(names, field(3, field(2, 1) + field(3, self.INT)))
        self.assertEqual(written, [("function", "(name f, result (class kotlin/Int), signature ()I)")])
        self.assertEqual(parts(names, table, field(3, field(2, 1) + field(7, 0))), written)
        # The second type and those after it are nullable.
        nullable = [("function", "(name f, result (class kotlin/Int, nullable 1), signature ()I)")]
        self.assertEqual(parts(names, table, field(3, field(2, 1) + field(7, 1))), nullable)
        self.assertEqual(parts(names, field(3, field(2, 1) + field(3, field(3, 1) + self.INT))), nullable)

    def test_a_signature_is_what_it_means(self):
        names = ["kotlin/Int", "kotlin/collections/MutableMap.MutableEntry", "f", "a/B.C", "g", "(I)V", "T"]
        function = field(2, 2) + field(3, self.INT) + field(5, self.STRING) + field(6, field(2, 4) + field(3, field(6, 3)))
        said = "(name f, parameter (name g, type (class a/B.C)), receiver (class {}), result (class kotlin/Int), signature {})".format
        self.assertEqual(parts(names, field(3, function)), [("function", said(names[1], "(Ljava/util/Map$Entry;La/B$C;)I"))])
        self.assertEqual(parts(names, field(3, function + field(100, field(1, 4) + field(2, 5)))), [("function", said(names[1], "g(I)V"))])
        # The bound of a type parameter isn't in its number.
        generic = field(4, field(1, 0) + field(2, 6)) + field(2, 2) + field(3, field(7, 0))
        self.assertEqual(parts(names, field(3, generic)), [("function", "(name f, result (parameter T), signature ()?, type parameter (id 0, name T))")])

    def test_the_order_of_arguments_and_supertypes_matters(self):
        def map_of(*classes):
            return field(6, 4) + b"".join(field(2, field(2, field(6, name))) for name in classes)
        names = ["kotlin/Int", "kotlin/String", "f", "()V", "kotlin/collections/Map"]
        one, other = (parts(names, field(3, field(2, 2) + field(3, map_of(*classes)))) for classes in ((0, 1), (1, 0)))
        self.assertEqual(one, [("function", "(name f, result (argument (type (class kotlin/Int)), argument (type (class kotlin/String)), class kotlin/collections/Map), signature ()Ljava/util/Map;)")])
        self.assertNotEqual(one, other)
        of_class = {**package(names, field(3, 2), field(6, self.STRING), field(6, self.INT)), "k": (b"\0\0\0\1",)}
        self.assertEqual([part for part in kotlin_metadata.read(of_class) if part[0] != "metadata"],
                         [("name", "f"), ("supertype 1", "(class kotlin/String)"), ("supertype 2", "(class kotlin/Int)")])

    def test_what_has_no_name_is_shown(self):
        self.assertEqual(parts(["f"], field(9, b"\1\2"), field(3, field(2, 0) + field(29, 5)))[0], ("field 9", "0102"))
        self.assertIn(("function", "(field 29 5, name f, signature ()V)"), parts(["f"], field(3, field(2, 0) + field(29, 5))))

    def test_names_come_from_the_strings(self):
        records = b"".join(field(1, record) for record in (field(2, 28), field(3, 2), field(3, 1), field(4, 1) + field(4, 3) + field(5, ord("b")) + field(5, ord("x")), field(6, b"own")))
        names = kotlin_metadata.strings(records, ["", "La/B$C;", "a/B$C", "abcd", ""])
        self.assertEqual(names, ["kotlin/collections/Iterable", "a/B.C", "a/B.C", "xc", "own"])


if __name__ == "__main__":
    unittest.main()
