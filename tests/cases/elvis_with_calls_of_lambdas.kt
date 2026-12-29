// The right side of an elvis is a call that only takes a lambda: the left side's class is a hint, no more
import kotlin.reflect.KFunction1

fun <T> id(x: T): T = x
fun <T> listFrom(b: () -> List<T>): List<T> = b()

fun list(m: MutableList<Int>?) = m ?: run { emptyList() }
fun map(m: MutableMap<String, Int>?) = m ?: run { emptyMap() }
fun collection(m: MutableCollection<Int>?) = m ?: run { listOf() }
fun ownFunction(m: MutableList<Int>?) = m ?: listFrom { listOf() }
fun function(m: KFunction1<Int, String>?) = m ?: id { "l$it" }
fun lambda(m: KFunction1<Int, String>?) = m ?: { "l$it" }

fun main() {
    println(list(null).size + map(null).size + collection(null).size + ownFunction(null).size)
    println(list(mutableListOf(1)))
    println(function(null)(1) + lambda(null)(2))
}
