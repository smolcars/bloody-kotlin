// NAMES:
// Of the errors about a reference, kotlinc has only a wrong result of a function at the start. All others are at the name after `::`.
import kotlin.reflect.*
fun over() = 1
fun over(x: Int) = 2
fun one(x: Int) = "a"
fun <T> bound(x: T) where T : Comparable<T> {}
class C { fun m() = 1; fun m(x: Int) = 2; fun s(x: Int) = 3; val p = 1 }
enum class E { X }
fun String.two() = 1
fun Long.two() = 1
class K1(val a: Int)
class K2(val a: Int) { constructor() : this(1) }
fun takeF(f: (String) -> Int) = 1
fun takeS(x: String) = 1
fun takeI(x: Int) = 1
fun two(x: Int, f: () -> Unit) = 1
val a01: (String) -> String = ::one
val a02: (String) -> Int = C::s
val a03: () -> Int = C()::s
val a04: String = ::one
val a05: String = C()::s
val a07 = takeF(C()::s)
val a08 = takeS(::one)
val a09 = takeS(::over)
val a14 = E::X
val a17 = Int::missing
val a19 = ::Runnable
val a20 = ::K2
val a21: (String) -> K1 = ::K1
val a22: (String) -> K2 = ::K2
val a23 = takeF(::over)
val a24 = takeF(::missing)
val a25: KFunction1<String, String> = ::one
val a27: KProperty1<C, String> = C::p
val a28: () -> String = C()::p
val a29 = listOf(::missing, ::one)
val a31 = two(::one, ::one)
fun f1(): (String) -> String = ::one
fun f2(): (String) -> String { return ::one }
fun f3(x: Int) { val g = ::x; var h: (String) -> String; h = ::one }
val a37 = C?::s
val a38 = C?::p
fun f4(c: C?) { val r = c::s; val q = c::p }
val a39 = unknown::foo
val a40 = unknown()::foo
val a41 = Unknown.Foo::foo
val a43 = Int::compareTo
val a44 = ::bound
val a45: suspend () -> Unit = ::missing
val a50 by ::missing
val a51 by ::over
val a53 = 1 to ::over
val a54 = takeI(::one)
val a55 = takeI(E::X)
