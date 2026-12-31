// The four functions accepted by #740 but refused by both Kotlin and its parent.
// https://github.com/smolcars/bloody-kotlin/pull/740#issuecomment-8260649211
// Compile each CASE with this shared header. An error in one must not hide another.
class C<T>(val v: T)
open class An
class Dog : An()
class Nope
fun <T> cell(x: T) = C(x)
fun <T> id(x: T): T = x
fun <T> make(f: () -> C<T>): C<T> = f()
fun <T> later(f: () -> T): T = f()
inline fun <R> inner(f: () -> R): R = f()
fun <A, R> given(x: A, f: (A) -> R): R = f(x)
fun <T> maybe(f: () -> T): T? = if (System.nanoTime() == 0L) null else f()
fun <T> two(a: () -> C<T>, b: () -> C<T>): C<T> { a(); return b() }
fun <T> overn(n: Int, f: () -> C<T>): C<T> = f()
fun <T> overn(n: Long, f: () -> C<T>): C<T> = f()
fun show(f: () -> Unit) { try { f() } catch (e: Exception) { println(e.javaClass.name) } }

// CASE: reject nested returns seed 2 483
fun f483(b: Boolean, s: String, ns: String?, i: Int, l: Long, nlg: Long?, an: An, dog: Dog, na: Any?) = if (b) overn(i) a4065@{ return@a4065 given(nlg) a4066@{ x -> if (!b) return@a4066 C<Int>(1); if (!b) return@a4066 C(an); later a4067@{ if (!b) return@a4067 C(dog); C(null) } } } else overn(l) a4068@{ given(nlg) a4069@{ x -> if (!b) return@a4069 C(i); if (!b) return@a4069 cell(2L); later a4070@{ if (b) return@a4070 cell(an); id(C(l)) } } }
fun main() { println("accepted") }

// CASE: reject nested returns seed 5 636
fun f636(b: Boolean, s: String, ns: String?, i: Int, l: Long, nlg: Long?, an: An, dog: Dog, na: Any?) = inner a5266@{ if (b) return@a5266 C<Long?>(nlg); inner a5267@{ return@a5267 (maybe a5268@{ if (i == 3) return@a5268 C<Dog>(dog); make a5269@{ if (b) return@a5269 C(null); C((s as Any)) } } ?: make a5270@{ if (b) return@a5270 C<Int>(i); return@a5270 C<Any>((s as Any)) }) } }
fun main() { println("accepted") }

// CASE: reject nested returns seed 5 1030
fun f1030(b: Boolean, s: String, ns: String?, i: Int, l: Long, nlg: Long?, an: An, dog: Dog, na: Any?) = two(a8400@{ inner a8401@{ if (i == 3) return@a8400 given(1) a8402@{ x -> if (i == 3) return@a8402 (maybe a8403@{ if (!b) return@a8403 C(nlg); if (!b) return@a8403 C(nlg); C<Int>(1) } ?: C<Long>(2L)); return@a8402 when (i) { 3 -> C(s); else -> id(C(i)) } }; (maybe a8404@{ if (!b) return@a8404 C<Nothing?>(null); make a8405@{ if (b) return@a8405 id(C(dog)); cell(null) } } ?: C(ns)) } }, a8406@{ C(i) })
fun main() { println("accepted") }

// CASE: reject nested returns seed 8 856
fun f856(b: Boolean, s: String, ns: String?, i: Int, l: Long, nlg: Long?, an: An, dog: Dog, na: Any?) = inner a6639@{ if (i == 3) return@a6639 id(C(i)); inner a6640@{ if (!b) return@a6640 (maybe a6641@{ if (!b) return@a6641 C(na); make a6642@{ if (i == 3) return@a6642 cell(na); if (!b) return@a6642 cell(null); id(C(ns)) } } ?: later a6643@{ if (!b) return@a6643 C(s); C(l) }); make a6644@{ if (i == 3) return@a6644 C((s as Any)); overn(i) a6645@{ if (b) return@a6645 C<String>(s); C(1) } } } }
fun main() { println("accepted") }

// CASE: run builder returned by label
fun main() {
    val xs = later { return@later buildList { add(1) } }
    println(xs)
}

// CASE: run labeled branches used in a range
fun test(b: Boolean) = inner outer@{
    if (b) return@outer later { 1 }
    2L
} in 0..2
fun main() {
    println(test(false))
    println(test(true))
}
