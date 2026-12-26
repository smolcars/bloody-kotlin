import a.ubyte
import a.ulong
import a.long

// A number passed for a Comparable of another type it fits stays an Int or UInt.
fun of(x: Comparable<Long>) = x::class.simpleName
fun ofByte(x: Comparable<Byte>?) = x!!::class.simpleName
fun ofShort(vararg x: Comparable<Short>) = x.map { it::class.simpleName }
fun ofUByte(x: Comparable<UByte>) = x::class.simpleName
fun ofULong(x: Comparable<ULong>) = x::class.simpleName
class Holder<T>(x: Comparable<UShort>) {
    val name = x::class.simpleName
    fun of(x: Comparable<T>) = x::class.simpleName
    infix fun with(x: Comparable<Long>) = x::class.simpleName
    operator fun get(x: Comparable<Long>) = x::class.simpleName
}

// The most specific one it fits is chosen. It isn't an Int first.
fun long(x: Comparable<Long>) = "comparable"
fun long(x: Long) = "long"
fun any(x: Comparable<Long>) = "comparable"
fun any(x: Any) = "any"
fun <T> generic(x: Comparable<UByte>) = "comparable"
fun <T> generic(x: T) = "generic"
fun Holder<Byte>.of(x: Int) = "extension"

fun String.ubyte(x: UInt) = "own"
fun String.ulong(x: UInt) = "own"
fun String.long(x: Int) = "own"

fun main() {
    println("${of(1)} ${of(+1)} ${of(-(-1))} ${of(1 + 2)} ${of(1.plus(2))} ${of((1))} ${of(3000000000)} ${ofByte(-128)}")
    println("${ofShort(1, -(2), 32767)} ${ofUByte(255u)} ${ofULong(1u)} ${ofULong(1uL)}")
    val holder = Holder<Byte>(65535u)
    println("${holder.name} ${holder.of(1)} ${holder.of(128)} ${holder with 1} ${holder[1]}")
    println("${long(1)} ${long(1 + 2)} ${any(1)} ${any(1L)} ${any("")} ${generic<Any>(1u)} ${generic<Any>(256u)}")
    println("".ubyte(1u) + " " + "".ubyte(256u) + " " + "".ulong(1u) + " " + "".long(1) + " " + "".long(1 + 2))
}
// FILE: a/A.kt
package a
fun String.ubyte(x: Comparable<UByte>) = "imported"
fun String.ulong(x: Comparable<ULong>) = "imported"
fun String.long(x: Comparable<Long>) = "imported"
