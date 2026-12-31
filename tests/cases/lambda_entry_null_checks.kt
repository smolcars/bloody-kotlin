// A lambda or an anonymous function that is an object throws if it gets null for a parameter that isn't nullable, before its code runs. One that kotlinc inlines doesn't.
// FILE: J.java
import java.util.*; public class J { public static <T> List<T> nullList() { return Collections.singletonList(null); } }

// CASE: omitted and explicit arguments of inline functions
// FILE: Main.kt
fun nullStr(): String {
    val l: List<String> = J.nullList()
    return l[0]
}
fun t(name: String, block: () -> Any?) {
    val out = try { "OK:${block()}" } catch (e: Throwable) {
        val msg = e.message ?: ""
        e.javaClass.simpleName + if (msg.contains(", parameter ")) "(param=" + msg.substringAfter(", parameter ") + ")" else ""
    }
    println("$name=$out")
}
inline fun defaultInline(f: (String) -> Any? = { "body:$it" }): Any? = f(nullStr())
inline fun defaultCross(crossinline f: (String) -> Any? = { "body:$it" }): Any? = f(nullStr())
inline fun defaultNo(noinline f: (String) -> Any? = { "body:$it" }): Any? = f(nullStr())
inline fun defaultWrap(crossinline f: (String) -> Any? = { "body:$it" }): () -> Any? = { f(nullStr()) }
fun ordinary(f: (String) -> Any? = { "body:$it" }): Any? = f(nullStr())
inline fun nested(f: () -> (String) -> Any? = { { s -> "body:$s" } }): Any? = f()(nullStr())
fun main() {
    t("default_inline") { defaultInline() }
    t("default_cross") { defaultCross() }
    t("default_noinline") { defaultNo() }
    t("default_wrap") { defaultWrap()() }
    t("ordinary_default") { ordinary() }
    t("nested_default") { nested() }
    t("explicit_inline") { defaultInline { "body:$it" } }
    t("explicit_cross") { defaultCross { "body:$it" } }
    t("explicit_noinline") { defaultNo { "body:$it" } }
    t("explicit_wrap") { defaultWrap { "body:$it" }() }
    t("ordinary_explicit") { ordinary { "body:$it" } }
    t("nested_explicit") { nested { { s -> "body:$s" } } }
}

// CASE: through unchecked casts and library calls
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
fun main() {
    val l: List<String> = J.nullList()
    t("d2") { l.asSequence().map { it }.first() is String? }
    t("d3") { val f: (String) -> Any? = { it is String? }; (f as (Any?) -> Any?)(null) }
    t("d4") { val f = fun(x: Any): Any? { return x is Any? }
        (f as (Any?) -> Any?)(null) }
}

// CASE: before a side effect, and with which name
// FILE: Main.kt
@JvmInline value class Text(val s: String)
@JvmInline value class Maybe(val s: String?)

var ran = false
fun ran(): Any? { ran = true; return "body" }
@Suppress("UNCHECKED_CAST")
fun t(name: String, f: Any, vararg given: Any?) {
    ran = false
    val out = try {
        if (given.size == 1) (f as (Any?) -> Any?)(given[0]) else (f as (Any?, Any?) -> Any?)(given[0], given[1])
    } catch (e: Throwable) { e.javaClass.simpleName + " " + (e.message ?: "").substringAfter(", parameter ", "") }
    println("$name ran=$ran $out")
}
fun receiver(f: String.() -> Any?): Any = f
fun <T> open(): Any { val f: (T) -> Any? = { ran() }; return f }
fun <T : Any> bounded(): Any { val f: (T) -> Any? = { ran() }; return f }
fun <T> definite(): Any { val f: (T & Any) -> Any? = { ran() }; return f }
fun <T> mixed(): Any where T : CharSequence?, T : Comparable<T> { val f: (T) -> Any? = { ran() }; return f }
fun <A, B : A> chained(): Any where A : CharSequence?, A : Comparable<A> { val f: (B) -> Any? = { ran() }; return f }

