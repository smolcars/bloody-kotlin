// CASE: object expression with a where clause
// NAMES:
fun f() {
    val x = object<T> where T : Comparable<T> { }
}
// CASE: if without a condition
// NAMES:
// ONLY OURS: Main.kt:3:24: warning: UNUSED_EXPRESSION
fun f(x: Any) {
    when (x) {
        if x == "1" -> 1
    }
}
// CASE: @ without a name in an assignment's target
// NAMES:
// ONLY OURS: Main.kt:3:8: warning: WRAPPED_LHS_IN_ASSIGNMENT_WARNING
fun f() {
    var b = 1
    (@ b) = 2
}
// CASE: supertype list with an error call
// NAMES:
// ONLY JETBRAINS: Main.kt:2:24: SYNTAX
class WithPC0()
class Foo() : WithPC0, this() {
}
// CASE: file annotation without file:
// NAMES:
// ONLY OURS: Main.kt:1:1: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:1:2: UNRESOLVED_REFERENCE
@myAnnotation public
package p

class A
// CASE: file annotation without file: of a known class
// NAMES:
@Deprecated("x")
package p
// CASE: use-site target before the package directive
// NAMES:
@get:Deprecated("x")
package p
fun f() = 1 +
// CASE: increment of a missing selector
// NAMES:
fun f() {
    val s = "s"
    ++s.
}
// CASE: assignment to a keyword selector
// NAMES:
// ONLY OURS: Main.kt:3:14: ASSIGNMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:3:12: ASSIGNMENT_TYPE_MISMATCH
object A
fun f() {
    A.else = 42
}
// CASE: function type supertype without ->
// NAMES:
// ONLY JETBRAINS: Main.kt:1:18: SYNTAX
// ONLY JETBRAINS: Main.kt:1:20: SYNTAX
class A : (name: ) {
}
// CASE: function type with a keyword for a parameter type
// NAMES:
// ONLY OURS: Main.kt:2:22: warning: UNUSED_EXPRESSION
// ONLY OURS: Main.kt:2:38: warning: UNUSED_LAMBDA_EXPRESSION
// ONLY JETBRAINS: Main.kt:2:14: SYNTAX
fun test(x: Int, y: Int) {
    if (x < (if (y > 115) 1 else 2)) {
        Unit
    }
}
// CASE: lambda without ->
// NAMES:
fun f(l: List<String>) {
    l.zip(l).forEach { left, right
    }
}
// CASE: named function as an expression
// NAMES:
// ONLY OURS: Main.kt:6:19: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY OURS: Main.kt:6:25: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:7:14: UNRESOLVED_REFERENCE
// ONLY OURS: Main.kt:8:8: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:6:19: NONE_APPLICABLE
// ONLY JETBRAINS: Main.kt:6:19: NO_VALUE_FOR_PARAMETER
// ONLY JETBRAINS: Main.kt:7:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:7:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:7:14: NO_VALUE_FOR_PARAMETER
// ONLY JETBRAINS: Main.kt:8:5: CANNOT_INFER_PARAMETER_TYPE
class Inv<T>
fun <E> Inv<E>.check() {}
infix fun <T> T.checkType(f: Inv<T>.() -> Unit) {}
fun test() {
    val x = fun named1(x: Int): Int { return 1 }
    x checkType { check<Function1<Int, Int>>() }
    val b = (fun named2(): Boolean { return true })()
    run(fun named3() {})
}
// CASE: generic invoke of another receiver
// NAMES:
// ONLY OURS: Main.kt:3:5: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:3:5: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:3:5: NONE_APPLICABLE
operator fun <T> String.invoke(t: T) {}
fun main() {
    8 { { 1 } }
}
// CASE: function without parameters, selector in parentheses
// NAMES:
// ONLY OURS: Main.kt:3:10: TYPECHECKER_HAS_RUN_INTO_RECURSIVE_PROBLEM
// ONLY JETBRAINS: Main.kt:3:5: TYPECHECKER_HAS_RUN_INTO_RECURSIVE_PROBLEM
// ONLY JETBRAINS: Main.kt:3:6: TYPECHECKER_HAS_RUN_INTO_RECURSIVE_PROBLEM
interface I {
    fun <T> f = "".
    (C().f)
    class C : I
}
// CASE: assignment of a selector in parentheses
// NAMES:
// ONLY OURS: Main.kt:3:23: VARIABLE_EXPECTED
// ONLY JETBRAINS: Main.kt:3:22: VARIABLE_EXPECTED
class Foo { var a: Int? = null }
fun f(foo: Foo) {
    with(foo) { this.(a) = 57 }
}
// CASE: infix call without its operand
// NAMES:
class C { fun <T> f() {} }
fun u() = C() f
// CASE: dangling annotation with a stray target colon
// NAMES:
// ONLY OURS: Main.kt:4:22: NAMED_PARAMETER_NOT_FOUND
// ONLY JETBRAINS: Main.kt:4:11: NAMED_PARAMETER_NOT_FOUND
package a

