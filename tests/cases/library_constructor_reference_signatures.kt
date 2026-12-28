// References to constructors of a library that have or take a value class: their signatures, by which reflection
// finds them.
import lib.*
import kotlin.jvm.internal.FunctionReference

@JvmInline value class Own(val n: Int)

fun signature(f: Any) = (f as FunctionReference).signature
fun main() {
    println(signature(::Own)); println(signature(::Num)); println(signature(::Text)); println(signature(::Nested)); println(signature(::Maybe))
    println(signature(::Pair2)); println(signature(::plain)); println(signature(Num::add)); println(signature(::boxed))
    val make: (Int) -> Num = ::Num
    println(make(3).n + ::Num.invoke(4).n)
    println(::Text.name)
    val second: (String, Int) -> Two = ::Two
    println(signature(second)); println(second("ab", 1).n)
    println(signature(::Defaults)); println(signature(Outer()::In))
    val none: () -> Defaults = ::Defaults
    println(none().a.n)
    val generic: (List<Num>) -> Generic<Num> = ::Generic
    println(signature(generic))
}
// FILE: lib/Lib.kt
package lib
@JvmInline value class Num(val n: Int) { fun add(o: Num) = Num(n + o.n) }
@JvmInline value class Text(val s: String)
@JvmInline value class Nested(val n: Num)
@JvmInline value class Maybe(val n: Num?)
class Pair2(val a: Num, val b: Int)
fun plain(n: Num) = n
fun boxed(n: Num?): Num? = n
@JvmInline value class Two(val n: Int) { constructor(s: String, m: Int) : this(s.length + m) }
class Defaults(val a: Num = Num(1), val b: String = "")
class Outer { inner class In(val n: Num) }
@JvmInline value class Generic<T>(val l: List<T>)