fun main() {
    val it1: (String) -> Any? = { ran() }
    val named: (String) -> Any? = { s -> ran() }
    val unused: (String) -> Any? = { _ -> ran() }
    val pair: (Pair<String, String>) -> Any? = { (a, b) -> ran() }
    val quoted: (String) -> Any? = { `a b` -> ran() }
    val extension: String.() -> Any? = { ran() }
    val function = fun(x: Any): Any? { return ran() }
    val functionReceiver = fun String.(): Any? { return ran() }
    val labelled: String.() -> Any? = lab@ fun String.(): Any? { return ran() }
    val context: context(String) () -> Any? = { ran() }
    val captured = "c".repeat(2)
    val captures: (String) -> Any? = { ran(); captured + it }
    t("it", it1, null)
    t("named", named, null)
    t("unused", unused, null)
    t("pair", pair, null)
    t("quoted", quoted, null)
    t("extension", extension, null)
    t("extension of a call", receiver { ran() }, null)
    t("function", function, null)
    t("function receiver", functionReceiver, null)
    t("labelled function receiver", labelled, null)
    t("function receiver of a call", receiver(fun String.(): Any? { return ran() }), null)
    t("context", context, null)
    val contexts: context(String, String) () -> Any? = { ran() }
    t("second context", contexts, "a", null)
    val namedContext: context(String) () -> Any? = context(`$contextName`: String) fun(): Any? { return ran() }
    val unnamedContext: context(String) () -> Any? = context(_: String) fun(): Any? { return ran() }
    t("context named like an unnamed one", namedContext, null)
    t("context of a function without a name", unnamedContext, null)
    t("unit", { x: Unit -> ran() }, null)
    t("unit receiver", fun Unit.(): Any? { return ran() }, null)
    t("second unit", { a: String, b: Unit -> ran() }, "a", null)
    t("captures", captures, null)
    t("array", { x: Array<String> -> ran() }, null)
    t("serializable", @JvmSerializableLambda { x: String -> ran() }, null)

    // These take null.
    t("nullable", { x: String? -> ran() }, null)
    val wider: (String) -> Any? = { x: String? -> ran() }
    val widerFunction: (String) -> Any? = fun(x: String?): Any? { return ran() }
    val widerReceiver: String.() -> Any? = fun String?.(): Any? { return ran() }
    val anyReceiver: String.() -> Any? = fun Any?.(): Any? { return ran() }
    val widerContext: context(String) () -> Any? = context(s: String?) fun(): Any? { return ran() }
    t("nullable unit", { x: Unit? -> ran() }, null)
    t("wider", wider, null)
    t("wider function", widerFunction, null)
    t("wider receiver", widerReceiver, null)
    t("any receiver", anyReceiver, null)
    t("any receiver that is a number", anyReceiver, 1)
    t("wider context", widerContext, null)
    t("open", open<String>(), null)
    t("bounded", bounded<String>(), null)
    t("definite", definite<String>(), null)
    t("mixed", mixed<String>(), null)
    t("chained", chained<String, String>(), null)

    // Every cast comes first, then the checks in order.
    t("two nulls", { a: Any, b: Any -> ran() }, null, null)
    t("null before a wrong class", { a: Any, b: String -> ran() }, null, 1)
    t("null before a wrong unit", { a: String, b: Unit -> ran() }, null, 1)
    t("wrong unit", { x: Unit -> ran() }, 1)
    t("null before a null number", { a: Any, b: Int -> ran() }, null, null)
    t("second", { a: Any, b: String -> ran() }, 1, null)
    val nothing: (Nothing, String) -> Any? = { a, b -> ran() }
    t("nothing before a wrong class", nothing, null, 1)

    // A value class whose value is null isn't null.
    t("value class", { x: Text -> ran() }, null)
    t("nullable value", { x: Maybe -> ran() }, Maybe(null))
    t("text", { x: Text -> ran() }, Text("a"))
    // Valid calls run.
    t("valid unit", { x: Unit -> ran() }, Unit)
    t("valid", { a: Any, b: String -> ran() }, 1, "b")
}

