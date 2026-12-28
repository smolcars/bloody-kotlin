// A library's interface has two properties of one name, with and without a context parameter. A class delegates both.
import l.*

class ByDelegate(p: Two) : Two by p

context(s: String) fun read(p: Named) = p.name

fun main() {
    println(ByDelegate(Impl()).x)
    println(with("abc") { read(ByNamed(NamedImpl())) })
}
class ByNamed(n: Named) : Named by n
// FILE: lib/l.kt
package l

interface Two {
    context(s: String) val x: Int
    val x: Int
}
class Impl : Two {
    context(s: String) override val x: Int get() = s.length
    override val x: Int get() = 7
}
interface Named { context(s: String) val name: String }
class NamedImpl : Named { context(s: String) override val name: String get() = "named $s" }
