// MESSAGES: -Xcompanion-blocks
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
val <`X:`> List<`X:`>.`<a.b1>`: Int get() = 1
context(`w>`: Int) fun h() {}
context(`w;`: Int) val `<no name provided>`: Int get() = 1
context(`v>`: Int) var both: Int get() = 1; set(v) {}
class Block { companion { fun `f>`() { val `x>` = 1; println(`x>`) }; val `p>` = 1 } }
var `<s>`: Int = 1; set(`v:`) { field = `v:` }
val early: List<Int>
    field = mutableListOf<Int>().apply { val `z>` = 1; add(`z>`) }

fun local() {
    println(listOf(1).map { `a>` -> `a>` }.map { `<a>` -> `<a>` }.map { `<>` -> 1 })
    println(listOf(1 to 2).map { (a, b) -> a + b } + listOf(1 to 2).map { (`o/p`, b) -> `o/p` + b })
    when (val `b.c/` = 1) { 1 -> println(`b.c/`) }
    val (`d/`, `e.f/`) = 1 to 2; println(`d/` + `e.f/`)
    for (`g>` in 1..2) println(`g>`)
    for ((`h>`, i) in listOf(1 to 2)) println(`h>` + i)
    for (`<element1>`: Any in 1..2) println(`<element1>`)
    for (`<element2>`: Int in 1..2) println(`<element2>`)
    val `<destructured1>` = 1; println(`<destructured1>`)
    val n = context(`<this>`: Int) fun(`<hidden a.b>`: Int) = `<this>` + `<hidden a.b>`
    val `j<` = 1; println(`j<`)
    fun `k>`(`l>`: Int) = `l>`
    val m = fun(`n>`: Int) = `n>`
    println(`k>`(1) + m(1))
}
