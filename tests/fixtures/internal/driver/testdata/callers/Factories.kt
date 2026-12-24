package factory

object Styles {
    interface Value { val text: String }
    fun Value(label: String, weight: Float): Value = object : Value {
        override val text = label + weight
    }
}
@JvmInline value class Shade(val value: ULong)
fun Shade(code: Int) = Shade(code.toULong())
