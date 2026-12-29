import kotlin.reflect.KClass

// A star or a projection that a call captures stays a projection in the type of the call around it.
class Ser<T>(val name: String)

fun <T : Any> KClass<T>.orNull(): Ser<T>? = null

fun <T : Any> poly(k: KClass<T>): Ser<T> = Ser("p")

fun <T> copy(l: MutableList<T>): MutableList<T> = l

class Cache<T>(val make: (KClass<*>) -> Ser<T>?)

class One<T>(val s: Any?)

fun <T> cache(make: (KClass<*>) -> Ser<T>?): Cache<T> = Cache(make)

fun <T> one(s: Ser<T>?): One<T> = One(s)

fun <T> later(s: () -> Ser<T>?): One<T> = One(s())

fun <T> list(l: MutableList<T>): One<T> = One(l)

val k: KClass<*> = String::class
val numbers: MutableList<out Number> = mutableListOf(1)
val sink: MutableList<in Int> = mutableListOf(1)

object Values {
    @JvmField val a = one(k.orNull())
    @JvmField val b = one(poly(k))
    @JvmField val c = later { poly(k) }
    @JvmField val d = list(copy(numbers))
    @JvmField val e = list(copy(sink))
    @JvmField val f = cache { it.orNull() }
    @JvmField val g = cache { it.orNull() ?: if (it.java.isInterface) poly(it) else null }
    @JvmField val h = cache { it.orNull() ?: poly(it) }
    @JvmField val i = cache { if (it.java.isInterface) poly(it) else null }
    @JvmField val j = cache { try { poly(it) } catch (e: Exception) { null } }
    @JvmField val l = one(poly(String::class))
    @JvmField val m = one(one2(poly(k)))
}

fun <T> one2(s: Ser<T>): Ser<T> = s

fun main() {
    for (f in Values::class.java.declaredFields.sortedBy { it.name }) {
        if (f.name != "INSTANCE") println(f.name + " " + f.genericType)
    }
    println(Values.f.make(k)?.name + " " + Values.h.make(k)?.name + " " + Values.d.s)
}
