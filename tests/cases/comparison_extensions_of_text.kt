// A literal beside a comparison or a nullable text gets its type from the extension. The members still come first.
operator fun String.compareTo(x: Long) = x.toInt()
operator fun String.compareTo(x: Any) = -1
operator fun Char.compareTo(x: Long) = x.toInt()
operator fun Char.compareTo(x: Any) = -1
operator fun Boolean.compareTo(x: Long) = x.toInt()
operator fun String?.minus(x: Long) = "n$x"
operator fun String?.minus(x: Any) = "na$x"
operator fun String?.times(x: Long) = "n$x"
operator fun String?.times(x: Any) = "na$x"
fun <T> id(x: T): T = x
fun <T> q(s: String?, a: String, c: Char, t: T, k: Any) where T : CharSequence {
  println(s - 3); println(s - id(3)); println(s * 3); println(a * 3); println(a - 3); println(if (k is String) k - 3 else "")
  println(a < "b"); println(a > "b"); println(a < id("b")); println(a >= 3); println(a < 'c'); println(c < 'z'); println(c > 'z'); println(c < 3); println(c < id('z')); 
  println(true < false); println(true > 3); println(true >= true); println(a < (if (c == 'a') "z" else "0")); println(a > (if (c == 'a') 1 else 2))
  if (a in "a".."b") println("in"); println(maxOf(a, "b")); println(s!! < "x"); println(s < "x")
}
fun main() { q("s", "a", 'a', "t", "k") }
