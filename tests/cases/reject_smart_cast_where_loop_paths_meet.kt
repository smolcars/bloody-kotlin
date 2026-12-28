// A loop that only changes a variable with an operator keeps its smart cast, but not where the paths out of it or to its condition meet.
// CASE: condition after a continue in a lambda
// REJECT: nullable
class S(val n: Int) { operator fun times(o: Int): S? = null }
fun main() {
    var x: S? = null
    x = S(1)
    do { x *= 1; run { continue } } while (x.n > 5)
}
// CASE: another class in the condition
// REJECT: unresolved reference
class A { operator fun plus(i: Int) = B(); fun ok() = false }
class B
fun main() {
    var x: Any = 0
    x = A()
    do { x += 1; run { continue } } while (x.ok())
}
// CASE: property in the condition
// REJECT: nullable
class P(val v: String?) { operator fun plus(i: Int) = P(null) }
fun main() {
    var x: P? = null
    x = P("a")
    if (x.v == null) return
    do { x += 1; run { continue } } while (x.v.length > 9)
}
// CASE: excluded value after a break
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun main() {
    var e: E? = E.Y
    if (e == null || e == E.X) return
    for (i in 0..1) { e++; break }
    println(when (e) { E.Y -> "y"; E.Z -> "z" })
}
// CASE: excluded value after a do-while loop
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun main() {
    var e: E? = E.Y
    if (e == null || e == E.X) return
    do { e++ } while (false)
    println(when (e) { E.Y -> "y"; E.Z -> "z" })
}
