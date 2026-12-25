import l.*
open class Q { fun go() = def { Async("s", this@Q::set) }; open fun set(a: String, p: P) {} }
fun main() = Q().go()
// FILE: lib/Lib.kt
package l
class P
class M { inline fun <reified R> Async(n: String, crossinline b: () -> R) = println("0 $n"); inline fun <reified R, reified A> Async(n: String, crossinline b: (a: A) -> R) = println("1 $n"); @JvmName("ap") inline fun <reified R> Async(n: String, crossinline b: (p: P) -> R) = println("p $n"); inline fun <reified R, reified A, reified B> Async(n: String, crossinline b: (a: A, b: B) -> R) = println("2 $n") }
inline fun def(b: M.() -> Unit) = M().b()
