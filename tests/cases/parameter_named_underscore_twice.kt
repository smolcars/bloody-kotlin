// REJECT: conflicting declarations
// Two parameters named `_` in backticks have the same name.
fun main() {
    println(Unit<Int>)
    println({ `_`: Int, `_`: Int -> 1 }(2, 3))
}
