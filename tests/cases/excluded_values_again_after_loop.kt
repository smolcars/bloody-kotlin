// A variable that a loop, a `try` or a call assigns isn't what every way out of it rules out again.
enum class E { X, Y, Z }
class Out(val i: In)
class In(val e: E)
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun whileLoop(start: E, times: Int): String {
    var e = start
    var n = 0
    if (e == E.X) return "x"
    while (n++ < times) {
        e = next(e)
        if (e == E.X) return "x again"
    }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun forLoop(start: E, times: Int): String {
    var e = start
    if (e == E.X) return "x"
    for (i in 0..<times) {
        e = next(e)
        if (e == E.X) return "x again"
    }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun doLoop(start: E, times: Int): String {
    var e = start
    var n = 0
    do {
        e = next(e)
        if (e == E.X) return "x again"
    } while (n++ < times)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun left(start: E, times: Int): String {
    var e = start
    var n = 0
    if (e == E.X) return "x"
    while (true) {
        e = next(e)
        if (e == E.X) return "x again"
        if (n++ == times) break
    }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun repeated(start: E, times: Int): String {
    var e = start
    if (e == E.X) return "x"
    for (i in 0..<times) {
        e = next(e)
        if (e == E.X) return "x again"
        if (i == 0) continue
        print("$i ")
    }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun tried(start: E): String {
    var e = start
    if (e == E.X) return "x"
    try {
        e = next(e)
        if (e == E.X) return "x again"
    } finally { print("finally ") }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun nullable(start: E?, times: Int): String {
    var e = start
    if (e == null) return "null"
    for (i in 0..<times) {
        e = if (i == 1) null else next(e!!)
        if (e == null) return "null again"
    }
    return e.name
}
fun property(start: Out, c: Boolean): String {
    // Without its type, K2 knows `o` as another name of `start`.
    var o: Out = start
    if (o.i.e == E.X) return "x"
    if (c) {
        o = Out(In(next(o.i.e)))
        if (o.i.e == E.X) return "x again"
    }
    return when (o.i.e) { E.Y -> "y"; E.Z -> "z" }
}
// At the `break` the variable still has the value with which the round started.
fun leftFirst(start: E, times: Int): String {
    var e = start
    var n = 0
    if (e == E.X) return "x"
    while (true) {
        if (n++ == times) break
        e = next(e)
        if (e == E.X) return "x again"
    }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun leftBeforeNull(start: E?, times: Int): String {
    var e = start
    if (e == null) return "null"
    for (i in 0..9) {
        try { if (i == times) break } finally { print("round $i ") }
        e = if (i == 1) null else next(e!!)
        if (e == null) return "null again"
    }
    return e.name
}
fun main() {
    for (e in E.entries) for (n in 0..2) println("${whileLoop(e, n)} ${forLoop(e, n)} ${doLoop(e, n)} ${left(e, n)} ${repeated(e, n)} ${nullable(e, n)}")
    for (e in E.entries) println("${tried(e)} ${property(Out(In(e)), true)} ${property(Out(In(e)), false)}")
    println(nullable(null, 1))
    for (e in E.entries) for (n in 0..2) println(leftFirst(e, n) + " " + leftBeforeNull(e, n))
}
