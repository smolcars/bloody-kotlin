// MESSAGES:
// The bounds in the warning come in the order in which the inference learns of them. The V of a
// map's `getValue` is exact, so it is known before the expected type.

import kotlin.reflect.KProperty

fun <T> make(): T = TODO()
class Foo<out T>(val v: T)
operator fun <T, S : T> Foo<T>.getValue(t: Any?, p: KProperty<*>): S = @Suppress("UNCHECKED_CAST") (v as S)

class Expression<M>(val x: M)
fun <T : Comparable<T>, S : T?> Expression<in S>.greater(other: T) {}

fun main() {
    val map: Map<String, Int> = mapOf("d" to 42)
    val foo: Foo<Int> = Foo(42)
    val a: String = map.getValue(null, make())
    val b: String by map
    val c: String = foo.getValue(null, make())
    val d: String by foo
    Expression(1L).greater("0")
}
