import java.util.concurrent.atomic.AtomicReference

open class Ref<T>(val ref: T) {
    fun read(): T = ref
    operator fun get(i: Int): T = ref
}
class Named<T>(val name: String, ref: T) : Ref<T>(ref)
val <T> Ref<T>.extension: T get() = ref
fun <T> valueOf(ref: Ref<T>): T = ref.ref

// The value has a captured type, which isn't nullable itself, though the value
// can be null.
fun property(r: Ref<*>) = r.ref::class
fun java(r: Ref<*>) = r.ref::class.java
fun bounded(r: Ref<out Number?>) = r.read()::class
fun operator(r: Ref<in String>) = r[0]::class
fun inherited(r: Named<*>) = r.ref::class
fun extended(r: Ref<*>) = r.extension::class
fun argument(r: Ref<*>) = valueOf(r)::class
fun Ref<*>.receiver() = ref::class
fun implicit(r: Ref<*>) = with(r) { read()::class }
fun checked(r: Any) = if (r is Ref<*>) r.ref::class else null
fun element(r: Array<*>) = r[0]::class
fun mutable(r: MutableList<*>) = r[0]::class
fun library(r: AtomicReference<out String?>) = r.get()::class
fun <T> generic(r: Ref<out T>) = r.ref::class.simpleName

fun main() {
    println(listOf(property(Ref("a")), java(Ref(1)), bounded(Ref(2.0)), operator(Ref<Any>("b"))))
    println(listOf(inherited(Named("n", 'c')), extended(Ref(1L)), argument(Ref("a")), Ref(true).receiver()))
    println(listOf(implicit(Ref(1.5f)), checked(Ref("a")), element(arrayOf("a")), mutable(mutableListOf(1))))
    println(listOf(library(AtomicReference("a")), generic(Ref("a"))))
    try { println(property(Ref(null))) } catch (e: NullPointerException) { println("null") }
}
