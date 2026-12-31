// A call in a branch of an if that ends a builder's lambda is expected
// to be a Unit. That bounds the builder's variable, if nothing else has
// yet. The value of any other if says nothing of it.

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
