// Smart cast of a safe call property to a nullable type narrows both branches, while an unconstrained reified type parameter does not narrow the receiver on `!is`.
// CASE: nullable target narrows safe call property and else receiver
// FILE: Main.kt
class A
class H(val s: Any?)

fun d(x: Any?) = "Any?"
fun d(x: A?) = "A?"

fun test(h: H?): String {
    if (h?.s is A?) {
        if (h != null) return d(h.s)
    } else {
        return "else:" + h.s.toString()
    }
    return "null"
}

fun main() {
    println(test(H(A())))
    println(test(H(null)))
    println(test(H(1)))
    println(test(null))
}

// CASE: unconstrained reified type parameter does not narrow receiver on negated is
// NAMES:
// FILE: Main.kt
class H(val s: Any?)

inline fun <reified T> bad(h: H?): String {
    if (h?.s !is T) {
        return "x" + h.s
    }
    return "is"
}
