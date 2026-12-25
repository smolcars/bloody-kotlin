// Members and extensions of the lambdas' receivers that can't take the
// arguments' types give way to outer receivers and top-level functions.
class A { fun foo(x: Int) = "A.foo $x"; fun bar(x: Int, f: () -> Unit) = "A.bar $x"; fun repeat(s: String, f: (Int) -> Unit) { println("A.repeat") } }
class B { fun foo(x: Double) = "B.foo $x"; fun bar(x: Double, f: () -> Unit) = "B.bar $x" }
fun foo(x: String) = "top.foo $x"
fun bar(x: String, f: () -> Unit) = "top.bar $x"
fun Any.ext(x: Int, f: () -> Unit) = "Any.ext $x"
fun Any.ext2(x: Int) = "Any.ext2 $x"
fun ext(x: String, f: () -> Unit) = "top.ext $x"
fun ext2(x: String) = "top.ext2 $x"
val s = "s"; val n = 1; val d = 1.5
fun main() {
    with(A()) { println(foo(s)); println(foo(n)); println(bar(s) {}); println(bar(n) {}); repeat(n) { print("r") }; repeat(s) {} }
    with(A()) { with(B()) { println(foo(s)); println(foo(n)); println(foo(d)); println(bar(s) {}); println(bar(n) {}); println(bar(d) {}); repeat(n) { print("r") }; repeat(s) {} } }
    with(A()) { with(B()) { println(ext(s) {}); println(ext(n) {}); println(ext2(s)); println(ext2(n)) } }
    with(A()) { println(ext(s) {}); println(ext(n) {}); println(ext2(s)); println(ext2(n)) }
}
