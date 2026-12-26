// The calls of an if or a when that is itself a branch take their types from the outer branches.
class S<T>(val v: T) { fun <R> flatMap(f: (T) -> S<out R>): S<R> = S(f(v).v) }
fun <T> err(t: Int): S<T> = throw Exception("e" + t)
fun rd(p: Int): S<String> = S("r" + p)
fun f0(p: Int): S<String> = S(p).flatMap { i -> when (i) { 0 -> rd(i); else -> { if (i == 1) { println("a"); err(1) } else { println("b"); err(2) } } } }
fun f1(p: Int): S<String> = S(p).flatMap { i -> if (i == 0) { rd(i) } else if (i == 1) { err(1) } else { err(2) } }
fun f2(p: Int): S<String> = S(p).flatMap { i -> when (i) { 0 -> { if (i == 0) { err(0) } else { err(1) } }; else -> rd(i) } }
fun f3(p: Int): S<String> = S(p).flatMap { i -> try { rd(i) } catch (e: Exception) { if (i == 0) { err(0) } else { err(1) } } }
fun f4(p: Int): S<String> = S(p).flatMap { i -> if (i == 0) rd(i) else { val x = i; if (x == 1) { if (x == 2) { err(1) } else { err(5) } } else { err(2) } } }
fun f5(p: Int): S<String> = S(p).flatMap { i -> if (i == 0) return@flatMap rd(1); if (i == 1) err(1) else err(2) }
fun f6(p: Int): S<String> = S(p).flatMap { i -> if (i == 0) return@flatMap rd(1); when (i) { 1 -> err(1); else -> err(2) } }
fun f7(p: Int): S<String> = listOf(p).map { i -> if (i == 0) return@map rd(1); if (i == 1) err(1) else err(2) }[0]

fun main() {
    for (f in listOf(::f0, ::f1, ::f2, ::f3, ::f4, ::f5, ::f6, ::f7)) println(listOf(0, 1, 2).map { runCatching { f(it).v } })
}
