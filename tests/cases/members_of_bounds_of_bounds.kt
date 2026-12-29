// A value has the members of all bounds of a type parameter that is only a part or a bound of its own type.
interface Plain
open class A {
    fun call() = "call"
    val read = "read"
    var written = "old"
}
fun <T> cast(t: T): Any where T : Plain, T : A {
    if (t !is Runnable) return 0
    t.written = "new"
    return t.call() + t.read + t.written
}
fun <T, U : T> bounded(u: U): Any where T : Plain, T : A {
    u.written = "newer"
    return u.call() + u.read + u.written
}
class B : A(), Plain, Runnable { override fun run() {} }

fun main() { println(listOf(cast(B()), bounded(B()))) }
