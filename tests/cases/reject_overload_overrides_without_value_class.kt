// REJECT: accidental override: the following declarations have the same JVM signature (f(Ljava/lang/String;)Ljava/lang/String;)
// The overload without t has no value class: it would override B's f(String).
@JvmInline value class V(val s: String)
open class B { open fun f(a: String) = "B$a" }
class C : B() { @JvmOverloads fun f(a: String, t: V = V("x")) = "over$a$t" }
fun main() = println(C().f("a") + C().f("a", V("b")))
