// CASE: a constructor behind a member of its name
class Buf { var s = ""; fun write(x: String): Buf { s += x; return this } }
class Reader(val b: Buf) { fun read() = "read ${b.s}" }
class Test {
    fun t() = Reader("x").read()
    private fun Reader(hex: String) = Reader(Buf().write(hex))
}
class Other { fun t() = make("y").read(); private fun make(hex: String) = make(Buf().write(hex)) }
fun make(b: Buf) = Reader(b)
private fun local(s: String) = local(s.length)
fun local(n: Int) = "local $n"
fun main() { println(Test().t()); println(Other().t()); println(local("abc")) }
// CASE: library functions beside imports of their name
import T.repeat
import T.lazy
object T { @JvmStatic fun repeat(c: Char, count: Int): String = String(CharArray(count) { c }); fun lazy(n: Int) = "lazy $n" }
class A { fun f(): Int { var n = 0; repeat(3) { n += it }; repeat(2) { n++ }; return n }; fun g() = repeat('a', 3); val h by lazy { "h" }; fun i() = lazy(3) }
fun main() { val a = A(); println("${a.f()} ${a.g()} ${a.h} ${a.i()}"); repeat(2) { print(it) }; println(repeat('b', 2)) }
// CASE: the methods of a String for an implicit receiver
fun String.sum(): Int { var n = 0; for (c in codePoints()) n += c; return n }
fun String.many() = chars().count()
fun CharSequence.more(): Int { var n = 0; for (c in codePoints()) n += c; return n }
fun StringBuilder.most() = codePoints().sum() + chars().count()
fun main() { println("${"ab".sum()} ${"abc".many()} ${"ab".more()} ${StringBuilder("ab").most()} ${with("xy") { codePoints().count() }} ${"xy".run { this.codePoints().count() }}") }
