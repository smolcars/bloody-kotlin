// A generic call that ends a lambda gives its variable a type before the next
// lambda takes it, though the other arguments have types already.
class Acc(val a: Long?, val b: Long?, val s: String) {
    fun copy(a: Long? = this.a, b: Long? = this.b, s: String = this.s) = Acc(a, b, s)
}
class F<T>(private val get: (Acc) -> T, private val set: Acc.(T) -> Acc) {
    fun move(from: Acc, to: Acc): Acc = to.set(get(from))
}
val fields: List<F<*>> = listOf(
    F({ it.a }) { copy(a = it) },
    F({ it.b to it.s }) { copy(b = it.first, s = it.second) },
)
class G<T>(val get: (Int) -> T, val set: (T) -> String)
val inferred = listOf(G({ it.toString() }) { it + 1 }, G({ it to "a" }) { it.second + it.first })
fun <T> G<T>.run(i: Int) = set(get(i))
val nested = listOf(G({ it.toString() }) { it + 1 }, G({ listOf(it to "b") }) { it.first().second + it.size }, G({ mapOf(1 to it) }) { "${it[1]}" })
class Inv<T> { fun add(t: T) {} }
fun <T> bar(f: Inv<T>.() -> Unit) = f
val given = listOf(bar<Char> { add('a') }, bar { add('b') })
fun main() {
    val r = fields.fold(Acc(1, 2, "s")) { to, f -> f.move(Acc(5, 6, "z"), to) }
    println("${r.a} ${r.b} ${r.s} ${given.size}")
    nested.forEach { println(it.run(8)) }
    inferred.forEach { println(it.run(7)) }
}
