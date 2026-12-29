// CASE: its members give way to top-level ones
fun f() = "top"
val p = "top"
var q = "top"
fun String.e() = "top"
val String.x get() = "top"
fun g(b: () -> String) = "top " + b()
open class V { fun f() = 1; val p = 1; var q = 1; fun String.e() = 1; val String.x get() = 1; fun g(b: () -> String) = 1 }
open class Inherits { private companion object : V() }
open class Declares { private companion object { fun f() = 1; val p = 1; var q = 1; fun String.e() = 1; val String.x get() = 1; fun g(b: () -> String) = 1 } }
class First : Inherits() {
    fun all() = "${f()} $p ${"".e()} ${"".x} ${g { "lambda" }} ${(::f)()}"
    fun write(): String { q = "first"; q += "!"; return q }
}
class Second : Declares() {
    fun all() = "${f()} $p ${"".e()} ${"".x} ${g { "lambda" }} ${(::f)()}"
    fun write(): String { q = "second"; q += "!"; return q }
}
fun main() = println("${First().all()} ${First().write()} ${Second().all()} ${Second().write()}")
// CASE: and to those of a class further out
open class V { fun f() = "V"; val p = "V" }
open class Base { private companion object : V() }
open class Between : Base() { companion object { fun f() = "between"; val p = "between" } }
class Outer {
    fun f() = "outer"
    val p = "outer"
    inner class Sub : Base() { fun all() = f() + p }
    class Nested : Base() { fun all() = f() + p }
    companion object { }
}
class Named { class Nested : Base() { fun all() = f() + p }; companion object { fun f() = "named"; val p = "named" } }
class Last : Between() { fun all() = f() + p }
fun f() = "top"
val p = "top"
fun main() = println("${Outer().Sub().all()} ${Named.Nested().all()} ${Last().all()}")
// CASE: extensions take it
open class V { inner class I { val n = "inner" } }
fun V.f() = "extension"
val V.p get() = "extension"
open class Base { private companion object : V() }
class Sub : Base() {
    fun all() = f() + p + I().n
}
fun main() = println(Sub().all())
// CASE: its class and the classes in it use them
open class V { protected fun f() = 1; protected val p = 1; fun g() = 3; val String.x get() = 2 }
open class Base {
    private companion object : V()
    fun all() = f() + p + g()
    class Nested { fun all() = f() + p + g() + Base.g() }
    class Sub : Base() { fun own() = f() + p + g() }
}
fun main() = println("${Base().all()} ${Base.Nested().all()} ${Base.Sub().own()}")
// CASE: suppressed
open class V { fun f() = 1; val p = 1 }
open class Base { private companion object : V() }
@Suppress("INVISIBLE_REFERENCE")
class Sub : Base() { fun all() = f() + p }
fun main() = println(Sub().all())
// CASE: in the arguments for a superclass
open class V { val p = "V"; fun q() = "Vq" }
open class Base(val s: String) { private companion object : V() }
class Outer { val p = "outer"; fun q() = "outerq"; inner class Sub : Base(p); inner class Sub2 : Base(q()) }
fun main() { println(Outer().Sub().s); println(Outer().Sub2().s) }
// CASE: and to static members of Java
// FILE: Main.kt
open class V { fun f() = "V" }
open class Base : J() { private companion object : V() }
class Sub : Base() { fun a() = f() }
fun main() = println(Sub().a())
// FILE: J.java
public class J { public static String f() { return "J"; } }
