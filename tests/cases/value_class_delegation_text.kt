// FILE: lib/Lib.kt
package lib
@JvmInline value class LibText(val value: String) : CharSequence by value
class LibRef(value: CharSequence) : CharSequence by value
open class LibOpen(value: CharSequence) : CharSequence by value
open class LibNum : Number() { override fun toInt() = 1; override fun toLong() = 2L; override fun toDouble() = 3.0; override fun toFloat() = 4f; override fun toShort(): Short = 5; override fun toByte(): Byte = 6 }
// FILE: Main.kt
import lib.*
@JvmInline value class S(val value: String) : CharSequence by value
@JvmInline value class Nested(val value: S) : CharSequence by value
@JvmInline value class Bound<T : CharSequence>(val value: T) : CharSequence by value
@JvmInline value class Both(val value: String) : CharSequence by value, Comparable<String> by value
@JvmInline value class Own(val value: String) : CharSequence by value { override val length get() = 9; override fun get(index: Int) = '!' }
@JvmInline value class Declared(val value: String) : CharSequence {
  override val length: Int get() = value.length + 1
  override fun get(index: Int) = value[index] + 1
  override fun subSequence(startIndex: Int, endIndex: Int) = value.subSequence(startIndex, endIndex)
}
class Ref(value: CharSequence) : CharSequence by value
open class Sub(value: CharSequence) : CharSequence by value { override val length get() = 7 }
class SubSub(value: CharSequence) : Sub(value) { override val length get() = super.length + 1; override fun get(index: Int) = 'z' }
abstract class Base : CharSequence { override val length get() = 5; override fun get(index: Int) = 'b' }
class Leaf : Base() { override val length get() = 6; override fun get(index: Int) = super.get(index) + 1; override fun subSequence(startIndex: Int, endIndex: Int) = "leaf" }
open class Num : Number() { override fun toInt() = 1; override fun toLong() = 2L; override fun toDouble() = 3.0; override fun toFloat() = 4f; override fun toShort(): Short = 5; override fun toByte(): Byte = 6 }
class SubNum : Num() { override fun toInt() = super.toInt() + 7; override fun toLong() = 8L }
class SubLib(value: CharSequence) : LibOpen(value) { override val length get() = super.length + 1; override fun get(index: Int) = 'y' }
class SubLibNum : LibNum() { override fun toInt() = super.toInt() + 7 }
fun num(n: Number) = println("${n.toInt()} ${n.toLong()} ${n.toShort()} ${java.math.BigDecimal(n.toInt())}")
fun show(c: CharSequence) = println("${c.length} ${c[1]} ${c.subSequence(0, 2)} ${StringBuilder().append(c, 0, 1)}")
fun main() { println(S("abc").length); val c: CharSequence = S("hey"); println(c.subSequence(0, 2))
  println("${S("abc")[1]} ${S("abc").subSequence(1, 3)} ${S("abc").count { it > 'a' }} ${S("abc")::length.get()} ${S::get.invoke(S("abc"), 2)}")
  println("${Nested(S("abc")).length} ${Bound(S("abc")).length} ${Bound("ab")[1]} ${Both("abc").length} ${Both("abc") < "b"} ${Own("abc").length} ${Own("abc")[0]} ${Declared("abc").length}")
  println("${LibText("abc").length} ${LibText("abc")[2]} ${LibText("abc").subSequence(0, 1)} ${LibRef("abc").length} ${LibRef("abc")[1]} ${Ref("abc").length} ${Ref("abc")[1]} ${Sub("abc").length}")
  for (t in listOf(S("abc"), Nested(S("abc")), Bound("abc"), Both("abc"), Own("abc"), Declared("abc"), LibText("abc"), LibRef("abc"), Ref("abc"), Sub("abc"), SubSub("abc"), Leaf(), SubLib("abc"))) show(t)
  num(Num()); num(SubNum()); num(SubLibNum())
}
