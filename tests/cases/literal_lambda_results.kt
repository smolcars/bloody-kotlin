// The integer literals a lambda ends with or returns are literals for the type
// inferred for its result too: 0 is a Long in f({ 0 }, { aLong }).
fun <T> one(a: () -> T): List<Any?> = listOf(a())
fun <T> two(a: () -> T, b: () -> T): List<Any?> = listOf(a(), b())
fun <T> value(a: () -> T, b: T): List<Any?> = listOf(a(), b)
fun <T> list(a: () -> T, b: () -> List<T>): List<Any?> = listOf(a()) + b()
fun <T, R> from(x: T, a: (T) -> R, b: (T) -> R): List<Any?> = listOf(a(x), b(x))
fun <T> nullable(a: () -> T?, b: () -> T): List<Any?> = listOf(a(), b())
fun <T> id(a: T): T = a
fun <T> call(a: () -> T): T = a()
fun over(a: Int) = "Int"
fun over(a: Long) = "Long"
fun over(a: Any?) = "Any"
fun show(l: List<Any?>) = println(l.map { it?.javaClass?.simpleName + " " + it })
fun early(flag: Boolean) = call { if (flag) return@call id(1); 2L }

fun main() {
    val c = true; val l = 5L; val b: Byte = 1; val nl: Long? = 4
    show(two({ 1 }, { l })); show(two({ l }, { if (c) 1 else 2 })); show(two({ if (c) return@two 0; 1 }, { if (c) return@two 0; l }))
    show(two({ try { 1 } finally { } }, { l })); show(two({ if (c) 0 else null }, { l })); show(two({ if (c) return@two null; 1 }, { nl })); show(two({ -1 }, { l })); show(two({ 1 + 2 }, { l }))
    show(two({ return@two 1 }, { l })); show(two(fun() = 1, { l })); show(two({ 1 }, fun(): Long = l)); show(two({ 1u }, { 2.toUByte() }))
    show(value({ 1 }, l)); show(value({ l }, if (c) 0 else 1)); show(list({ 1 }, { listOf(l) })); show(from("a", { 1 }, { l })); show(from("a", { it.length }, { 1L })); show(nullable({ 1 }, { l }))
    // a Byte's if they fit, and never arithmetic; else an Int
    show(two({ 1 }, { b })); show(two({ 300 }, { b })); show(two({ 1 + 2 }, { b })); show(two({ 0 }, { "a" })); show(two({ 1 }, { null })); show(two({ 1 }, { 2 }))
    // through a call of the lambda's own
    show(two({ run { 1 } }, { l })); show(two({ id(1) }, { l })); show(two({ id(id(1)) }, { l })); show(two({ l }, { call { call { 1 } } })); show(two({ "a".let { 1 } }, { l }))
    show(one { if (c) id(1) else l }); show(one { if (c) id(1) else "a" }); show(one { call { if (c) 0 else l } })
    for (flag in listOf(true, false)) {
        val result = early(flag)
        println("${over(result)} ${result::class.simpleName} $result")
    }
    // an expected type, an overload or nothing else
    val v1: Long = run { 1 }; val v2: Long? = run { if (c) 1 else null }; val v3: Any = run { 1 }; val v4: Number = run { if (c) 1 else 2 }; val v5: Byte = run { 1 }; show(listOf(v1, v2, v3, v4, v5))
    println(over(run { 1 })); println(over(run { if (c) 1 else 2 })); println(over(run { id(1) })); val r = run { if (c) 1 else 2 }; println(r + 1)
    show(listOf(l).map { if (c) 0 else 1 }); show(listOf(listOf(l).fold(l) { _, _ -> 1 })); show(listOf(listOf(l).fold(0) { _, _ -> 1 })); show(listOf(nl.let { if (it == null) 1 else 2 }))
    show(listOf(mapOf("a" to l).getOrElse("b") { 2 })); show(listOf(HashMap<String, Long>().getOrPut("a") { 0 })); show(listOf(runCatching { 1 }.getOrDefault(l)))
}
