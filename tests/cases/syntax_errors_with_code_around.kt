// CASE: statement
// NAMES:
// ONLY JETBRAINS: Main.kt:2:16: warning: UNNECESSARY_NOT_NULL_ASSERTION
// ONLY JETBRAINS: Main.kt:3:13: INVALID_IF_AS_EXPRESSION
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f() {
    val y = "s"!!
    val x = if
}
fun other(s: String) { val y = s!! }
// CASE: annotation argument
// NAMES:
// ONLY JETBRAINS: Main.kt:1:4: ANNOTATION_ARGUMENT_MUST_BE_CONST
// ONLY JETBRAINS: Main.kt:3:8: ANNOTATION_ARGUMENT_MUST_BE_CONST
// ONLY JETBRAINS: Main.kt:6:8: ANNOTATION_ARGUMENT_MUST_BE_CONST
// OTHER COLUMNS: Main.kt:1:1 Main.kt:3:5 Main.kt:6:5
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
@A({ if }) class B
fun f() {
    @A({ if }) class C
}
fun g() {
    @A({ if }) class D
    if
}
fun other(s: String) { val y = s!! }
// CASE: member
// NAMES:
// ONLY JETBRAINS: Main.kt:3:20: warning: UNNECESSARY_NOT_NULL_ASSERTION
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class C {
    fun g() {
        val y = "s"!!
        if
    }
}
fun other(s: String) { val y = s!! }
// CASE: local fun
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f() {
    fun g() {
        if
    }
}
fun other(s: String) { val y = s!! }
// CASE: init block
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class C {
    val a = 1
    init {
        if
    }
}
fun other(s: String) { val y = s!! }
// CASE: accessor
// NAMES:
// ONLY JETBRAINS: Main.kt:3:17: INVALID_IF_AS_EXPRESSION
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
val p: Int
    get() {
        val x = if
    }
fun other(s: String) { val y = s!! }
// CASE: inline
// NAMES:
// ONLY JETBRAINS: Main.kt:2:16: warning: UNNECESSARY_NOT_NULL_ASSERTION
// ONLY JETBRAINS: Main.kt:5:33: warning: UNNECESSARY_NOT_NULL_ASSERTION
inline fun f() {
    val y = "s"!!
    if
}
fun other(s: String) { val y = s!! }
// CASE: contract
// NAMES:
// ONLY JETBRAINS: Main.kt:5:33: warning: UNNECESSARY_NOT_NULL_ASSERTION
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f() {
    contract { }
    if
}
fun other(s: String) { val y = s!! }
// CASE: expression body
// NAMES:
// ONLY JETBRAINS: Main.kt:2:16: warning: UNNECESSARY_NOT_NULL_ASSERTION
// ONLY JETBRAINS: Main.kt:5:33: warning: UNNECESSARY_NOT_NULL_ASSERTION
fun f() = run {
    val y = "s"!!
    if
}
fun other(s: String) { val y = s!! }
// CASE: initializer
// NAMES:
// ONLY JETBRAINS: Main.kt:4:33: warning: UNNECESSARY_NOT_NULL_ASSERTION
val p by lazy {
    if
}
fun other(s: String) { val y = s!! }
// CASE: declaration
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f( {
}
fun g() {}
fun other(s: String) { val y = s!! }
// CASE: import
// NAMES:
// ONLY JETBRAINS: Main.kt:1:8: UNRESOLVED_IMPORT
// ONLY JETBRAINS: Main.kt:3:33: warning: UNNECESSARY_NOT_NULL_ASSERTION
import a.
fun f() {}
fun other(s: String) { val y = s!! }
// CASE: stray brace
// NAMES:
fun f() {}
fun other(s: String) { val y = s!! }
}
// CASE: dangling context
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
context(a: A)
// CASE: member dangling context
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class C {
    context(a: A)
}
// CASE: top-level destructuring
// NAMES:
val (a, b) = 1 to missing
// CASE: member destructuring
// NAMES:
class C {
    val (a, b) = 1 to missing
}
// CASE: qualified type without its name
// NAMES:
// ONLY JETBRAINS: Main.kt:1:12: SYNTAX
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo(a: A.) {}
// CASE: annotated type without a type
// NAMES:
// ONLY JETBRAINS: Main.kt:1:17: SYNTAX
// ONLY JETBRAINS: Main.kt:1:23: UNRESOLVED_REFERENCE
// OTHER COLUMNS: Main.kt:1:17
fun foo(a: List<@Anno(X)>) {}
// CASE: annotation of nothing
// NAMES:
// OTHER COLUMNS: Main.kt:2:5
fun foo() {
    @Anno
}
// CASE: nameless callable reference
// NAMES:
// ONLY JETBRAINS: Main.kt:2:9: UNRESOLVED_REFERENCE
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo() {
    f(::)
}
// CASE: selector missing in a template
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo() = "${buf.}"
// CASE: companion block's dangling annotation
// NAMES:
// OTHER COLUMNS: Main.kt:4:9
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class C {
    companion {
        fun t() {}
        @Anno
    }
}
// CASE: nameless function with modifiers
// NAMES:
// OTHER COLUMNS: Main.kt:2:5
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class C {
    @Anno companion {
        fun t() {}
    }
}
// CASE: names after a backing field
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
val x: List<String>
    field: MutableList<String> by lazy
// CASE: nameless constructor parameters
// NAMES:
// ONLY JETBRAINS: Main.kt:1:26: VALUE_PARAMETER_WITHOUT_EXPLICIT_TYPE
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
data class A(val x: Int, val, val : Int)
// CASE: missing initializer
// NAMES:
abstract class C {
    abstract var x: String = ?
    abstract fun f(): String =
}
fun g(c: C) { val a: Int = c.x; val b: Int = c.f() }
// CASE: local destructuring with a broken entry
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo(p: P) {
    val ( = missing)
}
// CASE: dotted type alias name
// NAMES:
// ONLY JETBRAINS: Main.kt:1:28: SYNTAX
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
typealias java.util.Date = String
// CASE: if without a body
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo(c: Boolean) {
    if (missing)
}
// CASE: argument without its comma
// NAMES:
fun f(a: Int) {}
fun foo() {
    f(1 2)
}