@
:Suppress(receiver = 1
// CASE: annotations that the parser looks past first
// NAMES:
// ONLY OURS: Main.kt:6:36: warning: RUNTIME_ANNOTATION_ON_LAMBDA_IS_NOT_RETAINED
annotation class A(val c: Char)
annotation class T<X>
fun f(b: Boolean) = if (b) @A('') 1 else 2
fun @A('') String.g() {}
fun h(b: Boolean) = if (b) @T<@A('') Int> 1 else 2
fun i(g: (() -> Unit) -> Unit) { g @A('') { } }
// CASE: annotation argument next to a number out of range
// NAMES:
annotation class A(val x: Long, val y: Int)
@A(999999999999999999999999, "wrong") fun f() {}
// CASE: annotation argument next to a named function
// NAMES:
annotation class A(val x: IntArray)
@A([fun f() {}, missing]) class B
@A(intArrayOf(missing, fun f() {})) class C
// CASE: illegal escapes in annotation arguments
// NAMES:
// ONLY OURS: Main.kt:3:9: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:3:10: UNRESOLVED_REFERENCE
annotation class A(val s: String, val t: String)
@A("\q\z", "\y") class B
val x = @Missing 1
@A("\q\q", "${"\z"}") class C : Missing
// CASE: illegal escapes in a lambda and an object in annotation arguments
// NAMES:
annotation class A(val f: Int)
@A({ "\q" }) class B
@A(object { fun f() = "\q\z" }) class C
// CASE: name of only underscores before a broken annotation argument
// NAMES:
// ONLY OURS: Main.kt:1:1: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:1:2: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:2:5: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:3:5: ANNOTATION_ARGUMENT_MUST_BE_CONST
@Missing(
    __,
    1 +
)
fun f() {}
// CASE: literals in templates in annotation arguments
// NAMES:
annotation class A(val s: String)
@A("${''}") class B
// CASE: annotations inside an object in an annotation argument
// NAMES:
// ONLY OURS: Main.kt:2:23: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:2:24: UNRESOLVED_REFERENCE
annotation class A(val s: String)
@A(object { fun f() { @Missing 1 } }) class B
// CASE: annotation arguments that swallow a member
// NAMES:
// ONLY JETBRAINS: Main.kt:2:13: ANNOTATION_ARGUMENT_MUST_BE_CONST
class X {
    @Throws(Nope::claut(key) {
    }

    @Throws(Exception::class)
    override fun close() {}
}
// CASE: type arguments of a broken name
// NAMES:
// ONLY OURS: Main.kt:1:44: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:1:27: SYNTAX
// ONLY JETBRAINS: Main.kt:1:27: SYNTAX
// ONLY JETBRAINS: Main.kt:1:46: UNRESOLVED_REFERENCE
val unwrapped = some.<cabc$Wrapper<out Any>::unwrap
// CASE: empty parentheses in a when condition
// NAMES:
fun t(a: Array<Any>) {
    when (a) {
        (*a) -> {}
    }
    val x: Int = ""
}
