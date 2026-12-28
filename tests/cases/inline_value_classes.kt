// CASE: refused
// NAMES:
// OTHER COLUMNS: Main.kt:10:14 Main.kt:3:14 Main.kt:4:23 Main.kt:9:14
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
inline value class A(val x: Int)
value inline class B(val x: String)
inline value class C(val x: Int, val y: String)
abstract inline value class D
inline value object E
@JvmInline inline value class New(val x: Int)
@JvmInline inline class Old(val x: Int)
value class NoAnnotation(val x: Int)
fun f(vararg xs: A) {}
fun g(vararg xs: B) {}
// CASE: deprecated
// MESSAGES: -Xrender-internal-diagnostic-names
inline class Old(val x: Int)
inline value class A(val x: Int)
value inline class B(val x: Int)
@JvmInline inline value class C(val x: Int)
