// A cast of a property to the type parameter of its own class is a smart cast, though the property is declared with that type.
class Var<T>(val value: T) {
    fun of(o: Var<*>): T { o.value as T; return o.value }
    fun onBoth(o: Var<*>, b: Boolean): T { if (b) { o.value as T } else { o.value as T }; return o.value }
    fun afterFinally(o: Var<*>): T { try { println("t") } finally { o.value as T }; return o.value }
}

class Node<T>(val value: T, val next: Node<T>?) {
    fun of(o: Node<*>): Node<T>? { o.next as Node<T>?; return o.next }
    fun moved(first: Node<*>, other: Node<*>): Node<T>? {
        var o = first
        o.next as Node<T>?
        o = other
        o.next as Node<T>?
        return o.next
    }
}

fun main() {
    println(Var("a").of(Var("b")))
    println(Var("a").onBoth(Var("c"), true))
    println(Var("a").afterFinally(Var("d")))
    println(Node(1, null).of(Node(2, Node(3, null)))?.value)
    println(Node(1, null).moved(Node(2, null), Node(2, Node(4, null)))?.value)
}
