// REJECT: 4:14: unresolved reference: y
// There is no `this` here, and kotlinc reports `X` and `y` as well.
fun main() {
    println(Unit<Int>)
    this<X>::y
}
