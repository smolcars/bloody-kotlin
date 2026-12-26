// REJECT: cannot infer type for type parameter 'T'
// The other operand doesn't say which type of number a call is.

fun <T> open(): T = TODO()

fun main() {
    println(1L + open())
}
