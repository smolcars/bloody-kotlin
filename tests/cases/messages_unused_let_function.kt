// MESSAGES: -Xreturn-value-checker=full
@file:MustUseReturnValues
package sl

// The unused value of x?.f() is judged by f alone, whose Unit is no Unit?, also where
// it is coerced to the Unit that a lambda returns.
fun <T, R> T.own(f: (T) -> R): R = f(this)
fun <R> two(a: R, f: () -> R): R = f()
fun <R> R?.pick(a: R, f: () -> R): R? = f()
fun <R> String.opt(f: (String) -> R): R? = null
fun <R> String.both(a: R, f: (String) -> R): R = f(this)
fun <T : Any> String.made(f: (String) -> T): List<T> = listOf(f(this))
fun num(s: String): Int = 1
fun unit(s: String) {}
fun maybe(s: String): Unit? = null
class Box(val f: ((String) -> Unit)?, val g: (String) -> Unit, val h: () -> Unit, val i: () -> Int)
fun take(f: () -> Unit) = f()
fun takeS(f: (String) -> Unit) = f("")

fun test(s: String?, u: (String) -> Unit, n: (String) -> Int, m: (String) -> Unit?, v: (String) -> Nothing, b: Box) {
    s?.let(u)
    s?.let(n)
    s?.let(m)
    s?.let(v)
    s?.let(::unit)
    s?.let(::num)
    s?.let(::maybe)
    s?.run(u)
    s?.run(n)
    s?.also(u)
    s?.apply(u)
    s?.own(u)
    s?.own(n)
    s?.own(m)
    s?.own(::unit)
    s?.own { unit(it) }
    s?.own { maybe(it) }
    s?.own { num(it) }
    s?.let<String, Unit?>(u)
    s?.own<String, Unit?>(u)
    s?.own<String, Any>(u)
    s?.opt(u)
    s?.opt { unit(it) }
    s?.both(Unit, u)
    s?.both(null, u)
    s?.both("", u)
    s?.made(u)
    s?.let(b.g)
    b.f?.let { s?.let(it) }
    b.f?.let { f -> s?.let(f) }
    s?.trim()?.let(u)
    s.let { it?.let(u) }
    s?.length?.let { u("$it") }
}

fun coerced(s: String?, u: (String) -> Unit, n: (String) -> Int, m: (String) -> Unit?, v: (String) -> Nothing, b: Box) {
    take { s?.let(u) }
    take { s?.let(n) }
    take { s?.let(m) }
    take { s?.own(u) }
    take { s?.own(n) }
    take { s?.own(m) }
    take { s?.own { unit(it) } }
    take { s?.own { num(it) } }
    take { s?.own { maybe(it) } }
    take { s?.own(::num) }
    take { s?.own(::unit) }
    take { s?.opt(u) }
    take { s?.also(u) }
    take { s?.both("", u) }
    take { s?.made(u) }
    take { s?.takeIf { it > "" }?.let(u) }
}

fun refs(s: String?, u: () -> Unit, n: () -> Int, m: () -> Unit?, su: (String) -> Unit, sn: (String) -> Int, b: Box, ext: String.() -> Unit) {
    take(u::invoke)
    take(n::invoke)
    take(m::invoke)
    take(b.h::invoke)
    take(b.i::invoke)
    takeS(su::invoke)
    takeS(sn::invoke)
    takeS(ext::invoke)
    takeS(::unit)
    takeS(::num)
    takeS(::maybe)
    takeS("".let { su }::invoke)
    val x: () -> Unit = u::invoke
    val y: () -> Unit = n::invoke
    x()
    y()
}

fun nested(s: String?, t: String?, u: (String) -> Unit, n: (String) -> Int) {
    run { s?.let(u) }
    run { s?.let(n) }
    take { run { s?.let(u) } }
    take { run { s?.let(n) } }
    take { s?.let { t?.let(u) } }
    take { s?.let { t?.let(n) } }
    take { s?.let { it.let(u) } }
    take { s?.own { t?.own(u) } }
    t.own { s?.let(u) }
    take { s?.let(u) ?: t?.let(u) }
    take { s?.let(n) ?: t?.let(u) }
    take { (s?.let(u)) }
    take { when (t) { "" -> s?.let(u); else -> s?.own(u) } }
}
