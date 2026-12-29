// What a Boolean `val` or the value of a safe call says of a variable ends with its next assignment, and says nothing where it's the other way round.
// CASE: a variable that was assigned after the val
// REJECT: unresolved reference: p
interface P { fun p(): Int }
interface Q { fun q(): Int }
fun <T> next(value: T): T = value
fun f(start: Any): Int { var x = next(start); val b = x is P; x = next(start); if (x !is Q) return 0; return if (b) x.p() + x.q() else x.q() }
fun main() { println(f(1)) }
// CASE: a variable that was assigned after both
// REJECT: unresolved reference: p
interface P { fun p(): Int }
interface Q { fun q(): Int }
fun <T> next(value: T): T = value
fun f(start: Any): Int { var x = next(start); val b = x is P; if (x !is Q) return 0; x = next(start); return if (b) x.p() else 0 }
fun main() { println(f(1)) }
// CASE: a variable that was assigned after a safe call
// REJECT: unresolved reference: p
interface P { fun p(): Int }
interface Q { fun q(): Int }
fun <T> next(value: T): T = value
fun f(start: Any?): Int { var x = next(start); val n = (x as? P)?.p(); x = next(start); if (x !is Q?) return 0; return if (n != null) x.p() else 0 }
fun main() { println(f(1)) }
// CASE: the val is false
// REJECT: unresolved reference: p
interface P { fun p(): Int }
interface Q { fun q(): Int }
fun f(x: Any): Int { val b = x is P; if (x !is Q) return 0; return if (b) x.q() else x.p() }
fun main() { println(f(1)) }
// CASE: the check since only holds on one way
// REJECT: unresolved reference: q
interface P { fun p(): Int }
interface Q { fun q(): Int }
fun f(x: Any, c: Boolean): Int { val b = x is P; if (c) { if (x !is Q) return 0 }; return if (b) x.p() + x.q() else 0 }
fun main() { println(f(1, true)) }
// CASE: null where the val is false
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver of type Q?
interface Q { fun q(): Int }
fun f(x: Any?): Int { val b = x != null; if (x !is Q?) return 0; return if (b) 0 else x.q() }
fun main() { println(f(1)) }
// CASE: a cast in an object before its initializer assigns the variable
// REJECT: unresolved reference: p
interface P { fun p(): Int }
interface Q { fun q(): Int }
fun <T> next(value: T): T = value
fun f(start: Any): Int { var x = next(start); val o = object { val a = x as P; init { x = next(start); x as Q } }; return x.p() }
fun main() { println(f(1)) }
