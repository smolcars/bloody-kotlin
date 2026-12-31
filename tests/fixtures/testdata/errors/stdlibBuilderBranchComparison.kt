// The branches of an `if` bound the element of a list also if nothing takes
// their value. An element with several bounds compares as any of them, and an
// integer literal or a null is no bound.

fun aBoolean(arg: Boolean) = buildList {
    if (arg) {
        val text: String = removeAt(0)
        if (arg) removeAt(0) else (removeAt(0) == 3) // ERROR operator '==' cannot be applied to String and Int
    }
}

fun aLiteral(arg: Boolean) = buildList {
    if (arg) {
        val text: String = removeAt(0)
        if (arg) removeAt(0) else 1
        if (removeAt(0) == 3) println() // ERROR operator '==' cannot be applied to String and Int
    }
}

fun severalBounds(arg: Boolean) = buildList {
    if (arg) {
        val text: String = removeAt(0)
        val flag: Boolean = removeAt(0)
        if (removeAt(0) == "a") println()
        if (removeAt(0) == listOf(2)) println()
        if (removeAt(0) != 3L) println() // ERROR operator '==' cannot be applied to String & Boolean and Long
    }
}

fun aNull(arg: Boolean) = buildList {
    val x = if (arg) removeAt(0) else null
    val text: String = removeAt(0)
    if (removeAt(0) == 3) println() // ERROR operator '==' cannot be applied to String and Int
}

fun anElvis() = buildList {
    val x = removeFirst() ?: null
    val text: String = removeAt(0)
    if (removeAt(0) == 3) println() // ERROR operator '==' cannot be applied to String and Int
}
