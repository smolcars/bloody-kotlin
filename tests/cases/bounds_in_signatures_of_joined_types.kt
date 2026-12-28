// What a function with a bound gives for two unrelated values has the bound in the signature.

import java.lang.reflect.Modifier

open class Base
interface Named
class A : Base(), Named
class B : Base(), Named
fun <T : Base> base(a: T, b: T): T = b
fun <T : CharSequence> chars(a: T, b: T): T = b
fun <T> any(a: T, b: T): T = b

val bases = base(A(), B())
val texts = chars(StringBuilder("f"), StringBuffer("g"))
val others = any(StringBuilder("f"), StringBuffer("g"))
fun more(c: Boolean) = base(if (c) A() else B(), B())

fun main() {
    for (m in Class.forName("MainKt").declaredMethods.filter { it.name in listOf("getBases", "getTexts", "getOthers", "more") }.sortedBy { it.name }) {
        println("${m.name} ${m.returnType.simpleName} ${Modifier.isPublic(m.modifiers)}")
    }
}
