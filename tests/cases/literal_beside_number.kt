// An integer literal in an elvis, an if, a when or a try takes the type of
// the others beside it, or of what is expected if they aren't an argument.
val size: Int? = 3
val long: Long? = 4
val none: Long? = null
val byte: Byte = 5
val ubyte: UByte? = null
val ulong: ULong? = null
var yes = true

fun show(vararg xs: Any?) = println(xs.joinToString { "$it:${if (it == null) "" else it::class.simpleName}" })
fun one(x: Any?) = "$x:${x?.javaClass?.simpleName}"
fun <T> id(x: T): T = x
fun <T> run1(f: () -> T): T = f()
fun <T> pair(f: () -> T, g: () -> T): String = one(f()) + " " + one(g())
fun any(f: () -> Any): Any = f()

fun operators() {
    val sum: Long = (size ?: 0) + 10L
    val total: Long = 2L * (size ?: 0) - (none ?: 7)
    show(sum, total, 1 + (none ?: 2), (none ?: 2) + 1, -(none ?: 2), (size ?: 0) + 1, byte + (none ?: 1))
    show(1L + (if (yes) 2 else 3), 1L + (when { yes -> 2; else -> 3 }), 1L + (try { 2 } catch (e: Exception) { 3 }))
    show((if (yes) 2 else 3L) + 1, (when { yes -> 2; else -> 3L }) + 1, (try { 2 } catch (e: Exception) { 3L }) + 1)
    var n = 1L
    n += size ?: 0
    n -= if (yes) 1 else 2
    show(n, 5L > (size ?: 0), (none ?: 7) == 7L, 3L in 1L..(none ?: 4), (none ?: 2) in 1L..4L)
    show(((none ?: 1)..5L).last, (1L..(long ?: 5)).last, ((size ?: 1)..5).last)
}

fun declared() {
    val a: Any = none ?: 1
    val b: Any = if (yes) 1 else 2L
    val c: Any = when { yes -> 1; else -> 2L }
    val d: Any = try { 1 } catch (e: Exception) { 2L }
    val e: Number = none ?: 1
    val f: Number = try { 1 } catch (e: Exception) { 2L }
    val g: Comparable<*> = if (yes) 1 else 2L
    val h: Any = if (yes) none ?: 1 else 2
    val i: Any = if (yes) { if (yes) 1 else 2L } else 3L
    println(listOf(a, b, c, d, e, f, g, h, i).map { one(it) })
}

fun inferred() {
    val a = none ?: 1
    val b = if (yes) 1 else 2L
    val c = when { yes -> 1; else -> 2L }
    val d = try { 1 } catch (e: Exception) { 2L }
    val e = if (yes) 1 else byte
    val f = if (yes) 300 else byte
    val g = when { yes -> 1; size == 0 -> 300; else -> byte }
    val h = if (yes) { if (yes) 1 else 2 } else 3L
    val i = ubyte ?: 1u
    val j = ulong ?: 1u
    val k = if (yes) 1u else ubyte
    val l = byte.takeIf { !yes } ?: 1
    println(listOf<Any?>(a, b, c, d, e, f, g, h, i, j, k, l).map { one(it) })
}

fun arguments() {
    println(one(none ?: 1) + " " + one(if (yes) 1 else 2L) + " " + one(when { yes -> 1; else -> 2L }) + " " + one(try { 1 } catch (e: Exception) { 2L }))
    println(one(id(none ?: 1)) + " " + one(id(if (yes) 1 else 2L)) + " " + one(if (yes) { if (yes) 1 else 2 } else 3L))
}

fun lambdas() {
    println(pair({ none ?: 1 }, { if (yes) 1 else 2L }))
    println(one(any { none ?: 1 }) + " " + one(any { if (yes) 1 else 2L }) + " " + one(run1<Any> { none ?: 1 }))
    println(one(run1 { if (yes) return@run1 1; 2L }) + " " + one(run1 { if (yes) return@run1 1; long }) + " " + one(run1 { if (!yes) return@run1 long; 1 }))
    println(one(run1 { if (yes) return@run1 1; byte }) + " " + one(run1 { if (yes) return@run1 300; byte }) + " " + one(any { if (yes) return@any 1; 2L }))
    println(listOf(1, 2).map { if (it == 1) return@map 0; it.toLong() }.map { one(it) })
}

fun main() {
    operators()
    declared()
    inferred()
    arguments()
    lambdas()
}
