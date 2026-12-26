// Literals beside a value that infers its own type from them: T of
// two(nullable(), 1) is Int?, and emptyList() is a List<Int> beside listOf(1).
fun <T> none(): T? = null
fun <T> two(a: T, b: T): List<Any?> = listOf(a, b)
fun <T> run2(a: () -> T, b: () -> T): List<Any?> = listOf(a(), b())
fun <T> id(a: T): T = a
fun <T> call(a: () -> T): T = a()
fun over(a: Int) = "Int"
fun over(a: Int?) = "Int?"
fun ints(a: List<Int>) = "List<Int> " + a
fun show(l: List<Any?>) = println(l.map { it?.javaClass?.simpleName + " " + it })

fun main() {
    val c = true; val l = 5L; var p: Int? = 1
    show(run2({ p = null; none() }, { 123 })); show(run2({ 123 }, { none() })); show(two(none(), 123)); show(two(123, none())); show(two(if (c) 1 else 2, none())); show(run2({ id(1) }, { none() })); show(two(none(), l)); println(p)
    val a = if (c) none() else id(1); println(over(a)); val b = if (c) id(1) else none(); println(over(b)); val d = when { !c -> null; !c -> none(); else -> id(1) }; println(over(d)); println(over(try { id(1) } catch (e: Exception) { none() }))
    // collections of literals, one of them empty
    val e = if (c) listOf() else listOf(1, 2, 3); println(ints(e)); val f = when { c -> listOf(1, 2, 3); else -> emptyList() }; println(ints(f)); val g = call { if (c) emptyList() else listOf(1) }; println(ints(g))
    val h = if (c) mapOf(1 to l) else mapOf(); println(over(h.keys.first())); val i = listOf(1, 2).map { if (it > 1) emptyList() else listOf(it) }; println(ints(i[0])); println(ints(call { if (!c) return@call listOf(); listOf(1) }))
    val j: List<Long> = if (c) listOf(1) else listOf(); show(j); val k = if (c) listOf(1) else listOf(l); show(k)
}
