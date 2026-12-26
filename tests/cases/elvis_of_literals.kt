// An elvis of integer literals is one of them, which takes the type of what it
// is beside; its left side's literals take the right side's type, but are Ints
// where an Any is expected.
fun <T> two(a: T, b: T): List<Any?> = listOf(a, b)
fun <T> lambdas(a: () -> T, b: () -> T): List<Any?> = listOf(a(), b())
fun name(x: Any?) = x?.javaClass?.simpleName + " " + x
fun show(x: Any?) = println(if (x is List<*>) x.map { name(it) } else name(x))
fun number(x: Number) = name(x)
fun <T> call(a: () -> T): T = a()

class P(c: Boolean) {
    val a: Any = nothing() ?: 1
    val b = nothing() ?: if (c) 0 else 1
    val d: Any by lazy { (if (c) 0 else null) ?: 5L }
}
fun nothing(): Long? = null

fun main() {
    val c = true; val l = 5L; val nl: Long? = null; val nb: Byte? = null
    // both sides literals, in a branch or an argument beside a Long
    val a1 = if (c) (if (c) 0 else null) ?: 1 else l; show(a1)
    val a2: Any = if (c) (if (c) 0 else null) ?: 1 else l; show(a2)
    show(if (c) (if (c) 0 else null) ?: 1 else l)
    val a3 = if (c) (null ?: 0) else l; show(a3)
    val a4: Any = when { !c -> l; c -> (null ?: 0); else -> 3 }; show(a4)
    val a5 = try { (if (c) 0 else null) ?: 1 } catch (e: Exception) { l }; show(a5)
    val a6: Any = if (c) (if (c) 0 else null) ?: 1 else 2; show(a6)
    show(two((if (c) 0 else null) ?: 1, l)); show(lambdas({ (if (c) 0 else null) ?: 1 }, { l })); show(listOf((if (c) 0 else null) ?: 1))
    // the left side only
    val b1 = (if (c) 0 else null) ?: l; show(b1); val b2: Any = (if (c) 0 else null) ?: l; show(b2); show((if (c) 0 else null) ?: l); println(number((if (c) 0 else null) ?: l))
    val b3 = (if (c) null else 0) ?: l; show(b3); val b4: Number = (if (c) 0 else null) ?: l; show(b4); show(two((if (c) 0 else null) ?: l, 1))
    val b5: Any = when { c -> (if (c) 0 else null) ?: l; else -> 2 }; show(b5); val b6: Any = call { (if (c) 0 else null) ?: l }; show(b6)
    val b7: Any = call { if (c) return@call (if (c) 0 else null) ?: l; l }; show(b7); val b8: () -> Any = { (if (c) 0 else null) ?: l }; show(b8())
    val b9 = (if (c) 0 else null) ?: 2.5; show(b9); show(((if (c) 0 else null) ?: l) + 1); show(two((if (c) 0 else null) ?: throw Exception(), l))
    // the right side only
    val c1 = nl ?: if (c) 0 else 1; show(c1); val c2: Any = nl ?: if (c) 0 else 1; show(c2); val c3 = nl ?: (if (c) null else 0) ?: 1; show(c3); val c4: Any = nl ?: (if (c) null else 0) ?: 1; show(c4)
    val c5: Any = if (c) nl ?: 1 else 2; show(c5); show(two(nl ?: 1, 2)); val c6 = nb ?: if (c) 1 else 2; show(c6); val c7 = nl ?: try { 1 } finally { }; show(c7)
    val p = P(c); show(listOf(p.a, p.b, p.d))
}
