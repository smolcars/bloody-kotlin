// The overload of an older version takes its name from its own parameters.
@file:OptIn(ExperimentalVersionOverloading::class)
@JvmInline value class V(val s: String)
class C { fun f(a: String, @IntroducedAt("2") v: V = V("x")) = a + v; fun g(v: V, @IntroducedAt("2") a: Int = 1) = "$v$a"; fun h(a: Int, @IntroducedAt("2") v: V = V("x"), @IntroducedAt("3") n: Int = 1) = "$a$v$n" }
fun top(a: String, @IntroducedAt("2") v: V = V("x")) = a + v
fun main() { for (c in listOf(C::class.java, Class.forName("MainKt"))) c.declaredMethods.map { it.name + it.parameterTypes.map { it.simpleName } }.sorted().forEach(::println) }
