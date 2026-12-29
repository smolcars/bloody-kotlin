fun text(f: () -> String) = f()
fun <R> run2(f: () -> R) = f()
fun <T, R> on(t: T, f: (T) -> R) = f(t)
fun <T, R> on1(t: T, i: Int, f: (T, Int) -> R) = f(t, i)
fun <A> same(a: A, b: A) = "$a".substringBefore(" ") + " " + (a == b)
class X {
    fun f(i: Int) = "member $i"
    fun g() = "member"
    val p = 7
    fun h(i: Int, j: Int = 1) = "member $i $j"
}
fun X.f() = "extension"
fun X.f(s: String) = "extension $s"
fun X.g(i: Int) = "extension $i"
fun X.p(i: Int) = "extension $i"
fun X.h() = "extension"
fun <T> T.h(s: List<T>) = "generic ${s.size}"
class Box<T>(val t: T) { fun f(i: Int) = "member $i $t" }
fun <T> Box<T>.f() = "extension $t"
fun Box<String>.f(s: String) = "extension $s $t"
class Y { fun a(x: X) = run2(x::f) + on(x, X::f); fun X.b() = run2(::f) + ", " + on1(this, 2, X::g) }
fun main() {
    val x = X()
    println("${text(x::f)}, ${run2(x::f)}, ${on(x, X::f)}, ${on1(x, 3, X::f)}, ${listOf("s").map(x::f)}, ${listOf(1).map(x::f)}")
    println("${run2(x::g)}, ${on(x, X::g)}, ${on1(x, 3, X::g)}, ${listOf(1).map(x::g)}, ${run2(x::p)}, ${listOf(1).map(x::p)}")
    println("${run2(x::h)}, ${on(x, X::h)}, ${listOf(1).map(x::h)}, ${listOf(listOf(x)).map(x::h)}")
    val b = Box("t")
    println("${run2(b::f)}, ${on(b, Box<String>::f)}, ${listOf(1).map(b::f)}, ${listOf("s").map(b::f)}, ${run2(Box(1)::f)}")
    println(Y().a(x) + ", " + with(Y()) { x.b() })
}
