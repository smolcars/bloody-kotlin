// A parameter named `_` in backticks has a name, but for one of a `catch`. One without backticks has none.
// The type arguments of `Unit` make the compiler read this file with its second parser, and the other one with its first.
fun beside(`_`: Int) {
    val lambda = { `_`: Int -> `_` }
    val function = fun(`_`: Int) = `_`
    val unnamed = { _: Int -> `_` }
    val unnamedToo = fun(_: Int) = `_`
    println("${lambda(2)} ${function(3)} ${unnamed(4)} ${unnamedToo(5)}")
    listOf(6, 7).forEach { `_` -> println(`_`) }
    listOf(8 to 9).forEach { (`_`, b) -> println(`_` + b) }
    listOf(8 to 9).forEach { (_, b) -> println(`_` + b) }
    try { error("thrown") } catch (`_`: Exception) { println(`_`) }
    try { error("thrown") } catch (_: Exception) { println(`_`) }
}

fun alone() {
    val lambda = { `_`: Int -> `_` }
    val function = fun(`_`: Int) = `_`
    println("${lambda(2)} ${function(3)}")
    listOf(6, 7).forEach { `_` -> println(`_`) }
    listOf(8 to 9).forEach { (`_`, b) -> println(`_` + b) }
}

fun main() {
    beside(1)
    alone()
    alsoBeside(1)
    alsoAlone()
    println(Unit<Int>)
}

// FILE: First.kt
fun alsoBeside(`_`: Int) {
    val lambda = { `_`: Int -> `_` }
    val function = fun(`_`: Int) = `_`
    val unnamed = { _: Int -> `_` }
    val unnamedToo = fun(_: Int) = `_`
    println("${lambda(2)} ${function(3)} ${unnamed(4)} ${unnamedToo(5)}")
    listOf(6, 7).forEach { `_` -> println(`_`) }
    listOf(8 to 9).forEach { (`_`, b) -> println(`_` + b) }
    listOf(8 to 9).forEach { (_, b) -> println(`_` + b) }
    try { error("thrown") } catch (`_`: Exception) { println(`_`) }
    try { error("thrown") } catch (_: Exception) { println(`_`) }
}

fun alsoAlone() {
    val lambda = { `_`: Int -> `_` }
    val function = fun(`_`: Int) = `_`
    println("${lambda(2)} ${function(3)}")
    listOf(6, 7).forEach { `_` -> println(`_`) }
    listOf(8 to 9).forEach { (`_`, b) -> println(`_` + b) }
}
