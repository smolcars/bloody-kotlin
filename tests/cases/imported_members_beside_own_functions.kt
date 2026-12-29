// A function that is imported from an object takes the calls that a receiver's own function doesn't, also in the lambda of `run`.
import m.G.reg
import m.C.Companion.comp
import m.C.Companion.stat
class Own {
    fun reg(n: Int) = "own"
    fun inRun(): Int = run { val s = "a"; println(reg(1L to s)); 1 }
    fun onThis(): Int = this.run { println(reg(1L to "a")); println(reg(2)); 1 }
    fun inWith(): Int = with(this) { println(reg(1L to "a")); 1 }
    fun inOther(): Int = with("x") { println(reg(1L to "a")); println(reg(3)); 1 }
    fun inApply() = apply { println(reg(1L to "a")) }
}
class Other { fun reg(n: List<Int>) = "other"; fun stat(n: Int) = "other" }
class T {
    companion object {
        private fun reg(n: Int): String = "companion"
        private fun comp(n: Int): String = "companion"
        fun inRun(): String = run { reg(1L to "a") + comp("b" + 1) + stat("c" + 1) }
        fun inNested(): String = run { "x".run { reg(length.toLong() to this) + reg(1) } }
    }
}
fun main() {
    val own = Own(); own.inRun(); own.onThis(); own.inWith(); own.inOther(); own.inApply(); println(T.inRun()); println(T.inNested())
    with(Other()) { with(own) { println(reg(1L to "a")); println(reg(1)); println(reg(listOf(1))); println(stat("a" + 1)); println(stat(1)) } }
}
// FILE: m/A.kt
package m
object G { fun reg(p: Pair<Long, String>): String = "imported ${p.first} ${p.second}" }
class C { companion object { fun comp(p: String) = "comp $p"; @JvmStatic fun stat(p: String) = "stat $p" } }
