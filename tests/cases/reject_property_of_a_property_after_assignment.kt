// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver of type L?
// The assignment to `n` ends the smart cast of `n.next.next` too, also where it is one of several paths.
class L(val next: L?, val v: Any)
fun afterIf(a: L, c: Boolean): Any {
    var n = a
    if (n.next != null && n.next.next != null) {
        if (c) n = L(L(null, 1), 2)
        if (n.next != null) return n.next.next.v
    }
    return 0
}
fun afterLoop(a: L, c: Boolean): Any {
    var n = a
    if (n.next != null && n.next.next != null) {
        while (c) { n = L(L(null, 1), 2); break }
        if (n.next != null) return n.next.next.v
    }
    return 0
}
