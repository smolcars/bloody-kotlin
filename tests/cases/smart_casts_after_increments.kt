// CASE: of numbers and text in a finally block and after it
fun counted(p: Int?): Int { var r = p; if (r == null) return 0; try { r++ } finally { r += 2 }; return r }
fun added(p: Int?): Int { var r = p; if (r == null) return 0; try { r += 1 } finally { r += 2 }; return r }
fun assigned(p: Int?): Int { var r = p; if (r == null) return 0; try { r = 5 } finally { r += 2 }; return r }
fun read(p: Int?): Int { var r = p; if (r == null) return 0; try { r++ } finally { println(r + 2) }; return r }
fun caught(p: Int?): Int { var r = p; if (r == null) return 0; try { r++ } catch (e: Exception) { r += 2 }; return r }
fun both(p: Int?): Int { var r = p; if (r == null) return 0; try { ++r; r / 0 } catch (e: ArithmeticException) { r += 2 } finally { r += 3 }; return r }
fun used(p: Int?): Int { var r = p; if (r == null) return 0; try { println(r++) } finally { println(r++) }; return r }
fun doubled(p: Int?): Int { var r = p; if (r == null) return 0; try { r += r } finally { r += r }; return r }
fun text(p: String?): String { var r = p; if (r == null) return ""; try { r += "a" } finally { r += "b" }; return r }
fun several(p: Int?): Int { var r = p; if (r == null) return 0; try { r -= 1; r *= 3 } finally { r-- }; return r }
fun any(p: Any): Int { var q = p; if (q !is Int) return 0; try { q++ } finally { q += 1 }; return q + 1 }
fun main() {
    println(counted(1)); println(added(1)); println(assigned(1)); println(read(1)); println(caught(1)); println(both(1)); println(used(1)); println(doubled(1))
    println(text("x")); println(several(4)); println(any(1))
}
// CASE: by operator functions in a finally block and after it
class P(val n: Int) { operator fun plus(o: Int) = P(n + o); operator fun inc() = P(n + 1); operator fun dec(): P = P(n - 1) }
class Q { var n = 0; operator fun plusAssign(o: Int) { n += o } }
fun counted(p: P?): P { var r = p; if (r == null) return P(0); try { r++ } finally { r += 2 }; return r }
fun added(p: P?): P { var r = p; if (r == null) return P(0); try { r += 1 } finally { r += 2 }; return r }
fun read(p: P?): P { var r = p; if (r == null) return P(0); try { --r } finally { println(r.n) }; return r }
fun any(p: Any): Int { var r = p; if (r !is P) return 0; try { r++ } finally { println(r.n) }; return r.n }
fun changed(p: Q?): Int { var q = p; if (q == null) return 0; try { q += 1 } finally { q.n += 5 }; return q.n }
fun caught(p: Q?): Int { var q = p; if (q == null) return 0; try { q += 1; error("") } catch (e: Exception) { q.n += 5 }; return q.n }
fun inLambda(p: Q?): Int { var q = p; if (q == null) return 0; try { run { q += 1 } } finally { q.n }; return q.n }
fun main() { println(counted(P(1)).n); println(added(P(1)).n); println(read(P(1)).n); println(any(P(1))); println(changed(Q())); println(caught(Q())); println(inLambda(Q())) }
// CASE: after lambdas that call plusAssign
class Q { var n = 0; operator fun plusAssign(o: Int) { n += o } }
fun two(a: Int, b: Int) = a * 10 + b
fun inRun(): Int { var q: Q? = null; q = Q(); run { q += 1 }; return q.n }
fun inWith(p: Q?): Int { var q = p; if (q == null) return 0; with(3) { q += this }; return q.n }
fun inForEach(p: Q?): Int { var q = p; if (q == null) return 0; listOf(1, 2).forEach { q += it }; return q.n }
fun inLet(p: Q?): Int { var q = p; if (q == null) return 0; val x = q.n.let { q += it; it }; return q.n + x }
fun inApply(p: Q?): Int { var q = p; if (q == null) return 0; q.apply { q += 1 }; return q.n }
fun twice(p: Q?): Int { var q = p ?: return 0; run { q += 1; q += 2 }; return q.n }
fun ofList(p: MutableList<Int>?): Int { var q = p; if (q == null) return 0; run { q += 1 }; return q.size }
fun ofCollection(p: Collection<Int>): Boolean { var q = p; if (q !is MutableList<Int>) return false; run { q += 1 }; return q.add(0) }
fun inArgument(p: Q?): Int { var q = p; if (q == null) return 0; println(two(1, run { q += 1; 1 })); return q.n }
fun inCondition(p: Q?): Int { var q = p; if (q == null) return 0; if (run { q += 1; true }) println("x"); return q.n }
fun asValue(p: Q?): Int { var q = p; if (q == null) return 0; val x = run { q += 1; q }; return q.n + x.n }
fun withReturn(p: Q?, c: Boolean): Int { var q = p; if (q == null) return 0; run { if (c) return@run; q += 1 }; return q.n }
fun main() {
    println(inRun()); println(inWith(Q())); println(inForEach(Q())); println(inLet(Q())); println(inApply(Q())); println(twice(Q())); println(ofList(mutableListOf()))
    println(ofCollection(mutableListOf(4))); println(inArgument(Q())); println(inCondition(Q())); println(asValue(Q())); println(withReturn(Q(), true)); println(withReturn(Q(), false))
}
// CASE: in and after loops with lambdas that change the variable
class P(val n: Int) { operator fun plus(o: Int) = P(n + o); operator fun inc() = P(n + 1) }
class Q { var n = 0; operator fun plusAssign(o: Int) { n += o } }
fun on(f: () -> Unit) { f() }
fun changed(p: Q?): Int { var q = p; if (q == null) return 0; for (i in 1..2) { println(q.n); run { q += 1 }; println(q.n) }; return q.n }
fun withoutBlock(p: Q?): Int { var q = p; if (q == null) return 0; for (i in 1..2) run { q += 1 }; return q.n }
fun inWhile(p: Q?): Int { var q = p; if (q == null) return 0; while (q.n < 3) { run { q += 1 }; println(q.n) }; return q.n }
fun added(p: P?): Int { var q = p; if (q == null) return 0; for (i in 1..2) { println(q.n); run { q += 1 } }; return q.n }
fun counted(p: P?): Int { var q = p; if (q == null) return 0; for (i in 1..2) { println(q.n); run { q++ } }; return q.n }
fun countedLater(p: P?): Int { var q = p; if (q == null) return 0; for (i in 1..2) { println(q.n); on { q++ }; println(q.n) }; return q.n }
fun number(p: Int?): Int { var q = p; if (q == null) return 0; for (i in 1..2) { println(q + 1); run { q += 1 } }; return q + 1 }
fun inObject(p: Q?): Int { var q = p; if (q == null) return 0; for (i in 1..2) { println(q.n); object { init { run { println("init") } } }; q += 1 }; return q.n }
fun main() {
    println(changed(Q())); println(withoutBlock(Q())); println(inWhile(Q())); println(added(P(1))); println(counted(P(1))); println(countedLater(P(1))); println(number(1)); println(inObject(Q()))
}
// CASE: by lambdas of calls that end a branch of a try
class P(val n: Int) { operator fun plus(o: Int) = P(n + o); operator fun inc() = P(n + 1) }
fun last(p: P?): Int { var q = p; if (q == null) return 0; try { println("a"); run { q += 1 } } catch (e: Exception) { println(q.n) }; return q.n }
fun inFinally(p: P?): Int { var q = p; if (q == null) return 0; try { println("a"); run { q++ } } finally { println(q.n) }; return q.n }
fun set(p: P?): Int { var q = p; if (q == null) return 0; try { run { run { q = P(7) }; println("b") } } finally { println(q.n) }; return q.n }
fun argument(p: P?): Int { var q = p; if (q == null) return 0; try { println(run { q += 1; 1 }) } finally { println(q.n) }; return q.n }
fun branch(p: P?, c: Boolean): Int { var q = p; if (q == null) return 0; try { if (c) run { q += 1 } else run { q++ }; println("c") } finally { println(q.n) }; return q.n }
fun nested(p: P?): Int { var q = p; if (q == null) return 0; try { try { run { q += 1 } } catch (e: Exception) { }; println("d") } finally { println(q.n) }; return q.n }
fun again(p: P?): Int { var q = p; if (q == null) return 0; try { run { q += 1 }; q = P(3) } catch (e: Exception) { println(q.n) }; return q.n }
fun asserted(p: P?): Int { var q = p; if (q == null) return 0; try { run { q += 1 }; q!!; println("e") } finally { println(q.n) }; return q.n }
fun checked(p: P?): Int { var q = p; if (q == null) return 0; try { run { q += 1 }; if (q == null) return 1 } catch (e: Exception) { println(q.n) }; return q.n }
fun compared(p: P?): Boolean { var q = p; if (q == null) return false; val same = try { 1 == run { q += 1; 1 } } finally { println(q.n) }; println(q.n); return same }
fun main() {
    println(last(P(1))); println(inFinally(P(1))); println(set(P(1))); println(argument(P(1))); println(branch(P(1), true)); println(branch(P(1), false))
    println(nested(P(1))); println(again(P(1))); println(asserted(P(1))); println(checked(P(1))); println(compared(P(1)))
}
// CASE: in a try where jumps stay in it or in the lambda
class P(val n: Int)
fun notReached(p: P?): Int { var q = p; if (q == null) return 0
    try { run { q = P(4) }; error("x") } catch (e: Exception) { return q.n } }
