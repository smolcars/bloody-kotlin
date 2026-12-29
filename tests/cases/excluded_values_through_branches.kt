// What a value is known not to be holds through casts, through branches that don't assign it and after one that rules it out again.
enum class E { X, Y, Z }
sealed interface S { val name: String }
interface Loud
class A : S { override val name = "a" }
class B : S, Loud { override val name = "b" }
class C : S { override val name = "c" }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
operator fun E.inc() = next(this)
fun onTheRight(start: E, c: Boolean): String {
    var e: E = start
    return if (e != E.X || run { e = next(e); c } && e != E.X) when (e) { E.Y -> "y"; E.Z -> "z" } else "x"
}
fun heldOnTheRight(start: S, end: S, c: Boolean): String {
    var s = start
    val moved = c && run { s = end; true }
    if (s is A) return "a"
    if (moved) return when (s) { is B -> "b, moved"; is C -> "c, moved" }
    return when (s) { is B -> "b"; is C -> "c" }
}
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
    if (c) print("${s.name}! ")
    return when (s) { is B -> "b"; is C -> "c" }
}
fun subclass(s: S): String {
    if (s is Loud) return "loud"
    if (s is B) print("never ")
    return when (s) { is A -> "a"; is C -> "c" }
}
fun skipped(start: E, other: E?, c: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    var n = 0
    if (c && n++ == 0 && e.name == "Y") print("yes ")
    other ?: print("none ")
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun several(e: E): String {
    if (e == E.Y) return "y"
    when (e) { E.X, E.Y -> print("x or y: "); else -> print("z: ") }
    return when (e) { E.X -> "x"; E.Z -> "z" }
}
fun both(e: E, c: Boolean): String {
    if (c) { if (e == E.X) return "x" } else if (e == E.X) return "not c"
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun nullable(b: Boolean?): String {
    if (b == true) return "true"
    if (b != null) print("not null ")
    return when (b) { false -> "false"; null -> "null" }
}
fun checked(b: Boolean, c: Boolean): String {
    if (b == true) return "true"
    if (c && b == false) print("checked ")
    if (c && b == true || !c && b == true) print("never ")
    return when (b) { false -> "false" }
}
sealed interface I
enum class One : I { X }
enum class Two : I { X }
fun two(i: I, c: Boolean): String {
    if (i == One.X) return "one"
    if (c) print("yes ")
    return when (i) { Two.X -> "two" }
}
fun other(start: E): String {
    val e = start
    if (e != E.X) print("not x ") else return "x"
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun count(n: Int?): Int {
    var i = n
    if (i != null && i++ < 5) return i + 1
    return -1
}
fun assigned(start: String?, c: Boolean): Int {
    var x = start
    if (x != null && (if (c) { x = "abc"; true } else false)) return x.length
    return -1
}
// The assignments are never reached.
fun unreached(start: E): String {
    var e = start
    if (e == E.X || e == E.Y) return "x or y"
    var s: String? = e.name
    if (s == null) return "null"
    run {
        when (e) { E.Z -> return@run }
        e = E.X
        s = null
    }
    return when (e) { E.Z -> s + s.length }
}
// The code that assigns `e` or `x` always jumps.
fun assignedBeforeJump(start: E, n: Int?, c: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    val m = n ?: return "no number, ${++e}"
    c || return "$m, ${++e}"
    n.takeIf { it > 1 }?.let {
        e = next(e)
        return "$it, $e"
    }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun checkedInBranch(start: String?, other: String?): Int {
    var x = start
    if (x != null && run { x = other; true }) { if (x == null) return 0 } else return 1
    return x.length
}
fun held(e: E): String {
    val notY = e != E.Y
    if (e == E.X) return "x"
    if (notY) return when (e) { E.Z -> "z" }
    return when (e) { E.Y -> "y" }
}
fun assignedAndReturned(start: String?): Int {
    var x = start
    if (requireNotNull(x).isEmpty()) {
        x = null
        return 0
    }
    return x.length
}
fun subjectAssigned(start: E, c: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    return when (e) { run { if (c) e = next(e); E.Z } -> "z, now $e"; E.Y -> "y, now $e"; E.Z -> "never" }
}
fun inFinally(start: S, end: S): String {
    var s = start
    try { print(s.name) } finally {
        s = end
        if (s is A) return "a"
    }
    return when (s) { is B -> " b"; is C -> " c" }
}
fun assignedInFinally(start: E): String {
    var e = start
    try { print("$e ") } finally { e = E.Y }
    return when (e) { E.Y -> "y at last" }
}
class Held(val e: E, val text: String?)
fun propertiesInFinally(next: Held): String {
    var held = Held(E.X, null)
    try { print(held.e) } finally {
        held = next
        if (held.e == E.X || held.text == null) return " none"
    }
    return " " + held.text.length + when (held.e) { E.Y -> "y"; E.Z -> "z" }
}
fun propertiesInFinallyOfLoop(next: Held): String {
    var held = Held(E.X, null)
    while (true) {
        try { if (held.text != null) break } finally {
            held = next
            if (held.e == E.X || held.text == null) return " none"
        }
    }
    return " " + held.text.length + when (held.e) { E.Y -> "y"; E.Z -> "z" }
}
fun onBothWays(start: Boolean, c: Boolean): String {
    var b = start
    if (c) {
        b = !b
        if (b == true) return "true"
    } else {
        b = b.not()
        if (b == true) return "true too"
    }
    return when (b) { false -> "false" }
}
fun uncalledInObject(start: String?): Int {
    var x = start
    if (x == null) return 0
    val o = object { val empty = lazy { "" } }
    val n = x.length
    x = o.empty.value
    return n + x.length
}
// The initializers of an object run before the code after it assigns `e`.
fun inInitializer(start: E): String {
    var e = start
    val o = object { val name = if (e != E.X) when (e) { E.Y -> "y"; E.Z -> "z" } else "x" }
    e = E.X
    return o.name + e.name
}
fun main() {
    for (c in listOf(true, false)) println(heldOnTheRight(B(), C(), c) + heldOnTheRight(A(), B(), c) + heldOnTheRight(C(), A(), c))
    for (e in E.entries) println(inInitializer(e))
    for (s in listOf(A(), B(), C())) println(inFinally(A(), s))
    println(assignedInFinally(E.X))
    for (e in E.entries) for (text in listOf("abc", null)) println(propertiesInFinally(Held(e, text)) + propertiesInFinallyOfLoop(Held(e, text)))
    for (b in listOf(true, false)) println(onBothWays(b, true) + " " + onBothWays(b, false))
    println(uncalledInObject("abc"))
    for (e in E.entries) println(held(e) + " " + subjectAssigned(e, true) + " " + subjectAssigned(e, false))
    for (e in E.entries) println(assignedBeforeJump(e, null, true) + ", " + assignedBeforeJump(e, 1, false) + ", " + assignedBeforeJump(e, 1, true) + ", " + assignedBeforeJump(e, 2, true))
    println(listOf(checkedInBranch("a", "bc"), checkedInBranch("a", null), checkedInBranch(null, "bc"), assignedAndReturned(""), assignedAndReturned("abcd")))
    for (e in E.entries) println(unreached(e))
    for (e in E.entries) for (c in listOf(true, false)) println(again(e, c) + " " + skipped(e, if (c) e else null, c))
    for (e in E.entries) println(cast(e))
    for (e in E.entries) println(onTheRight(e, true) + " " + onTheRight(e, false))
    for (s in listOf(A(), B(), C())) println(branch(s, true) + branch(s, false))
    for (s in listOf(A(), B(), C())) println(subclass(s))
    for (e in E.entries) println(several(e) + " " + both(e, true) + " " + both(e, false))
    for (c in listOf(true, false)) println(two(One.X, c) + " " + two(Two.X, c) + " " + assigned("a", c) + " " + assigned(null, c))
    for (e in E.entries) println(other(e))
    for (b in listOf(true, false, null)) println(nullable(b))
    for (b in listOf(true, false)) println(checked(b, true) + " " + checked(b, false))
    for (n in listOf(null, 1, 7)) println(count(n))
}
