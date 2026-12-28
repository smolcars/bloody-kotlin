// After an assignment to `n`, `n.next` has its declared type again, for the type arguments of `n`: a `Node<String>?`, not a `Node<T>?`.
class Node<T>(val value: T, val next: Node<T>?)
fun afterStep(first: Node<String>?) { var n = first; while (n?.next != null) { n = n?.next; println(n?.next?.value?.length) } }
fun afterCheckedStep(first: Node<String>) { var n = first; if (n.next != null) { n = n.next; println(n.next?.value?.length); println(n.value.length) } }
fun ofProjection(first: Node<out CharSequence>?) { var n = first; if (n?.next?.next != null) { n = n?.next; println(n?.next?.value?.length); println(n?.next?.next?.value?.length) } }
class Var<T>(var value: T)
fun ofNullableArgument(first: Var<String?>) { var n = first; if (n.value != null) { n = Var("abc"); println(n.value?.length) } }
fun afterIf(first: Node<String>, c: Boolean) { var n = first; if (n.next != null) { if (c) n = n.next; println(n.next?.value?.length) } }
fun afterLoop(first: Node<String>, c: Boolean) { var n = first; if (n.next != null) { while (c && n.next != null) { n = n.next }; println(n.next?.value?.length) } }
fun afterTry(first: Node<String>, c: Boolean) { var n = first; if (n.next != null) { try { n = n.next; if (c) error("x") } catch (e: Exception) { println(n.next?.value?.length) }; println(n.next?.value?.length) } }
fun afterAnotherCheck(first: Node<String>, c: Boolean) { var n = first; val m = n.next; if (n.next != null && c) { n = Node("abcd", m); if (n.next != null) println(n.next.value.length) }; println(n.next?.value?.length) }
fun ofAny(first: Any) { var n = first; if (n is Node<*> && n.next != null) { n = Node(1, Node(2, null)); println(n.next?.value?.plus(1)) } }
fun afterWhen(first: Node<String>, c: Boolean) { var n = first; when { c -> { if (n.next == null) return; n = n.next }; n.next == null -> return; else -> println(n.next.value.length) }; println(n.next?.value?.length) }
fun afterLambda(first: Node<String>) { var n = first; if (n.next != null) { val r = { n = Node("q", null) }; r(); println(n.next?.value?.length) } }
fun afterBothBranches(first: Node<String>) { var n = first; if (n.next != null) { if (n.value == "a") { n = Node("q", null) } else { n = Node("r", null) }; println(n.next?.value?.length) } }
fun afterOr(n: Node<String>, c: Boolean) { val x = c || n.next!!.value == "bb"; println(x); println(n.next?.value?.length) }
fun afterAssigningOperand(first: Node<String>, c: Boolean) { var n = first; if (n.next != null) { val x = c && run { n = Node("q", null); true }; println(x); println(n.next?.value?.length) } }
fun afterElvis(n: Node<String>, s: String?) { val x = s ?: n.next!!.value; println(x); println(n.next?.value?.length) }
fun afterFinally(n: Node<String>) { try { n.next!! } finally { println(n.next?.value?.length) }; println(n.next.value.length) }
fun main() {
    val l = Node("a", Node("bb", Node("ccc", null)))
    afterStep(l); afterCheckedStep(l); ofProjection(l); ofNullableArgument(Var("a"))
    for (c in listOf(true, false)) { afterIf(l, c); afterLoop(Node("a", Node("b", null)), c); afterTry(l, c); afterAnotherCheck(l, c); afterWhen(l, c) }; ofAny(Node("a", Node("b", null))); afterLambda(l); afterBothBranches(l)
    for (c in listOf(true, false)) { afterOr(l, c); afterAssigningOperand(l, c) }; afterElvis(l, null); afterElvis(l, "s"); afterFinally(l)
}
