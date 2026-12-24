class Owner {
    inner class Node<T> { fun echo(t: T) = t }
}
typealias Nested<T> = Owner.Node<T>
fun main() {
    with(Owner()) {
        Nested<Int>()
    }
}
