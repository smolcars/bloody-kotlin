// What code has ruled out of a variable ends with its next assignment, wherever that is, and so does its smart cast.
// CASE: inside of a skipped &&
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E, c: Boolean, d: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    if (c || d && e++ == E.Y) println()
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, false, true)) }
// CASE: an if in an elvis
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E, m: Int?, d: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    val n = m ?: if (d) { e = E.X; 1 } else 2
    println(n)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, null, true)) }
// CASE: a nullable variable in an elvis
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E?, m: Int?, other: E?): String {
    var e = start
    if (e == null || e == E.X) return "x"
    val n = m ?: if (other != E.Y) { e = other; 1 } else 2
    println(n)
    return when (e) { null -> "null"; E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, null, E.X)) }
// CASE: a while loop
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    var n = 0
    while (n++ < 2) e = next(e)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: a for loop
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    for (i in 0..1) { e = next(e) }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: a do-while loop
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    var n = 0
    do { e++ } while (n++ < 2)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: the condition of a loop
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    var n = 0
    while (e++ != E.X && n++ < 2) println()
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: the start of a loop
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    for (i in 0..1) {
        println(when (e) { E.Y -> "y"; E.Z -> "z" })
        e = next(e)
    }
    return ""
}
fun main() { println(f(E.Y)) }
// CASE: a try
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    try { e = next(e); error("") } catch (t: IllegalStateException) { println() }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Z)) }
// CASE: a lambda
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    run { e = next(e) }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Z)) }
// CASE: a Boolean
// REJECT: exhaustive
fun f(start: Boolean): String {
    var b = start
    if (b == true) return "true"
    for (i in 0..0) { b = !b }
    return when (b) { false -> "false" }
}
fun main() { println(f(false)) }
// CASE: the other branch of a return
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x" else e = next(e)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Z)) }
// CASE: the rest of a condition
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E): String {
    var e = start
    if (e == E.X || e++ == E.Z) return "x"
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: the other side of an equality
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E): String {
    var e = start
    if (e == run { e = E.X; E.X }) return "x"
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: an entry of another enum with the same name
// REJECT: exhaustive
sealed interface I
enum class A : I { X }
enum class B : I { X }
fun f(start: I, c: Boolean): String {
    var i = start
    if (i == A.X) return "a"
    if (c) {
        i = A.X
        if (i == B.X) return "b"
    }
    return when (i) { B.X -> "b" }
}
fun main() { println(f(B.X, true)) }
// CASE: a smart cast to not null in the other branch of a return
// REJECT: nullable
fun g(): String? = null
fun f(start: String?): Int {
    var x = start
    if (x == null) return 0 else x = g()
    return x.length
}
fun main() { println(f("a")) }
// CASE: a smart cast to not null in the rest of a condition
// REJECT: nullable
fun g(): String? = null
fun f(start: String?): Int {
    var x = start
    if (x != null && run { x = g(); true }) return x.length
    return 0
}
fun main() { println(f("a")) }
// CASE: an argument of a safe call
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
class Box { fun take(e: E) = println(e) }
fun f(start: E, b: Box?): String {
    var e = start
    if (e == E.X) return "x"
    b?.take(e++)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, Box())) }
// CASE: an argument after a contract
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
class Box { fun take(e: E) = println(e) }
fun f(start: E, b: Box?): String {
    var e = start
    if (e == E.X) return "x"
    requireNotNull(b).take(e++)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, Box())) }
// CASE: the value of a safe assignment
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
class Box(var e: E)
fun f(start: E, b: Box?): String {
    var e = start
    if (e == E.X) return "x"
    b?.e = e++
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, Box(E.Z))) }
// CASE: a smart cast in an argument of a safe call
// REJECT: nullable
fun g(): String? = null
class Box { fun take(s: String?) = println(s) }
fun f(start: String?, b: Box?): Int {
    var x = start
    if (x == null) return 0
    b?.take(run { x = g(); x })
    return x.length
}
fun main() { println(f("a", Box())) }
// CASE: the guard of a branch
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E, n: Int): String {
    var e = start
    if (e == E.X) return "x"
    when (n) { 1 if e++ == E.Z -> println("z"); else -> println("other") }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, 1)) }
