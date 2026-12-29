// CASE: smart casts to a mutable property in lambdas that are checked twice
// NAMES:
class Cell(var v: Any?)
fun <T> later(f: () -> T): T = f()
fun <R> both(f: () -> R, g: () -> R): R = f()
fun <T : Any> some(f: () -> T): T = f()
fun last(h: Cell): Int { return run { if (h.v is String) h.v.length else 0 } }
fun expressionBody(h: Cell): Int = run { if (h.v is String) h.v.length else 0 }
fun initializer(h: Cell) { val q: Int = run { if (h.v is String) h.v.length else 0 }; println(q) }
fun argument(h: Cell) { println(run { if (h.v is String) h.v.length else 0 }) }
fun notInline(h: Cell): Int { return later { if (h.v is String) h.v.length else 0 } }
fun bounded(h: Cell): Int { return some { if (h.v is String) h.v.length else 0 } }
fun nested(h: Cell): Int { return run { run { if (h.v is String) h.v.length else 0 } } }
fun nestedLater(h: Cell): Int { return later { later { if (h.v is String) h.v.length else 0 } } }
fun nestedInVariable(h: Cell): Int { return run { val n = later { if (h.v is String) h.v.length else 0 }; n } }
fun variable(h: Cell): Int { return run { val n = if (h.v is String) h.v.length else 0; n } }
fun inTry(h: Cell): Int { return run { try { if (h.v is String) h.v.length else 0 } finally { println() } } }
fun inCatch(h: Cell): Int { return run { try { if (h.v is String) h.v.length else 0 } catch (e: Exception) { if (h.v is String) h.v.length else 0 } } }
fun inFinally(h: Cell): Int { return run { try { 1 } finally { if (h.v is String) println(h.v.length) } } }
fun inWhen(h: Cell): Int { return run { when { h.v is String -> h.v.length; else -> 0 } } }
fun labeledReturn(h: Cell): Int { return run { if (h.v is String) return@run h.v.length; 0 } }
fun afterCast(h: Cell): Int { return run { val x = h.v as? String; h.v.length } }
fun twoLambdas(h: Cell): Int { return both({ if (h.v is String) h.v.length else 0 }, { 1 }) }
fun loop(h: Cell): Int { return run { while (true) { if (h.v is String) println(h.v.length) }; 1 } }
fun lambdaInLoop(h: Cell): Int { return run { for (i in 0..1) { later { if (h.v is String) h.v.length else 0 } }; 1 } }
fun unit(h: Cell) { return run { if (h.v is String) println(h.v.length) } }
// CASE: smart casts to a mutable property in declarations of lambdas that are checked twice
// NAMES:
class Cell(var v: Any?)
fun member(h: Cell): Int { return run { val o = object { fun m() = if (h.v is String) h.v.length else 0 }; o.m() } }
fun property(h: Cell): Int { return run { val o = object { val m = if (h.v is String) h.v.length else 0 }; o.m } }
fun localClass(h: Cell): Int { return run { class L { fun m() = if (h.v is String) h.v.length else 0 }; L().m() } }
fun localFunction(h: Cell): Int { return run { fun q() = if (h.v is String) h.v.length else 0; q() } }
fun anonymousFunction(h: Cell): Int { return run(fun(): Int { return if (h.v is String) h.v.length else 0 }) }
fun givenLambda(h: Cell): () -> Int { return run { { if (h.v is String) h.v.length else 0 } } }
// CASE: smart casts to a mutable property in lambdas with parameters
// NAMES:
class Cell(var v: Any?)
fun <T, R> into(x: T, f: (T) -> R): R = f(x)
fun <T> two(x: T, y: T, f: (T) -> Int): Int = f(x)
fun parameter(h: Cell): Int { return into(1) { if (h.v is String) h.v.length + it else 0 } }
fun long(h: Cell): Long { return into(1) { if (h.v is String) h.v.length.toLong() else 0 } }
fun self(h: Cell): Int { return h.let { if (it.v is String) it.v.length else 0 } }
fun receiver(h: Cell): Int { return with(h) { if (v is String) v.length else 0 } }
fun joined(h: Cell): Int { return two(1, "") { if (h.v is String) h.v.length else 0 } }
fun joinedWithNull(h: Cell, z: Long?): Int { return two(1, z) { val n = if (it is Long) it + 1 else 0; if (h.v is String) h.v.length else 0 } }
fun fold(h: Cell): Int { return listOf(1).fold(0) { a, b -> if (h.v is String) h.v.length + a else b } }
fun foldVariable(h: Cell): Int { return listOf(1).fold(0) { a, b -> val n = if (h.v is String) h.v.length + a else b; n } }
fun mapTo(h: Cell): Set<Int> { return listOf(1).mapTo(HashSet()) { if (h.v is String) h.v.length else it } }
fun elvis(h: Cell): Int { return h.v?.let { val n = if (h.v is String) h.v.length else 0; n } ?: 0 }
fun longElvis(h: Cell): Long { return h.v?.let { if (h.v is String) h.v.length.toLong() else 1 } ?: 0 }
fun afterLambda(h: Cell): Int { return runCatching { if (h.v is String) h.v.length else 0 }.getOrElse { if (h.v is String) h.v.length else 0 } }
// CASE: smart casts to a mutable property before a value of another type
// NAMES:
class Cell(var v: Any?)
fun <T> change(f: (T) -> T): (T) -> T = f
fun over(x: Int): Int = x
fun over(x: String): String = x
fun long(h: Cell): Long { return run { val n = if (h.v is String) h.v.length else 0; 1 } }
fun nullable(h: Cell): Long? { return run { val n = if (h.v is String) h.v.length else 0; 1 } }
fun any(h: Cell): Any { return run { val n = if (h.v is String) h.v.length else 0; n } }
fun longs(h: Cell): List<Long> { return run { val n = if (h.v is String) h.v.length else 0; listOf(1) } }
fun empty(h: Cell): List<Any> { return run { val n = if (h.v is String) h.v.length else 0; emptyList() } }
fun untyped(h: Cell): (Int) -> Int { return run { val n = if (h.v is String) h.v.length else 0; change { it + n } } }
fun untypedInList(h: Cell): List<(Int) -> Int> { return run { listOf({ it + if (h.v is String) h.v.length else 0 }) } }
fun reference(h: Cell): (Int) -> Int { return run { println(if (h.v is String) h.v.length else 0); ::over } }
// CASE: receivers that may be null in lambdas that are checked twice
// NAMES:
fun <T> later(f: () -> T): T = f()
fun aliasAtTheEnd(t: String?, z: String?): Int { var r = t; return run { val m = if (r != null) z.length else 0; r = z; m } }
fun last(s: String?): Int { return run { s.length } }
fun variable(s: String?): Long { return run { val n = s.length; 1 } }
fun nested(s: String?): Int { return run { later { s.length } } }
fun parameter(s: String?): Int { return s.let { it.length } }
fun operator(s: Int?): Int { return run { s + 1 } }
fun unary(s: Int?): Int { return run { -s } }
// CASE: other errors in lambdas that are checked twice
// NAMES:

