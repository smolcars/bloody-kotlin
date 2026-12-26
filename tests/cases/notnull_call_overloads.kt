interface Part
open class Wheel(val name: String) : Part, Comparable<Wheel> {
    override fun compareTo(other: Wheel) = name.compareTo(other.name)
    override fun toString() = name
}

class Box(val value: Any?)

// Only the parameter a call is an argument for says what T is.
@Suppress("UNCHECKED_CAST")
inline fun <reified T : Part> Box.read(): T? {
    println("read ${T::class.simpleName}")
    return value as T?
}

@Suppress("UNCHECKED_CAST")
inline fun <reified T> Box.any(): T {
    println("any ${T::class.simpleName}")
    return value as T
}

class Car(val wheel: Wheel) {
    constructor(name: String) : this(Wheel(name)) {
        println("by name")
    }
}

class Bike(val wheel: Wheel) {
    constructor(part: Part) : this(Wheel("a $part")) {
        println("by part")
    }
}

fun use(wheel: Wheel) = println("wheel $wheel")
fun use(text: String) = println("text $text")

fun main() {
    val box = Box(Wheel("w"))
    println(Car(requireNotNull(box.read())).wheel)
    println(Bike(requireNotNull(box.read())).wheel)
    println(Car(requireNotNull(box.read()) { "none" }).wheel)
    use(checkNotNull(box.read()))
    use(requireNotNull(requireNotNull(box.read())))
    println(maxOf(requireNotNull(box.read()), Wheel("v")))
    val wheel: Wheel = requireNotNull(box.any())
    println(wheel)
    println(listOf(requireNotNull(box.read<Wheel>())))
    try {
        use(requireNotNull(Box(null).read()))
    } catch (e: IllegalArgumentException) {
        println(e.message)
    }
}
