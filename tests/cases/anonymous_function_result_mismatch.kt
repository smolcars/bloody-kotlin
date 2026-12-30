// An anonymous function with the wrong return type passed to a variable or property call is rejected.
// REJECT: argument type mismatch
val topK: ((Int) -> Int) -> Int = { f -> f(1) }
class Box(val k: ((Int) -> Int) -> Int)
fun test() {
    val localK: ((Int) -> Int) -> Int = { f -> f(1) }
    localK(fun(i: Int): String = "")
    topK(fun(i: Int): String = "")
    Box { it(1) }.k(fun(i: Int): String = "")
}
