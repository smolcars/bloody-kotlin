// MESSAGES: -Xreturn-value-checker=full
package p

// The call of a safe call is judged alone: that of f?.invoke() is a Unit, though the
// whole is a Unit?.
class S(val f: (() -> Unit)?, val g: (() -> Int)?, val h: () -> Unit, val k: () -> Int) {
    val t: S? = this
    fun nothing() {}
    fun maybe(): Unit? = null
}

fun use(s: S, xs: List<Int>?) {
    s.f?.invoke()
    s.g?.invoke()
    s.h.invoke()
    s.k.invoke()
    s.let { it.f?.invoke() }
    s.let { it.g?.invoke() }
    s.let { it.h.invoke() }
    s.let { it.k.invoke() }
    s.run { f?.invoke() }
    s.run { g?.invoke() }
    s.let { if (xs != null) it.f?.invoke() else null }
    s.let { if (xs != null) it.g?.invoke() else null }
    s.let { it.f?.let { f -> f() } }
    s.let { it.g?.let { f -> f() } }
    xs?.forEach { }
    xs?.map { it }
    xs?.let { it.forEach { } }
    s.f?.let { it() } ?: println()
    s.g?.let { it() } ?: println()
    s.let { return@let it.f?.invoke() }
    s.let { return@let it.g?.invoke() }
    s.let { xs?.let { l -> it.h() } }
    s.let { xs?.let { l -> it.k() } }
    s.t?.h()
    s.t?.k()
    s.let { it.t?.h() }
    s.let { it.t?.k() }
    s.let { it.t?.nothing() }
    s.let { it.t?.maybe() }
    s.let { it.t?.also { } }
}

fun run1(b: () -> Unit) = b()

fun coerced(s: S, m: MutableList<Int>, e: ((Int) -> Unit)?, o: ((Int) -> Any?)?) {
    run1 { s.f?.invoke() }
    run1 { s.g?.invoke() }
    run1 { s.k.invoke() }
    run1 { e?.invoke(1) }
    run1 { o?.invoke(1) }
    run1 { s.f?.let { it() } }
    run1 { s.g?.let { it() } }
    run1 { e?.let { it(3) } }
    run1 { s.let { it.f?.invoke() } }
    run1 { m.add(3) }
    run1 { m.map { it } }
    run1 { e?.let { x -> x(3); m.size } }
}
