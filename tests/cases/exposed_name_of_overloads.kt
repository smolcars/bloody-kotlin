// The name that @JvmExposeBoxed gives is that of the overloads without a value
// class too, which don't clash with the function's own name then.
@file:OptIn(ExperimentalStdlibApi::class, kotlin.ExperimentalVersionOverloading::class)

@JvmInline
value class V(val s: String)

class A {
    fun f(a: String) = "plain $a"
    @JvmExposeBoxed("y") @JvmOverloads fun f(a: String, v: V = V("d")): String = "$a $v"
    fun g(a: String) = "plain $a"
    @JvmExposeBoxed("z") fun g(a: String, @IntroducedAt("2") v: V = V("d")): String = "$a $v"
}

fun main() {
    println(A().f("a") + A().f("b", V("c")) + A().g("a") + A().g("b", V("c")))
    A::class.java.declaredMethods.filter { !it.isSynthetic }
        .map { "${it.name}(${it.parameterTypes.joinToString { it.simpleName }})" }.sorted().forEach { println(it) }
}
