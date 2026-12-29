// `"s" % 3` has no member to call, so the `3` gets its type from the extension that is chosen, as in `"s".rem(3)`.
operator fun String.rem(x: Long) = "long $x"
operator fun String.rem(x: Any) = "any $x"
operator fun Boolean.plus(x: Long) = "long $x"
operator fun Boolean.plus(x: Any) = "any $x"
operator fun Char.times(x: Long) = "long $x"
operator fun Char.times(x: Any) = "any $x"
class V
operator fun V.times(x: Long) = "long $x"
operator fun V.times(x: Any) = "any $x"
operator fun V.contains(x: Long) = true
operator fun V.contains(x: Any) = false
operator fun V.get(x: Long) = "long"
operator fun V.get(x: Any) = "any"
operator fun V.rangeTo(x: Long) = "long"
operator fun V.rangeTo(x: Any) = "any"
operator fun String.minus(x: Byte) = "byte $x"
operator fun String.minus(x: Any) = "any $x"
infix fun String.foo(x: Long) = "long $x"
infix fun String.foo(x: Any) = "any $x"
fun <T> id(x: T): T = x
fun main() {
  println("s" % 3); println("s" % id(3)); println("s".rem(3)); println("s" % (if (id(true)) 1 else 2)); println("s" % 3L); println("s" % 'c')
  println(true + 3); println(true + id(3)); println('c' * 3); println('c' * id(3)); println(true.plus(3)); println(true.plus(id(3)))
  println(V() * 3); println(V() * id(3)); println(3 in V()); println(id(3) in V()); println(V()[3]); println(V()[id(3)]); println(V()..3); println(V()..id(3))
  println("s" - 3); println("s" - id(3)); println("s" foo 3); println("s" foo id(3)); println("s" % -3); println("s" % (1 + 2)); println("s" % (3)); println("s" - 300)
}
