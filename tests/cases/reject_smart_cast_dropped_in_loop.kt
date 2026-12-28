// An assignment in a loop ends the smart cast at the loop's start.
// REJECT: nullable receiver of type Q?
class Q { operator fun plusAssign(o: Int) {} }
fun main() { var q: Q? = null; q = Q(); for (i in 0..1) { q += 2; q = null } }
