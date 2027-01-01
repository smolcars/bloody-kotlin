import kotlin.coroutines.startCoroutine

// What the statements of tools/proof/compare_generated.blood call. Each overload says which one it is, and
// show() names the class of a value, so that a literal of the wrong type is seen.
fun show(x: Any?): String = when (x) {
    null -> "null"
    is Function<*> -> "function"
    is List<*> -> x.map { show(it) }.toString()
    is Pair<*, *> -> "(${show(x.first)}, ${show(x.second)})"
    else -> "${x.javaClass.simpleName} $x"
}
fun p(x: Any?) = print(show(x) + ";")
fun say(x: String) = print("$x;")

fun <T> id(x: T): T = x
fun <T> idn(x: T): T? = x
inline fun <reified T> log(x: T): T { print("<${T::class.simpleName}>"); return x }
inline fun <reified T> log2(a: T, b: T): T { print("<${T::class.simpleName}>"); return b }
fun <T> pick(a: T, b: T): T = b
fun <T : Number> num(x: T): T = x
fun <T : Comparable<T>> larger(a: T, b: T): T = if (a > b) a else b
fun <T, R> both(a: T, b: R, f: (T, R) -> T): T = f(a, b)
fun <T> later(f: () -> T): T = f()
fun <T> keyed(key: Any?, f: () -> T): T = f()
fun <T> either(a: () -> T, b: () -> T): T { a(); return b() }
fun <T, R> chain(a: () -> T, b: (T) -> R): R = b(a())
infix fun <T> T?.or(other: T): T = this ?: other
class Box<T>(var value: T) { fun put(x: T): Box<T> { value = x; return this } }
fun <T> box(x: T): Box<T> = Box(x)

fun a(x: Long) = say("Long $x"); fun a(x: Any) = say("Any ${show(x)}")
fun b(x: Long?) = say("Long? $x"); fun b(x: Any?) = say("Any? ${show(x)}")
fun c(x: Int) = say("Int $x"); fun c(x: Long) = say("Long $x"); fun c(x: Any) = say("Any ${show(x)}")
fun d(x: Long) = say("Long $x"); fun d(x: String) = say("String $x")
fun e(x: Int, y: Int) = say("Int $x $y"); fun e(x: Long, y: Int) = say("Long $x $y"); fun e(x: Any, y: Any) = say("Any ${show(x)} ${show(y)}")
fun f(x: Double) = say("Double $x"); fun f(x: Long) = say("Long $x"); fun f(x: Number) = say("Number ${show(x)}")
fun g(x: UInt) = say("UInt $x"); fun g(x: ULong) = say("ULong $x"); fun g(x: Any) = say("Any ${show(x)}")
fun h(x: () -> Int) = say("() -> Int ${x()}"); fun h(x: Any) = say("Any ${show(x)}")
fun k(x: () -> Long) = say("() -> Long ${x()}")
@JvmName("kString") fun k(x: () -> String) = say("() -> String ${x()}")
fun l(x: List<Long>) = say("List<Long> ${show(x)}"); fun l(x: Any) = say("Any ${show(x)}")
fun m(x: Long, f: () -> Any?) = say("Long $x ${show(f())}"); fun m(x: Any, f: () -> Any?) = say("Any ${show(x)} ${show(f())}")
fun n(x: Long, vararg y: Any) = say("Long $x ${y.size}"); fun n(x: Any, vararg y: Any) = say("Any ${show(x)} ${y.size}")
fun byte(x: Byte?) = say("Byte $x")
fun ulong(x: ULong) = say("ULong $x")
fun String.ext(x: Long) = say("ext Long $x"); fun String.ext(x: Any) = say("ext Any ${show(x)}")
class Index { operator fun get(x: Long) = "Long $x"; operator fun get(x: Any) = "Any ${show(x)}"; operator fun plus(x: Long) = "Long $x"; operator fun plus(x: Any) = "Any ${show(x)}" }

// Always true, though neither compiler knows it.
val on: Boolean get() = System.nanoTime() != 0L

