// Inside an inline function, an unnamed `_` doesn't hide the parameter that is named `_` in backticks.
inline fun invoked(`_`: () -> Int) {
    try { error("thrown") } catch (`_`: Exception) { println(`_`.invoke()) }
    try { error("thrown") } catch (_: Exception) { println(`_`.invoke()) }
    listOf(1).forEach { _ -> println(`_`.invoke()) }
    listOf(1 to 2).forEach { (_, b) -> println(`_`.invoke() + b) }
    for (_ in 1..2) println(`_`.invoke())
    for ((_, b) in listOf(1 to 2)) println(`_`.invoke() + b)
    val (_, b) = 1 to 2
    println(`_`.invoke() + b)
    val _ = `_`.invoke()
    println(`_`.invoke())
}

inline fun hidden(`_`: () -> Int) {
    println(`_`.invoke())
    listOf({ 7 }).forEach { `_` -> println(`_`.invoke()) }
    for (`_` in listOf({ 8 })) println(`_`.invoke())
    for ((`_`, b) in listOf({ 9 } to 1)) println(`_`.invoke() + b)
}

fun main() {
    invoked { 5 }
    hidden { 6 }
}
