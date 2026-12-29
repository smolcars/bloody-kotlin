// A `finally` block that assigns a variable ends the smart casts of its properties, also where a jump runs it.
// REJECT: nullable receiver of type Node?
class Node(val value: Int, val next: Node?)
fun afterCheck(first: Node, other: Node) { var n = first; if (n.next == null) return; try { println("a") } finally { n = other }
    println(n.next.value) }
fun afterCheckInBody(first: Node, other: Node) { var n = first; try { n.next!! } finally { n = other }
    println(n.next.value) }
fun afterBreak(first: Node, other: Node) { var n = first; while (true) { try { n.next!!; break } finally { n = other } }
    println(n.next.value) }
fun afterContinue(first: Node, other: Node, c: Boolean) { var n = first; do { try { n.next!!; continue } finally { n = other } } while (n.next.value > 5) }
fun deeper(first: Node, other: Node) { var n = first; if (n.next?.next == null) return; try { println("d") } finally { n = other }
    println(n.next.next) }
fun someTimes(first: Node, other: Node, c: Boolean) { var n = first; try { n.next!! } finally { if (c) { n = other } }
    println(n.next.value) }
fun inOuterBlock(first: Node, a: Node, b: Node) { var n = first; while (true) { try { try { break } finally { n = a; n.next!! } } finally { n = b } }
    println(n.next.value) }
fun main() {}
