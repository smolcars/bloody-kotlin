// What a lambda takes comes from the other arguments, and what it gives is for the arguments after it.
fun kind(x: Any?): String = if (x == null) "null" else x::class.java.simpleName + " " + x

fun <T> made(make: () -> T, change: (T) -> T): T = change(make())

fun <T> made2(first: () -> T, second: () -> T): T = if (first() == second()) first() else second()

fun typed(b: Boolean): () -> List<Int> = later { if (b) emptyList() else emptyList() }

// The lambdas at the ends of the branches give what is wanted of the call.
fun <T> given(x: T): T = x

fun branchesWithLambdas(b: Boolean) {
    val unsigned: () -> ULong = run { if (b) { { 1u } } else { { 2u } } }
    println(unsigned() + 1u)
    val long: () -> Long? = run { if (b) { { 7 } } else { { null } } }
    println(long()?.plus(1))
    val short: () -> Short = run { when { b -> { { 1 } }; else -> { { 2 } } } }
    println(kind(short()))
    val text: () -> String = run { if (b) { { System.getProperty("no such property") } } else { { "a" } } }
    println(runCatching { text() as Any? }.fold({ "$it" }, { "null refused" }))
    val nothing: () -> Unit = run { if (b) { { "x".length } } else { { } } }
    val any: () -> Any = nothing
    println(any())
    val measured: String.() -> Long = run { if (b) { { length.toLong() } } else { { 2 } } }
    println("abc".measured())
    val chosen: () -> Long = run { if (b) { { if (b) 1 else 2 } } else given { 2 } }
    println(kind(chosen()))
    val returned: () -> Long = run made@{ if (b) return@made { 1 }; { 2 } }
    println(kind(returned()))
}

// The body of the outer lambda is checked again, as it ends in a lambda. The inner one captures each value once.
fun chosenAdder(s: String, once: Boolean): (Int) -> Int = run {
    val x = s.length
    if (once) return@run { it -> it + x }
    run {
        val y = 2
        { x + y + it }
    }
}

// The bound of `firstOf` stays the type of a value that is an intersection.
interface Near { val near: Int get() = 1 }

interface Far { val far: Int get() = 2 }

object One : Near, Far

object Two : Near, Far

fun <T : Near> firstOf(vararg all: T): T = all[0]

fun shared() = run {
    val both = firstOf(One, Two)
    both
}

fun <T> anyOf(vararg all: T): T = all[0]

fun sharedFirst(b: Boolean) = run {
    val near = firstOf(One, Two)
    anyOf(near, if (b) One else Two)
}

fun sharedLast(b: Boolean) = run {
    val other = if (b) One else Two
    anyOf(other, firstOf(One, Two))
}

fun <T> changed(change: (T) -> T, make: () -> T): T = change(make())

fun <A, B, C> joined(first: (A) -> B, second: (B) -> C): (A) -> C = { second(first(it)) }

fun <T, R> chained(value: T, first: T.() -> R, second: (R) -> T): T = second(value.first())

fun <T> all(vararg makes: () -> T): List<T> = makes.map { it() }

inline fun <reified T> named(make: () -> T): String {
    make()
    return T::class.java.simpleName
}

fun <T> later(make: () -> T): () -> T = make

class Sm<T>(val v: T) {
    fun <R> mp(f: (T) -> R): R = f(v)
}

interface Snap {
    class Unknown : Snap
}

// Prints the type that the call is for.
inline fun <reified T : Any> decode(): T? {
    println("decode " + T::class.java.simpleName)
    return null
}

inline fun <reified T> log(x: T): T {
    println("log " + T::class.java.simpleName)
    return x
}

class Builder(var text: String = "") {
    fun put(more: String): Builder {
        text += more
        return this
    }
}

class Holder<S>(var state: S) {
    fun <R> step(next: (S) -> Pair<S, R>): R {
        val (state, result) = next(state)
        this.state = state
        return result
    }
}

fun main() {
    println(made({ 1 }) { it + 1 })
    println(made({ "a" }, { it + it.length }))
    println(changed({ x: Int -> x + 1 }, { 2 }))
    println(joined({ x: Int -> x.toString() }, { it.length })(100))
    println(chained("ab", { length }, { "n$it" }))
    println(all({ 1 }, { "a" }).map { kind(it) })
    println(all({ 1 }, { null }).map { kind(it) })
    println(kind(all({ 1 }, { 2L })))
    println(named { 1 } + named { "a" } + named { listOf(1) })
    // A variable that the lambda sets, and one that it knows not to be null.
    val set: Int
    run { set = 4 }
    val text: String? = if (set > 3) "text" else null
    println(run { if (text != null) text.length else 0 })
    // The last call of a lambda has lambdas of its own.
    println(3.let { a -> 4.let { b -> 5.let { c -> a * b * c } } })
    println(Builder("1").let { b -> b.put("2").run { put("3") } }.text)
    println(listOf("a", "bb", "cc").groupBy { it.length }.mapValues { (_, v) -> v.map { it.uppercase() } })
    val lists = HashMap<String, MutableList<Int>>()
    lists.getOrPut("a") { ArrayList() }.add(2)
    println(lists)
    // Returns to the lambda's label.
    println(listOf(1, 2, 3).map { if (it == 2) return@map null; it })
    println(listOf(1, 2, 3).map named@{ if (it == 2) return@named "two"; it.toString() })
    // Classes of the lambda's own.
    val local = later { object { val a = 3; fun b() = a + 1 } }()
    println(local.b())
    val holder = Holder(listOf("a"))
    println(holder.step { it + "b" to it.size })
    println(holder.state)
    println(kind(run { set.toString(); Unit }))
    println(runCatching { error("no") }.fold({ "yes" }, { it.message }))
    // The parameter for a `*` is an `Any?`.
    val some: Sm<*> = Sm(3)
    println(some.mp { it.toString() })
    println(some.mp { it }.hashCode())
    // The branches at the end of a lambda are inferred with the call.
    val snap: Snap = run { decode() ?: Snap.Unknown() }
    println(kind(snap).substringBefore(' '))
    val nested: Snap = run { run { decode() ?: Snap.Unknown() } }
    println(kind(nested).substringBefore(' '))
    val maybe: Long? = null
    val logged: Long = run { maybe ?: log(1) }
    println(kind(logged))
    val chosen: Long = 1.let { if (it > 1) 2L else log(3) }
    println(kind(chosen))
    val built: List<String> by lazy { if (set < 0) emptyList() else buildList(2) { add("a"); add("b") } }
    println(built)
    // One that never gives a value.
    println(listOf(1).map { x -> run<Int> { return@map x + 1 } })
    // Both branches get their type from outside, or from the other lambda.
    println(typed(true)())
    println(made2({ listOf(1) }, { if (set > 3) emptyList() else emptyList() }))
    println(chosenAdder("four", true)(1))
    branchesWithLambdas(set > 3)
    branchesWithLambdas(set < 3)
    println(chosenAdder("four", false)(1))
    for (m in Class.forName("MainKt").declaredMethods.filter { it.name.startsWith("shared") }.sortedBy { it.name }) println(m)
    try {
        val both = 0..1
        both as List<Double>
        println(both.joinToString { "" })
    } catch (e: ClassCastException) {
        println("no list")
    }
}