// For the trees of branches. What Java returns may be null, as far as the compiler knows.
val javaInts = java.util.Collections.singletonList(6)
val javaTexts = java.util.Collections.singletonList("j")
fun any(x: Any?): Any? = x
fun comparable(x: Comparable<*>?): Any? = x
fun unit(f: () -> Unit) = f()

// For the builders: what one makes, and the type that the element got, which no value shows if the list is empty.
fun <T> made(build: () -> List<T>) = p(try { build() } catch (x: Throwable) { x.javaClass.simpleName })
inline fun <reified T> element(noinline build: () -> List<T>) {
    print("<${kotlin.reflect.typeOf<T>().toString().substringBefore(" (")}>")
    made(build)
}

// For lambdas that return by label: invariant cells, helpers and printing the inferred type alongside the result.
class Cell<T>(val v: T) { override fun toString() = "Cell(${show(v)})" }
class Hold<T>(val v: T) { override fun toString() = "Hold(${show(v)})" }
open class An { override fun toString() = "An" }
class Dog : An() { override fun toString() = "Dog" }
fun interface Go { fun go() }
class GoImpl : Go { override fun go() {}; override fun toString() = "Go" }
fun <T> cell(x: T) = Cell(x)
fun <T> make(f: () -> Cell<T>): Cell<T> = f()
fun <T> makeL(f: () -> List<T>): List<T> = f()
fun <T> two(a: () -> Cell<T>, b: () -> Cell<T>): Cell<T> { a(); return b() }
fun <T> overn(n: Int, f: () -> Cell<T>): Cell<T> = f()
fun <T> overn(n: Long, f: () -> Cell<T>): Cell<T> = f()
fun <T> maybe(f: () -> T): T? = if (on) f() else null
inline fun <R> inner(f: () -> R): R = f()
fun <A, R> given(x: A, f: (A) -> R): R = f(x)
fun nul(): Nothing? = null
val an0 = An()
val dog0 = Dog()
val go0: Go = GoImpl()
val holdNum: Hold<out Number> = Hold(1)
val holdStar: Hold<*> = Hold("a")
val fn0: () -> Unit = {}
val fi0: (Int) -> Int = { it }
val ls0 = listOf("s")
val la0 = listOf<Any?>("a")
fun <T> ran(call: () -> T) = p(try { call() } catch (x: Throwable) { x.javaClass.simpleName })
inline fun <reified T> typed(noinline call: () -> T) {
    print("<${kotlin.reflect.typeOf<T>().toString().substringBefore(" (")}>")
    ran(call)
}

// For overloaded calls with lambda arguments.
fun interface KRun { fun go() }
fun interface KInt { fun go(x: Int): Int }
fun interface KStr { fun go(x: String): Int }
fun interface KMap { fun go(x: Int, y: String): Int }
fun interface KProd<T> { fun go(): T }
fun <T> runSuspend(f: suspend () -> T): T {
    var out: Result<T>? = null
    f.startCoroutine(object : kotlin.coroutines.Continuation<T> {
        override val context: kotlin.coroutines.CoroutineContext = kotlin.coroutines.EmptyCoroutineContext
        override fun resumeWith(result: Result<T>) { out = result }
    })
    return out!!.getOrThrow()
}
fun <A, T> runSuspend1(x: A, f: suspend (A) -> T): T = runSuspend { f(x) }
class DirectExec : java.util.concurrent.AbstractExecutorService() {
    override fun execute(command: Runnable) = command.run()
    override fun shutdown() {}
    override fun shutdownNow(): MutableList<Runnable> = mutableListOf()
    override fun isShutdown() = false
    override fun isTerminated() = false
    override fun awaitTermination(timeout: Long, unit: java.util.concurrent.TimeUnit) = true
}
val directExec = DirectExec()
fun ovPick(f: () -> Int): Int { say("pick0"); return f() }
@JvmName("ovPickStr") fun ovPick(f: (Int) -> String): String { say("pick1"); return f(4) }
fun ovPick(f: (Int, String) -> Int): Int { say("pick2"); return f(4, "p") }
fun takeInt(x: Int): Int = x
fun takeStr(x: String): String = x
fun takeAny(x: Any?): Any? = x
