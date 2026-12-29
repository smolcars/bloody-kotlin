// REJECT: none of the 2 candidates for 'rem' takes (Int)
// No operator extension of a String or a Boolean takes these operands.
operator fun String.rem(x: Long) = 1
operator fun String.rem(x: String) = 1
operator fun Boolean.plus(x: Long) = 1
fun String.div(x: Long) = 1
fun q(n: Int, m: Long?) {
  "s" % n
  "s" % 'c'
  true + n
  true + "s"
  "s" / 3
  true - 1
  "s" * 3
  "s" % m
  "s" % missing
  true + null
}
