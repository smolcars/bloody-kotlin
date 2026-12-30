// What a lambda takes from a `Sm<*>` has the type that was captured from the star: a `Number` where the class says so. The checker's own types only have an `Any?` there.
class Box<T>(val v: T)
class Sm<T>(val v: T) {
    fun <R> mp(f: (T) -> R): R = f(v)
    fun <R> two(x: R, f: (T, R) -> R): R = f(v, x)
    fun <R> nul(f: (T?) -> R): R = f(v)
    fun <R> lis(f: (List<T>) -> R): R = f(listOf(v))
    fun <R> rec(f: T.() -> R): R = v.f()
    fun <R> box(f: (Box<T>) -> R): R = f(Box(v))
}
class Nm<T : Number>(val v: T) {
    fun <R> mp(f: (T) -> R): R = f(v)
    fun <R> rec(f: T.() -> R): R = v.f()
}
class Sink<T>(var last: Any?) {
    fun <R> take(r: R, f: (R) -> T) { last = f(r) }
    fun <R> feed(f: ((T) -> Unit) -> R): R = f { last = it }
}
fun <R> anything(f: Function1<*, R>): Int = 1
fun stars(a: Sm<*>, n: Nm<*>) {
    println(a.mp { it }.hashCode())
    println(a.two(2) { x, y -> x.hashCode() + y })
    println(a.nul { it })
    println(a.lis { it.first() })
    println(a.rec { this })
    println(n.mp { it.toInt() })
    println(n.mp { it }.toInt() + n.rec { toInt() })
    println(anything { 1 } + anything { x -> 1 } + anything { it })
}
fun bounds(a: Sm<out CharSequence>, n: Nm<*>, i: Sink<in Int>, an: Sm<*>?) {
    println(a.mp { it.length } + a.mp { it }.length)
    println(a.box { it.v.length } + a.box { it }.v.length)
    i.take("abc") { it.length }
    println(i.last)
    i.take(3) { it }
    i.feed { it(4); 5 }
    println(i.last)
    println(an?.mp { it })
    with(a) { println(mp { it.length }) }
    with(n) { println(mp { it.toInt() + 1 } + v.let { it.toInt() }) }
}
class Pair2<X, Y>(val x: X, val y: Y)
typealias WithList<T> = Pair2<T, List<T>>
fun main() {
    stars(Sm(3), Nm(3))
    bounds(Sm("abc"), Nm(4), Sink<Number>(null), Sm(9))
    println(WithList(1, listOf(2)).y.first() + 1)
    val any: WithList<Any> = WithList(1, listOf("a"))
    println(any.y)
}
