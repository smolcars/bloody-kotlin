// CASE: this variable must either have an explicit type or be initialized
// NAMES:
fun f() { val x }
// CASE: local enum classes are not allowed
// NAMES:
// ONLY OURS: Main.kt:1:16: NESTED_CLASS_NOT_ALLOWED
fun f() { enum class E { A } }
// CASE: repeated 'in'
// NAMES:
interface I<in in T>
// CASE: modifier 'in' is incompatible with 'out'
// NAMES:
interface I<in out T>
// CASE: modifier 'public' is not applicable to 'enum entry'
// NAMES:
enum class E { public A }
// CASE: 'val' on secondary constructor parameter is not allowed
// NAMES:
class C { constructor(val x: Int) }
// CASE: 'var' on function parameter is not allowed
// NAMES:
fun f(var x: Int) {}
// CASE: modifier 'suspend' is not applicable to 'nullable type'
// NAMES:
val f: suspend (() -> Unit)? = null
// CASE: modifier 'suspend' is not applicable to 'nullable type', 2
// NAMES:
val f: suspend ((() -> Unit)?) = null
// CASE: empty character literal
// NAMES:
val c = ''
// CASE: illegal escape
// NAMES:
val c = '\q'
// CASE: too many characters in a character literal
// NAMES:
val c = '😀'
// CASE: modifier 'vararg' is only allowed on parameters
// NAMES:
vararg fun f() {}
// CASE: modifier 'public' is not applicable to 'initializer'
// NAMES:
class C { public init {} }
// CASE: delegated property cannot have accessors with non-default implementations
// NAMES:
val x by d
 get() = 1
// CASE: a 'val'-property cannot have a setter
// NAMES:
val x = 1
 set
// CASE: use the 'constructor' keyword
// NAMES:
class A private (x: Int)
// CASE: are reserved in Kotlin
// NAMES:
class A<_>
// CASE: are reserved in Kotlin, 2
// NAMES:
class _
// CASE: 'val' on loop parameter is not allowed
// NAMES:
// ONLY OURS: Main.kt:1:16: VAL_OR_VAR_ON_LOOP_PARAMETER
fun f() { for (val i in r) {} }
// CASE: 'var' on loop parameter is not allowed
// NAMES:
// ONLY OURS: Main.kt:1:16: VAL_OR_VAR_ON_LOOP_PARAMETER
// OTHER COLUMNS: Main.kt:1:11
fun f() { for (var [a, b] in r) {} }
// CASE: are reserved in Kotlin, 3
// NAMES:
fun __() {}
// CASE: are reserved in Kotlin, 4
// NAMES:
val Int._: String get() = ""
// CASE: are reserved in Kotlin, 5
// NAMES:
typealias __ = Int
// CASE: are reserved in Kotlin, 6
// NAMES:
// OTHER COLUMNS: Main.kt:1:1
import a.B as ___
// CASE: are reserved in Kotlin, 7
// NAMES:
class A(val _: Int)
// CASE: are reserved in Kotlin, 8
// NAMES:
fun f() { val __ = 1 }
// CASE: are reserved in Kotlin, 9
// NAMES:
val f = { __: Int -> }
// CASE: are reserved in Kotlin, 10
// NAMES:
val f = fun(__: Int) {}
// CASE: are reserved in Kotlin, 11
// NAMES:
fun f() { val [a, __] = p }
// CASE: 'val' on a loop's parameter
// NAMES:
fun f(r: IntRange) { for (val i in r) {} }
// CASE: 'var' on a loop's parameters
// NAMES:
fun f(r: List<Pair<Int, Int>>) { for (var (a, b) in r) {} }
