open class Spec
class Impl : Spec()
fun <T> later(f: () -> T): T = f()
inline fun <reified T> arr(x: T): Array<T> = arrayOf(x)
fun <T> box(x: T): MutableList<T> = mutableListOf(x)
fun <T> soon(f: suspend () -> T): List<T> = emptyList()
fun one(): Array<Spec> = later { return@later arr(Impl()) }
fun two(): MutableList<Spec> = later { return@later box(Impl()) }
fun three(): List<Array<Spec>> = soon { return@soon arr(Impl()) }
fun four(): Array<Spec> { return later { return@later arr(Impl()) } }
fun five(): Array<Spec> = later(fun() = arr(Impl()))
fun six(c: Boolean): Array<Spec> = later { if (c) return@later arr(Impl()); arr(Impl()) }
fun seven(): Array<Spec> = later(fun(): Array<Spec> { return arr(Impl()) })
inline fun <I, reified O> Iterable<I>.mapToArray(t: (I) -> O): Array<O> = map(t).toTypedArray()
fun eight(l: List<List<Int>>): Array<Array<Spec>> { return l.mapToArray { d -> return@mapToArray d.mapToArray { Impl() } } }
fun kind(a: Array<*>) = a.javaClass.simpleName
fun main() {
    println("${kind(one())} ${two().size} ${three().size} ${kind(four())} ${kind(five())}")
    println("${kind(six(true))} ${kind(six(false))} ${kind(seven())}")
    println(kind(eight(listOf(listOf(1)))) + " " + kind(eight(listOf(listOf(1)))[0]))
}
