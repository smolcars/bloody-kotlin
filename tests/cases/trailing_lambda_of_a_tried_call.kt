// A call is tried before a function of a library is called instead of the program's, and to find out which type its arguments are checked
// with. The lambda after the parentheses is for the last parameter there too, not for the one with a default value.
fun repeat(times: Long, p: String = "own", f: (Int) -> Unit) { println("$p $times"); f(0) }
fun <R> with(x: Long, p: String = "own", f: (Long) -> R): R { println("$p $x"); return f(x) }
fun <T> id(x: T) = x

fun pick(x: Long, g: (Int) -> String = { "default" }, f: (String) -> String = { it }) = "Long $x ${g(1)} ${f("s")}"
fun pick(x: String, g: (Int) -> String = { "default" }, f: (String) -> String = { it }) = "String $x ${g(1)} ${f("s")}"
fun number(b: Boolean) = pick(if (b) run({ 6 }) else 7) { s: String -> "$s!" }
fun text(b: Boolean) = pick(if (b) run({ "text" }) else "other") { s: String -> "$s!" }

fun main() {
    repeat(run({ 2 })) { println("i$it") }
    repeat(run({ 3 }), { println("i$it") })
    println(id(with(run({ 4 })) { "r$it" }))
    val r: Any = with(run({ 5 })) { it }
    println(r)
    println("${number(true)} ${number(false)} ${text(true)} ${text(false)}")
}
