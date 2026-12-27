// An overload of a function with a boxed form has one method of the exposed name, unless it still
// takes or returns a value class.
@file:OptIn(ExperimentalStdlibApi::class)
@JvmInline value class V(val s: String)
class A {
    @JvmExposeBoxed("y1") @JvmName("x1") @JvmOverloads fun f1(a: String, v: V = V("d")): String = "$a$v"
    @JvmExposeBoxed @JvmName("x2") @JvmOverloads fun f2(a: String, v: V = V("d")): String = "$a$v"
    @JvmExposeBoxed("y3") @JvmOverloads internal fun f3(a: String, v: V = V("d")): String = "$a$v"
    @JvmExposeBoxed @JvmOverloads internal fun f4(a: String, v: V = V("d")): String = "$a$v"
    @JvmExposeBoxed("y5") @JvmOverloads fun f5(a: String, v: V = V("d"), n: Int = 1, w: V = V("w")): String = "$a$v$n$w"
    @JvmExposeBoxed("y6") @JvmOverloads fun f6(a: String, v: V? = null, n: Int = 1): V? = v
    @JvmExposeBoxed("y7") @JvmOverloads fun V.f7(a: String = "", n: Int = 1): String = "$s$a$n"
}
@JvmExposeBoxed class B {
    @JvmOverloads fun f1(a: String, v: V = V("d")): String = "$a$v"
    @JvmOverloads fun f2(v: V = V("d"), n: Int = 1): String = "$v$n"
    @JvmOverloads fun f3(n: Int = 1): String = "$n"
}
class C { companion object {
    @JvmStatic @JvmExposeBoxed("z") @JvmOverloads fun f(a: String, v: V = V("d")): String = "$a$v"
    @JvmStatic @JvmExposeBoxed @JvmOverloads fun g(a: String, v: V = V("d")): String = "$a$v"
} }
object O {
    @JvmStatic @JvmExposeBoxed("z") @JvmOverloads fun f(a: String, v: V = V("d")): String = "$a$v"
    @JvmStatic @JvmExposeBoxed @JvmOverloads fun g(a: String, v: V = V("d")): String = "$a$v"
}
class D @JvmExposeBoxed @JvmOverloads constructor(val a: String = "", val v: V = V("d"))
@JvmExposeBoxed("t1") @JvmOverloads fun top(a: String, v: V = V("d")): String = "$a$v"
fun dump(n: String) {
    println("=== $n")
    try {
        for (m in Class.forName(n).declaredMethods.filter { it.name != "main" && !it.name.startsWith("dump") && !it.isSynthetic }.map { "${it.modifiers} ${it.name}(${it.parameterTypes.joinToString { it.simpleName }})${it.returnType.simpleName}" }.sorted()) println("  $m")
        for (m in Class.forName(n).declaredConstructors.map { "${it.modifiers} (${it.parameterTypes.joinToString { it.simpleName }})" }.sorted()) println("  $m")
    } catch (e: Throwable) { println("  ERR: ${e.javaClass.simpleName}: ${e.message}") }
}
fun main() {
    for (n in listOf("A", "B", "C", "C\$Companion", "O", "D", "MainKt")) dump(n)
    println(A().f1("a") + B().f1("b") + C.f("c") + O.g("d") + top("e"))
    println(J.calls())
}
// FILE: J.java
public class J {
    public static String calls() {
        A a = new A();
        return a.x1("a") + a.y3("b") + a.y5("c") + new B().f1("d") + C.z("e") + O.g("f") + MainKt.t1("g");
    }
}
