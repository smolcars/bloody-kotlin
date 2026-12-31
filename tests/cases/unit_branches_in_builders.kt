// If the last statement of a lambda that returns Unit is an if or a when, a call that ends a branch of it is expected to be a Unit. So a builder's variable is one, unless something before says what it is.
// CASE: a branch makes the elements Units
// REJECT: inferred type is Int but Unit was expected
fun member(b: Boolean) = buildList { if (b) removeAt(0) else add(42) }
fun removed(b: Boolean) = buildList { if (b) removeLast() else add(42) }
fun extension(b: Boolean) = buildList { if (b) first() else add(42) }
fun index(b: Boolean) = buildList { if (b) this[0] else add(42) }
fun cases(b: Boolean) = buildList { when { b -> removeAt(0); !b -> add(42); else -> clear() } }
fun nested(b: Boolean) = buildList { if (b) { if (size > 1) removeAt(0) else clear() } else add(42) }
fun elvis(s: Int?, b: Boolean) = buildList { s ?: if (b) removeAt(0) else add(42) }
fun elvises(s: Int?, b: Boolean) = buildList { s ?: (s ?: when { b -> removeAt(0); else -> add(42) }) }
fun lambda(b: Boolean) = buildList { if (b) getOrElse(0) { throw Exception() } else add(42) }
fun main() {}
// CASE: a builder of the program
// REJECT: inferred type is Int but Unit
class B<T> { fun get(): T = TODO(); fun add(t: T) = true; fun orNull(): T? = null }
fun <T> B<T>.ext(): T = get()
fun <T> build(f: B<T>.() -> Unit) = B<T>().apply(f)
fun a(b: Boolean) = build { if (b) get() else add(42) }
fun b(b: Boolean) = build { if (b) ext() else add(42) }
fun c(b: Boolean) = build { if (b) orNull()!! else add(42) }
fun main() {}
// CASE: what else is known of the elements, and branches that aren't the end
class B<T> { var all = mutableListOf<Any?>(); fun get(): T = throw IllegalStateException(); fun add(t: T) = all.add(t) }
fun <T> B<T>.ext(): T = get()
fun <T> build(f: B<T>.() -> Unit) = B<T>().apply(f).all
fun same(b: Boolean) = buildList<Int> { if (b) removeLast() else add(42) }
fun member(b: Boolean) = buildList<Int> { if (b) removeAt(0) else add(42) }
fun before(b: Boolean) = buildList { add(1); if (b) removeLast() else add(2) }
fun first(b: Boolean) = buildList { if (!b) add(42) else removeAt(0) }
fun value(b: Boolean) = buildList { add(5); val x = if (b) removeLast() else 3; add(x) }
fun statement(b: Boolean) = buildList { if (b) removeAt(0) else add(42); println("after") }
fun unused(b: Boolean) = buildList { if (b) removeLast() else println("else"); add(42) }
fun variable(b: Boolean) = buildList { val x = if (b) removeAt(0) else add(42); println(x) }
fun units(b: Boolean) = buildList { if (b) removeAt(0) else add(Unit) }
fun text(b: Boolean) = build { if (b) ext() else "" }
fun number(b: Boolean) = build { if (b) 1 else get() }
fun both(b: Boolean) = build { if (b) ext() else ext() }
fun only(b: Boolean) = build { if (b) ext() }
fun late(b: Boolean) = build { if (b) ext() else { }; add(42) }
fun main() {
    println(same(false)); println(member(false)); println(before(true)); println(before(false)); println(first(false)); println(value(true)); println(value(false))
    println(statement(false)); println(unused(false)); println(variable(false)); println(units(false)); println(text(false)); println(number(true)); println(late(false))
    for (f in listOf(::both, ::only)) try { println(f(true)) } catch (e: IllegalStateException) { println("none") }
}
// CASE: branches that tell the type if nothing else does
inline fun <reified T> elements(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName + (null is T))
fun <T> MutableList<T>.orNull(): T? = null
fun main() {
    elements { if (true) removeLast() else 3; println() }
    elements { if (true) removeAt(0) else println(); println() }
    elements { if (true) removeAt(0) else null; println() }
    elements { if (true) orNull() else "s"; println() }
    elements { when { true -> firstOrNull(); else -> 3 } }
    elements { when { true -> removeAt(0); false -> 3; else -> 4 }; println() }
    elements { if (true) orNull() else { } }
    elements { if (true) firstOrNull() else { } }
    elements { if (true) removeAt(0) else 3; add("s") }
    elements { if (true) removeAt(0) else 'c'; if (true) removeAt(0) else "s"; println() }
    elements { if (true) removeAt(0) else 3; if (true) removeAt(0) else "s"; println() }
    elements { if (true) removeAt(0) else null; if (true) removeAt(0) else "s"; println() }
}
// CASE: which of several branches tells the type
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName + (null is T))
class B<A, C> { fun a(): A = TODO(); fun c(): C = TODO() }
inline fun <reified A, reified C> two(noinline f: B<A, C>.() -> Unit) = println(A::class.simpleName + " " + C::class.simpleName)
fun jump(b: Boolean) = buildList { if (b) removeLast() else return@buildList; println() }
fun fail(b: Boolean) = buildList { when { b -> removeLast(); else -> throw Exception() }; println() }
fun main() {
    val b = true
    el { if (b) removeAt(0) else TODO(); if (b) removeAt(0) else null; println() }
    el { if (b) removeAt(0) else null; if (b) removeAt(0) else 3; println() }
    el { if (b) removeAt(0) else 3; if (b) removeAt(0) else 1u; println() }
    el { if (b) removeAt(0) else 1u; if (b) removeAt(0) else "s"; println() }
    el { if (b) removeAt(0) else 4294967296u; if (b) removeAt(0) else "s"; println() }
    el { if (b) removeAt(0) else 2147483648; if (b) removeAt(0) else "s"; println() }
    el { when { b -> removeAt(0); !b -> 3; else -> 3.toInt() }; if (b) removeAt(0) else "s"; println() }
    el { when { b -> removeLast(); !b -> 3 }; println() }
    el { when (size) { 1 -> "s"; 2 -> removeLast() }; println() }
    el { if (b) { if (b) removeAt(0) else removeLast() } else "s"; println() }
    two { if (b) a() else ("s" as CharSequence); if (b) a() else "s"; if (b) c() else 1; println() }
    two { if (b) a() else "s"; val x: Any = a(); if (b) c() else 1; println() }
    el { when { b -> removeAt(0); !b -> "s"; else -> null }; if (b) removeAt(0) else true; println() }
    el { when { b -> removeAt(0); !b -> 3; else -> null }; if (b) removeAt(0) else 1u; println() }
    el { if (b) removeAt(0) else 3; when { b -> removeAt(0); !b -> 1u; else -> TODO() }; println() }
    el { when { b -> removeAt(0); !b -> 3; else -> 4L }; println() }
    el { when { b -> removeAt(0); !b -> 1u; else -> 4294967296u }; println() }
    el { when { b -> removeAt(0); !b -> null; else -> Any() }; if (b) removeAt(0) else null; println() }
    el { when { b -> removeAt(0); !b -> null; else -> Any() }; if (b) removeAt(0) else 3; println() }
    el { when { b -> removeAt(0); !b -> null; else -> { throw Exception(); "s" } }; if (b) removeAt(0) else "a"; println() }
    el { when { b -> removeAt(0); !b -> 3; else -> { throw Exception(); val x = 1 } }; if (b) removeAt(0) else "a"; println() }
    val none: List<Nothing> = jump(false); println(none)
    try { val no: List<Nothing> = fail(false) } catch (e: Exception) { println("failed") }
}
// CASE: which of the branches of an if in another one's tells the type
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName + (null is T))
fun main() {
    val b = true; val c = false
    el { if (b) { if (c) removeAt(0) else "s" } else Any(); println() }
    el { if (b) { if (c) removeAt(0) else "s" } else ("s" as CharSequence); println() }
    el { if (b) { if (c) removeAt(0) else "s" } else { }; println() }
    el { if (b) { if (c) removeAt(0) else "s" } else null; println() }
    el { if (b) { if (c) removeAt(0) else null } else "s"; println() }
    el { if (b) { if (c) removeAt(0) else 3 } else null; println() }
    el { if (b) { when { c -> removeAt(0); b -> "s" } } else 3; println() }
    el { if (b) { if (c) { if (b) removeAt(0) else "s" } else null } else "s"; println() }
    el { if (b) { if (c) removeAt(0) else "s" } else { if (c) Any() else removeAt(0) }; println() }
    el { if (c) null else if (b) removeAt(0) else 3; println() }
    el { if (c) Unit else if (b) removeAt(0) else "s"; println() }
    el { if (b) { if (c) removeAt(0) else null } else { if (c) 3 else removeAt(0) }; println() }
}
// CASE: a value that may be null in a branch
class B<T> { fun g(): T = TODO(); fun n(): T? = null }
inline fun <reified T> el(noinline f: B<T>.() -> Unit) = println(T::class.simpleName + (null is T))
fun main() {
    val b = true; val c = false; val cs: CharSequence = "s"
    el { if (b) n() else { } }
    el { if (b) n() else "s"; println() }
    el { if (b) n() else "s"; if (c) g() else 3; println() }
    el { if (b) n() else "s"; if (c) g() else cs; println() }
    el { if (b) n() else "s"; if (b) n() else cs; println() }
    el { if (b) n() else null; when { b -> n(); c -> g(); else -> TODO() }; println() }
    el { if (b) { if (b) n() else "s" } else Any(); println() }
    el { when { b -> n(); c -> g(); else -> 3 }; println() }
}
// CASE: a signed and an unsigned literal
// REJECT: cannot infer type for type parameter 'E'
fun a(n: Int) = buildList { when (n) { 0 -> removeAt(0); 1 -> 3; else -> 1u }; println() }
fun b(n: Int) = buildList { when (n) { 0 -> removeAt(0); 1 -> 1u; else -> 3 }; println() }
inline fun <reified E> el(noinline f: MutableList<E>.() -> Unit) {}
fun c(b: Boolean) = el { if (b) { if (b) removeAt(0) else 3 } else 1u; println() }
fun d(b: Boolean) = buildList { if (b) 3 else if (b) removeAt(0) else 1u; println() }
fun e(n: Int) = buildList { when (n) { 0 -> removeAt(0); 1 -> 1u; else -> 3 }; if (n == 0) removeAt(0) else "s"; println() }
fun main() {}
// CASE: a variable that isn't reified has the type that all branches agree on
fun <T> build(f: MutableList<T>.() -> Unit): List<T> = buildList(f)
inline fun <reified T> show(x: List<T>) = println(T::class.simpleName + (null is T))
fun main() {
    val b = false; val c = true; val cs: CharSequence = "s"
    try { val x: List<String> = build { if (b) removeAt(0) else cs; if (b) removeAt(0) else "s"; println() } } catch (e: Exception) { println(e) }
    show(build { if (b) removeAt(0) else cs; if (b) removeAt(0) else "s"; println() })
    show(build { if (b) removeAt(0) else null; if (b) removeAt(0) else "s"; println() })
    show(build { if (c) { if (b) removeAt(0) else "s" } else Any(); println() })
    show(build { if (c) { if (b) removeAt(0) else 3 } else null; println() })
    show(build { if (b) removeAt(0) else 1; if (b) removeAt(0) else 2L; println() })
    show(build { when { b -> removeAt(0); b -> TODO(); else -> 3 }; if (b) removeAt(0) else null; println() })
}
// CASE: a branch that can't be a Unit says nothing of the elements
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName + (null is T))
fun <T> pick(a: T, b: T): T = a
fun <T> MutableList<T>.pickFirst(x: T): T = x
fun main() {
    val b = false
    el { if (b) pick(removeAt(0), "a") else add("x") }
    el { if (b) pick(removeAt(0), 1) else add(2) }
    el { if (b) pickFirst(1) else add(2) }
    el { if (b) add("x") else pick(removeAt(0), "a") }
    el { pick(removeAt(0), "a") }
}
// CASE: calls in the branches outside a builder
inline fun <reified T> make(): T { println(T::class.simpleName); throw IllegalStateException() }
inline fun <reified T> run1(f: () -> T): T { println(T::class.simpleName); return f() }
fun unit(f: () -> Unit) { try { f() } catch (e: IllegalStateException) { println("none") } }
val none: Int? = null
fun go(b: Boolean) {
    unit { if (b) make() else 1 }
    unit { if (b) run1 { 1 } else 2 }
    unit { when { b -> run1 { "a" }; else -> make() } }
    unit { if (b) { if (b) make() else println() } else "x" }
    unit { none ?: if (b) make() else 1 }
    unit { if (b) (none ?: make()) else 1 }
}
fun main() { go(true); go(false) }
// CASE: what the ends of several branches say together
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName + (null is T))
fun <T> build(f: MutableList<T>.() -> Unit): List<T> = emptyList()
inline fun <reified T> show(x: List<T>) = println(T::class.simpleName + (null is T))
fun <T> id(x: T): T = x
fun useAny(x: Any) {}
val none: Int? = null
fun main() {
    val b = false; val c = true
    el { if (b) removeAt(0) else id(1); if (b) removeAt(0) else "s"; println() }
    el { if (b) removeAt(0) else 1u + 1u; if (b) removeAt(0) else "s"; println() }
    el { if (b) removeAt(0) else (none ?: if (c) 1 else null); if (b) removeAt(0) else "s"; println() }
    el { when { b -> removeAt(0); b -> 3; b -> 1u; else -> "s" }; println() }
    el { if (b) first() else "s"; println() }
    el { val x = if (b) removeAt(0) else 3; if (b) removeAt(0) else "s"; println() }
    show(build { if (b) removeAt(0) else 1 / 0; if (b) removeAt(0) else 2L; println() })
    show(build { useAny(removeAt(0)); if (b) removeAt(0) else "s"; println() })
}
// CASE: the ends of several branches that no type fits
// REJECT: cannot infer type for type parameter 'T'
fun <T> build(f: MutableList<T>.() -> Unit): List<T> = buildList(f)
inline fun <reified T> show(x: List<T>) {}
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) {}
fun a(b: Boolean) = show(build { if (b) removeAt(0) else "s"; if (b) removeAt(0) else true; println() })
fun b(n: Int) = el { when (n) { 0 -> removeAt(0); 1 -> 1u; 2 -> 3; else -> "s" }; println() }
fun main() {}
// CASE: branches at the end of a lambda that returns a Unit
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName + (null is T))
fun <T> build(f: MutableList<T>.() -> Unit): List<T> = emptyList()
inline fun <reified T> show(x: List<T>) = println(T::class.simpleName + (null is T))
fun <T> make(): T = TODO()
fun <T> pick(a: T, b: T): T = a
fun <T> MutableList<T>.orNull(): T? = null
val none: Int? = null
fun main() {
    val b = false
    el { listOf(1).forEach { if (b) removeAt(0) else "s" }; println() }
    el { apply { if (b) removeAt(0) else "s" } }
    el { val x: String = removeAt(0); if (b) removeAt(0) else "s" }
    el { val x: Any = removeAt(0); if (b) orNull() else make() }
    el { if (b) removeAt(0) else pick(removeAt(0), "a") }
    el { if (b) removeAt(0)!! else 3 }
    el { none ?: if (b) removeAt(0) else "s" }
    show(build { if (b) removeAt(0) else "z"; if (b) removeAt(0) else "s" })
    show(build { val x: String = removeAt(0); if (b) removeAt(0) else "s" })
    show(build { none ?: if (b) removeAt(0) else "s" })
    el { if (b) (none ?: if (b) removeAt(0) else "s") else println() }
    el { if (b) (none ?: if (b) removeAt(0) else "s") else println(); println() }
    el { if (b) { if (b) first() else null } else "s"; println() }
}
// CASE: branches that make a reified element an intersection
// REJECT: inferred to the intersection of
fun <T> build(f: MutableList<T>.() -> Unit): List<T> = buildList(f)
inline fun <reified T> show(x: List<T>) {}
inline fun <A, reified B> showBoth(a: A, b: List<B>) {}
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) {}
fun useInt(x: Int) {}
val none: Int? = null
fun a(b: Boolean) = show(build { useInt(removeAt(0)); if (b) removeAt(0) else "s"; println() })
fun b(b: Boolean) = show(build { val x: Int = removeLast(); if (b) removeLast() else "s"; println() })
fun c(b: Boolean) = showBoth(42, build { val x: Int = removeLast(); if (b) removeLast() else "s"; println() })
fun d(b: Boolean) = el { if (b) (none ?: if (b) removeAt(0) else "s") else 1 }
fun main() {}
// CASE: what a builder's unused branches leave to other calls
fun <T : Comparable<T>> comparable(x: T): T = x
fun <T> make(): T = TODO()
fun double(x: Int) = 2 * x
fun <T> buildWith(f: (Int) -> Int, g: MutableList<T>.() -> Unit): List<T> = buildList(g)
fun main() {
    val b = false
    val none: List<Int>? = null
    println(buildList { add(1); none ?: if (b) emptyList() else emptyList() })
    println(buildWith(::double) { if (b) removeAt(0) else 1; add(1) })
    println(buildList { add(1); if (b) comparable(make()) else 3 })
}
// CASE: a signed and an unsigned literal in branches of a builder that don't end with an element
// REJECT: type mismatch: inferred type is Int but UInt was expected
fun a(b: Boolean) = buildList { add(1); if (b) 3 else 1u; println() }
fun <T> pick(a: T, b: T): T = a
fun c(b: Boolean) = buildList { add(1); val x = pick(removeAt(0), 2); if (b) 3 else 1u; println() }
fun main() {}
// CASE: calls that end branches are solved with them or before them
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName + (null is T))
fun <T> pick(a: T, b: T): T = a
fun main() {
    val b = false
    el { if (b) pick(removeAt(0), "a") else println() }
    el { add(null); if (b) pick(removeAt(0), "a") else println() }
    el { add(null); if (b) println() else pick(removeAt(0), "a"); println() }
    el { add(null); if (b) pick(removeAt(0), "a") else 3; println() }
    el { add(null); if (b) pick(removeAt(0), 1L) else pick(removeAt(0), "a"); println() }
    el { add(null); if (b) pick(removeAt(0), 1L) else pick(removeAt(0), "a")!!; println() }
    el { if (b) add(null) else pick(removeAt(0), "a"); println() }
    el { add(null); if (b) removeAt(0) else "s"; pick(removeAt(0), 1) }
    el { add(null); if (b) pick(removeAt(0), "a") else println(); listOf(1).forEach { if (b) pick(removeAt(0), 1) else 2L } }
}
// CASE: calls that end branches and leave the element an intersection
// REJECT: inferred to the intersection of
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) {}
fun <T> pick(a: T, b: T): T = a
fun a(b: Boolean) = el { if (b) pick(removeAt(0), "a") else 3 }
fun b(b: Boolean) = el { if (b) add(null) else pick(removeAt(0), "a") }
fun c(b: Boolean) = el { add(null); if (b) pick(removeAt(0), 1L) else pick(removeAt(0), "a") }
fun main() {}
// CASE: lambdas passed to the last call come in their order
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName + (null is T))
fun <T> pick(a: T, b: T): T = a
fun both(first: () -> Unit, last: () -> Unit) {}
fun one(f: () -> Unit) {}
fun main() {
    val b = false
    el { both({ if (b) pick(removeAt(0), 2L) else 1L }, { if (b) pick(removeAt(0), 1L) else 1 }) }
    el { both({ pick(removeAt(0), 1L) }, { pick(removeAt(0), "x") }) }
    el { both({ one { pick(removeAt(0), 1L) } }, { pick(removeAt(0), "x") }) }
    el { pick(removeAt(0), 1L); one { pick(removeAt(0), "x") } }
    el { pick(removeAt(0), 1L); one { pick(removeAt(0), "x") }; println() }
}
// CASE: the first of the lambdas passed to the last call makes the element an intersection
// REJECT: inferred to the intersection of
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName + (null is T))
fun <T> pick(a: T, b: T): T = a
fun both(first: () -> Unit, last: () -> Unit) {}
fun main() {
    val b = false
    el { both({ if (b) pick(removeAt(0), 2L) else 3 }, { pick(removeAt(0), "x") }) }
}
// CASE: lists of elements at the ends of branches
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName + (null is T))
fun <T> two(a: T, b: T): List<T> = listOf(a, b)
fun main() {
    val b = false
    val ints: List<Int>? = null
    el { two(removeAt(0), 1L); if (b) two(removeAt(0), "a") else two(removeAt(0), "a") }
    el { add(null); two(removeAt(0), "a"); if (b) two(removeAt(0), "a") else two(removeAt(0), 1L) }
    el { two(removeAt(0), 1L); if (b) two(removeAt(0), null) else two(removeAt(0), "a") }
    el { if (b) listOf(removeAt(0)) else listOf("a"); two(removeAt(0), 1L); println() }
    el { two(removeAt(0), 1L); listOf(1).forEach { if (b) listOf(removeAt(0)) else listOf("a") }; println() }
    el { if (b) this else listOf("a") }
    el { ints ?: if (b) listOf(removeAt(0)) else null }
}
// CASE: a list of elements at the end of a branch isn't a Unit
fun one(b: Boolean) = buildList { add(1); if (b) this else null }
fun two(b: Boolean) = buildList { add(1); when { b -> listOf(removeAt(0)); else -> null } }
fun main() {
    println(one(true))
    println(two(true))
    println(two(false))
}
// CASE: an elvis around branches is one end of a lambda
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName)
fun <T> pick(a: T, b: T): T = a
fun both(first: () -> Unit, last: () -> Unit) {}
fun main() {
    val b = false
    val ints: List<Int>? = null
    el { pick(removeAt(0), 1L); both({ ints ?: if (b) listOf(removeAt(0)) else null }, { pick(removeAt(0), "a") }) }
    el { pick(removeAt(0), 1L); both({ (ints as List<*>?) ?: if (b) listOf(removeAt(0)) else null }, { pick(removeAt(0), "a") }) }
}
// CASE: a lambda passed to a call that ends a branch or an operand ends the one around it, but not one of a safe call
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName)
fun <T> two(a: T, b: T): List<T> = listOf(a, b)
fun <T> id(value: T): T = value
fun both(first: () -> Unit, last: () -> Unit) {}
fun one(f: () -> Unit) {}
class Holder {
    fun one(f: () -> Unit) {}
    fun <T> two(a: T, b: T): List<T> = listOf(a, b)
}
fun main() {
    val b = false
    val u: Unit? = null
    val h: Holder? = null
    el { both({ if (b) one { two(removeAt(0), 1L) } else one { two(removeAt(0), 1L) } }, { two(removeAt(0), "x") }) }
    el { two(removeAt(0), 1L); u ?: one { two(removeAt(0), "a") } }
    el { two(removeAt(0), 1L); id(one { two(removeAt(0), "a") }) }
    el { two(removeAt(0), 1L); try { one { two(removeAt(0), "a") } } finally { } }
    el { two(removeAt(0), 1L); h?.one { two(removeAt(0), "a") } }
    el { two(removeAt(0), 1L); h?.two(removeAt(0), "a") }
    el { two(removeAt(0), 1L); if (b) h?.one { two(removeAt(0), "a") } else println() }
}
// CASE: the calls of an attempt without the hint of an elvis are forgotten
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName)
fun main() {
    val b = false
    val ints: List<Int>? = null
    el { ints ?: if (b) { if (b) removeAt(0) else emptyList() } else emptyList(); println("ok") }
    el { ints ?: if (b) { if (b) listOf(removeAt(0)) else emptyList() } else emptyList() }
}
// CASE: a call of the same type as an end isn't it
class Box<E> {
    fun get(): E = TODO()
    fun add(x: E) {}
    fun <U> withSame(a: U, b: U): Box<E> = this
}
inline fun <reified T> box(noinline f: Box<T>.() -> Unit) = println(T::class.simpleName + (null is T))
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName + (null is T))
fun <T> pick(a: T, b: T): T = a
fun <T> same(a: T, b: T): Unit {}
fun main() {
    val b = false
    println(buildList {
        add(null)
        forEach { }
        when {
            b -> removeAt(0)
            !b -> println()
            else -> println()
        }
    })
    el { add(null); same(removeAt(0), 1L); pick(removeAt(0), "a"); if (b) removeAt(0) else println(); println() }
    el { add(null); same(removeAt(0), 1L); same(removeAt(0), "a"); if (b) println() else removeAt(0); println() }
    box { add(null); pick(get(), "a"); withSame(get(), 1L); this }
}
// CASE: nested branches that have nothing to do with the builder
@Suppress("UNCHECKED_CAST")
fun <T> get(): T = "s" as T
inline fun <reified T> name(): T? { println(T::class.simpleName); return null }
fun main() {
    val b = true
    println(buildList {
        add(1)
        if (b) { if (b) get() else null } else "s"
        if (b) { if (b) name() else null } else 3
        if (b) (if (b) (if (b) get() else null) else null) else "s"
        add(2)
    })
}
// CASE: an error in branches on the right of an elvis
// REJECT: type mismatch: inferred type is List<Int> but Unit was expected
fun main() {
    val b = false
    val ints: List<Int>? = null
    val x: Unit = buildList { ints ?: if (b) removeAt(0) else { add(listOf(1)); emptyList() } }[0]
}
// CASE: the left side of an elvis and branches on its right make the element an intersection
// REJECT: inferred to the intersection of
inline fun <reified T> el(noinline f: MutableList<T>.() -> Unit) = println(T::class.simpleName + (null is T))
fun main() {
    val b = false
    val i: Int? = null
    el { i ?: if (b) removeAt(0) else "s"; println() }
}
