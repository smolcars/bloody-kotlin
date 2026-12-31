// A member comes before a function value of its name, also if a lambda after the parentheses is for its last parameter and
// those before have default values. In the parentheses the lambda is for the first one, which can't take it.
class Log { fun show(p: String = "member", f: () -> String) = p + f() }
fun omitted(show: Log.(() -> String) -> String) = Log().show { "!" }
fun explicit(show: Log.(String, () -> String) -> String) = Log().show("given") { "!" } + Log().show("given", { "?" })
fun named(show: Log.(() -> String) -> String) = Log().show(f = { "!" })
fun implicit(show: Log.(() -> String) -> String) = with(Log()) { show { "!" } }
fun safe(log: Log?, show: Log.(() -> String) -> String) = log?.show { "!" }
fun nested(show: Log.(() -> String) -> String) = Log().show { Log().show { "!" } }

class Many { fun show(vararg p: Int, f: () -> String) = "member ${p.size}" + f() }
class Grid { operator fun set(i: Int, j: Int = 7, v: String) = println("member $i $j $v") }
fun vararg(show: Many.(Int, () -> String) -> String) = Many().show(1) { "!" }
fun indexed(set: Grid.(Int, String) -> Unit) { Grid()[1] = "x" }

fun parenthesized(show: Log.(() -> String) -> String) = Log().show({ "!" })
fun otherLambda(show: Log.((Int) -> String) -> String) = Log().show { i: Int -> "!$i" }

class Strict { fun show(p: String, f: () -> String) = p + f() }
class First { fun show(f: () -> String, p: String = "member") = p + f() }
fun missing(show: Strict.(() -> String) -> String) = Strict().show { "!" }
fun first(show: First.(() -> String) -> String) = First().show { "!" }

fun main() {
    println("${omitted { "value" }} ${explicit { _, _ -> "value" }} ${named { "value" }} ${implicit { "value" }}")
    println("${safe(Log()) { "value" }} ${safe(null) { "value" }} ${nested { "value" }} ${vararg { _, _ -> "value" }}")
    indexed { i, v -> println("value $i $v") }
    println("${parenthesized { "value" + it() }} ${otherLambda { "value" + it(1) }} ${missing { "value" + it() }} ${first { "value" + it() }}")
}
