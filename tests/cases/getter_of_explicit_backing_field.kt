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

// FILE: Main.kt
import p.grow
import p.items
import p.total

fun main() {
    grow()
    println(items.size + total.toInt())
    println(::items.get() === items)
    for (m in Class.forName("p.PropertiesKt").declaredMethods.map { it.toString() }.sorted()) println(m)
}
