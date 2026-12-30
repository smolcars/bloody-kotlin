// CASE: a literal in a call for a T? beside a T that is compared with itself
// NAMES:
// ONLY JETBRAINS: Main.kt:15:5: TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:25:5: TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:26:5: TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:29:5: TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:33:13: TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:34:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:15:5: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:25:5: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:25:10: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:26:10: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:33:26: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:34:15: UPPER_BOUND_VIOLATED
inline fun <reified T> log(x: T): T = x
fun <T> id(x: T): T = x
fun <T> two(a: T, b: T): T = b
fun <R : Comparable<R>> beside(a: R, b: R?) = println("$a $b")
fun <R : Comparable<R>> before(a: R?, b: R) = println("$a $b")
fun <R : Comparable<R>> array(a: Array<R>, b: R?) = println("$a $b")
fun <R : Comparable<R>> arrayAfter(a: R?, b: Array<R>) = println("$a $b")
fun <R : Comparable<R>> run1(a: R, b: () -> R?) = println("$a ${b()}")
fun <R : Comparable<R>> by(f: () -> R?) = println(f())
fun <R : Comparable<R>> byValue(f: () -> R) = println(f())
fun <R : Comparable<R>> alone(a: R?) = println(a)
fun <R : Number> number(a: R?) = println(a)
fun <R> free(a: R?, b: Array<R>) = println("$a $b")
fun test(c: Boolean, l: Long, a: Array<Long>, s: Array<Short>) {
    beside(l, log(0))
    beside(l, id(0))
    beside(l, 0)
    before(l, log(0))
    array(a, id(0))
    array(s, id(0))
    array(a, two(0, 1))
    array(a, two(0, 1L))
    arrayAfter(id(0), a)
    free(id(0), a)
    run1(l) { log(0) }
    by { if (c) l else log(0) }
    byValue { if (c) l else log(0) }
    alone(if (c) l else log(0))
    alone<Long>(id(0))
    number<Long>(id(0))
}
fun sorted(l: List<Long>) {
    val a = l.sortedBy { if (it > 9) it else log(0) }
    println(l.sortedBy { if (it > 9) it else log(0) })
    println(l.sortedBy { if (it > 9) it else id(0) })
    println(l.maxOf { if (it > 9) it else log(0) })
    val b = l.minByOrNull { if (it > 9) it else log(0) }
}
