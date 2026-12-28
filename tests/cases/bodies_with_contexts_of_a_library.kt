// LIBRARY OPTIONS: -jvm-default=disable
// The bodies of a library's interface take the context parameters too.
import l.*

class C : Lib

fun main() {
    with("ab") {
        println(C().x)
        println(with(C()) { 5.n })
        println(C().f(4))
    }
}
// FILE: lib/l.kt
package l

interface Lib {
    context(s: String) val x: Int get() = s.length
    context(s: String) val Int.n: Int get() = s.length + this
    context(s: String) fun f(i: Int): String = s + i
}
