// The number in -(128) is no Byte, but its negation is.
annotation class Limits(val low: Byte, val short: Short)
@Limits(-(128), -(32768)) class Limited
const val LOW: Byte = -(128)
fun text(x: Byte) = "$x"
fun main() {
    val b: Byte = -(128)
    val s: Short = -(32768)
    val n: Byte? = -(128)
    println("$b $s $n $LOW " + (b == n))
    println(text(-(128)) + " " + text(-(-127)) + " " + text(+(127)) + " " + text(-(1)))
    val limits = Limited::class.java.getAnnotation(Limits::class.java)
    println("${limits.low} ${limits.short}")
    println(listOf<Any>(b, s).map { it.javaClass.simpleName })
}
