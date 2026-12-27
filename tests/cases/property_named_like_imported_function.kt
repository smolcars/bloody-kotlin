// FILE: lib/Check.kt
package lib

class Rule(val x: Int)
class Check(val rule: Rule) {
    companion object {
        fun checkThat(make: () -> Rule): (String) -> Check = { Check(make()) }
        fun plain(n: Int): Int = n + 1
    }
}
object Tools { fun tool(n: Int): (Int) -> Int = { it + n } }
fun top(n: Int): (Int) -> Int = { it * n }
// FILE: Main.kt
import lib.Check.Companion.checkThat
import lib.Check.Companion.plain
import lib.Rule
import lib.Tools.tool
import lib.top

class Uses {
    private val checkThat = checkThat { Rule(1) }
    private val plain = plain(1)
    val tool = tool(2)
    val top = top(3)
    fun go() = checkThat("a").rule.x + plain + tool(1) + top(2)
}

fun local(): Int {
    val plain = plain(4)
    return plain
}

fun main() {
    println(Uses().go())
    println(local())
}
