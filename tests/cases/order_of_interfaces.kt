// As kotlinc writes them: the interfaces in the order of the source, then the marker of suspend function types, then those of Kotlin's collections.
interface I
interface J

abstract class Before : I, Collection<Int>, J
abstract class After : MutableList<Int>, I
abstract class Two : I, Iterable<Int>, J, Map<Int, Int>, MutableIterator<Int>
abstract class Mutable : MutableIterator<Int>, Iterable<Int>, I, MutableCollection<Int>, Map<Int, Int>
abstract class Suspending : I, suspend () -> Unit, Collection<Int>, Runnable, suspend (Int) -> Unit
abstract class Inherits : After(), Collection<Int>, J
interface Extends : suspend () -> Unit, I, MutableSet<Int>, J
object Single : suspend () -> Unit, I {
    override suspend fun invoke() {}
}

@JvmInline
value class Value(val x: Int) : suspend () -> Unit, I {
    override suspend fun invoke() {}
}

@JvmInline
value class Values(val x: List<Int>) : I, List<Int> by x, J

fun main() {
    val made: I = object : suspend () -> Unit, I {
        override suspend fun invoke() {}
    }
    val classes = listOf(
        Before::class.java, After::class.java, Two::class.java, Mutable::class.java, Suspending::class.java, Inherits::class.java, Extends::class.java, Single::class.java,
        Value::class.java, Values::class.java, made.javaClass,
    )
    for (c in classes) println("${c.name}: ${c.interfaces.joinToString { it.name }}")
}
