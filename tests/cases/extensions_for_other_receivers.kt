// CASE: one extension of another receiver
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY OURS: Main.kt:19:7: UNSAFE_CALL
// ONLY JETBRAINS: Main.kt:19:6: UNSAFE_CALL
// ONLY JETBRAINS: Main.kt:15:15: UNRESOLVED_REFERENCE
import lib.imported
import lib.star.*
fun String.f() = 1
val String.p get() = 1
fun <A, B> String.two(a: A) = 1
fun <R> List<R>.items(): R = first()
fun <T : CharSequence> T.bounded() = this
fun <T : Any> T.present() = this
fun <T> T.any() = this
fun a(x: Int, n: Int?, y: Any) {
    x.f()
    x.p
    x.two(1)
    x.two<Int, Int>(1)
    x.items().foo
    x.bounded()
    n.f()
    n?.f()
    n.present()
    y.imported()
    y.starred()
    y.starredValue
    x.f
    x.p()
    x.f() + 1
    x.p.toString()
    x.missing()
}
// FILE: lib/Lib.kt
package lib
fun String.imported() = 1
// FILE: lib/star/Star.kt
package lib.star
fun String.starred() = 1
val String.starredValue get() = 1

// CASE: several extensions of other receivers
// NAMES:
fun String.f() = 1
fun Long.f() = 1
val String.p get() = 1
val Long.p get() = 1
@Deprecated("", level = DeprecationLevel.HIDDEN) fun Double.h() = 1
fun Float.h() = 1
private fun a(x: Int) {
    x.f()
    x.p
    x.h()
    fun Boolean.f() = 1
    x.f()
}

// CASE: implicit receivers
// NAMES:
// ONLY OURS: Main.kt:23:9: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:12:11: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:12:11: UNRESOLVED_REFERENCE_WRONG_RECEIVER
fun String.f() = 1
val String.p get() = 1
class D
class M {
    fun D.member() = 1
    val D.value get() = 1
    fun D.both() = 1
    fun use() {
        f()
        p
        1.member()
        1.value
        member()
        value
        both()
    }
}
fun M.both() = 1
fun D.both() = 1
fun a() {
    f()
    p
    with(1) {
        f()
        p
    }
    with(M()) {
        member()
        value
        value()
        1.member()
        both()
    }
}

// CASE: values that are called
// NAMES:
// ONLY OURS: Main.kt:7:5: NONE_APPLICABLE
// ONLY OURS: Main.kt:6:5: NONE_APPLICABLE
// ONLY OURS: Main.kt:5:5: NONE_APPLICABLE
// ONLY JETBRAINS: Main.kt:7:5: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:6:5: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:5:5: UNRESOLVED_REFERENCE_WRONG_RECEIVER
operator fun String.invoke() = 1
operator fun <T> Long.invoke(t: T) = 1
val x = 1
fun a(f: Boolean) {
    x()
    f(1)
    8 { }
}

// CASE: one invoke
// NAMES:
// ONLY OURS: Main.kt:7:6: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY OURS: Main.kt:7:6: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:6:5: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY OURS: Main.kt:6:5: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:7:5: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:7:5: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:6:5: NONE_APPLICABLE
operator fun <T> String.invoke(t: T) = 1
val x = 1
fun a() {
    x(1)
    x<Int>(1)
    8 { }
    (x)(1)
}

// CASE: intersections and type parameters
// NAMES:
// ONLY OURS: Main.kt:25:7: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:25:7: NONE_APPLICABLE
interface A
interface B
class C1 : A, B
class C2 : A, B
class Box<T>(val x: T)
fun String.own() = 1
fun a(b: Boolean, c: Box<*>, d: Box<out Number>) {
    val z = if (b) "" else 1
    z.count()
    z.length
    z.indices
    z.own()
    z + 1
    val w = if (b) C1() else C2()
    w.own()
    w.first()
    c.x.own()
    c.x.trim()
    d.x.own()
    d.x.count()
}
fun <T> b(t: T) {
    t.own()
    t.count()
    t.indices
    t + 1
    t.trim()
    t?.trim()
}

