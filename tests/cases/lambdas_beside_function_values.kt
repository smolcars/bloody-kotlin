// CASE: results that fit
var said = ""
fun g() { said += "g" }
fun use(f: () -> Unit) = f()
fun opt(f: (() -> Unit)?) = f?.invoke()
fun <T> gen(t: T, f: (T) -> Unit) = f(t)
class P(val f: () -> Unit) { fun m(f: () -> Unit) = f(); infix fun i(f: () -> Unit) = f() }
fun a(f: (() -> Unit)?) = use(f ?: { g(); Unit })
fun b(b: Boolean, f: () -> Unit) = use(if (b) f else { { g() } })
fun c(b: Boolean, f: (() -> Unit)?) = opt(when { b -> { { g(); Unit } }; else -> f ?: { said += "c" } })
fun d(b: Boolean, f: (() -> Unit)?) = use(f ?: { if (b) g() })
fun e(b: Boolean, f: (() -> Unit)?) = use(f ?: { if (b) { g(); Unit } else { Unit } })
fun f(f: ((Int) -> Unit)?) = gen(1, f ?: { said += it })
fun h(f: (() -> Unit)?) = P(f ?: { g(); Unit }).f()
fun i(f: (() -> Unit)?) { P {}.m(f ?: { g(); Unit }); P {} i (f ?: { g(); Unit }) }
fun j(b: Boolean, f: () -> Unit) = use(try { if (b) throw Exception(); f } catch (e: Exception) { { g(); Unit } })
fun k(f: (() -> Unit)?) = use(f ?: { throw Error("k") })
fun l(b: Boolean) = use(if (b) { { g(); 5 } } else { { g(); "" } })
fun m(b: Boolean) = opt(if (b) null else { { g(); 5 } })
fun n(b: Boolean) = use(if (b) { { g(); 5 } } else error("n"))
fun o(b: Boolean) = use(if (b) fun() { g() } else { { g(); 5 } })
fun q(b: Boolean, f: (() -> Unit)?) = use(f ?: if (b) { { g(); 5 } } else { { g(); 6 } })
fun made(): (() -> Unit)? = null
fun r() = use(made() ?: { g(); Unit })
fun p(b: Boolean, f: (() -> Unit)?): () -> Unit { val x: () -> Unit = f ?: { g(); 5 }; x(); return if (b) x else { { g(); 6 } } }
fun main() {
    a(null); a { said += "a" }; b(true) { said += "b" }; b(false) {}; c(true, null); c(false, null); d(true, null); e(true, null); f(null); h(null); i(null); j(true) {}
    try { k(null) } catch (e: Error) { said += e.message }
    l(true); l(false); m(true); m(false); n(true); o(true); o(false); p(false, null)(); q(true, null); r()
    println(said)
}
// CASE: results that only the expected type gives
fun <T> make(): T { println("make"); @Suppress("UNCHECKED_CAST") return Unit as T }
fun <T> id(t: T): T = t
fun use(f: () -> Unit) = f()
fun <R> gen(f: () -> R): R = f()
fun a(f: (() -> Unit)?) = use(f ?: { make() })
fun b(b: Boolean, f: () -> Unit) = use(if (b) f else { { make() } })
fun c(f: (() -> Unit)?) = use(f ?: { id(Unit) })
fun d(f: (() -> Unit)?) = use(f ?: { id(id(make())) })
fun e(f: (() -> Unit)?) = use(f ?: { val x = 1; println(x); id(make()) })
fun f(f: (() -> Unit)?): Unit = gen(f ?: { make() })
fun main() { a(null); a {}; b(false) {}; b(true) {}; c(null); d(null); e(null); f(null) }
// CASE: values that nobody uses
// NAMES:
fun g() {}
fun use(f: () -> Unit) = f()
fun d3(b: Boolean) = use(when { b -> { { g(); 5 } }; else -> { { g(); 7 } } })
fun d4(b: Boolean) = use(if (b) { { 5 } } else { { "" } })
fun d5(b: Boolean) = use(if (b) { { Unit } } else { { "" } })
fun d6(b: Boolean) = use(try { { Unit } } finally { g() })
fun d7(b: Boolean) = use(when { b -> { { g() } }; else -> { { 7 } } })
fun d8(b: Boolean, f: (() -> Unit)?) = use(if (b) { { g() } } else { f ?: { g(); Unit } })
fun d9(b: Boolean, f: () -> Unit) = use(if (b) f else { { g(); Unit } })
fun e1(b: Boolean, f: () -> Unit) = use(if (b) f else { { if (b) g() } })
fun e2(b: Boolean, f: (() -> Unit)?) = use(f ?: { if (b) g() })
fun e3(b: Boolean, f: (() -> Unit)?) = use(f ?: { if (b) { Unit } else { Unit } })
fun e4(f: (() -> Unit)?): () -> Unit = f ?: { g(); Unit }
fun e5(f: (() -> Unit)?): () -> Unit { return f ?: { g(); 5 } }
fun e6(b: Boolean, f: () -> Unit): () -> Unit = if (b) f else { { g(); 5 } }
fun e7(b: Boolean, f: () -> Unit) { val x: () -> Unit = if (b) f else { { g(); 5 } }; x(); var y: () -> Unit = f; y = if (b) f else { { g(); 5 } }; y() }
fun main() { d3(true); d4(true); d5(true); d6(true); d7(true); d8(true, null); d9(true, {}); e1(true, {}); e2(true, null); e3(true, null); e4(null)(); e5(null)(); e6(true, {})(); e7(true, {}) }
// CASE: results that do not fit
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun g() {}
fun h() = 1
fun use(f: () -> Unit) = f()
class P(val f: () -> Unit) { fun m(f: () -> Unit) = f(); infix fun i(f: () -> Unit) = f() }
fun <T> gen(t: T, f: (T) -> Unit) = f(t)
fun a(f: (() -> Unit)?) = use(f ?: { 5 })
fun b(f: (() -> Unit)?) = P(f ?: { h() }).f()
fun c(f: (() -> Unit)?) = P {}.m(f ?: { h() })
fun d(f: (() -> Unit)?) = P {} i (f ?: { h() })
fun e(b: Boolean, f: () -> Unit) = use(if (b) f else { { 5 } })
fun i(b: Boolean, f: () -> Unit) = use(when { b -> f; else -> { { h() } } })
fun j(f: () -> Unit) = use(try { f } catch (e: Exception) { { 5 } })
fun k(f: ((Int) -> Unit)?) = gen(1, f ?: { it + 1 })
fun l(f: ((Int) -> Unit)?) = listOf(1).forEach(f ?: { it + 1 })
fun m(f: (() -> Int)?) = use(f ?: { 5 })
fun n(b: Boolean, f: () -> Nothing) = use(if (b) f else { { 5 } })
fun o(b: Boolean) = use(if (b) ::g else { { 5 } })
fun p(b: Boolean) = use(if (b) fun() {} else { { 5 } })
fun q(b: Boolean) = use(if (b) fun() = Unit else { { 5 } })
fun r(b: Boolean) = use(if (b) ::h else { { 5 } })
fun s(b: Boolean, f: (() -> Unit)?) = use(f ?: { g(); if (b) 5 else 6 })
fun t(f: (() -> Unit)?) = use(f ?: { return })
fun u(f: (() -> Unit)?) = use(f ?: { throw Error() })
fun v(f: (() -> Unit)?) = use(f ?: { val x = 1 })
fun w(f: (() -> Unit)?) = use(f ?: { null })
fun made(): (() -> Unit)? = null
fun x() = use(made() ?: { 5 })
fun <T> id(t: T): T = t
fun y(f: (() -> Unit)?) = use(f ?: { id(5) })
fun z(b: Boolean, x: Any) = use(if (b) (x as () -> Unit) else { { 5 } })
fun main() {}
// CASE: results that do not fit in nested branches
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY JETBRAINS: Main.kt:10:40: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:10:62: warning: UNUSED_EXPRESSION
fun g() {}
fun use(f: () -> Unit) = f()
fun a(b: Boolean, f: (() -> Unit)?) = use(if (b) { { 5 } } else { f ?: { g() } })
fun c(b: Boolean, f: (() -> Unit)?) = use(if (b) { { g() } } else { f ?: { g() } })
fun d(b: Boolean) = use(if (b) { { 5 } } else error(""))
fun e(b: Boolean) { use(if (b) { { 5 } } else return) }
fun h(b: Boolean, f: (() -> Unit)?) = use(f ?: if (b) { { 5 } } else { { 6 } })
fun <T> id(t: T) = t
fun i(b: Boolean, f: () -> Unit) = use(id(if (b) f else { { 5 } }))
fun j(b: Boolean, f: () -> Unit) = use(if (b) id(f) else { { 5 } })
fun k(b: Boolean, f: (() -> Unit)?) { val x: (() -> Unit)? = null; use((f ?: x) ?: { 5 }) }
fun l(b: Boolean) = use(if (b) id { 5 } else { { 6 } })
fun m(b: Boolean, f: () -> Unit) = id<() -> Unit>(if (b) f else { { 5 } })
fun n(b: Boolean, f: () -> Unit) = run<() -> Unit> { if (b) f else { { 5 } } }
fun o(b: Boolean, f: () -> Unit) = listOf<() -> Unit>(if (b) f else { { 5 } })
fun opt(f: (() -> Unit)?) = f?.invoke()
fun p(b: Boolean, f: () -> Unit) = opt(if (b) f else { { 5 } })
fun q(b: Boolean) = opt(if (b) null else { { 5 } })
fun s(b: Boolean, f: suspend () -> Unit) = sus(if (b) f else { { 5 } })
fun sus(f: suspend () -> Unit) {}
fun main() {}
