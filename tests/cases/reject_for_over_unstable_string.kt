// A loop takes an unstable smart cast for not null only, not for another type.
// REJECT: for-loop range must have an 'iterator()' method
class Own { var s: Any = "" }
fun main() { val x = Own(); if (x.s is String) for (e in x.s) println(e) }
