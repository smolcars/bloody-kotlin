// A companion's functions and extensions that can't take the arguments'
// types give way to a library's or a top-level function.
// FILE: lib/Lib.kt
package logs
enum class P { D, E }
inline fun Any.logcat(priority: P = P.D, tag: String? = null, message: () -> String) { println("ext $priority $tag ${message()}") }
inline fun logcat(tag: String, priority: P = P.D, message: () -> String) { println("top $priority $tag ${message()}") }
inline fun note(tag: String, message: () -> String) { println("note $tag ${message()}") }
fun lib(s: String) { println("lib $s") }
// FILE: Main.kt
import logs.*
class K(val s: String) {
    fun a() { logcat(s) { "a" } }
    fun b() { "x".run { logcat(s) { "b" } } }
    fun c() { logcat { "c" }; logcat(P.E) { "c" } }
    fun d() { note(s) { "d" }; note(1) { "d" } }
    fun own() { mine(s) { "d" }; mine(1) { "d" }; plain(s); plain(1); lib(s); lib(2) }
    companion object {
        fun note(n: Int, message: () -> String) { println("member $n ${message()}") }
        fun plain(n: Int) { println("member $n") }
        fun lib(n: Int) { println("member $n") }
        fun mine(n: Int, message: () -> String) { println("member $n ${message()}") }
        fun e(s: String) { logcat(s) { "e" }; note(s) { "f" }; mine(s) { "g" } }
    }
}
fun plain(s: String) { println("plain $s") }
fun mine(tag: String, message: () -> String) { println("mine $tag ${message()}") }
class O { object N { fun a(s: String) { logcat(s) { "n" } } } }
open class B { companion object }
class S : B() { fun a(s: String) { logcat(s) { "s" }; "".apply { logcat(s) { "t" } } } }
fun main() { K("s").run { a(); b(); c(); d(); own() }; K.e("z"); O.N.a("o"); S().a("q") }
