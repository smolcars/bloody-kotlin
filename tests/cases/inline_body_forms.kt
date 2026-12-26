import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

sealed interface Shape
class Circle(val radius: Int) : Shape
data class Square(val side: Int, val name: String) : Shape
object Nothingness : Shape

class Stored<T>(var value: T) : ReadWriteProperty<Any?, T> {
    override fun getValue(thisRef: Any?, property: KProperty<*>) = value
    override fun setValue(thisRef: Any?, property: KProperty<*>, value: T) { this.value = value }
}

open class Drawing(protected val hidden: Int = 1) {
    var count = 0
    val sizes = mutableMapOf("a" to 1)

    // Every form of statement and expression in one public inline
    // function: a when's conditions without an expression among them.
    inline fun <reified T : Shape> draw(shape: Shape?, vararg extra: Any?, block: (Int) -> Unit = {}): String {
        val kind = when (shape) {
            null -> "null"
            is Circle -> "circle ${shape.radius}"
            is Square if shape.side > 5 -> "big"
            !is Nothingness -> "other"
            else -> "nothing"
        }
        val number = when { shape is T -> 1; count in 1..3 || count > 100 -> 2; else -> 3 }
        when (number) { 1, 2 -> count++; in 3..4 -> ++count; !in 5..6 -> Unit }
        var stored by Stored(number)
        stored += 2
        sizes["a"] = (sizes["a"] ?: 0) + 1
        sizes["b"] = sizes.getValue("a").also { count += it }
        val (side, name) = shape as? Square ?: Square(0, "none")
        var total = 0
        loop@ for ((index, item) in extra.withIndex()) {
            if (item == null) continue@loop
            total += index
        }
        for (i in 3 downTo 1) { block(i); total -= -i }
        do { total--; if (total < 0) break } while (total > 10)
        while (total > 5) total -= 1
        val text = try { extra[0]!!.toString() } catch (e: Exception) { "caught" } finally { count += 1 }
        val made = object : Drawing(3) { fun own() = hidden + count }
        val lambda = { x: Int -> x + total }
        val function = fun(x: Int): Int { return lambda(x) * 2 }
        val reference = String::length
        val bound = text::length
        return if (kind == "none") return "never" else listOf(kind, T::class.java.simpleName, number, stored, side, name,
            total, text, made.own(), function(1), reference(kind), bound.get(), count, arrayOf(*extra).size,
            -total, !text.isEmpty(), 1 shl 2, "a" in sizes, shape === null).joinToString()
    }
}

fun main() {
    println(Drawing().draw<Circle>(Circle(2), "x", null, 3) { print("$it ") })
    println(Drawing().draw<Square>(Square(7, "seven")))
    println(Drawing().draw<Circle>(Square(1, "one"), null))
    println(Drawing().draw<Shape>(null).replace(Regex("@.*"), ""))
}
