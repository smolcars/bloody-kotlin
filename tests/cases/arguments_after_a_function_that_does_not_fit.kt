// Kotlin tries the functions of a call one level of scope after the other. What the check of one that doesn't fit found out about the arguments, as that `x` isn't null after `x ?: return`, doesn't count for the next.

// CASE: a member before an extension
class Log { fun show(x: String) = println("member $x") }
fun Log.show(x: Int) = println("ext $x")
fun read(x: Int?) = run outer@{
    Log().show(x ?: return@outer "ok")
    "done"
}
fun main() { println(read(null)); println(read(3)) }

// CASE: a member of an implicit receiver before a top-level function
class Log { fun show(x: String) = println("member $x") }
fun show(x: Int) = println("top $x")
fun read(x: Int?) = run outer@{
    with(Log()) { show(x ?: return@outer "ok") }
    "done"
}
fun main() { println(read(null)); println(read(3)) }

// CASE: a member of an implicit receiver that fits
class Log { fun show(x: Int) = println("member $x") }
fun show(x: Int) = println("top $x")
fun read(x: Int?) = run outer@{
    with(Log()) { show(x ?: return@outer "ok") }
    "done"
}
fun main() { println(read(null)); println(read(3)) }

// CASE: a member of an implicit receiver before an extension
class Log { fun show(x: String) = println("member $x") }
fun Log.show(x: Int) = println("ext $x")
fun read(x: Int?) = run outer@{
    with(Log()) { show(x ?: return@outer "ok") }
    "done"
}
fun main() { println(read(null)); println(read(3)) }

// CASE: a function of the program before one of the library
fun listOf(x: String) = "top"
fun read(x: Int?) = run outer@{
    println(listOf(x ?: return@outer "ok"))
    "done"
}
fun main() { println(read(null)); println(read(3)) }

// CASE: an extension that hides members
@file:Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
class Log { fun forEach(x: Int, f: (Int) -> Unit) = f(x) }
@kotlin.internal.HidesMembers fun Log.forEach(x: String, f: (Int) -> Unit) = println("ext")
fun report(x: Int) = println(x)
fun read(x: Int?) = run outer@{
    Log().forEach(x ?: return@outer "ok", ::report)
    "done"
}
fun main() { println(read(null)); println(read(3)) }

// CASE: an extension that hides members, with a returned call that needs the other results
@file:Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
class Log { fun forEach(x: Int, f: (Int) -> Unit) = f(x) }
@kotlin.internal.HidesMembers fun Log.forEach(x: String, f: (Int) -> Unit) = println("ext")
fun report(x: Int) = println(x)
class Cell<T>(val value: T)
fun <T> make(f: () -> Cell<T>) = f()
fun read(x: Int?) = make outer@{
    Log().forEach(x ?: return@outer Cell("ok"), ::report)
    Cell<Any>(2)
}
fun main() { println(read(null).value); println(read(3).value) }

// CASE: a member that fits
class Log { fun show(x: Int) = println("member ${x + 1}") }
fun Log.show(x: String) = println("ext $x")
fun read(x: Int?) = run outer@{
    Log().show(x ?: return@outer "ok")
    println(x + 1)
    "done"
}
fun main() { println(read(null)); println(read(3)) }

// CASE: the smart cast that the call leaves
class Log { fun show(x: String) = println("member $x") }
fun Log.show(x: Int) = println("ext $x")
fun read(x: Int?): String {
    Log().show(x ?: return "none")
    return "${x + 1}"
}
fun main() { println(read(null)); println(read(3)) }

// CASE: arguments that jump out of a loop
class Log { fun show(x: String) = println("member $x") }
fun Log.show(x: Int) = println("ext $x")
fun main() {
    for (x in listOf(1, null, 2, 9, 4)) { Log().show(if (x == 9) break else x ?: continue) }
    var last: Int? = 5
    while (true) { Log().show(last ?: break); last = null }
    println(last)
}

// CASE: other smart casts in the arguments
class Log { fun show(x: String, y: Int) = println("member $x $y") }
fun Log.show(x: Int, y: Int) = println("ext $x $y")
fun cast(x: Any?) = Log().show((x as? Int) ?: -1, if (x is Int) x else 0)
fun asserted(x: Int?) = try { Log().show(x!!, x) } catch (e: NullPointerException) { println("null") }
fun checked(x: Any) = try { Log().show(x as Int, x) } catch (e: ClassCastException) { println("no Int") }
fun called(x: Int?) = try { Log().show(requireNotNull(x), x) } catch (e: IllegalArgumentException) { println("refused") }
fun main() { cast(1); cast("a"); cast(null); asserted(1); asserted(null); checked(1); checked("a"); called(1); called(null) }

// CASE: arguments that assign
class Log { fun show(x: String, y: Int?) = println("member $x $y") }
fun Log.show(x: Int, y: Int?) = println("ext $x $y")
fun read(start: Int?) {
    var x = start
    Log().show(run { val old = x ?: 7; x = null; old }, x)
    println(x)
    x = start
    Log().show(x ?: 8, x?.let { x = it + 1; x })
    println(x)
}
fun main() { read(null); read(3) }

