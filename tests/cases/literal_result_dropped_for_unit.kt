// A lambda checked again as one that returns a Unit drops the integer literal
// it ends with: return@runIt nested { 5 }, first checked without a type.
inline fun <R> runIt(block: () -> R): R = block()
fun <T> nested(body: () -> T): T = body()
fun <T> two(a: () -> T, b: () -> T): T { a(); return b() }

fun main() {
    val c = true
    println(runIt<Unit> { return@runIt nested { 5 } })
    println(runIt<Unit> { if (c) return@runIt nested { print("in "); 5 }; println("not here") })
    println(runIt<Unit> { return@runIt nested { if (c) 5 else 6 } })
    println(runIt<Unit> { return@runIt two({ 1 }, { 2 }) })
    println(runIt<Unit> { return@runIt nested { nested { 5 } } })
    val f: () -> Unit = f@{ return@f nested { 7 } }; println(f())
    // but not for another type
    val g: () -> Any = g@{ return@g nested { 7 } }; println(g())
    val h: () -> Long = h@{ return@h two({ 1 }, { 2 }) }; println(h())
}
