// The type of a branch or a try's block is that of its last statement, though a
// throw or a return before it makes that dead: the 1 beside it is a Long.
fun <T> two(a: T, b: T): List<Any?> = listOf(a, b)
fun <T> id(a: T) = a
fun name(x: Any?) = x?.javaClass?.simpleName + " " + x
fun show(x: Any?) = println(if (x is List<*>) x.map { name(it) } else name(x))
fun fail(): Nothing = throw RuntimeException()

fun main() {
    val c = true; val l = 5L; val n = 1
    val a1 = if (c) 1 else { throw Exception(); l }; show(a1)
    val a2 = if (c) 1 else { return; l }; show(a2)
    val a3 = when { c -> 1; else -> { fail(); l } }; show(a3)
    val a4 = when (n) { 100 -> { throw Exception(); 5L }; in 1..99 -> 1; else -> { return; l } }; show(a4)
    val a5 = try { if (c) 1 else 2 } catch (e: Exception) { throw e; l }; show(a5)
    val a6 = try { throw Exception(); l } catch (e: Exception) { 1 }; show(a6)
    val a7 = if (c) 1 else { while (true) { }; l }; show(a7)
    val a8 = if (c) 1 else { if (n > 1) throw Exception() else return; l }; show(a8)
    for (i in 1..2) { val a9 = if (i == 1) 1 else { break; l }; show(a9) }
    // where an Any is expected, and in a call
    val b1: Any = if (c) 1 else { throw Exception(); l }; show(b1); show(if (c) 1 else { throw Exception(); l }); show(two(if (c) 1 else { throw Exception(); l }, 2))
    val b2: Any = try { 1 } catch (e: Exception) { throw e; l }; show(b2); show((if (c) 1 else { throw Exception(); l }) + 1); show(run { if (c) 1 else { throw Exception(); l } })
    val b3 = if (c) id(1) else { throw Exception(); l }; show(b3)
    // a dead literal, null, declaration or value of another type
    val c1 = if (c) 1 else { throw Exception(); 2 }; show(c1); val c2 = if (c) l else { throw Exception(); 2 }; show(c2); show(two(if (c) 1 else { throw Exception(); 2 }, l))
    val c3 = if (c) 1 else { throw Exception(); null }; show(c3); show(two(if (c) 1 else { throw Exception(); null }, l)); val c4 = if (c) 1 else { throw Exception(); "a" }; show(c4)
    val c5 = if (c) 1 else { fail(); val x = 3 }; show(c5); val c6 = if (c) 1 else { while (true) { } }; show(c6); val c7: Any? = if (c) null else { return; 1 }; show(c7)
    // a lambda's result is only what it may return
    show(run { if (c) return@run 1; throw Exception(); l })
    // a branch that only jumps has no type
    val d1: Int = if (c) 1 else { println(); throw Exception() }; show(d1); val d2: Int = if (c) 1 else { if (n > 1) return else throw Exception() }; show(d2)
}