// CASE: receivers out of the bounds
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY OURS: Main.kt:25:30: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:25:21: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:25:21: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY OURS: Main.kt:24:7: NONE_APPLICABLE
// ONLY OURS: Main.kt:23:15: NONE_APPLICABLE
// ONLY OURS: Main.kt:20:13: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:18:10: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:13:9: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:25:21: NONE_APPLICABLE
// ONLY JETBRAINS: Main.kt:24:7: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:24:7: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:23:15: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:23:15: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:17:7: UNRESOLVED_REFERENCE_WRONG_RECEIVER
import java.util.Optional
open class A
fun <T : A> T.c() = 1
fun <T : A> T.d(x: Int) = 1
fun <T : Any> List<T>.present() = 1
fun <T : Any> Array<T?>.values() = 1
class Foo<T>
fun <T : Any> Foo<T>.boo() = 1
fun <T : Comparable<T>> List<T>.top(): T = first()
fun <K, V : K> Map<K, V>.same(k: K): V = getValue(k)
fun a(o: Optional<Any?>, n: List<Int?>, r: Array<out Int?>, f: Foo<out Number?>, l: List<Any>, m: Map<Int, String>) {
    1.c()
    1.d("")
    n.present()
    r.values()
    r.filterNotNull()
    f.boo()
    l.top()
    l.top<String>()
    l.sorted()
    m.same(1)
    m.same("")
    listOf(1).use { }
    n.use { it }
    listOf(1, null).maxOrNull()
}

// CASE: references and other uses
// NAMES:
// ONLY OURS: Main.kt:28:7: VARIABLE_EXPECTED
// ONLY OURS: Main.kt:27:7: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:27:7: NONE_APPLICABLE
// ONLY OURS: Main.kt:25:5: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:24:7: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:22:6: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY OURS: Main.kt:21:6: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY OURS: Main.kt:21:5: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:20:7: VARIABLE_EXPECTED
// ONLY OURS: Main.kt:19:7: VARIABLE_EXPECTED
// ONLY OURS: Main.kt:19:11: ASSIGNMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:16:11: warning: UNUSED_EXPRESSION
// ONLY OURS: Main.kt:16:11: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY OURS: Main.kt:15:11: warning: UNUSED_EXPRESSION
// ONLY OURS: Main.kt:15:11: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:27:7: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:22:5: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:21:5: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:16:13: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:15:13: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:15:5: warning: UNUSED_EXPRESSION
// ONLY JETBRAINS: Main.kt:16:5: warning: UNUSED_EXPRESSION
class C { companion object }
fun C.f() = 1
val C.p get() = 1
var C.v: Int
    get() = 1
    set(value) {}
operator fun C.get(i: Int) = 1
operator fun C.set(i: Int, v: Int) {}
operator fun C.iterator() = listOf(1).iterator()
operator fun C.plus(o: Int) = 1
operator fun C.unaryMinus() = 1
operator fun C.component1() = 1
operator fun C.contains(o: Int) = true
fun a(x: Any) {
    String::f
    String::p
    C.f()
    C.p
    x.v = 1
    x.v += 1
    x[1]
    x[1] = 1
    for (i in x) { }
    x + 1
    -x
    val (q) = x
    1 in x
    x.v++
}

// CASE: renamed, private and imported members
// NAMES:
// ONLY OURS: Main.kt:13:7: UNRESOLVED_REFERENCE
// ONLY OURS: Main.kt:11:7: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:13:7: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:11:7: UNRESOLVED_REFERENCE_WRONG_RECEIVER
import lib.star.*
import lib.star.starred as s
import lib.star.starredValue as v
import lib.Obj.ofObject
import lib.Obj.valueOfObject
fun a(x: Int) {
    x.starred()
    x.starredValue
    x.s()
    x.v
    x.ofObject()
    x.valueOfObject
    x.hidden()
    x.hiddenValue
}
// FILE: own/Other.kt
private fun String.hidden() = 1
private val String.hiddenValue get() = 1
// FILE: lib/Obj.kt
package lib
object Obj {
    fun String.ofObject() = 1
    val String.valueOfObject get() = 1
}
// FILE: lib/star/Star.kt
package lib.star
fun String.starred() = 1
val String.starredValue get() = 1

// CASE: values of projected types and of builders
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY OURS: Main.kt:8:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:7:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:12:13: UPPER_BOUND_VIOLATED
// ONLY JETBRAINS: Main.kt:8:7: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:7:7: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:13:9: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:12:9: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:12:9: ARGUMENT_TYPE_MISMATCH
class Box<T>(val x: T)
fun String.own() = 1
fun <K, V : K, R> Map<K, V>.other(f: (V) -> R) = 1
fun a(p: Pair<*, *>, r: Any, m: Map<Int, String>) {
    p.first.own()
    if (r is Box<*>) r.x.own()
    m.other { it }
    m.other { it.length }
    buildList {
        add(1)
        own()
        use { }
        first().own()
    }
}
