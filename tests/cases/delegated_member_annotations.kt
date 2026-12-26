import l.*

// Delegated members carry the annotations of the interface's, whichever file it comes from.
class Two(i: Icon, j: Names, k: Jn) : Icon by i, Names by j, Jn by k
class Own(i: OwnI) : OwnI by i
interface OwnI { @Comp(1) fun f(@Comp(2) a: Int, b: Int = 3): Int; @Comp(3) val p: Int; @Deprecated("x") fun old(); @Throws(java.io.IOException::class) fun io(); @JvmSynthetic fun syn(); @Src fun src(); @Bin fun bin(@Bin a: Int, @Src b: Int); suspend fun sus(@Comp(4) c: Int): Int; @Comp(5) fun <T> g(t: T): T; @Comp(6) fun String.ext(): Int; @get:Comp(7) val String.ep: Int; @Suppress("a") @SinceKotlin("1.0") fun sup(); }
@Retention(AnnotationRetention.SOURCE) annotation class Src
@Retention(AnnotationRetention.BINARY) annotation class Bin
fun show(c: Class<*>) {
    for (m in c.declaredMethods.sortedBy { it.toString() }) println("${m.name} ${m.annotations.toList()} ${m.parameters.map { it.annotations.toList() }} ${java.lang.reflect.Modifier.toString(m.modifiers)} ${m.isSynthetic} ${m.exceptionTypes.toList()}")
    for (m in c.declaredConstructors) println("$m ${m.annotations.toList()} ${m.parameterAnnotations.map { it.toList() }}")
}
fun main() { show(Two::class.java); show(Own::class.java) }
// FILE: lib/L.kt
package l
@Target(AnnotationTarget.PROPERTY_GETTER, AnnotationTarget.PROPERTY_SETTER, AnnotationTarget.FUNCTION, AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.PROPERTY)
annotation class Comp(val n: Int = 0)
interface Icon { @get:Comp val painter: Int }
interface Names { @Comp(5) fun name(@Comp(6) s: String): String; @get:Comp(7) @set:Comp(8) @Comp(9) var label: String; @setparam:Comp(3) var sp: Int; @Deprecated("no") fun dep() }
// FILE: lib/Jn.java
package l;
public interface Jn { @Comp(n = 4) int jm(@Comp(n = 5) String s); @Deprecated void jd(); void th() throws java.io.IOException; }
