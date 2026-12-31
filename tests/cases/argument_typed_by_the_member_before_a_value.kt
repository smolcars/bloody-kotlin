// Whether a member takes a call before a function value of its name is tried with its arguments, whose lambdas come after default values here.
fun <T> make(p: String = "p", f: () -> T) = f()
class Box<T>(val item: T)
fun <T> box(p: String = "p", f: () -> T) = Box(f())
fun text(p: String = "p", f: () -> String) = p + f()

class OfLong { fun take(x: Long) = "member $x"; operator fun get(x: Long) = "member $x" }
class OfBox { fun take(x: Box<Any>) = "member ${x.item}" }
class OfComparable { fun take(x: Comparable<Long>) = "member $x" }
fun default(take: OfLong.(Any) -> String) = OfLong().take(make { 1 })
fun branches(take: OfLong.(Any) -> String) = OfLong().take(if (text { "a" } == "pa") 5 else 6)
fun implicit(take: OfLong.(Any) -> String) = with(OfLong()) { take(make { 7 }) }
fun indexed(get: OfLong.(Any) -> String) = OfLong()[make { 8 }]
fun boxed(take: OfBox.(Any) -> String) = OfBox().take(box { "a" })
fun constructed(take: OfBox.(Any) -> String) = OfBox().take(Box(text { "b" }))
fun comparable(take: OfComparable.(Any) -> String) = OfComparable().take(make { 9 })

// The argument calls the member too.
class Echo { fun take(x: Long) = x }
fun again(take: Echo.(Any) -> String) = Echo().take(make { Echo().take(1); 2 })

// The type of the argument tells whether the member takes it.
class OfInt { fun take(x: Int) = "member $x" }
class OfText { fun take(x: String) = "member $x" }
fun argument(take: OfText.(String) -> String) = OfText().take(text { "!" })

// A safe call of a function that returns `Unit` can be null.
class OfUnit { fun take(x: Unit) = "member $x" }
fun safe(s: String?, take: OfUnit.(Any?) -> String) = OfUnit().take(s?.let { print(it) })

// A lambda that a lambda gives has no type before the member is chosen. What else the lambda gives has.
fun returned(b: Boolean, take: OfInt.(Any) -> String) = OfInt().take(run { if (b) return@run "h"; { 1 } })
fun mixed(b: Boolean, take: OfText.(Any) -> String) = OfText().take(run { if (b) { { 1 } } else "i" })

fun main() {
    println("${default { "value" }} ${branches { "value" }} ${implicit { "value" }} ${indexed { "value" }}")
    println("${boxed { "value" }} ${constructed { "value" }} ${comparable { "value" }} ${again { "value" }}")
    println("${argument { "value $it" }} ${returned(true) { "value $it" }} ${mixed(false) { "value $it" }}")
    println("${safe("g") { "value $it" }} ${safe(null) { "value $it" }}")
}
