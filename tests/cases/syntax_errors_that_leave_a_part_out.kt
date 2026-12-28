// CASE: an object without its name
// NAMES:
// OTHER COLUMNS: Main.kt:2:5
class Outer {
    @Anno
    object : Any() {
    }
    fun f() {}
}
fun use(o: Outer) = o.f()
// CASE: a type whose arguments aren't closed
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class Bar<T>
class Foo<P> {
    val a: Bar<out P!!> = TODO()
    val b: Int = 1
}
fun use(f: Foo<Int>) { val a: String = f.a; val b: String = f.b }
// CASE: context parameters written as variables declare those
// NAMES:
// OTHER COLUMNS: Main.kt:1:9 Main.kt:3:9
context(val a: String)
val b: Int get() = 1
context(val a: String)
val c: Int get() = 1
val d: String = b
// CASE: numbers out of range
// NAMES:
val a = 1e400
val b = 1e-400
val c = 1e40f
val d = 1_0.5F
// CASE: prefixes of strings that aren't needed, beside syntax errors
// NAMES: -Xuse-fir-experimental-checkers
// ONLY OURS: Main.kt:10:34: warning: REDUNDANT_INTERPOLATION_PREFIX
// ONLY OURS: Main.kt:13:9: warning: REDUNDANT_INTERPOLATION_PREFIX
// ONLY OURS: Main.kt:2:5: warning: REDUNDANT_INTERPOLATION_PREFIX
// ONLY OURS: Main.kt:3:5: warning: REDUNDANT_INTERPOLATION_PREFIX
// ONLY OURS: Main.kt:5:5: warning: REDUNDANT_INTERPOLATION_PREFIX
// ONLY JETBRAINS: Main.kt:10:34: warning: UNUSED_EXPRESSION
// ONLY JETBRAINS: Main.kt:2:5: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:3:5: warning: UNUSED_EXPRESSION
// ONLY JETBRAINS: Main.kt:4:5: warning: UNUSED_EXPRESSION
// ONLY JETBRAINS: Main.kt:5:5: warning: UNUSED_EXPRESSION
// ONLY JETBRAINS: Main.kt:6:5: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:7:5: warning: UNUSED_EXPRESSION
// ONLY JETBRAINS: Main.kt:8:5: warning: UNUSED_EXPRESSION
// ONLY JETBRAINS: Main.kt:9:49: warning: UNUSED_EXPRESSION
fun f() {
    $"${}"
    $"a"
    $$$"$${}"
    $$$"a"
    $$$"$$$${}"
    $$$"\$$a"
    "a"
    @Suppress("REDUNDANT_INTERPOLATION_PREFIX") $"a"
    @Suppress("UNUSED_VARIABLE") $"a"
}
@Suppress("warnings") fun g() { $"a" }
val x = $"a" +
// CASE: a type alias without its type
// NAMES:
// ONLY JETBRAINS: Main.kt:3:1: SYNTAX
// ONLY JETBRAINS: Main.kt:5:1: SYNTAX
interface I {
    typealias A
}
typealias B<T>
fun use(i: I.A, b: B<Int>): String = b
// CASE: type arguments without a call
// NAMES:
// ONLY OURS: Main.kt:8:5: TYPE_ARGUMENTS_FOR_OUTER_CLASS_WHEN_NESTED_REFERENCED
// ONLY JETBRAINS: Main.kt:8:12: NESTED_CLASS_ACCESSED_VIA_INSTANCE_REFERENCE
// OTHER COLUMNS: Main.kt:6:16
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class C<T> { companion object }
class D { val b = D(); val c = 1 }
fun g(x: Any) {}
fun f(a: D) {
    Unit<Int>
    Unit<Int>?.toString()
    a.b<Int>.c
    C<Int>.Companion
    g(Unit<Int>)
}
// CASE: a constructor's call without this or super
// NAMES:
open class Base
class C : Base {
    constructor(a: String) : (1) {}
}
val c: Int = C("a")
// CASE: super without a type
// NAMES:
// ONLY JETBRAINS: Main.kt:4:15: SYNTAX
interface T { fun foo() {} }
class A : T {
    fun t() {
        super<>.foo()
        val s: Int = ""
    }
}
// CASE: type parameters of an anonymous function
// NAMES:
fun test() {
    val anon = fun <T, U> (x: Any) { val t: T? = null; val u: U? = null; val v: V? = null }
}