fun innerBreak(p: P?): Int { var q = p; if (q == null) return 0
    try { for (i in 1..2) { run { q = P(i) }; println(); break }; q = P(3) } finally { println(q.n) }
    return 1 }
fun innerContinue(p: P?): Int { var q = p; if (q == null) return 0
    try { for (i in 1..2) { if (i == 1) continue; run { q = P(i) } }; q = P(3) } finally { println(q.n) }
    return 1 }
fun localReturn(p: P?): Int { var q = p; if (q == null) return 0; try { run { q = P(1); return@run }; q = P(3) } finally { println(q.n) }; return 1 }
fun returnInside(p: P?): Int { var q = p; if (q == null) return 0; try { run { q = P(1); return 1 }; println() } finally { println(q.n) } }
fun returnBefore(p: P?, c: Boolean): Int { var q = p; if (q == null) return 0; try { run { if (c) return 1; q = P(1) }; q = P(3) } finally { println(q.n) }; return 1 }
fun returnAfter(p: P?, c: Boolean): Int { var q = p; if (q == null) return 0; try { run { q = P(1); if (c) return 1 }; q = P(3) } finally { println(q.n) }; return 1 }
fun returnNested(p: P?, c: Boolean): Int { var q = p; if (q == null) return 0; try { run { q = P(1); run { if (c) return 1 } }; q = P(3) } finally { println(q.n) }; return 1 }
fun otherLocalReturn(p: P?, c: Boolean): Int { var q = p; if (q == null) return 0; try { run { q = P(1) }; run { if (c) return@run; println() }; q = P(3) } finally { println(q.n) }; return 1 }
fun forEach(p: P?, c: Boolean): Int { var q = p; if (q == null) return 0; try { run { q = P(1) }; listOf(1).forEach { if (c) return@forEach; println() }; q = P(3) } finally { println(q.n) }; return 1 }
fun innerLoop(p: P?, c: Boolean): Int { var q = p; if (q == null) return 0; try { run { q = P(1) }; while (true) { if (c) break; println() }; q = P(3) } finally { println(q.n) }; return 1 }
fun localFunctions(p: P?, c: Boolean): Int { var q = p; if (q == null) return 0; try { run { q = P(1) }; fun z() { return }; val y = fun(): Int { return 1 }; q = P(3) } finally { println(q.n) }; return 2 }
fun thrown(p: P?, c: Boolean): Int { var q = p; if (q == null) return 0; try { run { q = P(1) }; if (c) throw Exception(); q = P(3) } finally { println(q.n) }; return 2 }
fun main() {
    try { println(notReached(P(1))) } catch (e: Throwable) { println("thrown") }
    println(innerBreak(P(1))); println(innerContinue(P(1))); println(localReturn(P(1))); println(returnInside(P(1)))
    for (c in listOf(true, false)) {
        println(returnBefore(P(1), c)); println(returnAfter(P(1), c)); println(returnNested(P(1), c)); println(otherLocalReturn(P(1), c))
        println(forEach(P(1), c)); println(localFunctions(P(1), c))
        try { println(thrown(P(1), c)) } catch (e: Exception) { println("thrown") }
    }
    println(innerLoop(P(1), true))
}