// CASE: calls in each other
class Log { fun show(x: String) = "member $x" }
fun Log.show(x: Int) = x + 1
fun Log.show(x: Long) = x + 10
fun read(x: Int?) = run outer@{
    val n = Log().show(Log().show(Log().show(x ?: return@outer "ok")))
    println(n)
    "done $x"
}
fun main() { println(read(null)); println(read(3)) }

// CASE: objects and lambdas in the arguments
class Log { fun show(x: String) = println("member $x") }
fun Log.show(x: Any) = println("ext $x")
fun read(x: Int?) = run outer@{
    Log().show(object { override fun toString() = "object ${x ?: "none"}" })
    Log().show(listOf(1, 2).map { it + (x ?: return@outer "ok") })
    "done"
}
fun main() { println(read(null)); println(read(3)) }

// CASE: an operator
class Log { operator fun plus(x: String) = "member $x"; operator fun get(x: String) = "member $x" }
operator fun Log.plus(x: Int) = "ext $x"
operator fun Log.get(x: Int) = "ext $x"
fun plus(x: Int?) = run outer@{ println(Log() + (x ?: return@outer "ok")); "done" }
fun get(x: Int?) = run outer@{ println(Log()[x ?: return@outer "ok"]); "done" }
fun main() { println(plus(null)); println(plus(3)); println(get(null)); println(get(3)) }

// CASE: a bound reference in a lambda
class X { fun each(k: String, v: Int) { println(k+v) } }
fun main() { run { mapOf("a" to 1).forEach(X()::each) } }

// CASE: overloads, members and properties whose types arguments ask for
class Log { fun show(x: String, y: Any = 1) = "member $x" }
fun Log.show(x: Int, y: Any = 1) = "ext $x ${y.javaClass.name}"
fun start(b: Boolean) = Log().show(if (b) start(1) else 0, object {})
fun start(x: Int) = (object { fun go() = x + 3 }).go()
fun start(x: Long) = (object { fun go() = object { fun again() = x.toInt() + 4 } }).go().again()
class K {
    fun a() = Log().show(b, "")
    val b = run { class L { fun go() = object { val v = 5 }.v }; L().go() }
    val c by lazy { listOf(1).map { it + object { val v = 5 }.v }.first() }
}
fun main() {
    println(start(true).substringBefore("Main")); println(start(1)); println(start(2L))
    println(K().a().substringBefore("Main")); println(Log().show(K().c).substringBefore("java"))
    val o = object {
        fun a() = Log().show(b(), object {})
        fun b() = (object { fun go() = 6 }).go()
        fun c() = Log().show(d.first(), 1)
        val d = listOf(1).map { object { val v = it + 7 }.v }
    }
    println(o.a().substringBefore("Main")); println(o.b()); println(o.c())
}

// CASE: a class in an argument whose members ask for each other's types
class Log { fun show(x: String) = "member $x" }
fun Log.show(x: Any) = "ext $x"
fun f(x: Int?) = run<String> {
    Log().show(object {
        val p = q() + 1
        fun q() = (object { fun go() = r() }).go()
        fun r() = run { class A { val v = x ?: 0 }; A().v }
        override fun toString() = "$p ${q()} ${r()}"
    })
}
fun main() { println(f(null)); println(f(3)) }

// CASE: nested calls that ask for types
class Log { fun show(x: String) = 0; fun other(x: String) = 0 }
fun Log.show(x: Int) = x + 1
fun Log.other(x: Int) = x + 2
fun g(b: Boolean?): Int = Log().show(Log().other(if (b ?: return -1) v() else Log().show(w)))
fun v() = Log().show((object { fun go() = w }).go())
val w = Log().other({ listOf(1).map { object { val a = it }.a }.first() }())
fun main() { println(g(null)); println(g(true)); println(g(false)) }

// CASE: a field whose type its property doesn't have
class Log { fun show(s: String) = "member $s" }
fun Log.show(n: Int) = "ext $n"
fun before() = Log().show(object {
    fun x(): Int = value.toInt()
    val value: Number
        field = 3
}.x())
fun after() = Log().show(object {
    val value: Number
        field = 4
    fun x(): Int = value
}.x())
fun written() = Log().show(object {
    fun x(): Int = value
    val value: Number
        field: Int = 5
}.x())
class C {
    fun x(): Int = value
    val value: Number
        field = 6
}
fun main() { println(before()); println(after()); println(written()); println(C().x()) }

// CASE: a class of a function that a trial needs the type of
class M { fun take(x: String, p: String = "", f: () -> Unit) = "member" }
fun go(take: M.(Any, () -> Unit) -> String) = M().take(object { fun read() = value(); fun more() = read() }.read()) { }
fun value() = (object { fun go() = 3 }).go()
fun main() { println(go { x, _ -> "value $x" }); println(value()) }

// CASE: the same with a function that a trial takes
class M { fun take(x: Int, p: String = "", f: () -> Unit) = "member $x" }
fun go(take: M.(Any, () -> Unit) -> String) = M().take(object { fun read() = value() }.read()) { }
fun value() = run { class A { fun go() = listOf(3).map { object { val v = it }.v }.first() }; A().go() }
fun main() { println(go { x, _ -> "value $x" }); println(value()) }