// CASE: in the branch of a guard
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E, n: Int): String {
    var e = start
    if (e == E.X) return "x"
    return when (n) { 1 if e++ == E.Y -> when (e) { E.Y -> "y"; E.Z -> "z" }; else -> "other" }
}
fun main() { println(f(E.Y, 1)) }
// CASE: a condition of an earlier branch
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E, other: E): String {
    var e = start
    if (e == E.X) return "x"
    return when (other) { e++ -> "same"; else -> when (e) { E.Y -> "y"; E.Z -> "z" } }
}
fun main() { println(f(E.Y, E.Z)) }
// CASE: the second condition of a branch
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E, c: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    when (c) { !c, (e++ == E.Z) -> return "c"; else -> {} }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, true)) }
// CASE: a property of a property
// REJECT: exhaustive
enum class E { X, Y, Z }
class In(val e: E)
class Out(val i: In)
fun f(start: Out, c: Boolean): String {
    var o = start
    if (o.i.e == E.X) return "x"
    if (c) o = Out(In(E.X))
    return when (o.i.e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(Out(In(E.Y)), true)) }
// CASE: a property of a property in a loop
// REJECT: exhaustive
enum class E { X, Y, Z }
class In(val e: E)
class Out(val i: In)
fun f(start: Out): String {
    var o = start
    if (o.i.e == E.X) return "x"
    for (i in 0..1) { o = Out(In(E.X)) }
    return when (o.i.e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(Out(In(E.Y)))) }
// CASE: a condition that a val holds
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    val isX = e == E.X
    for (i in 0..1) {
        if (isX) return "x"
        println(when (e) { E.Y -> "y"; E.Z -> "z" })
        e = next(e)
    }
    return ""
}
fun main() { println(f(E.Z)) }
// CASE: null on one side of a condition
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(e: E?): String {
    if (e != null && e == E.Y || e != E.X && e != E.Z) return when (e) { E.Y -> "y" }
    return "other"
}
fun main() { println(f(null)) }
// CASE: an argument after an if that returns
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun two(a: Int, e: E) = println("$a $e")
fun f(start: E): String {
    var e = start
    two(if (e == E.X) return "x" else 1, e++)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: an argument after a require
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun two(a: Unit, e: E) = println("$a $e")
fun f(start: E): String {
    var e = start
    two(require(e != E.X), e++)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: a branch after a requireNotNull
// REJECT: nullable
fun f(start: String?): Int {
    var x = start
    if (requireNotNull(x).isEmpty()) x = null
    return x.length
}
fun main() { println(f("a")) }
// CASE: a branch after a cast
// REJECT: nullable
fun f(start: Any?): Int {
    var x = start
    if ((x as String).isEmpty()) x = null
    return x.length
}
fun main() { println(f("a")) }
// CASE: a property of the assigned variable
// REJECT: nullable
class Node(val next: Node?)
fun f(start: Node): Node? {
    var n = start
    n = requireNotNull(n.next)
    return n.next.next
}
fun main() { println(f(Node(Node(null)))) }
// CASE: the argument of a safe call before !!
// REJECT: nullable
fun f(start: String?): Int {
    var x = start
    x?.compareTo(run { x = null; "a" })!!
    return x.length
}
fun main() { println(f("a")) }
// CASE: the argument of a safe call whose value a val holds
// REJECT: nullable
fun f(start: String?): Int {
    var x = start
    val n = x?.compareTo(run { x = null; "a" })
    if (n != null) return x.length
    return 0
}
fun main() { println(f("a")) }
// CASE: the subject in a condition
// REJECT: nullable
fun f(start: String?): Int {
    var x = start
    return when (x) { run { x = null; "b" } -> x.length; else -> 0 }
}
fun main() { println(f("b")) }
// CASE: the subject in an earlier condition
// REJECT: nullable
fun f(start: String?): Int {
    var x = start
    return when (x) { run { x = null; "b" } -> 0; "c" -> x.length; else -> 1 }
}
fun main() { println(f("c")) }
// CASE: the receiver of the subject in a condition
// REJECT: nullable
fun f(start: String?): Int {
    var x = start
    return when (x?.length) { run { x = null; 1 } -> x.length; else -> 0 }
}
fun main() { println(f("b")) }
// CASE: a loop around the break
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    var n = 0
    if (e == E.X) return "x"
    outer@ while (true) {
        while (true) {
            if (n++ == 2) break@outer
            e = next(e)
        }
    }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: a finally on the way out of a loop
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E, times: Int): String {
    var e = start
    var n = 0
    if (e == E.X) return "x"
    while (true) {
        try { if (n++ == times) break } finally { e = E.X }
        e = E.Y
    }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, 0)) }
