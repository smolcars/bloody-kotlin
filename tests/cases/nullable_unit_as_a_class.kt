// What a `Unit?` shows of the object `Unit`: its members and supertypes, and that it's the only value.
package app

import kotlin.properties.Delegates
import kotlin.reflect.typeOf

fun byName(saved: Unit?) = when (saved) {
    Unit -> "Unit"
    null -> "null"
}
fun byQualifiedName(saved: Unit?) = when (saved) {
    kotlin.Unit -> "Unit"
    null -> "null"
}
fun byType(saved: Unit?) = when (saved) {
    is Unit -> "Unit"
    null -> "null"
}
fun <T : Unit?> byBound(saved: T) = when (saved) {
    kotlin.Unit -> "Unit"
    null -> "null"
    else -> "another"
}
fun narrowed(saved: Unit?): Unit = if (saved != null) saved else println("none")
fun compared(saved: Unit?, any: Any?) = listOf(saved == Unit, saved === kotlin.Unit, saved == any, any == saved, saved != null)
fun checked(any: Any?) = listOf(any is Unit, any is Unit?, any as? Unit, (any as? Unit?) == null)
fun members(saved: Unit?) = listOf(saved.toString(), saved?.toString(), saved.hashCode() == Unit.hashCode(), saved?.equals(Unit), saved?.javaClass?.name, saved?.let { it::class.java.name })
fun references(saved: Unit) = listOf(saved::toString, Unit::toString, kotlin.Unit::toString).map { it() }

inline fun <reified T> shown(value: T) = "${typeOf<T>()} ${value is T} ${null is T} ${T::class.java.name.substringAfterLast('.')} ${arrayOf(value).javaClass.name}"
inline fun <reified T> isOf(any: Any?) = any is T

data class Holder(val saved: Unit?, val pair: Pair<Unit?, Int> = saved to 1) {
    var changed: Unit? by Delegates.observable(null) { _, old, new -> println("$old $new") }
    val lazily: Unit? by lazy { saved }
}
@JvmInline value class Wrapped(val saved: Unit?)
interface Has { val saved: Unit?; fun give(): Unit? }
class Has1(override val saved: Unit?) : Has { override fun give() = saved }
class Has2(has: Has) : Has by has

fun Unit?.own() = "own $this"
val Unit?.isThere get() = this != null
fun Any.ofAny() = "any $this"
fun <T : Any> notNull(value: T) = "not null $value"
fun takesAll(vararg all: Unit?) = all.toList()

fun main() {
    for (saved in listOf(Unit, null)) {
        println("${byName(saved)} ${byQualifiedName(saved)} ${byType(saved)} ${byBound(saved)} ${narrowed(saved)}")
        println("${compared(saved, Unit)} ${compared(saved, "a")} ${checked(saved)} ${members(saved)}")
        println("${shown(saved)} ${isOf<Unit?>(saved)} ${isOf<Unit>(saved)}")
        val holder = Holder(saved)
        holder.changed = saved
        println("$holder ${holder == Holder(saved)} ${holder.hashCode() == Holder(saved).hashCode()} ${holder.copy(saved = null)} ${holder.lazily}")
        println("${Wrapped(saved)} ${Wrapped(saved) == Wrapped(Unit)} ${Has2(Has1(saved)).saved} ${Has2(Has1(saved)).give()}")
        println("${saved.own()} ${saved.isThere} ${saved?.ofAny()} ${saved?.let(::notNull)} ${takesAll(saved, Unit, null)}")
        println("${J.same(saved)} ${J.sameObject(saved)} ${J.name(saved)} ${J.first(listOf(saved))}")
    }
    println("${typeOf<Map<Unit?, List<Unit>>>()} ${references(Unit)}")
}
// FILE: app/J.java
package app;

public class J {
    public static <T> T same(T t) { return t; }
    public static Object sameObject(Object o) { return o; }
    public static String name(kotlin.Unit u) { return "Java's " + u; }
    public static kotlin.Unit first(java.util.List<? extends kotlin.Unit> l) { return l.get(0); }
}
