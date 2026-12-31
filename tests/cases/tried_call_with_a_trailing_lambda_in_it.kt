// CASE: argument
fun input(p: String = "", f: () -> String) = f()
fun input(g: () -> String, i: Int = 1) = i
class M { fun take(x: Int, p: String = "", f: () -> Unit) = "member" }
fun go(take: M.(Any, () -> Unit) -> String) = M().take(input { "ok" }) { }
fun main() = println(go { x, _ -> "value $x" })

// CASE: receiver
fun input(p: String = "", f: () -> String) = f()
fun input(g: () -> String, i: Int = 1) = i
class N { fun take(p: String = "", f: () -> Unit) = "member" }
fun receiver(p: String = "", f: () -> String) = f()
fun receiver(g: () -> String, i: Int = 1) = N()
fun go(take: Any.(() -> Unit) -> String) = receiver { "ok" }.take { }
fun main() = println(go { "value" })

// CASE: beside a function of a library
fun input(p: String = "", f: () -> Int) = f()
fun <T> input(g: () -> T, i: Int = 1) = g()
fun repeat(times: Long, p: String = "own", f: (Int) -> Unit) { println("$p $times"); f(0) }
fun main() { repeat(input { 2 }) { println("i$it") } }

// CASE: beside overloads
fun input(p: String = "", f: () -> String) = f()
fun input(g: () -> String, i: Int = 1) = i
fun pick(x: Long, y: Int, g: (Int) -> String = { "default" }, f: (String) -> String = { it }) = "Long"
fun pick(x: Any, y: String, g: (Int) -> String = { "default" }, f: (String) -> String = { it }) = if (x is Int) "Int" else "other"
fun number(b: Boolean) = pick(if (b) run { 6 } else 7, input { "ok" }) { s: String -> "$s!" }
fun main() = println(number(true))

// CASE: in an object
fun input(p: String = "", f: () -> String) = f()
fun input(g: () -> String, i: Int = 1) = i
class M { fun take(x: Int, p: String = "", f: () -> Unit) = "member" }
fun go(take: M.(Any, () -> Unit) -> String) = M().take(object { fun read() = input { "ok" } }.read()) { }
fun main() = println(go { x, _ -> "value $x" })

// CASE: in a backing field
fun input(p: String = "", f: () -> String) = f()
fun input(g: () -> String, i: Int = 1) = i
class M { fun take(x: Int, p: String = "", f: () -> Unit) = "member" }
fun go(take: M.(Any, () -> Unit) -> String) = M().take(object {
    val x: Any
        field = input { "ok" }
    fun read() = x
}.read()) { }
fun main() = println(go { x, _ -> "value $x" })

// CASE: in a backing field, beside overloads
fun input(p: String = "", f: () -> String) = f()
fun input(g: () -> String, i: Int = 1) = i
fun pick(x: Long, y: Int, g: (Int) -> String = { "default" }, f: (String) -> String = { it }) = "Long"
fun pick(x: Any, y: String, g: (Int) -> String = { "default" }, f: (String) -> String = { it }) = if (x is Int) "Int" else "other"
fun number(b: Boolean) = pick(if (b) run({ 6 }) else 7, object {
    val x: Any
        field = input { "ok" }
    fun read() = x
}.read()) { s: String -> "$s!" }
fun main() = println(number(true))

// CASE: in a backing field, beside a function of a library
class N { fun <T> num(x: T) = x }
class Other { fun num(x: Int) = x }
fun input(p: String = "", f: () -> Int) = Other()
fun input(g: () -> Int, i: Int = 1) = N()
fun repeat(times: Long, p: String = "own", f: (Int) -> Unit) { println("$p $times"); f(0) }
fun main() {
    repeat(object {
        val x: Any
            field = input { 2 }
        fun read() = x
    }.read().num(2)) { println("i$it") }
}
