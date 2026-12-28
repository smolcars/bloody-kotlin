// The getter returns the property's type, also that of a file, and other files call it so.
// FILE: Properties.kt
package p

interface Items { val size: Int }
class MutableItems : Items { override var size = 1 }

val items: Items
    field = MutableItems()
val total: Number
    field = 4

fun grow() { items.size += total }

// The getter returns the box, although its descriptor is that of the field.
@JvmInline value class Held(val value: Any)
@JvmInline value class Wrapped(val value: Items) : Items by value
val top: Any
    field = Held("s")
val wrapped: Items
    field = Wrapped(items)
class Holder {
    val member: Any
        field = Held("s")
    fun own() = member
}

// FILE: Main.kt
import p.*

fun main() {
    grow()
    println(items.size + total.toInt())
    println(::items.get() === items)
    println("$top ${top is Held} ${Holder().member} ${Holder().member is Held} ${Holder().own()} ${wrapped is Wrapped} ${wrapped.size}")
    for (m in Class.forName("p.PropertiesKt").declaredMethods.map { it.toString() }.sorted()) println(m)
}
