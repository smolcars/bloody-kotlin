// REJECT: cannot infer type for type parameter 'T'
// Every overload of `plus` takes the operand, so nothing says what its T is.

fun <T> none(): T? = null

fun main() {
    println(7L + none()!!)
}
