// An inline member of an inner or local class reads what its own object captured. Its arguments and
// lambdas read what the caller's did.

fun show(name: String, f: () -> Any?) = println(name + " " + f())
inline fun later(crossinline block: (Int) -> Int): (Int) -> Int = { block(it) + 1 }
class Out(val o: Int) {
    inner class In(val i: Int) {
        inline fun value(n: Int): Int = n * 1000 + o * 10 + i
        inline fun direct(b: () -> Int): Int = b() * 1000 + o * 10 + i
        inline fun kept(crossinline b: () -> Int): () -> Int = { b() * 100 + o * 10 + i }
        inline fun passed(crossinline b: (Int) -> Int): (Int) -> Int = later { b(it) * 100 + o * 10 + i }
        inline fun default(n: Int = o + i, b: (Int) -> Int = { it + o }): Int = b(n) * 100 + o
        fun values(x: In) = x.value(o)
        fun directs(x: In) = x.direct { o }
        fun keeps(x: In) = x.kept { o }()
        fun twice(x: In) = kept { x.kept { o * 10 + i }() }()
        fun passes(x: In) = passed { a -> x.passed { b -> o * 10 + i + a + b }(a) }(3)
        fun defaults(x: In) = x.default() + x.default { o }
        fun inLambda(x: In): () -> Int = { x.value(o) + x.direct { o } + o }
        fun after(x: In) = x.value(1) + o
    }
}
fun local(o: Int): Int {
    class Local(val i: Int) {
        inline fun value(n: Int): Int = n * 1000 + o * 10 + i
        inline fun kept(crossinline b: () -> Int): () -> Int = { b() * 100 + o * 10 + i }
        fun twice(x: Local) = kept { x.kept { o * 10 + i }() }()
        fun values(x: Local) = x.value(o)
    }
    return Local(3).twice(Local(4)) + Local(3).values(Local(4))
}
fun main() {
    val a = Out(1).In(3); val b = Out(2).In(4)
    show("values") { a.values(b) }
    show("directs") { a.directs(b) }
    show("keeps") { a.keeps(b) }
    show("twice") { a.twice(b) }
    show("passes") { a.passes(b) }
    show("defaults") { a.defaults(b) }
    show("inLambda") { a.inLambda(b)() }
    show("after") { a.after(b) }
    show("outside") { a.kept { b.kept { 7 }() }() }
    show("local") { local(5) }
}
