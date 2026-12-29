// Companion objects and functions of the library by the names that the code gives them.
// FILE: Main.kt
// CASE: extension of the companion object of Enum
fun Enum.Companion.ext() = "ext"
val Enum.Companion.v get() = "v"
enum class E { A; fun f() = ext(); fun g() = v }
class C { fun h() = Enum.ext() + Enum.v }

fun main() {
    println(E.A.f() + E.A.g() + C().h())
    val companion = Enum
    println(companion.ext())
    println(with(Enum) { ext() })
    println((Enum::ext)())
    println(kotlin.Enum.ext())
    println(java.lang.Enum.valueOf(E::class.java, "A"))
    println(Enum.Companion === Enum)
}
// CASE: class of the program with the name Enum
class Enum { companion object { fun f() = "own"; val v = "own value" } }

fun main() {
    println(Enum.f() + Enum.v + Enum.Companion.f())
    val companion = Enum
    println(companion.f())
}
// CASE: import of the companion object of a number
import kotlin.Int.Companion
import kotlin.String.Companion as Text

fun Companion.largest() = MAX_VALUE
fun Text.name() = "text"

fun main() {
    println(Companion.MAX_VALUE)
    println(Companion.largest())
    println(Int.largest())
    println(Text.name() + String.name())
    val companion = Companion
    println(companion === Int)
}
// CASE: import of a function that makes an array
import kotlin.arrayOf as a
import kotlin.arrayOfNulls as nulls
import kotlin.emptyArray as none
import kotlin.intArrayOf as ints

fun main() {
    println(a(1, 2).size)
    println(ints(1, 2, 3).sum())
    println(none<String>().size)
    println(nulls<String>(3).toList())
    val x: Array<String> = a("x")
    println(x[0])
}
// CASE: function of an interface beside a private one of the superclass
interface I { fun f() = "I"; val v get() = "Iv"; fun h(x: Any) = "Ih" }
open class S {
    private fun f() = "S"
    private val v = "Sv"
    private fun h(x: String) = "Sh"
    fun own() = f() + v + h("")
    fun ofClass(s: S) = if (s is C) s.f() + s.h("") else "no"
    fun ofInterface(s: S) = if (s is I) s.f() else "no"
    fun given(c: C) = c.f() + c.h("")
    fun self() = if (this is C) f() + this.h("") else "no"
}
class C : S(), I { fun g() = f() + v + h("") + this.f() + super<I>.f() }

fun main() {
    val c = C()
    println(c.f() + c.v + c.h("") + c.g() + c.own())
    println(with(c) { f() + v })
    println(c.ofClass(c) + c.ofInterface(c) + c.given(c) + c.self())
}
// CASE: static methods of the Java classes that Kotlin has its own for
// MESSAGES: -Xrender-internal-diagnostic-names
import java.lang.CharSequence as JSeq
import java.lang.Enum as JEnum

enum class E { A }
typealias Alias<T> = java.lang.Enum<T>

fun f(s: String, c: Class<E>) {
    Enum.valueOf(c, "A")
    kotlin.Enum.valueOf(c, "A")
    java.lang.Enum.valueOf(c, "A")
    JEnum.valueOf(c, "A")
    Alias.valueOf(c, "A")
    String.valueOf(1)
    java.lang.String.valueOf(1)
    CharSequence.compare(s, s)
    java.lang.CharSequence.compare(s, s)
    JSeq.compare(s, s)
    List.of(1)
    java.util.List.of(1)
}

fun main() {}
