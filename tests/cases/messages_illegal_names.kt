// MESSAGES:
// Names in backticks with characters that the JVM doesn't allow.
enum class Entry(val `a.b;`: Int) {
    First(1) { val `x>`: Int = 1; fun `y;z`() { println(object { val `in/side` = 1 }) } },
    `Sec[ond`(2);
    open fun f() {}
}

fun `f>`() {}
class `C<x`
object `T:`
fun <`T/`> g(`p;`: Int, q: (`r]`: Int) -> Unit) {}
var `<s>`: Int = 1; set(`v:`) { field = `v:` }

fun local() {
    println(listOf(1).map { `a>` -> `a>` }.map { `<a>` -> `<a>` }.map { `<>` -> 1 })
    when (val `b.c/` = 1) { 1 -> println(`b.c/`) }
    val (`d/`, `e.f/`) = 1 to 2; println(`d/` + `e.f/`)
    for (`g>` in 1..2) println(`g>`)
    for ((`h>`, i) in listOf(1 to 2)) println(`h>` + i)
    val `j<` = 1; println(`j<`)
    fun `k>`(`l>`: Int) = `l>`
    val m = fun(`n>`: Int) = `n>`
    println(`k>`(1) + m(1))
}
