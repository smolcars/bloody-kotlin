// The forms that annotation arguments are written in, as the program sees them when it runs.
import kotlin.reflect.KClass
import l.*
import l.Color.GREEN

annotation class Inner(val s: String, val n: Int = 1)
annotation class All(
    val s: String = "", val n: Int = 0, val l: Long = 0, val c: Char = 'x', val d: Double = 0.0, val f: Float = 0f, val b: Boolean = false,
    val u: UInt = 0u, val k: KClass<*> = Any::class, val color: Color = Color.RED, val inner: Inner = Inner(""),
    val ns: IntArray = [], val ss: Array<String> = [], val ks: Array<KClass<*>> = [], val inners: Array<Inner> = [], val colors: Array<Color> = [],
)
annotation class Many(vararg val s: String)
class Generic<T> { class Nested }
const val TWO = 2
const val `odd name` = "odd"

@All("a$TWO${TWO + 1}\n\"\u0041$`odd name`", -TWO, 5_000_000_000, '\'', 1.5e3, .5f, !(TWO > 3) && true, 0xFFu, Generic.Nested::class, GREEN, Inner("i" + NAME, TWO * (3 + 1)))
class Positional
@All(n = (0b11 shl 2) or 1, s = """raw "$NAME" ${"$"}""", k = Array<String>::class, color = l.Color.GREEN, inner = Inner(n = 7, s = "named"))
class Named
@All(ns = [1, -2, TWO], ss = ["a", "b" + "c"], ks = [Int::class, Generic::class, l.Color::class], inners = [Inner("x"), Inner(s = "y", n = 2)], colors = [Color.RED, GREEN])
class Arrays
@All(ns = intArrayOf(1, *intArrayOf(2, 3)), ss = arrayOf("a", *["b"]), ks = arrayOf<KClass<*>>(String::class), inners = arrayOf(Inner("z")))
class Calls
@Many("a", *["b", NAME], *arrayOf("c")) class Spread
@FromJava(value = ["v"], type = Generic::class, nested = FromJava.Part(3), parts = [FromJava.Part(4), FromJava.Part(TWO)]) class Java
@FromJava("v", "w") class JavaVararg

fun main() {
    for (c in listOf(Positional::class, Named::class, Arrays::class, Calls::class, Spread::class, Java::class, JavaVararg::class))
        println(c.java.annotations.filter { it !is Metadata }.map(::text))
}

// An annotation's toString() has no fixed order.
fun text(x: Any?): String = when (x) {
    is Annotation -> "@${x.annotationClass.java.name}" + x.annotationClass.java.declaredMethods.sortedBy { it.name }.map { "${it.name}=${text(it(x))}" }
    is Array<*> -> x.map(::text).toString()
    is IntArray -> x.toList().toString()
    else -> x.toString()
}
// FILE: lib/l/Lib.kt
package l
enum class Color { RED, GREEN }
const val NAME = "name"
// FILE: lib/l/FromJava.java
package l;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
public @interface FromJava {
    String[] value() default {};
    Class<?> type() default Object.class;
    Part nested() default @Part(1);
    Part[] parts() default {};
    @Retention(RetentionPolicy.RUNTIME) @interface Part { int value(); }
}
