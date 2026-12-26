// The branches of an if, a when, a try or an elvis on the right of an elvis are
// joined by themselves: the left side's type is not expected of them, but a
// call or a lambda with nothing else to infer from still takes it.
fun boom(): Nothing = throw Exception()
fun <T> none(): T? = null
fun <T> id(a: T): T = a
fun <T> two(a: T, b: T) = listOf(a, b)
fun nm(x: Any?): String = if (x is List<*>) x.map { nm(it) }.toString() else (x?.let { (it as Any).javaClass.simpleName } ?: "null") + " " + x

fun main() {
    val c = true; val l = 5L; val b: Byte = 7
    val x: Any? = null; val s: String? = null; val n: Number? = null; val ln: Long? = null; val d: Double? = null; val bn: Byte? = null
    // a literal beside a Long is a Long, whatever the left side is
    println(nm(x ?: if (c) 1 else l)); println(nm(s ?: if (c) 1 else l)); println(nm(n ?: if (c) 1 else l)); println(nm(d ?: if (c) 1 else l))
    println(nm(x ?: when { c -> 1; else -> l })); println(nm(s ?: when (l) { 5L -> 1; else -> l })); println(nm(x ?: try { 1 } catch (e: Exception) { l })); println(nm(s ?: try { 1 } catch (e: Exception) { l }))
    println(nm(x ?: if (c) 1 else { boom(); l })); println(nm(s ?: if (c) 1 else { boom(); l })); println(nm(x ?: (ln ?: 1))); println(nm(s ?: (ln ?: 1))); println(nm(s ?: ln ?: 1))
    println(nm(s ?: if (c) { if (l == 5L) 1 else 2 } else l)); println(nm(s ?: if (!c) 'a' else if (c) 1 else l)); println(nm(s ?: (if (c) null else l) ?: 1)); println(nm((s ?: if (c) 1 else l) ?: 2))
    println(nm(listOf(x ?: if (c) 1 else l))); println(nm(two(s ?: if (c) 1 else 2, l))); println(nm(run { s ?: if (c) 1 else l }))
    // of the left side's type only if the others let it be
    println(nm(ln ?: if (c) 1 else 2)); println(nm(ln ?: if (c) 1 else null)); println(nm(ln ?: if (c) 1 else 'c')); println(nm(ln ?: if (c) 1 else l.toInt())); println(nm(ln ?: if (c) 1 else { boom(); "s" }))
    println(nm(bn ?: if (c) 1 else b)); println(nm(bn ?: if (c) 1 else 300)); println(nm(d ?: if (c) 1 else 2.0)); println(nm(ln ?: if (c) (if (!c) 'a' else 1) else 2))
    // a declared type is expected of the branches
    val e: Any = x ?: if (c) 1 else { boom(); l }; println(nm(e)); val f: Any? = s ?: if (c) 1 else l; println(nm(f)); val g: Long = ln ?: if (c) 1 else l; println(nm(g))
    // other types than the left side's
    println(nm(s ?: if (c) 'a' else l)); println(nm(s ?: when { !c -> 1; else -> 2.0 })); println(nm(s ?: try { l } catch (e: Exception) { "a" })); println(nm(s ?: if (c) l else null)); println(nm(s ?: (none() ?: l)))
    // calls and lambdas without a type of their own
    val li: List<Int>? = null; val fn: ((Int) -> Int)? = null; val lo: List<Long>? = null
    val h = li ?: if (c) emptyList() else null; println(nm(h)); val i = li ?: when { c -> emptyList(); else -> mutableListOf() }; println(nm(i)); val j = ln ?: if (c) none() else none(); println(nm(j))
    val k = ln ?: if (c) none() else null; println(nm(k)); val m = x ?: if (c) none() else l; println(nm(m))
    println(nm(lo ?: if (c) listOf(1) else listOf(2))); println((fn ?: if (c) { a -> a + 1 } else null)?.invoke(1)); println((fn ?: when { !c -> { a -> a }; else -> { { it + 2 } } })(1))
}
