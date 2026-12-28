// A check of `box?.value` says nothing of a value that may be another one at the next read, or of a box that may be null.
// CASE: a property that is a var
// REJECT: smart cast to 'Q' is impossible
interface Q { fun q(): Int }
class Box(var v: Any?)
fun f(y: Box?): Int { if (y?.v !is Q) return 0; return y.v.q() }
fun main() { println(f(null)) }
// CASE: a property with a getter
// REJECT: smart cast to 'Q' is impossible
interface Q { fun q(): Int }
class Box(val w: Any?) { val v: Any? get() = w }
fun f(y: Box?): Int { if (y?.v !is Q) return 0; return y.v.q() }
fun main() { println(f(null)) }
// CASE: a box that was assigned since
// REJECT: unresolved reference 'q'
interface Q { fun q(): Int }
class Box(val v: Any?)
fun <T> next(value: T): T = value
fun f(start: Box): Int { var y: Box = next(start); if (y?.v !is Q) return 0; y = next(start); return y.v.q() }
fun main() { println(f(Box(1))) }
// CASE: a box that may be null
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed
interface Q { fun q(): Int }
class Box(val v: Any?)
fun f(y: Box?): Int { if (y?.v !is Q?) return 0; return y.v?.q() ?: 1 }
fun main() { println(f(null)) }
// CASE: a value that may be null
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed
interface Q { fun q(): Int }
class Box(val v: Any?)
fun f(y: Box?): Int { if (y?.v !is Q?) return 0; return y?.v.q() }
fun main() { println(f(null)) }
// CASE: another box
// REJECT: unresolved reference 'q'
interface Q { fun q(): Int }
class Box(val v: Any?)
fun f(y: Box?, z: Box): Int { if (y?.v !is Q) return 0; return z.v.q() }
fun main() { println(f(null, Box(1))) }
// CASE: an entry that wasn't ruled out
// REJECT: exhaustive
enum class E { X, Y, Z }
class Box(val e: E)
fun f(y: Box?): Int { if (y?.e == E.X) return 0; return when (y?.e) { E.Y -> 1; E.Z -> 2 } }
fun main() { println(f(null)) }
