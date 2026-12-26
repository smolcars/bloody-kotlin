// The value of a property with a context parameter, invoked: its getter
// takes the context argument there too, as where it is only read.
// FILE: Main.kt
class Scale(val by: Int)
class Box(val size: Int)
class Times { operator fun invoke(n: Int) = "times $n" }

context(s: Scale) val twice: (Int) -> Int get() = { it * s.by }
context(s: Scale) val Box.scaled: () -> Int get() = { size * s.by }
context(s: Scale) val Box.plus: (Int) -> Int get() = { size * s.by + it }
context(s: Scale) val Box.named: String.(Int) -> String get() = { this + size * s.by + it }
context(s: Scale) val Box.maybe: (() -> Int)? get() = { size - s.by }
context(s: Scale) val Box.times: Times get() = Times()
context(s: Scale) val <T> List<T>.pick: (Int) -> T get() = { this[it / s.by] }

class Shop(val name: String) {
    context(s: Scale) val label: () -> String get() = { name + s.by }
    context(s: Scale) val price: (Int) -> Int get() = { it * s.by }
    context(s: Scale) val Box.price: () -> Int get() = { size + s.by }

    context(s: Scale) fun all(box: Box) = listOf(label(), this.label(), price(2), box.price(), with(box) { price() })
}

// Two of a name, by the arguments of the call.
val Box.show: (Int) -> String get() = { "int $it" }
context(s: Scale) val Box.show: (String) -> String @JvmName("showString") get() = { "string $it" }

fun main() {
    val box = Box(10)
    val shop = Shop("shop")
    context(Scale(3)) {
        println(twice(4))
        println(listOf(box.scaled(), box.plus(1), box.times(2), box.maybe?.invoke(), (box.scaled)(), box.scaled.invoke()))
        println(with(box) { listOf(scaled(), plus(1), "x".named(5)) } + box.named("y", 6))
        println(listOf("a", "b").pick(3))
        println(listOf(shop.label(), shop.price(2), with(shop) { label() + price(5) }))
        println(shop.all(box))
        val some: Shop? = shop
        println(some?.label())
        println(box.show(1) + ", " + box.show("s"))
    }
}