// CASE: an enum entry in a finally
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E, end: E): String {
    var e = start
    if (e == E.X) return "x"
    try { println(e) } finally { e = end }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, E.X)) }
// CASE: a Boolean in a finally
// REJECT: exhaustive
fun f(start: Boolean, end: Boolean): String {
    var b = start
    if (b) return "yes"
    if (b == true) return "yes"
    try { println(b) } finally { b = end }
    return when (b) { false -> "no" }
}
fun main() { println(f(false, true)) }
// CASE: an enum entry that a finally rules out
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E, end: E): String {
    var e = start
    try { println(e) } finally {
        e = end
        if (e == E.X) return "x"
    }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, E.X)) }
// CASE: a finally that assigns what the loop ruled out
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E, end: E): String {
    var e = start
    while (true) {
        try {
            if (e == E.X) return "x"
            break
        } finally { e = end }
    }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, E.X)) }
// CASE: a Boolean that one branch assigns and checks again
// REJECT: exhaustive
fun f(start: Boolean, c: Boolean): String {
    var b = start
    if (b == true) return "yes"
    if (c) {
        b = !b
        if (b == true) return "now"
    }
    return when (b) { false -> "no" }
}
fun main() { println(f(false, false)) }
// CASE: a Boolean that a loop assigns and checks again
// REJECT: exhaustive
fun f(start: Boolean, times: Int): String {
    var b = start
    b = !b
    if (b == true) return "yes"
    for (i in 1..times) {
        b = !b
        if (b == true) return "now"
    }
    return when (b) { false -> "no" }
}
fun main() { println(f(true, 0)) }
// CASE: classes that a branch assigns and checks again
// REJECT: exhaustive
sealed class S
class A : S()
class B : S()
class C : S()
fun f(start: S, next: S, c: Boolean): String {
    var s = start
    if (s is A) return "a"
    if (s is B) return "b"
    if (c) {
        s = next
        if (s is A) return "now a"
        if (s is B) return "now b"
    }
    return when (s) { is C -> "c" }
}
fun main() { println(f(C(), C(), true)) }
// CASE: an enum entry in a lambda in the property of an object
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E, end: E): String {
    var e = start
    if (e == E.X) return "x"
    val o = object { val n = run { e = end; 1 } }
    println(o.n)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, E.X)) }
// CASE: a smart cast in a lambda in the property of an object
// REJECT: nullable
fun f(start: String?, end: String?): Int {
    var x = start
    if (x == null) return 0
    val o = object { val n = run { x = end; 1 } }
    println(o.n)
    return x.length
}
fun main() { println(f("a", null)) }
// CASE: a smart cast in a lambda in the initializer of an object
// REJECT: nullable
fun f(start: String?, end: String?): Int {
    var x = start
    if (x == null) return 0
    println(object { init { run { x = end } } } == null)
    return x.length
}
fun main() { println(f("a", null)) }
// CASE: a finally after a try that asked first
// REJECT: exhaustive
fun g(): Boolean = true
fun f(): String {
    var b = !g()
    try {
        if (b == true) return "yes"
        println(b)
    } finally { b = g() }
    return when (b) { false -> "no" }
}
fun main() { println(f()) }
// CASE: a finally on the way out of a loop whose try asked first
// REJECT: exhaustive
fun g(): Boolean = true
fun f(): String {
    var b = !g()
    while (true) {
        try {
            if (b == true) return "yes"
            break
        } finally { b = g() }
    }
    return when (b) { false -> "no" }
}
fun main() { println(f()) }
// CASE: an enum entry in a finally after a try that asked first
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E): E = E.entries[(e.ordinal + 1) % 3]
fun f(): String {
    var e = next(E.X)
    try { if (e == E.X) return "x" } finally { e = next(E.Z) }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f()) }
