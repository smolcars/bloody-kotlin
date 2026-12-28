// CASE: an unresolved class literal
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f() {
    Kek::class
    String::class
}
// CASE: projections of a typealias's arguments on a class literal's left side
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class UpperBoundOutIn<out A, in T : A>
typealias UB<A, T> = UpperBoundOutIn<A, T>
fun f() {
    val a = UB<in Int, in Long>::class
    val b = UB<out Int, out Long>::class
    val c = UB<in Int, out Long>::class
    val x: UB<out Number, in Long>? = null
}
// CASE: a cast to a type with an argument that doesn't resolve
// NAMES:
// ONLY OURS: Main.kt:5:7: warning: USELESS_CAST
class Box<T>
fun f(z: Any) {
    z as Box<List<Int>>
    z as Box<List<Foo>>
    z as Box<List<Int>>
}
// CASE: no warning of a class used as a value, an error
// NAMES:
// ONLY JETBRAINS: Main.kt:4:15: warning: USELESS_ELVIS
class A
fun f() {
    A!!
    val x = A ?: 1
}
// CASE: redundant projection
// NAMES:
class GO<out T>
class GI<in T>
class G<T>
typealias TL<T> = List<T>
fun f1(a: List<out String>) {}
fun f2(b: GO<out Int>) {}
fun f3(c: GI<in Int>) {}
fun f4(d: G<out Int>) {}
fun f5(e: TL<out Int>) {}
fun f6(g: MutableList<out Int>) {}
// CASE: platform class mapped to kotlin
// NAMES:
import java.lang.Integer
fun f1(x: java.lang.Integer) {}
fun f2(x: Integer) {}
fun f3(x: List<Int>, y: Comparable<Int>, z: Any) {}
fun f4(x: java.util.List<Int>) {}
fun f5() = java.lang.Object()
fun f6() = Any()
val v = java.lang.String::class
fun f7(x: Any) = x is java.lang.Number
// CASE: platform class mapped to kotlin: kotlin.jvm.functions
// NAMES:
import kotlin.jvm.functions.Function0
import kotlin.jvm.functions.Function2 as F2
class Mine : Function0<Int> { override fun invoke() = 1 }
class Mine2 : F2<Int, Int, Int> { override fun invoke(p1: Int, p2: Int) = 1 }
fun f1(f: Function0<Int>, g: kotlin.jvm.functions.Function1<Int, Int>) {}
fun f2(h: Function1<Int, Int>, i: kotlin.Function1<Int, Int>, j: (Int) -> Int) {}
// CASE: java class itself cast and compared as the kotlin class
// NAMES:
@file:Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
fun f(s: String, cs: CharSequence, jcs: java.lang.CharSequence, l: List<Int>, jl: java.util.List<Int>) {
    s as java.lang.CharSequence
    cs as java.lang.CharSequence
    jcs as String
    jcs as CharSequence
    l as java.util.List<Int>
    jl as MutableList<Int>
    if ("a" == jcs) {}
    if (jl == l) {}
    jcs as Int
}
// CASE: subclass of a java class itself cast as the kotlin class
// NAMES:
@file:Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
abstract class JSub : java.lang.CharSequence
abstract class Sub : CharSequence
fun f(js: JSub, s: Sub) {
    js as CharSequence
    s as java.lang.CharSequence
    js as Sub
}
// CASE: published properties, and the components of data classes, in public inline functions
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
data class D(@property:PublishedApi internal val x: Int, val y: Int)
data class F(@PublishedApi internal val w: Int)
inline fun use(data: D, f: F) {
    data.x + f.w
    val (c1, c2) = data
    val (_, c3) = data
    val (c4) = f
    for ((c5) in listOf(f)) {}
    c1 + c2 + c3 + c4
}
internal inline fun use2(f: F) = f.let { (w) -> w }
