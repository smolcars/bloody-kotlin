// MESSAGES:
// Each name of a destructuring declaration calls a component, `_` too.
package p

@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
annotation class Fresh

@Fresh class New
@Fresh data class Two(val a: New, val b: New)
class Parts { @Fresh operator fun component1() = 1; @Fresh operator fun component2() = 2 }

fun values(t: Two, p: Parts) { val (x, y) = t; val (v, w) = p; println("$x $y $v $w") }
fun skipped(p: Parts) { val (_, y) = p; println(y) }
fun loops(ts: List<Two>, ps: List<Parts>) { for ((x, y) in ts) println("$x $y"); for ((x, y) in ps) println(x + y) }
fun taken(use: (Two) -> Unit) {}
fun lambdas() { taken { (x, y) -> println("$x $y") }; taken { (_, y) -> println(y) } }
fun entries(m: Map<String, UIntArray>) { for ((k, v) in m) println("$k $v") }