// CASE: a smart cast of a property in a finally after a try that asked first
// REJECT: nullable
class O(val s: String?)
fun make(s: String?): O = O(s)
fun f(): Int {
    var o = make("a")
    try { if (o.s == null) return 0 } finally { o = make(null) }
    return o.s.length
}
fun main() { println(f()) }
// CASE: an argument of an object's superclass
// REJECT: exhaustive
enum class E { X, Y, Z }
open class P(val n: Int)
fun f(start: E, end: E, c: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    println(object : P(if (c) { e = end; 1 } else 2) {}.n)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, E.X, true)) }
// CASE: a smart cast in an argument of an object's superclass
// REJECT: nullable
open class P(val n: Int)
fun f(start: String?, end: String?, c: Boolean): Int {
    var x = start
    if (x == null) return 0
    println(object : P(if (c) { x = end; 1 } else 2) {}.n)
    return x.length
}
fun main() { println(f("a", null, true)) }
// CASE: the last argument, after a lambda in the first one
// REJECT: exhaustive
enum class E { X, Y, Z }
fun two(a: Any?, b: Any?) = println("$a $b")
fun f(start: E, end: E): String {
    var e = start
    two(run { e = end; 1 }, if (e == E.X) return "x" else 2)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.X, E.Y)) }
// CASE: in the last argument, after a lambda in the first one
// REJECT: exhaustive
sealed interface S
object A : S
object B : S
object C : S
fun two(a: Any?, b: Any?) = println("$a $b")
fun f(start: S, end: S) {
    var s = start
    two(run { s = end; 1 }, if (s !is A) (when (s) { is B -> "b"; is C -> "c" }) else "a")
}
fun main() { f(A, B) }
// CASE: the last argument, after a lambda in a call in the first one
// REJECT: exhaustive
fun two(a: Any?, b: Any?) = println("$a $b")
fun f(start: Boolean): String {
    var b = start
    two(two(run { b = !b; 1 }, 2), if (b == true) return "true" else 3)
    return when (b) { false -> "false" }
}
fun main() { println(f(true)) }
// CASE: a Boolean in the last argument, after a lambda in the first one
// REJECT: exhaustive
fun two(a: Any?, b: Any?) = println("$a $b")
fun f(start: Boolean, end: Boolean) {
    var b = start
    two(run { b = end; 1 }, if (b != true) (when (b) { false -> "false" }) else "true")
}
fun main() { f(true, false) }
// CASE: another name of a value, assigned on the right of an operator whose left side decides or that returns
// REJECT: nullable
fun f(first: String?, c: Boolean): Int {
    var s = first
    s != null || ((if (c) { s = "abc"; true } else { s = "x"; true }) && return 0)
    return s.length
}
fun main() { println(f("a", true)) }
// CASE: another name of a value, assigned and checked again on the right
// REJECT: nullable
fun f(first: String?, next: String?): Int {
    var s = first
    return if (s != null || run { s = next; true } && s != null) s.length else 0
}
fun main() { println(f("a", null)) }
// CASE: another name of an enum's value, assigned and checked again on the right
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(first: E, next: E): String {
    var e = first
    return if (e != E.X || run { e = next; true } && e != E.X) when (e) { E.Y -> "y"; E.Z -> "z" } else "x"
}
fun main() { println(f(E.X, E.Y)) }
// CASE: an entry that both branches on the right assign
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(first: E, c: Boolean): String {
    var e: E = first
    return if (c && (if (first == E.Z) { e = E.Y; true } else { e = E.Y; true })) when (e) { E.Y -> "y"; E.Z -> "z" } else "x"
}
fun main() { println(f(E.X, true)) }
// CASE: a value that fits the smart cast, but was ruled out
// REJECT: exhaustive
fun f(start: Boolean?, next: Boolean): String {
    var b: Boolean? = start
    if (b == true) { b = next; println("set") } else return "other"
    return when (b) { true -> "true" }
}
fun main() { println(f(true, false)) }
// CASE: an entry that fits the smart cast, but was ruled out
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E?, next: E): String {
    var e: E? = start
    if (e == null || e == E.X) return "x" else { e = next; println("set") }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, E.X)) }
