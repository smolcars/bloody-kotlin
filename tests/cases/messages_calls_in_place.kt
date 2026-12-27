// MESSAGES: -Wextra
// Contracts that promise how often a function calls its parameter, and what it does with it.
@file:OptIn(ExperimentalContracts::class)
package promises

import kotlin.contracts.*

fun later(f: () -> Unit) {}
inline fun now(f: () -> Unit) { f() }
inline fun kept(crossinline f: () -> Unit) { later { f() } }
fun flag(): Boolean = true

fun nested(f: () -> Unit) { contract { callsInPlace(f, InvocationKind.EXACTLY_ONCE) }; if (flag()) { try { f() } finally { println() } } else { when (flag()) { true -> f(); false -> f() } } }
fun missing(f: () -> Unit) { contract { callsInPlace(f, InvocationKind.EXACTLY_ONCE) }; when (flag()) { true -> f(); false -> {} } }
fun loop(f: () -> Unit) { contract { callsInPlace(f, InvocationKind.AT_MOST_ONCE) }; for (i in 1..2) { f() } }
fun atLeast(f: () -> Unit) { contract { callsInPlace(f, InvocationKind.AT_LEAST_ONCE) }; do { f() } while (flag()) }
fun caught(f: () -> Unit) { contract { callsInPlace(f, InvocationKind.AT_MOST_ONCE) }; try { f() } catch (e: Exception) { f() } }
fun forever(f: () -> Unit) { contract { callsInPlace(f, InvocationKind.AT_LEAST_ONCE) }; do { f() } while (true) }
fun early(f: () -> Unit) { contract { callsInPlace(f, InvocationKind.EXACTLY_ONCE) }; if (flag()) return; f() }
fun leaks(g: () -> Unit) { contract { callsInPlace(g) }; later(g); later { g() } }
fun inlined(f: () -> Unit, g: () -> Unit) { contract { callsInPlace(f, InvocationKind.UNKNOWN); callsInPlace(g) }; now(f); now { f() }; kept(g); kept { g() } }
fun returned(f: () -> Unit): () -> Unit { contract { callsInPlace(f, InvocationKind.AT_MOST_ONCE) }; return f }
fun inObject(f: () -> Unit): Any { contract { callsInPlace(f, InvocationKind.AT_MOST_ONCE) }; class Local { fun g() { f() } }; return object { val h = f; fun g() { f() } } }
class Member { fun twice(f: () -> Unit) { contract { callsInPlace(f, InvocationKind.EXACTLY_ONCE) }; f.invoke(); f() } }
