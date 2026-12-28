// After a `finally` block a property has the smart casts of the other blocks, unless the block assigns the variable that it is read through. Then it has those of the block, also where a jump runs it.
class Node<T>(val value: T, val next: Node<T>?)
fun f(first: Node<Int>) {
    var n = first
    if (n.next != null) {
        try { n = n.next; n.next!! } finally { println("f") }
        println(n.next.value + 1)
    }
}
fun g(first: Node<*>) {
    var n = first
    if (n.next != null) {
        try { n = n.next; n.next as Node<String> } finally { println("g") }
        println(n.next.value.length)
    }
}
fun afterFinally(first: Node<Int>, other: Node<Int>) { var n = first; try { println("a") } finally { n = other; n.next!! }; println(n.next.value) }
fun afterBreak(first: Node<Int>, other: Node<Int>) { var n = first; while (true) { try { n.next!!; break } finally { println(n.next?.value) } }; println(n.next.value) }
fun afterOther(first: Node<Int>, other: Node<Int>) { var n = first; var m = first; if (n.next == null) return; try { println("b") } finally { m = other }; println(n.next.value + m.value) }
fun afterBreakAndMove(first: Node<Int>, other: Node<Int>) { var n = first; while (true) { try { break } finally { n = other; n.next!! } }; println(n.next.value) }
class A { fun a() = "a" }
fun afterBreakAndAssignment(x: Any) { var v = x; while (true) { try { break } finally { v = A() } }; println(v.a()) }
fun main() {
    f(Node(1, Node(2, Node(3, null))))
    g(Node("a", Node("b", Node("abc", null))))
    val l = Node(1, Node(2, Node(3, null)))
    afterFinally(l, Node(4, Node(5, null))); afterBreak(l, l); afterOther(l, Node(7, null))
    afterBreakAndMove(Node(1, null), Node(4, Node(5, null))); afterBreakAndAssignment(1)
}
