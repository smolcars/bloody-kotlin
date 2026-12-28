// CASE: statement
// NAMES:
// ONLY JETBRAINS: Main.kt:2:13: INVALID_IF_AS_EXPRESSION
fun f() {
    val x = if
}
// CASE: annotation argument
// NAMES:
// ONLY JETBRAINS: Main.kt:1:4: ANNOTATION_ARGUMENT_MUST_BE_CONST
// ONLY JETBRAINS: Main.kt:3:8: ANNOTATION_ARGUMENT_MUST_BE_CONST
// ONLY JETBRAINS: Main.kt:6:8: ANNOTATION_ARGUMENT_MUST_BE_CONST
// OTHER COLUMNS: Main.kt:1:1 Main.kt:3:5 Main.kt:6:5
@A({ if }) class B
fun f() {
    @A({ if }) class C
}
fun g() {
    @A({ if }) class D
    if
}
// CASE: member
// NAMES:
class C {
    fun g() {
        if
    }
}
// CASE: local fun
// NAMES:
fun f() {
    fun g() {
        if
    }
}
// CASE: init block
// NAMES:
class C {
    val a = 1
    init {
        if
    }
}
// CASE: accessor
// NAMES:
// ONLY JETBRAINS: Main.kt:3:17: INVALID_IF_AS_EXPRESSION
val p: Int
    get() {
        val x = if
    }
// CASE: inline
// NAMES:
inline fun f() {
    if
}
// CASE: contract
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f() {
    contract { }
    if
}
// CASE: expression body
// NAMES:
fun f() = run {
    if
}
// CASE: initializer
// NAMES:
val p by lazy {
    if
}
// CASE: declaration
// NAMES:
fun f( {
}
fun g() {}
// CASE: import
// NAMES:
// ONLY JETBRAINS: Main.kt:1:8: UNRESOLVED_IMPORT
import a.
fun f() {}
// CASE: stray brace
// NAMES:
fun f() {}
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
val (a, b) = 1 to 2
// CASE: member destructuring
// NAMES:
class C {
    val (a, b) = 1 to 2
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
// CASE: local destructuring with a broken entry
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo(p: P) {
    val ( = p)
}
// CASE: dotted type alias name
// NAMES:
// ONLY JETBRAINS: Main.kt:1:28: SYNTAX
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
typealias java.util.Date = String
// CASE: if without a body
// NAMES:
fun foo(c: Boolean) {
    if (c)
}
// CASE: argument without its comma
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo() {
    f(1 2)
}
