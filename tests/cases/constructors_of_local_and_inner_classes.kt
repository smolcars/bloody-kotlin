// CASE: local class named like a library's
class List<T>(val value: T, val next: List<T>? = null)
fun <T> List<T>.change(transform: (T) -> T) = List<T>(transform(value), null)
fun main() { check(List(1).change { it + 1 }.value == 2) }
// CASE: alias of an inner class
class Owner {
    inner class Node<T> { fun echo(t: T) = t }
}
typealias Nested<T> = Owner.Node<T>
fun main() {
    with(Owner()) {
        Nested<Int>()
    }
}
