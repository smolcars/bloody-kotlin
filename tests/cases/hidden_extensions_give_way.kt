// CASE: to others
@Deprecated("", level = DeprecationLevel.HIDDEN)
fun String.trim() = "own"
@Deprecated("", level = DeprecationLevel.HIDDEN)
fun List<Int>.size2() = "own"
fun Any.size2() = "any"
object O { @Deprecated("", level = DeprecationLevel.HIDDEN) fun String.trim() = "O"
  @Deprecated("", level = DeprecationLevel.HIDDEN) operator fun String.minus(o: String) = "O"
  fun f() = " o ".trim() + ("a" - "b") }
operator fun String.minus(o: String) = "top$o"
class K { @Deprecated("", level = DeprecationLevel.HIDDEN) fun uppercase() = "K" 
  @Deprecated("", level = DeprecationLevel.HIDDEN) fun q() = "K"
  fun f() = q() + with(this) { q() } }
fun K.uppercase() = "ext"
fun q() = "topq"
fun main() { println(" a ".trim()); println(listOf(1).size2()); println(O.f()); println(K().uppercase()); println(K().f()) }
// CASE: in destructuring declarations, properties and loops
@Deprecated("", level = DeprecationLevel.HIDDEN)
val String.length2 get() = "own"
val Any.length2 get() = "any"
class B(val n: Int)
@Deprecated("", level = DeprecationLevel.HIDDEN)
operator fun B.component1() = "hidden"
object P { operator fun B.component1() = "P"
  fun f() { val (a) = B(1); println(a) } }
class I2 { var i = 0; @Deprecated("", level = DeprecationLevel.HIDDEN) operator fun hasNext() = true
   operator fun next() = i++ }
operator fun I2.hasNext() = i < 3
operator fun B.iterator() = I2()
fun main() { println("a".length2); P.f(); for (e in B(1)) println(e) }
// CASE: in loops over text, collections and maps
@Deprecated("", level = DeprecationLevel.HIDDEN)
operator fun String.iterator() = listOf("own").iterator()
@Deprecated("", level = DeprecationLevel.HIDDEN)
operator fun <T> List<T>.iterator() = listOf("own list").iterator()
class M : Iterable<Int> { override fun iterator() = listOf(1, 2).iterator() }
class I { @Deprecated("", level = DeprecationLevel.HIDDEN) operator fun iterator() = listOf("hidden member").iterator() }
operator fun I.iterator() = listOf("extension").iterator()
@Deprecated("", level = DeprecationLevel.HIDDEN)
operator fun Map<Int, Int>.iterator() = listOf("own map").iterator()
class S { @Deprecated("", level = DeprecationLevel.HIDDEN) operator fun String.iterator() = listOf("member").iterator()
  fun f() { for (e in "cd") println(e) } }
fun main() { for (e in "ab") println(e); for (e in listOf(1)) println(e); for (e in M()) println(e); for (e in I()) println(e); for (e in mapOf(1 to 2)) println(e); S().f() }
