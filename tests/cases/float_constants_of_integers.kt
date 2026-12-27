// An integer constant becomes a Float in one step. Through a Double it would
// be rounded twice: 1152921573326323713 is just over the middle of two Floats.
// FILE: Main.kt
annotation class Sizes(val java: Float, val kotlin: Float)

@Sizes(J.ASSIGNED, 1f * 1152921573326323713L)
class Annotated

const val CONVERTED = 1152921573326323713L.toFloat()
const val SUM = 1152921573326323713L + 0f
const val DIFFERENCE = 0f - 1152921573326323713L
const val PRODUCT = 1152921573326323713L.times(1f)
const val QUOTIENT = 1152921573326323713L / 3f
const val REST = 1152921573326323713L % 5f
const val DOUBLE = 1152921573326323713L + 0.0
const val LESS = 2147483646 < 2147483647f
const val MORE = 16777217L > 16777216f
const val COMPARED = 16777217.compareTo(16777216f)
const val COMPARED_LONG = 16777216f.compareTo(16777217L)
const val COMPARED_DOUBLE = 16777217.compareTo(16777216.0)

fun less(i: Int, f: Float) = i < f

fun main() {
    println(listOf(J.ASSIGNED, J.CAST, J.SUM, J.CHOSEN, J.NEGATIVE, J.INT))
    println(listOf(J.DOUBLE, J.THROUGH_FLOAT, J.EQUAL, J.LESS))
    println(listOf(CONVERTED, SUM, DIFFERENCE, PRODUCT, QUOTIENT, REST, DOUBLE))
    println(listOf(LESS, MORE, COMPARED, COMPARED_LONG, COMPARED_DOUBLE))
    println(if (16777217 > 16777216f) "more" else "not more")
    println(less(2147483646, 2147483647f))
    val sizes = Annotated::class.java.getAnnotation(Sizes::class.java)
    println(listOf(sizes.java, sizes.kotlin))
}
// FILE: J.java
public class J {
    public static final float ASSIGNED = 1152921573326323713L, CAST = (float) 1152921573326323713L;
    public static final float SUM = 1152921573326323713L + 0f, CHOSEN = true ? 1152921573326323713L : 0f;
    public static final float NEGATIVE = -1152921573326323713L, INT = 16777217;
    public static final double DOUBLE = 1152921573326323713L, THROUGH_FLOAT = (float) 1152921573326323713L;
    public static final boolean EQUAL = 1152921573326323713L == 1.15292157E18f, LESS = -1152921573326323713L < -1.15292157E18f;
}
