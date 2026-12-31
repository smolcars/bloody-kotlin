// The value of the last branches in a builder's lambda is the Unit that the
// lambda returns. While nothing bounds the builder's variable yet, a call
// that gives such a value makes it a Unit, whatever the lambda does after.

fun first(arg: Boolean) = buildList {
    if (arg) {
        removeLast()
    } else {
        add(42) // ERROR type mismatch: inferred type is Int but Unit was expected
    }
}

fun afterAdd(arg: Boolean): List<Int> = buildList {
    if (!arg) {
        add(42)
    } else {
        removeLast()
    }
}

fun bounded(arg: Boolean): List<Int> = buildList {
    add(1)
    if (arg) removeLast() else add(2)
}

fun value(arg: Boolean): List<Int> = buildList {
    val x = if (arg) removeLast() else 3
    add(x)
}
