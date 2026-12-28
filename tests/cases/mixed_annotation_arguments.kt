// NAMES:
// Without a name, an argument can't follow a named one that isn't in its own place. `@Size(height = 1, 2)` set the width to 2.
annotation class Size(val width: Int, val height: Int = 0, val depth: Int = 0)
annotation class Names(vararg val names: String, val count: Int = 0)
annotation class Box(val size: Size, val others: Array<Size> = [])

@Size(height = 1, 2) class First
@Size(height = 1, width = 2, 3) class AllGiven
@Size(width = 1, depth = 2, 3) class Skipped
@Size(1, depth = 2, 3) class SkippedAfterPosition
@Size(height = 1, 2, 3, 4) class TooMany
@Size(length = 1, 2) class UnknownName
@Size(1, width = 2, 3) class GivenTwice
@Size(height = 1, nope) class Unresolved
@Size(height = 1, "text") class WrongType
@Names("a", count = 1, "b") class AfterVararg
@Names(count = 1, "a") class BeforeVararg
@Names(names = ["a"], count = 1, 2) class NamedVararg
@Box(Size(height = 1, 2)) class Nested
@Box(Size(1), others = [Size(height = 1, 2)]) class NestedInArray
@Deprecated(level = DeprecationLevel.WARNING, "m") class FromLibrary

fun local(@Size(height = 1, 2) parameter: Int) {
    @Size(height = 1, 2) val variable = parameter
    println(variable)
}
