// The common supertype of a type with a star and of a call whose type argument
// isn't known before its lambda is checked has the star.
class Pair2<A, B>(val a: A?, val b: B?)
class Out2<out A, out B>(val a: A?, val b: B?)

fun <A, B> inv(b: B, f: () -> A): Pair2<A, B> = Pair2(f(), b)
fun <A, B> cov(b: B, f: () -> A): Out2<A, B> = Out2(f(), b)

fun test(c: Boolean, p: Pair2<*, String>, q: Out2<*, String>) {
    val a = if (c) p else inv(null) { 1 }
    val b = if (c) inv(null) { 1 } else p
    val d = if (c) q else cov(null) { 1 }
    val e = when { c -> cov(null) { 1 }; else -> q }
    println("${a.a} ${a.b?.length} ${b.a} ${b.b?.length} ${d.a} ${d.b?.length} ${e.a} ${e.b?.length}")
}

fun main() {
    test(false, Pair2(2, "one"), Out2(3, "four"))
    test(true, Pair2(2, "one"), Out2(3, "four"))
}