// CASE: a value that fits, assigned by a lambda whose call is done
// REJECT: nullable
fun f(start: String?): Int {
    var s: String? = start
    if (s != null) { run { s = "abc" }; println("set") } else return 0
    return s.length
}
fun main() { println(f("a")) }
// CASE: a value that fits, assigned by the lambda of an inline function without a contract
// REJECT: nullable
fun f(start: String?): Int {
    var s: String? = start
    if (s == null) return 0 else { listOf(1).forEach { s = "abc" }; println("set") }
    return s.length
}
fun main() { println(f("a")) }
// CASE: an object that fits, assigned by a lambda in a branch of its own
// REJECT: exhaustive
sealed interface S
object A : S
object B : S
fun f(start: S, c: Boolean): String {
    var s: S = start
    if (s !is B) return "a" else { if (c) run { s = B }; println("set") }
    return when (s) { is B -> "b" }
}
fun main() { println(f(B, true)) }
// CASE: another name of a variable that a lambda in an earlier argument assigns
// REJECT: exhaustive
sealed interface S
object A : S
object B : S
object C : S
fun two(a: Any?, b: Any?) = println("$a $b")
fun f(start: S, end: S) {
    var s = start
    two(run { s = end; 1 }, if (s !is A) { val y = s; when (y) { is B -> "b"; is C -> "c" } } else "a")
}
fun main() { f(A, B) }
// CASE: a property's property of a variable that a lambda in an earlier argument assigns
// REJECT: exhaustive
enum class E { X, Y, Z }
class In(val e: E)
class Out(val i: In)
fun two(a: Any?, b: Any?) = println("$a $b")
fun f(start: Out, end: Out) {
    var o = start
    two(run { o = end; 1 }, if (o.i.e != E.X) (when (o.i.e) { E.Y -> "y"; E.Z -> "z" }) else "x")
}
fun main() { f(Out(In(E.X)), Out(In(E.Y))) }
// CASE: a value that fits, assigned on one way through a loop in the branch that goes on
// REJECT: nullable
fun f(start: String?, c: Boolean): Int {
    var s: String? = start
    if (s == null) return 0 else { for (i in 1..2) { if (c) s = "a" }; println("set") }
    return s.length
}
fun main() { println(f("abc", true)) }
// CASE: an object that fits, assigned on one way through a loop in the branch that goes on
// REJECT: exhaustive
sealed interface S
object A : S
object B : S
fun f(start: S, c: Boolean): String {
    var s: S = start
    if (s !is B) return "a" else { for (i in 1..2) { if (c) s = B }; println("set") }
    return when (s) { is B -> "b" }
}
fun main() { println(f(B, true)) }
// CASE: a value that fits, assigned by the initializer of an object
// REJECT: nullable
fun f(start: String?): Int {
    var s: String? = start
    if (s == null) return 0 else { val o = object { val n = run { s = "a"; 1 } }; println(o.n) }
    return s.length
}
fun main() { println(f("abc")) }
// CASE: a value that fits, assigned in a loop, beside a local that hides the variable in the last call of the branch
// REJECT: nullable
fun f(start: String?, c: Boolean): Int {
    var s: String? = start
    if (s == null) return 0 else {
        for (i in 1..2) { if (c) s = "a" }
        if (c) { var s = "x"; run { s = "b" } }
    }
    return s.length
}
fun main() { println(f("abc", true)) }
// CASE: a value that fits, assigned in a loop in a later argument, beside a local that hides the variable
// REJECT: nullable
fun two(a: Any?, b: Any?) = println("$a $b")
fun f(start: String?, c: Boolean): Int {
    var s: String? = start
    two(if (s == null) return 0 else 1, if (c) { for (i in 1..2) { if (i > 1) s = "a" }; 1 } else { var s = 1; s = 2; s })
    return s.length
}
fun main() { println(f("abc", true)) }
