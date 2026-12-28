// What a value is known not to be holds through casts, through branches that don't assign it and after one that rules it out again.
enum class E { X, Y, Z }
sealed interface S { val name: String }
interface Loud
class A : S { override val name = "a" }
class B : S, Loud { override val name = "b" }
class C : S { override val name = "c" }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun again(start: E, c: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    if (c) {
        e = next(e)
        if (e == E.X) return "x again"
    }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun cast(start: E?): String {
    var e = start
    if (e == E.X) return "x"
    e!!
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun branch(s: S, c: Boolean): String {
    if (s is A) return "a"
    if (c) { if (s is Loud) print("${s.name}! ") }
    return when (s) { is B -> "b"; is C -> "c" }
}
fun skipped(start: E, other: E?, c: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    var n = 0
    if (c && n++ == 0 && e.name == "Y") print("yes ")
    other ?: print("none ")
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() {
    for (e in E.entries) for (c in listOf(true, false)) println(again(e, c) + " " + skipped(e, if (c) e else null, c))
    for (e in E.entries) println(cast(e))
    for (s in listOf(A(), B(), C())) println(branch(s, true) + branch(s, false))
}
