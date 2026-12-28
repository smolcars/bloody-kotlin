// The compiler gives a name such as `<destructured1>` to what has none here. It isn't checked like a written one.
class Pairs(val list: List<Pair<Int, String>>) { operator fun iterator() = list.iterator() }
enum class Entry(val n: Int) {
    First(1) { override fun f() = listOf(1 to 2).map { (a, b) -> a + b + n }.sum() },
    `Second one`(2);
    open fun f() = n
}
fun interface Joined { fun join(a: Pair<Int, Int>, b: Int): String }
fun <T> each(list: List<T>, f: (T, Int) -> Unit) { for (x in list) f(x, 1) }
context(_: Int) fun hidden() = "hidden"
val String.`a-b`: Int get() = length

fun lambdas(list: List<Pair<Int, String>>) {
    list.forEach { (a, b) -> println("$a$b") }
    list.forEach { (a: Int, b: String) -> println("$a$b") }
    list.forEach { (_, b) -> println(b) }
    list.forEach { (a, _: String): Pair<Int, String> -> println(a) }
    list.forEach { (_, _) -> println() }
    list.forEach { _ -> println("none") }
    each(list) { (a, b), n -> println("$a$b$n") }
    each(list) { (_, `b c`: String), _ -> println(`b c`) }
    println(list.map(fun(p): Int { val (a) = p; return a }) + list.map(Pair<Int, String>::first))
    println(Joined { (a, b), _ -> "$a$b" }.join(1 to 2, 3))
}

fun loops(list: List<Pair<Int, String>>) {
    for ((a, b) in list) println("$a$b")
    for ((a: Int, b: String) in list) println("$a$b")
    for ((_, b) in list) println(b)
    for ((a, _) in Pairs(list)) println(a)
    for (p: Any in list) println(p)
    for (n: Int in 1..2) println(n)
    for (_: Any in 1..2) println("any")
    for (_ in 1..2) println("none")
}

fun variables(pair: Pair<Int, String>) {
    val (a, b) = pair; println("$a$b")
    val (c: Int, d: String) = pair; println("$c$d")
    val (_, e) = pair; println(e)
    var (f, _: String) = pair; f++; println(f)
    val (_, _) = pair
    val `g h` = object { val x = 1; fun y() = pair.let { (a) -> a + x } }; println(`g h`.y())
    when (val n = pair.first) { 1 -> println(n); else -> println(pair.component2()) }
    try { error("x") } catch (_: Exception) { println("caught") }
    val i by lazy { listOf(pair).map { (a, _) -> a } }; println(i)
}

fun main() {
    val list = listOf(1 to "x", 2 to "y")
    lambdas(list); loops(list); variables(list[0])
    println(Entry.First.f() + Entry.`Second one`.f()); println("abc".`a-b`); println(with(1) { hidden() })
}
