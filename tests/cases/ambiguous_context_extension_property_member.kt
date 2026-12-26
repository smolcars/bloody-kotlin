// The same for generic ones of a class, assigned on an implicit receiver.
// REJECT: overload resolution ambiguity: first
// FILE: Main.kt
class Scale

class Lists {
    context(scale: Scale) var <T> MutableList<T>.first: T
        get() = this[0]
        set(value) { this[0] = value }
    var <T> MutableList<T>.first: T
        get() = this[0]
        set(value) { this[0] = value }

    context(scale: Scale) fun assign(list: MutableList<Int>) = list.apply { first = 2 }
}

fun main() = context(Scale()) { println(Lists().assign(mutableListOf(1))) }