fun initializer(s: String?): Int { return run { val x: Int = s; x } }
fun unassigned(): Int { return run { val x: Int; x } }
fun reassigned(): Int { return run { val x = 1; x = 2; x } }
fun noElse(s: Any): Int { return run { val n = when (s) { is String -> 1 }; n } }
fun unknownFunction(s: Any): Int { return run { foo(s); 1 } }
fun unknownMember(s: Any): Int { return run { s.foo } }
fun wrongResult(): Int { return run { "" } }
fun wrongBranch(s: Any): Int { return run { if (s is Int) s else "" } }
// CASE: variables and declarations in lambdas that are checked twice
// NAMES:
fun <T> both(f: () -> T, g: () -> T): List<T> = listOf(f(), g())
fun <T> later(f: () -> T): T = f()
fun assignedInSibling(s: String?): List<List<(Int) -> Int>> { var r = s; if (r == null) return emptyList(); return both({ val n = r.length; listOf({ it + n }) }, { r = null; listOf({ it }) }) }
fun nullAfterRun(s: String?): Int { var r: String? = "a"; val l: List<(Int) -> Int> = run { r = null; listOf({ it }) }; return r.length }
fun nullAfterLater(s: String?): Int { var r: String? = "a"; val l: List<(Int) -> Int> = later { r = null; listOf({ it }) }; return r.length }
fun nullAfterCheck(s: String?): Int { var r = s; if (r == null) return 0; val f: List<() -> Int> = run { r = null; listOf({ 1 }) }; return r.length }
fun nullInLoop(s: String?): List<(Int) -> Int> { var r = s; return run { while (r != null) { r = null; println(r.length) }; listOf({ it }) } }
fun nestedLater(s: String?): List<(Int) -> Int> = run { val n = later { s.length }; listOf({ it + n }) }
fun maybeUnassigned(): List<(Int) -> Int> = run { val x: Int; if (System.nanoTime() > 1) x = 1; listOf({ it + x }) }
fun assignedInLater(): List<(Int) -> Int> { val x: Int; val l: List<(Int) -> Int> = later { x = 1; listOf({ it }) }; return l }
fun propertyInClass(): List<(Int) -> Int> = run { class A { val q: Int }; listOf({ it }) }
fun memberOfObject(): List<(Int) -> Int> = run { val o = object { fun z(): String = 1 }; listOf({ it }) }
fun argumentOfLocal(): List<(Int) -> Int> = run { fun z(x: Int): Int { return 1 }; z(""); listOf({ it }) }
// CASE: errors that are reported once, and smart casts that a later assignment forbids, in lambdas that are checked twice
// NAMES:
fun <T> later(f: () -> T): T = f()
@Target(AnnotationTarget.TYPE) annotation class Mark
typealias Marked = @Mark Int
interface Names { fun name(): Int }
fun assignedInLambda(): Long = run { var r: Any? = 1; val f = { if (r is String) { println(r.length) } else println("no"); r = "x" }; f(); f(); 1 }
fun assignedAfterLambda(): Int { return later { var r: Any = "a"; if (r is String) { later { r.length }; r = "b" }; 1 } }
fun assignedInLoop(): Long { var r: String? = "a"; return run { for (i in 0..1) { if (r != null) { later { r.length } }; r = "b" }; 1 } }
fun assignedAfterObject(): Long { return run { var r: String? = "a"; if (r != null) { val x = object { fun z() = r.length }; println(x); r = "b" }; 1 } }
fun repeatedParameter(): Long = run { val f: (a: Int, a: Int) -> Int = { x, y -> x + y }; println(f); 1L }
fun repeatedInArgument(): List<(Int) -> Int> = run { val x = listOf<(a: Int, a: Int) -> Int>(); println(x); listOf({ it }) }
fun arrayOfNothing(): Int { return later { val z: Array<Nothing>? = null; 1 } }
fun repeatedAnnotation(): Long = run { val x: @Mark Marked = 1; println(x); 1L }
fun conflicting(): Long = run { class L { constructor(a: Int); constructor(a: Int) }; println(L::class); 1L }
fun conflictingFunctions(): Long = run {
    fun a(x: Int) = x
    fun a(x: Int) = x + 1
    1L
}
fun missingMember(): Long = run { val o = object : Names { }; println(o); 1L }
fun wrongInitializer(): Long = run { class L { val y: Int = "" }; println(L()); 1L }
