class Node(val next: Node?, val any: Any = 1, val gen: List<String>? = null)
class Box<T>(val value: T?, val item: T)
fun a(n: Node): String { if (n.next == null) return "null"; var c = n.next; val d = c.next; c = null; return "$c $d" }
fun b(n: Node): Int { if (n.any is String) { var s = n.any; val l = s.length; s = 5; return l + s.hashCode() }; return -1 }
fun c(n: Node): Int { if (n.next != null) { val s = n.next; return if (s.next == null) 1 else 2 }; return -1 }
fun d(n: Box<String>): String { if (n.value == null) return "null"; var s = n.value; val l = s.length; s = null; return "$s $l" }
fun <T> e(n: Box<T>): String { if (n.value == null) return "null"; var s = n.value; s = null; return "$s" }
fun f(n: Node): Int { if (n.gen == null) return 0; var s = n.gen; val z = s.size; s = null; return z }
class Own(val q: Node?) { fun g(): Int { if (q == null) return 0; var s = q; val r = if (s.next == null) 1 else 2; s = null; return r }
  fun h(): Any? { if (this.q == null) return 0; var s = this.q; s = null; return s }
  fun i(): Int { if (q != null) { val l = listOf(q); return l[0].hashCode() }; return 0 }
  val copy = if (q != null) q else Node(null) }
fun main() {
  println(a(Node(Node(null)))); println(b(Node(null, "abc"))); println(c(Node(Node(null)))); println(d(Box("abc", ""))); println(e(Box(1, 2))); println(f(Node(null, 1, listOf("a"))))
  println(Sub(3).f() + Sub(4).g() + j() + k(Node(Node(null))) + l(Node(Node(Node(null)))))
  println(Own(Node(null)).g()); println(Own(Node(null)).h())
}
sealed class S { fun f(): String { if (this is Sub) { var c = this; val k = c.sub; c = Other(); return "$k ${c is Other}" }; return "no" }
  fun g(): String { if (this is Sub) { var c = this@S; val k = c.sub; c = Other(); return "$k ${c is Other}" }; return "no" } }
class Sub(val sub: Int) : S()
class Other : S()
val topNode: Node? = Node(null)
fun j(): Any? { if (topNode == null) return 1; var c = topNode; c = null; return c }
fun k(n: Node): Any? { var c = n.next ?: return 5; c = Node(null); return c.next }
fun l(n: Node): Int { var cur = n.next; while (cur != null) { var step = cur.next; if (step == null) break; cur = step }; return if (cur == null) 0 else 1 }
