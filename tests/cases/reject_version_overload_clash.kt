// REJECT: platform declaration clash: the following declarations have the same JVM signature (top(Ljava/lang/String;)Ljava/lang/String;)
// So does the overload of an older version.
@file:OptIn(ExperimentalVersionOverloading::class)
@JvmInline value class V(val s: String)
fun top(a: String) = "plain$a"
fun top(a: String, @IntroducedAt("2") t: V = V("x")) = "over$a$t"
fun main() = println(top("a") + top("a", V("b")))