// CASE: ways to an inline parameter
// FILE: Main.kt
import kotlin.coroutines.*
fun nullStr(): String { val l: List<String> = J.nullList(); return l[0] }
fun t(name: String, block: () -> Any?) {
    println(name + " " + try { "OK:${block()}" } catch (e: Throwable) { e.javaClass.simpleName + (e.message ?: "").substringAfter(", parameter ", "") })
}
typealias F = (String) -> Any?
class C {
    var kept: Any? = null
    inline infix fun fix(f: F): Any? = f(nullStr())
    inline operator fun plus(f: F): Any? = f(nullStr())
    inline operator fun get(f: F): Any? = f(nullStr())
    inline operator fun set(i: Int, f: F) { kept = f(nullStr()) }
    inline operator fun contains(f: F): Boolean = f(nullStr()) != null
    inline operator fun invoke(f: F): Any? = f(nullStr())
    inline operator fun plusAssign(f: F) { kept = f(nullStr()) }
    inline var p: F
        get() = { "got:$it" }
        set(v) { kept = v(nullStr()) }
    inline fun member(f: F = { "member:$it" }): Any? = f(nullStr())
}
inline var C.ext: F
    get() = { "got:$it" }
    set(v) { kept = v(nullStr()) }
class Scope(var kept: Any? = null)
context(s: Scope)
inline var contextual: F
    get() = { "got:$it" }
    set(v) { s.kept = v(nullStr()) }
context(s: Scope)
var stored: F
    get() = { "got:$it" }
    set(v) { s.kept = v(nullStr()) }
var top: F
    get() = { "got:$it" }
    inline set(v) { topKept = v(nullStr()) }
