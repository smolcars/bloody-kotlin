// LIBRARY: friend
// A getter may return anything each time.
// REJECT: smart cast to 'Int' is impossible
import lib.*
fun take(i: Int) = i
fun f(x: Same) = if (x.d != null) take(x.d) else 0
fun main() {}
// FILE: lib/Lib.kt
package lib
interface I { val o: Int? }
open class Op : I { override val o: Int? = 1; open val w: Int? = 2; open val d: Int? get() = 1; open var m: Int? = 1 }
class Same : Op()
