// CASE: is checks after an erroneous bare type
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo(a: Any) {
    when (a) {
        is Map -> {}
        is Map<out Any?, Any?> -> {}
        is Map<*, *> -> {}
        is List<*> -> {}
        is List<*> -> {}
        else -> {}
    }
}
// CASE: is Any? of a dynamic subject
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun subject(): dynamic = null
val n = when (subject()) { is Any? -> "" }
val a = when (subject()) { is Any -> ""; else -> "" }
// CASE: an object named through its class or package is an unused expression
// NAMES:
package a.b
class A { object O { val p = 1 }; companion object { val q = 2 } }
object Obj { val r = 3 }
fun f() {
    A.O
    A.Companion
    a.b.Obj
    String.Companion
    A.O.p
    A.q
    Obj.r
}
// CASE: after a smart cast
// NAMES:
fun f(n: String?) {
    if (n != null) n!!.length
}
// CASE: checks and casts of a type with a placeholder argument
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class Foo<K>
fun f() {
    val o = object : Foo<_>() {}
    val p = object : _ {}
    if (o is _) {}
    if (o is Foo<_>) {}
    p as _
    p as Foo<_>
}
// CASE: unreachable nothing operands
// NAMES: -Wextra
fun use(a: Any?) {}

fun h1(x: Nothing) {
    x == 2
}

fun h2() {
    TODO() == 2
}

fun h3(x: Nothing) {
    if (x == 2) use(1) else use(2)
}

fun h4(x: Nothing) {
    if (use(x) == Unit) use(1)
}

fun h5(x: Nothing) {
    if (x) use(1)
}

fun h7(x: Nothing) {
    when (x == 2) { true -> use(1); else -> use(2) }
}

fun h8(x: Nothing) {
    while (x == 2) { use(1) }
}

fun h10(x: Nothing): Boolean = 2 != x
// CASE: unreachable nothing operands, 2
// NAMES: -Wextra
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun use(a: Any?) {}

fun k1(b: Boolean): Int {
    val value = if (b) XYZ else return 0
    if (value != 2) {
        use(value)
    }
    return value
}

fun k2(): Int {
    val value = try {
        XYZ
    } catch (e: Exception) {
        return 0
    }
    when (value == 2) {
        true -> use(1)
        else -> use(2)
    }
    return 1
}
