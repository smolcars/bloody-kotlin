// REJECT: y(Ljava/lang/String;)
// The overload without the value class has the name that @JvmExposeBoxed gives.
@file:OptIn(ExperimentalStdlibApi::class)

@JvmInline
value class V(val s: String)

class A {
    fun y(a: String) = "plain $a"
    @JvmExposeBoxed("y") @JvmOverloads fun f(a: String, v: V = V("d")): String = "$a $v"
}
