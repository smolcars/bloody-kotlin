// T of <T : Base<T>> for an R : Cmd is Cmd, where Cmd : Base<Cmd>.
abstract class Base<T : Base<T>>(val n: String) {
    val subs = mutableListOf<T>()
    override fun toString() = n + subs
    @Suppress("UNCHECKED_CAST") fun me(): T = this as T
}
abstract class Cmd(n: String) : Base<Cmd>(n)
class R : Cmd("r")
class S : Cmd("s")
class Q : Base<Q>("q")
fun <T : Base<T>, C : T> C.with(vararg c: T): C { subs.addAll(c); return this }
fun <T : Base<T>> lone(x: T): T = x
inline fun <reified T : Base<T>> name(x: T): String = T::class.simpleName!!

fun main() {
    println(R().with())
    println(R().with(S(), S().with(R())))
    val c: Cmd = lone(R())
    println(c)
    println(name(R()))
    println(name(Q()))
    println(listOf(R()).map(::lone))
    val x = lone(R())
    val y: Cmd = x.me()
    println(y)
}
