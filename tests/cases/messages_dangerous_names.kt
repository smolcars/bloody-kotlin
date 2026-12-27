// MESSAGES: -Wextra -Xcontext-parameters
// Names in backticks with characters that Windows doesn't allow.
enum class Entry(val `a?b`: Int) {
    First(1) { val `x?`: Int = 1; fun `y?z`() { println(object { val `in|side` = `x?` }) } },
    `Sec*ond`(2);
    open fun f() {}
}

abstract class `T?`
fun <`T%`> g(`p?`: Int, q: (`r"`: Int) -> Unit) { q(`p?`) }
context(`w?`: Int) fun h() = `w?`
var `s?`: Int = 1; set(`v?`) { field = `v?` }
object `O?` { val `k?` by lazy { 1 }; class `N"` }
interface I<`X|`> { fun `m*`(`n*`: Int) }

fun local() {
    listOf(1).map { `a?` -> `a?` }
    when (val `b?c` = 1) { 1 -> println(`b?c`); else -> println() }
    val (`d?`, `e%f`) = 1 to 2; println(`d?` + `e%f`)
    for (`g?` in 1..2) println(`g?`)
    for ((`h?`, i) in listOf(1 to 2)) println(`h?` + i)
    for (`u?`: Any in 1..2) println(`u?`)
    val `j?` = 1; println(`j?`)
    fun `k?`(`l?`: Int) = `l?`
    println(`k?`(1))
}
