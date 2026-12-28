// The type that a call infers from the end of its lambda isn't one that the lambda has to have.
fun <T> twice(f: () -> T, g: () -> T): List<T> = listOf(f(), g())

fun result(d: Boolean): Any? = run { if (d) 1u else 300 }

fun show(c: Boolean, d: Boolean) {
    val any: Any = run { if (d) 1 else 2u }
    val same: Comparable<*>? = run { if (d) null else if (c) 1u else 300 }
    println("$any $same ${result(d)}")
    val list: List<Any?> = twice({ if (d) 1u else 300 }, { 5 })
    println(list)
    val let: Any? = 5.let { if (d) 1u else it }
    val early: Any? = run out@{
        if (c) return@out 5
        if (d) 1u else 300
    }
    println("$let $early")
}

fun main() {
    for (c in listOf(true, false)) for (d in listOf(true, false)) show(c, d)
}
