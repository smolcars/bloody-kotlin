// CASE: that give another type in a try
// REJECT: nullable receiver of type P?
// REJECT: unresolved reference: n
// REJECT: operator '+' cannot be applied to Int? and Int
class P(val n: Int) { operator fun minus(o: Int): P? = P(n - o); operator fun plus(o: Int): Any = P(n - o) }
fun minus(p: P?): Int { var r = p; if (r == null) return 0
    try { r -= 1 } finally { r.n }
    return 1 }
fun plus(p: Any?): Int { var r = p; if (r !is P) return 0
    try { r += 1 } finally { r.n }
    return 1 }
fun nullBetween(p: Int?): Int { var r = p; if (r == null) return 0
    try { r++; r = null; r = 1 } finally { r + 2 }
    return 1 }
fun assertedInTry(p: Int?): Int { var r = p
    try { r!!; r++ } finally { r + 1 }
    return 1 }
fun main() {}
// CASE: in lambdas that assign
// REJECT: nullable receiver of type P?
// REJECT: nullable receiver of type Q?
// REJECT: smart cast to 'P' is impossible
// REJECT: smart cast to 'Q' is impossible
class P(val n: Int) { operator fun plus(o: Int) = P(n + o); operator fun inc() = P(n + 1) }
class Q { var n = 0; operator fun plusAssign(o: Int) { n += o } }
fun two(a: Int, b: Int) = a * 10 + b
fun on(f: () -> Unit) { f() }
fun counted(p: P?): Int { var q = p; if (q == null) return 0
    run { q++ }
    return q.n }
fun added(p: P?): Int { var q = p; if (q == null) return 0
    run { q += 1 }
    return q.n }
fun inForEach(p: P?): Int { var q = p; if (q == null) return 0
    listOf(1).forEach { q += 1 }
    return q.n }
fun inArgument(p: P?): Int { var q = p; if (q == null) return 0
    return two(run { q += 1; 1 }, q.n) }
fun assignedToo(p: Q?): Int { var q = p; if (q == null) return 0
    run { q += 1; q = Q() }
    return q.n }
fun assignedNull(p: Q?): Int { var q = p; if (q == null) return 0
    try { run { q += 1; q = null } } finally { q.n }
    return 1 }
fun inFunction(p: Q?): Int { var q = p; if (q == null) return 0
    fun change() { q += 1 }
    return q.n }
fun later(p: Q?): Int { var q = p; if (q == null) return 0
    on { q += 1 }
    return q.n }
fun main() {}
// CASE: that a lambda gives
// REJECT: nullable receiver of type Q?
// REJECT: unresolved reference: r2
interface R { val r: Int }
interface R2 { val r2: Int }
class Q { var n = 0; operator fun plusAssign(o: Int) { n += o } }
operator fun R.plusAssign(o: Int) { }
fun checked(p: Q?): Int { var q = p
    run { if (q == null) return 0; q += 1 }
    return q.n }
fun checkedAgain(p: Any?): Int { var q = p; if (q !is R) return 0
    run { if (q !is R2) return 0; q += 1 }
    q.r
    return q.r2 }
fun main() {}
// CASE: in loops with lambdas
// REJECT: nullable receiver of type P?
// REJECT: operator '+' cannot be applied to Int? and Int
class P(val n: Int) { operator fun plus(o: Int) = P(n + o); operator fun inc() = P(n + 1) }
fun added(p: P?): Int { var q = p; if (q == null) return 0
    for (i in 1..2) { q.n
        run { q += 1 }
        q.n }
    return 1 }
fun assigned(p: P?): Int { var q = p; if (q == null) return 0
    for (i in 1..2) {
        q.n
        run { q = P(1) } }
    return 1 }
fun number(p: Int?): Int { var q = p; if (q == null) return 0
    for (i in 1..2) { run { q += 1 }
        q + 1 }
    return 1 }
fun main() {}
// CASE: in a try after calls with lambdas
// REJECT: nullable receiver of type P?
class P(val n: Int) { operator fun plus(o: Int) = P(n + o); operator fun inc() = P(n + 1) }
fun followed(p: P?): Int { var q = p; if (q == null) return 0
    try { run { q += 1 }; println() } catch (e: Exception) { q.n }
    return q.n }
fun counted(p: P?): Int { var q = p; if (q == null) return 0
    try { run { q++ }; println() } finally { q.n }
    return q.n }
fun assigned(p: P?): Int { var q = p; if (q == null) return 0
    try { run { q = P(1) }; println() } catch (e: Exception) { q.n }
    return q.n }
fun value(p: P?): Int { var q = p; if (q == null) return 0
    try { val z = run { q = P(1); 1 } } finally { q.n }
    return q.n }
fun receiver(p: P?): Int { var q = p; if (q == null) return 0
    try { run { q += 1; 1 }.hashCode() } finally { q.n }
    return q.n }
fun left(p: P?): Int { var q = p; if (q == null) return 0
    try { run { q += 1 }; if (q == null) return 1 } finally { q.n }
    return 1 }
fun inCatch(p: P?): Int { var q = p; if (q == null) return 0
    try { println() } catch (e: Exception) { run { q += 1 }; println() } finally { q.n }
    return q.n }
fun main() {}
// CASE: in a try that throws or that jumps leave
// REJECT: nullable receiver of type P?
class P(val n: Int)
fun nullThenThrown(p: P?): Int { var q = p; if (q == null) return 0
    try { run { q = null }; error("x") } catch (e: Exception) { return q.n } }
fun nullThenAssigned(p: P?): Int { var q = p; if (q == null) return 0
    try { run { q = null }; check(false); q = P(3) } catch (e: Exception) { return q.n }
    return 1 }
fun nullable(p: P?, r: P?): Int { var q = p; if (q == null) return 0
    try { run { q = r }; check(false); q = P(3) } catch (e: Exception) { return q.n }
    return 1 }
fun nullThenReturned(p: P?): Int { var q = p; if (q == null) return 0
    try { run { q = null; return 1 }; println() } finally { q.n } }
fun nullInNested(p: P?): Int { var q = p; if (q == null) return 0
    try { run { run { q = null }; q = P(2) }; q = P(3) } finally { q.n }
    return 1 }
fun returned(p: P?, c: Boolean): Int { var q = p; if (q == null) return 0
    try { run { q = P(1) }; run { if (c) return 1 }; q = P(3) } finally { q.n }
    return 1 }
fun returnedFromLambda(p: P?, c: Boolean): Int { var q = p; if (q == null) return 0
    run { try { run { q = P(1) }; if (c) return@run; q = P(3) } finally { q.n } }
    return 1 }
fun broken(p: P?): Int { var q = p; if (q == null) return 0
    for (i in 1..2) { try { run { q = P(i) }; println(); break } finally { q.n } }
    return 1 }
fun main() {}
