// REJECT: platform declaration clash: the following declarations have the same JVM signature (top(Ljava/lang/String;)Ljava/lang/String;)
// The overload without t has no value class: it is a plain top(String), as the other function.
@JvmInline value class V(val s: String)
fun top(a: String) = "plain$a"
@JvmOverloads fun top(a: String, t: V = V("x")) = "over$a$t"
fun main() = println(top("a") + top("a", V("b")))
