// Operators that a String, a Char and a Boolean have by extensions beside those that are members.
operator fun String.compareTo(x: Long) = x.toInt()
operator fun String.compareTo(x: Any) = -1
operator fun Boolean.compareTo(x: Long) = x.toInt()
operator fun Boolean.compareTo(x: Any) = -1
operator fun Char.plus(x: Any) = "any"
operator fun Char.minus(x: Any) = "any"
operator fun String.times(n: Int) = repeat(n)
operator fun Int.times(s: String) = s.repeat(this)
operator fun <T> String.div(x: T): List<T> = listOf(x)
operator fun String?.minus(x: Long) = "n$x"
operator fun String?.minus(x: Any) = "na$x"
operator fun Boolean.minus(f: () -> Int) = f()
operator fun Boolean.div(x: Byte) = "b"
operator fun Boolean.div(x: Short) = "s"
fun main() {
  println("s" < 3); println("s" > 3); println(true > 3); println(true < 3); println('a' + 1); println('a' + 1L); println('a' - 'b'); println('a' - "s")
  println("ab" * 3); println(3 * "ab"); println("ab" * 2 * 2 + "x"); val l: List<Long> = "s" / 3; println(l); println("s" / 3 / 4)
  println("s" - 3); val s: String? = null; println(s - 3); println(true - { 4 }); println(true / 3)
  var t = "a"; t *= 3; println(t); val r: Any = "s" / null; println(r); println("s" / (if (t == "") 1 else "x"))
  println("s" / listOf(1, 2)); println(("s" / 'c')[0])
}
operator fun List<Any?>.div(x: Any) = "list $x"
