// An assignment ends the smart cast of the range.
// REJECT: not nullable value required
class Own { var l: List<Int>? = null }
fun main() { val x = Own(); if (x.l == null) return; x.l = null; for (e in x.l) println(e) }
