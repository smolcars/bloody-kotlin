fun later(f: () -> Unit) { f() }
inline fun now(f: () -> Unit) { f() }
fun take(s: String) = println("took $s")
fun show(x: Any) = println("took $x")
fun fail(s: String): String = throw IllegalStateException(s)
class Rounds(var left: Int) { fun next(): Boolean = left-- > 0 }
class Taken { fun next() = this; operator fun invoke() = this }
open class Counted(val count: Int)
class Named(val name: String, val other: String?)
fun <T> gather(f: MutableList<T>.() -> Unit): List<T> = mutableListOf<T>().apply(f)
// CASE: variable that is still an alias after code that assigns it and jumps
fun branch(t: String?, isAsked: Boolean): Int {
    val r = t
    var n = r
    if (isAsked) { n = "a"; return n.length }
    if (n != null) return r.length
    return -1
}
fun otherBranch(t: String?, isAsked: Boolean): Int {
    val r = t
    var n = r
    if (isAsked) n = "ab" else if (n != null) return r.length
    return n?.length ?: -1
}
fun branchOfWhen(t: String?, isAsked: Boolean): Int {
    val r = t
    var n = r
    when { isAsked -> { n = "abc"; return n.length } }
    if (n != null) return r.length
    return -1
}
fun catchBlock(t: String?, isAsked: Boolean): Int {
    val r = t
    var n = r
    try { if (isAsked) fail("no") } catch (e: Exception) { n = "abcd"; return n.length }
    if (n != null) return r.length
    return -1
}
fun rightSide(t: String?, isAsked: Boolean): Int {
    val r = t
    var n = r
    isAsked || run { n = "a"; return 5 }
    if (n != null) return r.length
    return -1
}
fun lambdaInPlace(t: String?, isAsked: Boolean): Int {
    var a = t
    var r: String? = null
    r = a
    run { if (isAsked) { r = "abcdef"; return r.length } }
    if (r != null) return a.length
    return -1
}
fun main() {
    for (get in listOf(::branch, ::otherBranch, ::branchOfWhen, ::catchBlock, ::rightSide, ::lambdaInPlace)) {
        println("${get("text", false)} ${get("text", true)} ${get(null, false)} ${get(null, true)}")
    }
}
// CASE: variable that is an alias at the end of all ways through the code
fun branches(t: String?, z: String?, isAsked: Boolean): Int {
    var a = t
    var r = a
    if (isAsked) { r = z; r = a }
    if (r != null) return a.length
    return -1
}
fun condition(t: String?, rounds: Rounds): Int {
    var a = t
    var r: String? = null
    while (run { r = a; rounds.next() }) { r = "round" }
    if (r != null) return a.length
    return -1
}
fun laterBranch(t: String?, isAsked: Boolean): Int {
    var a = t
    var r: String? = null
    when {
        isAsked -> {}
        run { r = a; isAsked } -> {}
        else -> { if (r != null) return a.length }
    }
    return -1
}
fun breakInLambda(t: String?, rounds: Rounds): Int {
    var a = t
    var r: String? = null
    while (true) {
        r = a
        now { if (!rounds.next()) break }
        r = "round"
    }
    if (r != null) return a.length
    return -1
}
fun returnsOfLambda(t: String?, isAsked: Boolean): Int {
    var a = t
    var r: String? = null
    run {
        if (isAsked) { r = a; return@run }
        r = a
    }
    if (r != null) return a.length
    return -1
}
fun initializers(t: String?): Int {
    var a = t
    var r: String? = null
    val o = object : Counted(run { r = a; 1 }) { val double = count * 2 }
    if (r != null) return a.length + o.double
    return -1
}
fun objectInObject(t: String?): Int {
    var a = t
    var r: String? = null
    val o = object { val inner = object { init { r = a } } }
    if (r != null) return a.length + o.toString().length.coerceAtMost(1)
    return -1
}
fun main() {
    println("${branches("text", null, true)} ${branches(null, "z", true)} ${branches("text", null, false)}")
    println("${condition("text", Rounds(2))} ${condition(null, Rounds(2))}")
    println("${laterBranch("text", false)} ${laterBranch(null, false)}")
    println("${breakInLambda("text", Rounds(2))} ${breakInLambda(null, Rounds(2))}")
    println("${returnsOfLambda("text", true)} ${returnsOfLambda("text", false)} ${returnsOfLambda(null, true)}")
    println("${initializers("text")} ${initializers(null)}")
    println("${objectInObject("text")} ${objectInObject(null)}")
}
// CASE: value that a lambda run in place gives a variable
fun checkedValue(t: String?): Int {
    var r: String? = null
    if (t == null) return -1
    run { r = t }
    return r.length
}
fun valueOfProperty(h: Named): Int {
    var r: String? = null
    if (h.other == null) return -1
    run { r = h.other }
    return r.length
}
fun requiredValue(t: String?): Int {
    var r: String? = null
    requireNotNull(t).let { r = t }
    later { r = "later" }
    if (r != null) return r.length
    return -1
}
fun nextOfLambda(rounds: Rounds): Int {
    var r: String? = null
    do {
        r = "ab"
        now { if (rounds.next()) continue }
        r = "abc"
    } while (r.length < 3)
    return r.length
}
fun readBeforeTheEnd(t: String?): Int {
    var r = t
    if (r == null) return -1
    return run { val n = r.length; r = null; n }
}
// The types of both are inferred, that of the second while the call of it is checked.
fun lengthInCall() = lengthAfterBranch("text", true)
fun lengthAfterBranch(t: String?, isAsked: Boolean) = try {
    var r = t
    if (r == null) throw IllegalStateException()
    val k = if (isAsked) run { r = "ab"; 1 } else 2
    r.length + k
} finally {}
// The type of the second member is inferred while that of the first is, in the lambda of a call.
fun membersInCall(t: String?, isAsked: Boolean) = show(object {
    fun first() = try {
        var r = t
        if (r == null) throw IllegalStateException()
        val n = run {
            val k = if (isAsked) run { r = "ab"; 1 } else 2
            k + second()
        }
        if (r != null) r.length + n else n
    } finally {}
    fun second() = try {
        var s = t
        val k = if (isAsked) run { s = "x"; 1 } else 2
        k + (s?.length ?: 0)
    } finally {}
    override fun toString() = "${first()} ${second()}"
})
fun branchThatRuns(t: String?, isAsked: Boolean): Int {
    var r = t
    if (r == null) return -1
    val k = if (isAsked) run { r = "ab"; 1 } else 2
    return r.length + k
}
fun branchInChain(t: String?, isAsked: Boolean): Int {
    var r = t
    if (r == null) return -1
    val k = (if (isAsked) run { r = "ab"; Taken() } else null)?.next()()
    return r.length
}
fun rightSideThatRuns(t: String?, other: String?): Int {
    var r = t
    if (r == null) return -1
    val k = other ?: run { r = "ab"; "abc" }
    return r.length + k.length
}
fun lambdaInTry(t: String?): Int {
    var r = t
    try { later { r = "abc" } } catch (e: Exception) { take("caught") }
    if (r != null) return r.length
    return -1
}
fun main() {
    println("${checkedValue("text")} ${checkedValue(null)}")
    println("${branchThatRuns("text", true)} ${branchThatRuns("text", false)} ${branchThatRuns(null, true)}")
    membersInCall("text", true)
    membersInCall("text", false)
    println("${readBeforeTheEnd("text")} ${readBeforeTheEnd(null)} ${lengthInCall()}")
    println("${branchInChain("text", true)} ${branchInChain("text", false)}")
    println("${rightSideThatRuns("text", "other")} ${rightSideThatRuns("text", null)} ${rightSideThatRuns(null, null)}")
    println("${lambdaInTry("text")} ${lambdaInTry(null)}")
    println("${valueOfProperty(Named("name", "other"))} ${valueOfProperty(Named("name", null))}")
    println(requiredValue("text"))
    println(nextOfLambda(Rounds(2)))
}
// CASE: lambda in one that is checked again for its result
@OptIn(kotlin.experimental.ExperimentalTypeInference::class)
@OverloadResolutionByLambdaReturnType
@JvmName("chooseLong")
fun choose(f: () -> Long): Long = f()
@JvmName("chooseString")
fun choose(f: () -> String): String = f()
fun conditionAround(t: String?): Long = choose {
    val isText = t != null
    show(run { if (isText) t.length else -1 })
    1
}
fun aliasAround(t: String?): Long = choose {
    val r = t
    show(run { if (r != null) t.length else -1 })
    2
}
fun main() {
    println(conditionAround("abc"))
    println(conditionAround(null))
    println(aliasAround("ab"))
    println(aliasAround(null))
}
// CASE: variable that isn't an alias after all ways through the code
// NAMES:
fun rightSideThatJumps(t: String?): Int {
    var n = t
    val k = t ?: run { n = "a"; return 5 }
    if (n != null) return k.length
    return 1
}
fun callAtEndOfBranch(t: String?, isAsked: Boolean): Int {
    var a = t
    var r: String? = null
    val k = if (isAsked) run { r = a; mutableListOf() } else run { r = a; mutableListOf(1) }
    if (r != null) return a.length + k.size
    return 0
}
fun leftSideOfElvis(t: String?, z: String?): Int {
    var a = t
    var r: String? = null
    val k = run { r = a; z } ?: "right"
    if (r != null) return a.length + k.length
    return 0
}
fun rightSideInCondition(t: String?, z: Boolean?): Int {
    var r = t
    if (r != null && (z ?: run { r = null; true })) return r.length
    return 0
}
fun leftSideInCondition(t: String?, z: Boolean?): Int {
    var r = t
    if (r == null) return 0
    if (run { r = null; z } ?: true) return r.length
    return 0
}
fun operandOfPlus(t: String?, i: Int?, n: Int): Int {
    var r = t
    if (r == null) return 0
    val k = n + (i ?: run { r = null; 1 })
    return r.length + k
}
fun operandOfComparison(t: String?, isAsked: Boolean, n: Int): Int {
    var r = t
    if (r == null) return 0
    if (n < if (isAsked) run { r = null; 1 } else 2) return r.length
    return 0
}
fun operandOfAssignment(t: String?, i: Int?, n: Int): Int {
    var r = t
    if (r == null) return 0
    var k = n
    k += i ?: run { r = null; 1 }
    return r.length + k
}
fun indexOfAssignment(t: String?, i: Int?, a: IntArray): Int {
    var r = t
    if (r == null) return 0
    a[i ?: run { r = null; 0 }] += 1
    return r.length
}
fun conditionInVariable(t: String?): Int {
    val isText = t != null
    var isAsked = isText
    later { isAsked = true }
    if (isAsked) return t.length
    return 0
}
fun branchInLambdaCheckedTwice(t: String?, isAsked: Boolean): Int {
    var r: String? = null
    return run {
        val k = if (isAsked) run { r = t; 1 } else 2
        if (r != null) r.length + k else k
    }
}
fun sizeOf(vararg x: Int) = x.size
fun spreadArgument(t: String?, isAsked: Boolean): Int {
    var r = t
    if (r == null) return 0
    val k = sizeOf(*(if (isAsked) run { r = null; intArrayOf(1) } else intArrayOf(2)))
    return r.length + k
}
fun onlyBranchNegated(t: String?): Int {
    var r = t
    if (r == null) return 0
    if (!when { else -> run { r = null; true } }) return 1
    return r.length
}
fun onlyBranchNegatedAroundNegation(t: String?, isAsked: Boolean): Int {
    var r = t
    if (r == null) return 0
    if (!when (!isAsked) { else -> run { r = null; !isAsked } }) return 1
    return r.length
}
fun onlyBranchInOnlyBranchNegated(t: String?): Int {
    var r = t
    if (r == null) return 0
    if (!when { else -> when { else -> run { r = null; true } } }) return 1
    return r.length
}
fun onlyBranchOnLeftSide(t: String?, i: Int?): Int {
    var r: String? = null
    if (t == null) return 0
    val k = when { else -> run { r = t; i } } ?: 1
    return r.length + k
}
fun sideOfLeftSideNegated(t: String?, isAsked: Boolean?): Int {
    var r: String? = null
    if (t == null) return 0
    if (!((run { r = t; isAsked } ?: isAsked) ?: true)) return 1
    return r.length
}
fun sideOfRightSideNegated(t: String?, isAsked: Boolean?): Int {
    var r: String? = null
    if (t == null) return 0
    if (!(isAsked ?: (run { r = t; isAsked } ?: r.isEmpty()))) return 1
    return 2
}
fun branchOfRightSideNegated(t: String?, isAsked: Boolean?, isOther: Boolean): Int {
    var r: String? = null
    if (t == null) return 0
    if (!(isAsked ?: if (isOther) (run { r = t; isAsked } ?: r.isEmpty()) else true)) return 1
    return 2
}
fun usedInCallAroundLambda(t: String?, isAsked: Boolean?): Int {
    var r = t
    if (r == null) return 0
    if (!(run { r = "a"; isAsked } ?: r.isEmpty())) return 1
    return r.length
}
fun callOfUnitInBranch(t: String?, isAsked: Boolean): Int {
    var r = t
    if (r == null) return 0
    if (isAsked) listOf(1).forEach { r = null } else println()
    return r.length
}
fun rightSideNegated(t: String?, isAsked: Boolean?): Int {
    var r = t
    if (r == null) return 0
    if (!(isAsked ?: run { r = null; true })) return 1
    return r.length
}
fun onlyBranchAsArgument(t: String?): Int {
    var r: String? = null
    if (t == null) return 0
    val k = sizeOf(when { else -> run { r = t; 1 } })
    return r.length + k
}
fun guard(s: String, t: String?, isAsked: Boolean): Int {
    var a = t
    var r: String? = null
    when (s) {
        "q" if run { r = a; isAsked } -> { if (r != null) return a.length }
        else -> {}
    }
    return 0
}
fun oneBranch(t: String?, isAsked: Boolean): Int {
    var a = t
    var r: String? = null
    if (isAsked) r = a
    if (r != null) return a.length
    return 0
}
fun superclassArgument(t: String?): Int {
    var r = t
    if (r == null) return 0
    val o = object : Counted(r.length) {}
    r = null
    return o.count
}
fun superclassArgumentAlone(t: String?): Int {
    var r = t
    if (r == null) return 0
    val o = object : Counted(r.length) { val again = count }
    return o.again + r.length
}
fun loneBranch(t: String?, isAsked: Boolean): Int {
    var r = t
    if (r == null) return 0
    if (isAsked) run { r = null }
    return r.length
}
fun loneBuilder(t: String?, isAsked: Boolean): Int {
    var r = t
    if (r == null) return 0
    if (isAsked) gather { r = null; add(1) }
    return r.length
}
fun loneBuilderOfWhen(t: String?, isAsked: Boolean): Int {
    var r = t
    if (r == null) return 0
    when { isAsked -> gather { r = null; add(1) } }
    return r.length
}
fun jumpOutOfRepeated(rounds: Rounds): Int {
    var r: String? = null
    while (true) {
        r = "ab"
        repeat(2) {
            if (!rounds.next()) break
            r = null
        }
    }
    return r.length
}
