// CASE: extensions of the class
fun <V> V.up(): String = if (this is String) shout() + this.shout() else "-"
fun String.shout() = uppercase() + "!"
fun Int.twice() = this * 2
fun <V> V.two(): Int = if (this is Int) twice() + this.twice() else 0
fun <V : Comparable<V>> V.three(): Int = if (this is Int) twice() else if (this is String) shout().length else 0
fun <V> four(v: V): Int = if (v is Int) v.twice() else if (v is String) v.shout().length else 0
fun main() { println("a".up() + 1.up() + 3.two() + "x".two() + 4.three() + "abc".three() + four(1) + four("ab")) }
// CASE: extensions of an object
class Engine(val n: Int)
object Env {
    fun String.eval(e: Engine): String = "<$this ${e.n}>"
    fun List<String>.eval(e: Engine): List<String> = map { it.eval(e) }
    fun Map<String, String>.eval(e: Engine): Map<String, String> = mapValues { it.value.eval(e) }
    @Suppress("UNCHECKED_CAST")
    private fun <V> V.ifString(e: Engine): V = if (this is String) eval(e) as V else this
    fun <V> Map<String, V>.keys2(e: Engine): Map<String, V> { val r = LinkedHashMap<String, V>(); forEach { (k, v) -> r[k.eval(e)] = v.ifString(e) }; return r }
    fun Any?.kind(e: Engine): String = when (this) { is String -> eval(e); is Int -> "int"; else -> "?" }
    fun <V> V.length2(): Int = if (this is String) length + this.length else -1
    fun <V : Any> V.up(): String = if (this is String) uppercase() else toString()
}
fun main() { with(Env) { println(mapOf("a" to "b", "c" to 1).keys2(Engine(3))); println("x".kind(Engine(1)) + 5.kind(Engine(1)) + "abc".length2() + 7.length2() + "u".up() + 9.up()) } }
// CASE: a delegate
interface Src<out T> { val value: T }
interface MutableSrc<T> : Src<T> { override var value: T }
class State<T>(override var value: T) : MutableSrc<T>
fun <T> Src<T>.drop(n: Int): Src<T> = this
fun <T> Src<T>.keep(f: (T) -> Boolean): Src<T> { println(f(value)); return this }
fun <T> Src<T>.each(f: (T) -> Unit): Src<T> { f(value); return this }
open class Setting<T : Any>(val other: T, val check: ((T) -> String?)?) {
    var flow: MutableSrc<T>? = null
    @Suppress("UNCHECKED_CAST")
    inline fun <reified F : MutableSrc<R>, reified R> get(f: F): F {
        val state = f
        flow = state as MutableSrc<T>
        check?.let { c ->
            val first = state.value
            if (c(first) != null) state.value = other
        }
        state.drop(1).keep { it != other }.each { v -> check?.let { c -> println(c(v as T)) }; println(v as Any) }
        return state
    }
}
fun main() {
    val s = Setting("b") { if (it == "a") "bad" else null }
    println(s.get<State<String>, String>(State("a")).value)
    println(s.flow?.value)
}