var topKept: Any? = null
inline fun two(a: F = { "a:$it" }, crossinline b: F = { "b:$it" }, noinline c: F = { "c:$it" }): Any? = "${a(nullStr())} ${b(nullStr())} " + try { c(nullStr()) } catch (e: NullPointerException) { "npe" }
inline fun anon(f: F = fun(s: String): Any? = "anon:$s"): Any? = f(nullStr())
inline fun paren(f: F = ({ "paren:$it" })): Any? = f(nullStr())
inline fun labelled(f: F = l@{ return@l "labelled:$it" }): Any? = f(nullStr())
inline fun after(x: String, crossinline f: F = { "$x:$it" }, noinline g: F = { "g:$it" }, noinline h: () -> Any? = { f(nullStr()) }): Any? = h()
fun nullable(f: F?): Any? = f!!(nullStr())
inline fun forwards(crossinline f: F = { "fw:$it" }): Any? = crossed(f)
inline fun crossed(crossinline f: F): Any? = object { fun go() = f(nullStr()) }.go()
inline fun stores(crossinline f: F): () -> Any? = { listOf(1).map { f(nullStr()) }[0] }
inline fun escapes(f: () -> F = { { s -> "esc:$s" } }): F = f()
inline fun compares(crossinline by: (String) -> Int, order: Comparator<String> = compareBy(by)) = order.compare(nullStr(), "bbb")
inline fun F.received(): Any? = this(nullStr())
inline fun <T> generic(x: T, f: (T) -> Any?): Any? = f(x)
inline fun vararged(vararg fs: F): Any? = fs[0](nullStr())
fun higher(): (F) -> Any? = { f -> f(nullStr()) }
@JvmName("overInt") fun over(f: (Int) -> Any?): Any? = "int"
inline fun over(f: (String) -> Any?): Any? = f(nullStr())
suspend fun susp(f: suspend (String) -> Any?): Any? = f(nullStr())
inline fun suspInline(crossinline f: suspend (String) -> Any?): suspend () -> Any? = { f(nullStr()) }
fun run1(b: suspend () -> Any?): Any? { var r: Result<Any?>? = null; b.startCoroutine(Continuation(EmptyCoroutineContext) { r = it }); return r!!.getOrThrow() }
fun main() {
    val c = C(); val yes = true
    t("infix") { c fix { "b:$it" } }
    t("plus") { c + { "b:$it" } }
    t("get") { c[{ "b:$it" }] }
    t("set") { c[1] = { "b:$it" }; c.kept }
    t("in") { { s: String -> "b:$s" } in c }
    t("invoke") { c { "b:$it" } }
    t("plusAssign") { val d = C(); d += { "b:$it" }; d.kept }
    t("setter") { c.p = { "b:$it" }; c.kept }
    t("extension setter") { c.ext = { "b:$it" }; c.kept }
    t("contextual setter") { with(Scope()) { contextual = { "b:$it" }; kept } }
    t("contextual setter that isn't inline") { with(Scope()) { stored = { "b:$it" }; kept } }
    t("top-level setter") { top = { "b:$it" }; topKept }
    t("getter escapes") { (c.p as (Any?) -> Any?)(null) }
    t("member default") { c.member() }
    t("safe member default") { (c as C?)?.member() }
    t("safe member") { (c as C?)?.member { "b:$it" } }
    t("all omitted") { two() }
    t("reordered") { two(c = { "C:$it" }, a = { "A:$it" }) }
    t("reordered 2") { two(b = { "B:$it" }, a = fun(s: String): Any? = "A:$s") }
    t("anon default") { anon() }
    t("anon") { anon(fun(s: String): Any? = "b:$s") }
    t("paren default") { paren() }
    t("paren") { paren(({ "b:$it" })) }
    t("labelled default") { labelled() }
    t("labelled") { labelled l@{ return@l "b:$it" } }
    t("later default") { after("x") }
    t("later default 2") { after("x", { "F:$it" }) }
    t("forwards default") { forwards() }
    t("forwards") { forwards { "b:$it" } }
    t("stores") { stores { "b:$it" }() }
    t("escapes default") { escapes()(nullStr()) }
    t("escapes") { escapes { { "b:$it" } }(nullStr()) }
    t("compares") { compares({ "$it".length }) }
    t("branch") { anon(if (yes) { { "b:$it" } } else { { "c:$it" } }) }
    t("elvis") { anon((null as F?) ?: { "b:$it" }) }
    t("cast") { anon({ s: String -> "b:$s" } as F) }
    t("variable") { val f: F = { "b:$it" }; anon(f) }
    t("receiver") { { s: String -> "b:$s" }.received() }
    t("generic") { generic(nullStr()) { "b:$it" } }
    t("vararg") { vararged({ "b:$it" }) }
    t("function value") { higher()({ "b:$it" }) }
    t("overload") { over { s: String -> "b:$s" } }
    t("called at once") { { s: String -> "b:$s" }(nullStr()) }
    t("function called at once") { (fun(s: String): Any? = "b:$s")(nullStr()) }
    t("let") { nullStr().let { "b:$it" } }
    t("map") { J.nullList<String>().map { "b:$it" } }
    t("sequence") { J.nullList<String>().asSequence().map { "b:$it" }.toList() }
    t("suspend") { run1 { susp { "b:$it" } } }
    t("suspend crossinline") { run1(suspInline { "b:$it" }) }
    t("nullable parameter") { nullable { "b:$it" } }
}

// CASE: wider declared receiver and context on anonymous functions reject narrower member access
// REJECT: nullable
// REJECT: unresolved
// FILE: Main.kt
fun badRecvNullable() {
    val f: String.() -> Int = fun String?.(): Int { return this.length }
}
fun badRecvSuper() {
    val f: String.() -> Int = fun Any.(): Int { return this.length }
}
fun badCtxNullable() {
    val f: context(String) () -> Int = context(s: String?) fun(): Int { return s.length }
}
fun badCtxSuper() {
    val f: context(String) () -> Int = context(s: Any) fun(): Int { return s.length }
}
