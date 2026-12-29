fun later(f: () -> Unit) { f() }
fun laterText(f: (String) -> Unit) { f("text") }
fun some(isNull: Boolean): String? = if (isNull) null else "some"
fun take(s: String) = println("took $s")
// CASE: variable that code which may run later assigns from another
// What that assigns changes nothing for the code after it but which smart casts are stable.
interface Setter { fun set(s: String) }
fun lambda(): Int {
    var r: String? = null
    laterText { r = it }
    if (r != null) return r.length
    return -1
}
fun lambdaAndReturn(t: String): Int {
    var r: String? = null
    later { r = t }
    if (r == null) return -1
    take(r)
    return r.length
}
fun lambdaOfLocal(t: String): Int {
    var r: String? = null
    later { val u = t; r = u }
    return r!!.length
}
fun lambdaWithCondition(isAsked: Boolean): Int {
    var r: String? = null
    laterText { if (isAsked) r = it }
    if (r is String) take(r)
    return r?.length ?: -1
}
fun twoLambdas(t: String): Int {
    var r: String? = null
    later { r = t }
    laterText { r = it }
    if (r != null) return r.length
    return -1
}
fun lambdaThatAssignsTwice(t: String, u: String): Int {
    var r: String? = null
    later { r = t; r = u }
    if (r != null) return r.length
    return -1
}
fun localFunctionThatAssignsTwice(t: String): Int {
    var r: String? = null
    fun set(s: String) { r = s; if (s == "") r = "empty" }
    set(t)
    if (r != null) return r.length
    return -1
}
fun branchThatReturns(t: String, first: String?, isAsked: Boolean): Int {
    var r: String? = null
    if (isAsked) { r = first; r = t + first; return r.length }
    later { r = t }
    if (r != null) return r.length
    return -1
}
fun lambdaAndAssertion(): Int {
    var r: String? = null
    laterText { r = it }
    return r!!.length + r.length
}
fun localFunction(t: String): Int {
    var r: String? = null
    fun set(s: String) { r = s }
    set(t)
    if (r != null) return r.length
    return -1
}
fun localFunctionWithExpression(t: String): Int {
    var r: String? = null
    fun set(s: String) = run { r = s }
    set(t)
    if (r == null) return -1
    return r.length
}
fun objectExpression(t: String): Int {
    var r: String? = null
    val setter = object : Setter {
        override fun set(s: String) { r = s }
    }
    setter.set(t)
    if (r != null) take(r)
    if (r != null) return r.length
    return -1
}
fun localClass(t: String): Int {
    var r: String? = null
    class Local : Setter {
        override fun set(s: String) { r = s }
    }
    Local().set(t)
    if (r != null) return r.length
    return -1
}
fun anonymousFunction(t: String): Int {
    var r: String? = null
    val f = fun() { r = t }
    f()
    if (r != null) return r.length
    return -1
}
fun main() {
    println(lambda())
    println(lambdaAndReturn("a"))
    println(lambdaOfLocal("ab"))
    println(lambdaWithCondition(true))
    println(lambdaWithCondition(false))
    println(twoLambdas("abc"))
    println(lambdaAndAssertion())
    println(lambdaThatAssignsTwice("a", "ab"))
    println(localFunctionThatAssignsTwice(""))
    println(branchThatReturns("a", null, true))
    println(branchThatReturns("a", null, false))
    println(localFunction("abcd"))
    println(localFunctionWithExpression("abcde"))
    println(objectExpression("abcdef"))
    println(localClass("abcdefg"))
    println(anonymousFunction("abcdefgh"))
}
// CASE: variable assigned on some paths before code that assigns it later
// It's no alias of the value where the paths meet, unless all of them make it one.
fun branch(t: String?, isAsked: Boolean): Int {
    var r: String? = null
    if (isAsked) r = t
    later { r = r ?: "b" }
    if (r != null) return r.length
    return -1
}
fun branchWithLambda(t: String?, isAsked: Boolean): Int {
    var r = some(true)
    if (isAsked) {
        r = t
        laterText { r = it }
    }
    if (r != null) return r.length
    return -1
}
fun branchOfWhen(t: String, i: Int): Int {
    var r: String? = null
    when (i) {
        1 -> r = t
        2 -> r = "two"
    }
    later { r = r ?: "b" }
    if (r != null) take(r)
    return r!!.length
}
fun loop(all: List<String>): Int {
    var r: String? = null
    for (t in all) r = t
    later { r = r ?: "b" }
    if (r == null) return -1
    return r.length
}
fun whileLoop(t: String?): Int {
    var r: String? = null
    var i = 0
    while (i < 2) { r = t; i++ }
    later { r = r ?: "b" }
    if (r != null) return r.length
    return -1
}
fun attempt(t: String): Int {
    var r: String? = null
    try { r = t } catch (e: IllegalStateException) { println(e) }
    later { r = r ?: "b" }
    if (r != null) return r.length
    return -1
}
fun rightSide(t: String?, z: String?): Int {
    var r: String? = null
    val q = z ?: run { r = t; "right" }
    later { r = r ?: q }
    if (r != null) return r.length
    return -1
}
fun initializer(t: String): Int {
    var r: String? = null
    val o = object { init { r = t } }
    later { r = r ?: o.toString() }
    if (r != null) return r.length
    return -1
}
fun main() {
    println(branch("branch", true))
    println(branch(null, false))
    println(branchWithLambda("a", true))
    println(branchWithLambda("a", false))
    println(branchOfWhen("w", 1))
    println(branchOfWhen("w", 2))
    println(branchOfWhen("w", 3))
    println(loop(listOf("a", "bc")))
    println(whileLoop("while"))
    println(attempt("try"))
    println(rightSide(null, "z"))
    println(rightSide("r", null))
    println(initializer("init"))
}
// CASE: messages about a variable that code which may run later assigns
// NAMES:
fun afterLoop(): Int {
    var r: String? = null
    laterText { r = it }
    while (r == null) { println() }
    return r!!.length
}
fun assertedTwice(t: String): Int {
    var r: String? = null
    later { r = t }
    r!!
    return r!!.length
}
fun assertedInOneExpression(): Int {
    var r: String? = null
    laterText { r = it }
    return r!!.length + r!!.length
}
fun checkedTwice(): Int {
    var r: String? = null
    fun set(s: String) { r = s }
    set("a")
    if (r != null) return r?.length ?: 0
    if (r == null) return 1
    return 2
}
fun comparedAgain(t: String): Int {
    var r: String? = null
    val o = object { fun set() { r = t } }
    o.set()
    if (r == null) return 0
    if (r != null) return 1
    return 2
}
// CASE: smart casts that code which may run later makes unstable
// REJECT: smart cast to
fun nullable(f: (String?) -> Unit) { f(null) }
fun lambda(): Int {
    var r: String? = null
    nullable { r = it }
    if (r != null) return r.length
    return 0
}
fun localFunction(): Int {
    var r: String? = null
    fun set(s: String?) { r = s }
    set("a")
    if (r != null) return r.length
    return 0
}
fun objectExpression(): Int {
    var r: String? = null
    val o = object { fun set(s: String?) { r = s } }
    o.set("a")
    if (r == null) return 0
    return r.length
}
fun assertion(): Int {
    var r: String? = null
    nullable { r = it }
    return r!!.length + r.length
}
fun main() = println(lambda() + localFunction() + objectExpression() + assertion())
// CASE: variable that still is an alias of a nullable one
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver
// As in K2, a check of it is a check of the other one once a lambda may have assigned it.
fun plain(t: String?): Int {
    var r: String? = null
    r = t
    later { r = "a" }
    if (r != null) return r.length
    return 0
}
fun fromCall(t: String?): Int {
    var r: String? = null
    run { r = t }
    later { r = "b" }
    if (r != null) return r.length
    return 0
}
fun onAllPaths(t: String?, isAsked: Boolean): Int {
    var r: String? = null
    if (isAsked) r = t else r = t
    later { r = "b" }
    if (r != null) return r.length
    return 0
}
fun assignedByLambda(t: String?): Int {
    var r = t
    laterText { r = it }
    if (r != null) return r.length
    return 0
}
fun main() = println(plain("a") + fromCall("a") + onAllPaths("a", true) + assignedByLambda("a"))
// CASE: variable that one part of a class assigns and another checks
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver
// Each part starts with what is known where the class is, so the check is one of the other variable.
open class Base(i: Int)
fun initializers(first: String?) {
    var v = first
    object {
        init { v = "a" }
        val i = if (v != null) v.length else 0
        init { if (v != null) println(v.length) }
        fun check() { if (v != null) println(v.length) }
    }
}
fun property(first: String?) {
    var v = first
    object {
        val i = run { v = "a"; 2 }
        val length = if (v != null) v.length else 0
        fun check() { if (v != null) println(v.length) }
    }
}
fun superclass(first: String?) {
    var v = first
    object : Base(run { v = "a"; 2 }) {
        fun check() { if (v != null) println(v.length) }
    }
}
fun functions(first: String?) {
    var v = first
    object {
        fun set() { v = "a"; check() }
        fun check() = if (v != null) v.length else 0
        fun byDefault(i: Int = run { v = "b"; 2 }) = i
        fun again() { if (v != null) println(v.length) }
    }
}
fun localClass(first: String?) {
    var v = first
    class Local(i: Int = run { v = "a"; 2 }) : Base(run { v = "b"; i }) {
        init { v = "c" }
        constructor() : this(1) { if (v != null) println(v.length) }
        fun check() { if (v != null) println(v.length) }
    }
}
fun main() = functions("a")
// CASE: messages about the properties of a variable that a lambda sets to null
// NAMES:
class My(val x: My?) { fun f() = 1 }
fun two() {
    var y: My? = My(My(null))
    val f = { y = null }
    if (y?.x != null) { y.x.x }
    f()
}
fun call() {
    var y: My? = My(My(null))
    later { y = null }
    if (y?.x?.f() != null) { y.x.f() }
}
fun separately() {
    var y: My? = My(My(null))
    val f = { y = null }
    if (y != null && y.x != null) { y.x.x }
    f()
}
fun inside() {
    var y: My? = My(My(null))
    later { if (y?.x != null) { y.x.x } }
    y = null
}
// CASE: variable whose alias changes in a finally block or an initializer after it
// The alias keeps the value that it got, and stays one of the other variables with that.
fun aliasOfTheNewValue(first: String?, next: String?): Int {
    var a = first
    var r: String? = null
    try { r = a } finally { a = next; r = a }
    if (r != null) return a.length
    return -1
}
fun aliasOfTheOldValue(first: String?, next: String?): Int {
    var a = first
    var r: String? = null
    try { r = a } finally { a = next }
    println(a)
    if (r != null) return first.length + r.length
    return -1
}
fun initializer(first: String?, next: String?): Int {
    var a = first
    var r: String? = null
    val o = object { init { r = a; a = next } }
    println(o.toString().isEmpty())
    if (r != null) return r.length
    return a?.length ?: -1
}
fun main() {
    println(aliasOfTheNewValue("a", "ab"))
    println(aliasOfTheNewValue("a", null))
    println(aliasOfTheOldValue("abc", null))
    println(aliasOfTheOldValue(null, "a"))
    println(initializer("abcd", null))
    println(initializer(null, "abcde"))
}
// CASE: variable whose alias another value has after a finally block or an initializer
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver
fun finallyBlock(first: String?, next: String?): Int {
    var a = first
    var r: String? = null
    try { r = a } finally { a = next }
    if (r != null) return a.length
    return 0
}
fun finallyBlockWithBranch(first: String?, next: String?, isAsked: Boolean): Int {
    var a = first
    var r: String? = null
    try { r = a } finally { if (isAsked) a = next }
    r!!
    return a.length
}
fun finallyBlockAfterBreak(first: String?, next: String?): Int {
    var a = first
    var r: String? = null
    while (true) { try { r = a; break } finally { a = next } }
    if (r != null) return a.length
    return 0
}
fun initializer(next: String?): Int {
    var a: String? = null
    var r: String? = null
    val o = object { init { a = "a"; r = a; a = next } }
    if (r != null) return a.length + o.hashCode()
    return 0
}
fun initializerWithTwoValues(first: String?, second: String?): Int {
    var b = first
    var x: String? = null
    var r: String? = null
    val o = object { init { x = b; b = second; r = b; b = null } }
    if (r != null) return x.length + o.hashCode()
    return 0
}
fun otherAliasAfterCatch(get: () -> String?, next: String?): Int {
    var a = get()
    var b: String? = null
    var r: String? = null
    try { b = a; r = b } catch (e: Exception) { r = b } finally { a = next }
    if (r != null) return b.length
    return 0
}
