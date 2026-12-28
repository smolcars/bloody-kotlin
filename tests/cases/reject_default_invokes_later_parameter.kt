// REJECT: parameter 'block' is uninitialized here
// A default value can't call a parameter declared after it, also not one that is inlined, and it doesn't call the function of that name instead.
fun block() = 5
inline fun early(x: Int = block.invoke(), block: () -> Int) = x + block()

fun main() {
    println(early { 1 })
}
