// CASE: 1 fun f() { 1 + }
// NAMES:
fun f() { 1 + }
// CASE: 2 fun f(
// NAMES:
// ONLY OURS: Main.kt:2:4: VALUE_PARAMETER_WITHOUT_EXPLICIT_TYPE
// ONLY JETBRAINS: Main.kt:2:3: VALUE_PARAMETER_WITHOUT_EXPLICIT_TYPE
fun f(
  x
) {}
// CASE: 3 fun f(x, y: Int) {}
// NAMES:
// ONLY OURS: Main.kt:1:8: VALUE_PARAMETER_WITHOUT_EXPLICIT_TYPE
// ONLY JETBRAINS: Main.kt:1:7: VALUE_PARAMETER_WITHOUT_EXPLICIT_TYPE
fun f(x, y: Int) {}
// CASE: 4 fun f() { val a = 1 val b = 2 }
// NAMES:
fun f() { val a = 1 val b = 2 }
// CASE: 5 val c =  a
// NAMES:
val c = 'a
// CASE: 6 val s =    abc
// NAMES:
// ONLY OURS: Main.kt:1:15: SYNTAX
val s = """abc
// CASE: 7 fun f(g: (Int, Int)) {}
// NAMES:
// ONLY JETBRAINS: Main.kt:1:22: SYNTAX
fun f(g: (Int, Int)) {}
// CASE: 8 val x: Box<Int = 1
// NAMES:
val x: Box<Int = 1
// CASE: 9 fun f() {}
// NAMES:
// ONLY OURS: Main.kt:2:1: UNRESOLVED_IMPORT
// ONLY JETBRAINS: Main.kt:2:8: UNRESOLVED_IMPORT
fun f() {}
import a.B
// CASE: 10 import a. .b
// NAMES:
// ONLY OURS: Main.kt:1:1: UNRESOLVED_IMPORT
// ONLY JETBRAINS: Main.kt:1:12: SYNTAX
// ONLY JETBRAINS: Main.kt:1:8: UNRESOLVED_IMPORT
import a.*.b
// CASE: 11 import a.B as
// NAMES:
// ONLY JETBRAINS: Main.kt:1:8: UNRESOLVED_IMPORT
import a.B as
// CASE: 12 fun ((@receiver:A Int) -> Unit).f() {}
// NAMES:
// ONLY JETBRAINS: Main.kt:1:17: UNRESOLVED_REFERENCE
fun ((@receiver:A Int) -> Unit).f() {}
// CASE: 13 val s =  abc
// NAMES:
val s = "abc
// CASE: 14 fun f() { try { } }
// NAMES:
fun f() { try { } }
// CASE: 15 fun <T> f() where U : Any {}
// NAMES:
fun <T> f() where U : Any {}
// CASE: 16 context(Int) fun f() = 1
// NAMES:
context(Int) fun f() = 1
// CASE: 17 context() fun f() = 1
// NAMES:
context() fun f() = 1
// CASE: 18 fun f(g: context() () -> Unit) {}
// NAMES:
fun f(g: context() () -> Unit) {}
// CASE: 19 context(_: Any ) package p
// NAMES:
context(_: Any?) package p
// CASE: 20 class C {
// NAMES:
class C {
  context(a: A)
}
// CASE: 21 context(a: A)
// NAMES:
context(a: A)
// CASE: 22 fun f() { fun a() = 1; println(a()) }
// NAMES:
fun f() { fun a() = 1; println(a()) }
// CASE: 23 fun f() {
// NAMES:
fun f() {
  fun a() = 1
  ; println(a())
}
// CASE: 24 fun f() { run { fun a() = 1; println(a()
// NAMES:
fun f() { run { fun a() = 1; println(a()) } }
// CASE: 25 fun f() { println(1);; }
// NAMES:
fun f() { println(1);; }
// CASE: 26 val x = 1;;
// NAMES:
val x = 1;;
// CASE: 27 class A3 { val x = 1 fun b() {} }
// NAMES:
class A3 { val x = 1 fun b() {} }
// CASE: 28 class A { val x: Int get() { return 1 }
// NAMES:
class A { val x: Int get() { return 1 } fun b() {} }
// CASE: 29 val y by lazy { 1 } fun f() {}
// NAMES:
val y by lazy { 1 } fun f() {}
// CASE: 30 fun f() { fun g() {} val x = 1 }
// NAMES:
fun f() { fun g() {} val x = 1 }
// CASE: 31 fun f() { val l = { fun g() {} val x = 1
// NAMES:
fun f() { val l = { fun g() {} val x = 1 } }
// CASE: 32 class C { fun a() = 1 2 }
// NAMES:
class C { fun a() = 1 2 }
// CASE: 33 fun f() { take(suspend fun() {}) }
// NAMES:
// ONLY OURS: Main.kt:1:16: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:1:16: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:1:16: FUNCTION_CALL_EXPECTED
// ONLY JETBRAINS: Main.kt:1:16: NON_MODIFIER_FORM_FOR_BUILT_IN_SUSPEND
// ONLY JETBRAINS: Main.kt:1:16: NO_VALUE_FOR_PARAMETER
fun f() { take(suspend fun() {}) }
// CASE: 34 val t = tailrec fun() {}
// NAMES:
val t = tailrec fun() {}
// CASE: 35 val a = 1l
// NAMES:
// ONLY OURS: Main.kt:1:9: WRONG_LONG_SUFFIX
// ONLY JETBRAINS: Main.kt:1:10: WRONG_LONG_SUFFIX
val a = 1l
fun f() { 1 + }
// CASE: 36 package a
// NAMES:
// ONLY OURS: Main.kt:4:15: NAMED_PARAMETER_NOT_FOUND
// ONLY JETBRAINS: Main.kt:4:11: NAMED_PARAMETER_NOT_FOUND
package a

@
:Suppress(x = y
// CASE: 37 class {
// NAMES:
class {
    val one = 1
}
fun main() {}
// CASE: 38 class A {
// NAMES:
class A {
    object {
        val b = 1
    }
}
fun main() {}
// CASE: 39 fun main() {
// NAMES:
fun main() {
    try { error("x") } catch (`_`: Exception) { println(`_`.message) }
}
// CASE: 40 fun main() {
// NAMES:
fun main() {
    println("é€😀" + foo)
    println("ascii" + foo)
}
// CASE: 41 fun main() {
// NAMES:
fun main() {
    val f = l1@ l2@{ 1 }
    println(f())
}
// CASE: 42 @file:JvmName( é )
// NAMES:
@file:JvmName("é")
@file:Suppress("é", "UNUSED") fun main() { println(foo) }
// CASE: 43 var u: String =
// NAMES:
var u: String = ""
    set(value): Any { field = value }

var v: String = ""
    set(value): String { field = value }; val c: Int = "s"
// CASE: 44 fun f(x: Any) = when (val = x) { else ->
// NAMES:
fun f(x: Any) = when (val = x) { else -> 1 }
fun main() {}
// CASE: 45 fun f() {
// NAMES:
fun f() {
    "\q"
}
fun g() {
    "\q\z"
}
// CASE: 46 interface {}
// NAMES:
// ONLY JETBRAINS: Main.kt:3:14: ILLEGAL_ESCAPE
interface {}
fun f() {
    println("\q\z")
}
// CASE: 47 interface {}
// NAMES:
// ONLY JETBRAINS: Main.kt:3:17: WRONG_SETTER_RETURN_TYPE
interface {}
var u: String = ""
    set(value): Any { field = value }; val x = ::class
// CASE: 48 var v: String =
// NAMES:
// ONLY JETBRAINS: Main.kt:2:17: WRONG_SETTER_RETURN_TYPE
var v: String = ""
    set(value): String { field = value }; val c: Int = "s"
// CASE: 49 fun f() {
// NAMES:
// ONLY JETBRAINS: Main.kt:2:24: ILLEGAL_ESCAPE
// ONLY JETBRAINS: Main.kt:2:26: ILLEGAL_ESCAPE
fun f() {
    val c: Int = "s"; "\q\z"
}
// CASE: 50 fun f() {
// NAMES:
// ONLY JETBRAINS: Main.kt:3:10: ILLEGAL_ESCAPE
fun f() {
    println("\q" +
        "\z"); val d: Int = "s"
}
// CASE: 51 fun f() {
// NAMES:
// ONLY JETBRAINS: Main.kt:2:14: ILLEGAL_ESCAPE
fun f() {
    println("\q" + missing)
}
// CASE: 52 fun f() {
// NAMES:
// ONLY JETBRAINS: Main.kt:2:30: ILLEGAL_ESCAPE
// ONLY JETBRAINS: Main.kt:2:6: ILLEGAL_ESCAPE
fun f() {
    "\q"; val c: Int = "s"; "\z"
}
// CASE: 53 fun f(z: Int) {
// NAMES:
// ONLY OURS: Main.kt:2:5: SYNTAX
// ONLY OURS: Main.kt:7:1: SYNTAX
// ONLY JETBRAINS: Main.kt:2:15: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:2:18: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:2:18: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:2:18: EXPRESSION_EXPECTED
// ONLY JETBRAINS: Main.kt:2:18: NO_VALUE_FOR_PARAMETER
// ONLY JETBRAINS: Main.kt:2:23: VARIABLE_WITH_NO_TYPE_NO_INITIALIZER
fun f(z: Int) {
    val q = 1 to val  emptyList()
    println(q)
}

fun g() {}
// CASE: 54 fun f() {
// NAMES:
// ONLY OURS: Main.kt:4:1: SYNTAX
// ONLY JETBRAINS: Main.kt:2:15: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:2:18: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:2:18: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:2:18: EXPRESSION_EXPECTED
// ONLY JETBRAINS: Main.kt:2:18: NO_VALUE_FOR_PARAMETER
// ONLY JETBRAINS: Main.kt:2:22: VARIABLE_WITH_NO_TYPE_NO_INITIALIZER
fun f() {
    val q = 1 to val emptyList(); "\q\z"
}
// CASE: 55 fun f() {
// NAMES:
// ONLY JETBRAINS: Main.kt:2:29: ILLEGAL_ESCAPE
// ONLY JETBRAINS: Main.kt:2:31: ILLEGAL_ESCAPE
fun f() {
    val r = 1 + val x = 2; "\q\z"
}
// CASE: 56 class D6 { operator fun getValue(a: Any
// NAMES:
// ONLY JETBRAINS: Main.kt:5:9: ACCESSOR_FOR_DELEGATED_PROPERTY
// ONLY JETBRAINS: Main.kt:6:9: ACCESSOR_FOR_DELEGATED_PROPERTY
class D6 { operator fun getValue(a: Any?, b: Any?) = 1
 operator fun setValue(a: Any?, b: Any?, c: Int) {} }
class C6 {
    var s6: Int by D6()
        get() = 1
        set {}
}
// CASE: 57 var s8 = 1
// NAMES:
// ONLY JETBRAINS: Main.kt:2:13: WRONG_SETTER_RETURN_TYPE
var s8 = 1
    set(v): Int { field = v }
    get) = 1
// CASE: 58 val e1 = 1 to val  emptyList()
// NAMES:
// ONLY OURS: Main.kt:5:1: SYNTAX
// ONLY JETBRAINS: Main.kt:1:12: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:1:15: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:1:15: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:1:15: EXPRESSION_EXPECTED
// ONLY JETBRAINS: Main.kt:1:15: NO_VALUE_FOR_PARAMETER
// ONLY JETBRAINS: Main.kt:1:20: VARIABLE_WITH_NO_TYPE_NO_INITIALIZER
// ONLY JETBRAINS: Main.kt:3:10: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:3:10: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:3:10: EXPRESSION_EXPECTED
// ONLY JETBRAINS: Main.kt:3:10: NO_VALUE_FOR_PARAMETER
// ONLY JETBRAINS: Main.kt:3:15: VARIABLE_WITH_NO_TYPE_NO_INITIALIZER
// ONLY JETBRAINS: Main.kt:3:7: CANNOT_INFER_PARAMETER_TYPE
val e1 = 1 to val  emptyList()
class C { val e2 =
    1 to val  emptyList()
}
// CASE: 59 fun g() {
// NAMES:
// ONLY OURS: Main.kt:2:5: SYNTAX
// ONLY OURS: Main.kt:5:1: SYNTAX
// ONLY JETBRAINS: Main.kt:3:11: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:3:14: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:3:14: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:3:14: EXPRESSION_EXPECTED
// ONLY JETBRAINS: Main.kt:3:14: NO_VALUE_FOR_PARAMETER
// ONLY JETBRAINS: Main.kt:3:19: VARIABLE_WITH_NO_TYPE_NO_INITIALIZER
fun g() {
    val e3 =
        1 to val  emptyList()
}
// CASE: 60 fun main() {
// NAMES:
// ONLY JETBRAINS: Main.kt:2:20: EXPRESSION_EXPECTED
// ONLY JETBRAINS: Main.kt:2:20: ILLEGAL_SELECTOR
fun main() {
    println(String.class)
}
// CASE: 61 annotation class A
// NAMES:
// ONLY OURS: Main.kt:2:1: INAPPLICABLE_FILE_TARGET
// ONLY JETBRAINS: Main.kt:2:2: INAPPLICABLE_FILE_TARGET
annotation class A
@file:A
fun main() {}
// CASE: 62 fun main() {
// NAMES:
fun main() {
    val f = l1@ l2@{
        run { return@l1 }
        return@l2
    }
}
// CASE: 63 fun main() {
// NAMES:
// ONLY OURS: Main.kt:2:10: NESTED_CLASS_NOT_ALLOWED
fun main() {
    enum class
}
data class
data interface
// CASE: 64 class T {
// NAMES:
// ONLY OURS: Main.kt:2:22: SYNTAX
// ONLY OURS: Main.kt:4:23: SYNTAX
// ONLY JETBRAINS: Main.kt:2:15: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:2:20: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:4:14: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:4:14: FUNCTION_CALL_EXPECTED
// ONLY JETBRAINS: Main.kt:4:14: NO_THIS
// ONLY JETBRAINS: Main.kt:4:14: NO_VALUE_FOR_PARAMETER
// ONLY JETBRAINS: Main.kt:4:18: EXPLICIT_TYPE_ARGUMENTS_IN_PROPERTY_ACCESS
// ONLY JETBRAINS: Main.kt:4:18: WRONG_NUMBER_OF_TYPE_ARGUMENTS
// ONLY JETBRAINS: Main.kt:4:24: UNRESOLVED_REFERENCE
class T {
    fun f() { this<X>.y }
}
fun main() { this<Int>.y }
// CASE: 65 annotation class Ann
// NAMES:
annotation class Ann
fun main() {
    @Ann l@ for (i in 1..3) { if (i == 2) break@l; println(i) }
}
// CASE: 66 fun main() {
// NAMES:
// ONLY JETBRAINS: Main.kt:2:15: REDECLARATION
fun main() {
    val f = { `_`: Int, `_`: Int -> 1 }
    println(f(1, 2))
}
// CASE: 67 enum class E {
// NAMES:
enum class E {
    A,
    fun f() = 1
}
fun main() { println(E.A) }
// CASE: 68 enum class E {
// NAMES:
enum class E {
    A
    fun f() = 1
}
fun main() { println(E.A.f()) }
// CASE: 69 enum class E {
// NAMES:
enum class E {
    fun f() = 1
}
fun main() { println(E.values().size) }
// CASE: 70 fun main() {
// NAMES:
fun main() {
    val a = 1
    val b = 2
    val c = true
    println(a<b>c)
    val d = a < b > c
    println(d)
}
// CASE: 71 fun c(x: Int) = x > 0
// NAMES:
fun c(x: Int) = x > 0
fun main() {
    val a = 1
    val b = 2
    val d = a<b>c(0)
    println(d)
}
// CASE: 72 fun main() {
// NAMES:
fun main() {
    val x: Any = 1
    val w = x is Int .. true
    println(w)
}
// CASE: 73 annotation class Ann
// NAMES:
// ONLY JETBRAINS: Main.kt:3:16: NOT_AN_ANNOTATION_CLASS
// ONLY JETBRAINS: Main.kt:4:22: IMPOSSIBLE_IS_CHECK_ERROR
annotation class Ann
open class B
class A @Ann : B()
fun main() { println(A() is B) }
// CASE: 74 @   c   JvmName( g )
// NAMES:
// ONLY JETBRAINS: Main.kt:1:16: SYNTAX
// ONLY JETBRAINS: Main.kt:1:17: SYNTAX
// ONLY JETBRAINS: Main.kt:1:18: SYNTAX
// ONLY JETBRAINS: Main.kt:1:19: SYNTAX
// ONLY JETBRAINS: Main.kt:1:20: SYNTAX
@/* c */JvmName("g")
fun f() {}
fun main() { f() }
// CASE: 75 fun <T> T   Any.foo() = 1
// NAMES:
// ONLY JETBRAINS: Main.kt:1:13: SYNTAX
// ONLY JETBRAINS: Main.kt:1:16: SYNTAX
// ONLY JETBRAINS: Main.kt:1:17: SYNTAX
// ONLY JETBRAINS: Main.kt:1:20: SYNTAX
// ONLY JETBRAINS: Main.kt:1:21: SYNTAX
// ONLY JETBRAINS: Main.kt:1:23: SYNTAX
// ONLY JETBRAINS: Main.kt:1:25: SYNTAX
fun <T> T & Any.foo() = 1
fun main() { println(1.foo()) }
// CASE: 76 val a = 1
// NAMES:
// ONLY OURS: Main.kt:3:22: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:2:12: EXPLICIT_TYPE_ARGUMENTS_IN_PROPERTY_ACCESS
// ONLY JETBRAINS: Main.kt:2:13: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:2:9: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:2:9: FUNCTION_CALL_EXPECTED
// ONLY JETBRAINS: Main.kt:2:9: UNRESOLVED_REFERENCE_WRONG_RECEIVER
val a = 1
val x = 453<a>true
fun main() { println(x) }
// CASE: 77 fun main() {
// NAMES:
fun main() {
    println(l@{ a: Int -> if (a > 1) return@l 5; 6 }(9))
    println((m@ { return@m 4 })())
    val h = n@ { b: Int -> if (b > 1) return@n 1; 2 }
    println(h(2))
}
// CASE: 78 infix fun Int.foo(x: Int) = x
// NAMES:
infix fun Int.foo(x: Int) = x
fun main() { val a = 1; println(0b1foo a) }
// CASE: 79 fun f(x: Int) = x
// NAMES:
fun f(x: Int) = x
fun main() {
    f(1)
    l@{ println(1) }
}
// CASE: 80 fun main() {
// NAMES:
fun main() {
    val a = 1
    println("${a // }")
}
