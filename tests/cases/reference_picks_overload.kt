fun f(b: () -> Any) = "0"
fun f(b: (Int) -> Any) = "1 " + b(1)
fun f(b: (Int, Int) -> Any) = "2 " + b(1, 2)
open class Base { fun up(a: Int) = "up" }
class R { fun set(a: Int) = "R.set"; fun only(a: Int, b: Int) = "only" }
class Q : Base() {
    fun set(a: Int, b: Int) = "Q.set"
    fun a() = f(::set) + f(this::set) + f(this@Q::set) + f(::up)
    fun b() = with(R()) { f(::only) + f(this::set) + f(this@Q::set) }
    inner class I { fun set(a: Int) = "I.set"; fun a() = f(this@Q::set) + f(this@I::set) + f(::up) }
}
class G<T : Any>(val t: T) {
    fun x(a: Int) = "x"
    fun z(a: Int, b: Int) = "z"
    fun a() = f(::x) + f(::z) + f(this@G::x) + f(this::x)
}
class K
fun K.w(a: Int, b: Int) = "w"
fun Any.w2(a: Int, b: Int) = "w2"
fun K.z() = f(this::w) + f(this@z::w2)
fun m(l: List<String>, k: K, g: G<String>) = f(l::get) + f(k::w) + f(g::x)
fun main() {
    println(Q().a())
    println(Q().b())
    println(Q().I().a())
    println(G("").a())
    println(K().z())
    println(m(listOf("a", "b"), K(), G("k")))
}
