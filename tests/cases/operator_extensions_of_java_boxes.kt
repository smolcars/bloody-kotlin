// The box of a Boolean or a Char that Java gives is unboxed for the receiver of an operator.
import java.util.ArrayList
operator fun Boolean.plus(x: Long) = "BL$x"
operator fun Boolean.plus(x: String) = "BS$x"
operator fun Boolean.compareTo(x: Long) = if (this) 1 else -1
operator fun Char.times(x: Long) = "CL$x"
operator fun Boolean.contains(x: Int) = this
operator fun Boolean.unaryMinus() = "-$this"
operator fun Int.rem(x: String) = "I$this$x"
operator fun Double.rem(x: String) = "D$this$x"
fun main() {
  for (b in ArrayList(listOf(true, false))) { println(b + 3); println(b + "x"); println(b < 3); println(3 in b); println(-b) }
  for (c in ArrayList(listOf('c'))) println(c * 3)
  for (i in ArrayList(listOf(5))) println(i % "x")
  for (d in ArrayList(listOf(1.5))) println(d % "x")
  println(java.lang.Boolean.TRUE < 3); println(java.lang.Boolean.TRUE + 4)
}
