// CASE: over_library_class
// FILE: lib/Elements.kt
package lib

abstract class Elements<E> : MutableCollection<E>

// FILE: Main.kt
abstract class Unsigned : lib.Elements<UInt>()

class Numbers : Unsigned() {
    private val values = mutableListOf(7u, 7u)
    override val size get() = values.size
    override fun isEmpty() = values.isEmpty()
    override fun iterator() = values.iterator()
    override fun contains(element: UInt) = values.contains(element)
    override fun containsAll(elements: Collection<UInt>) = values.containsAll(elements)
    override fun add(element: UInt) = values.add(element)
    override fun addAll(elements: Collection<UInt>) = values.addAll(elements)
    override fun clear() = values.clear()
    override fun removeAll(elements: Collection<UInt>) = values.removeAll(elements)
    override fun retainAll(elements: Collection<UInt>) = values.retainAll(elements)
    override fun remove(element: UInt): Boolean {
        println("remove $element")
        return values.remove(element)
    }
}

@Suppress("UNCHECKED_CAST")
fun main() {
    val numbers: MutableCollection<UInt> = Numbers()
    println(numbers.remove(7u))
    println(numbers.remove(8u))
    println(numbers.toList())
    // Neither of these gets to the override.
    val any = numbers as MutableCollection<Any?>
    println(any.remove(null))
    println(any.remove(7))
    println(any.remove("7"))
    println(numbers.toList())
}

// CASE: both_classes_in_library
// FILE: lib/Elements.kt
package lib

abstract class Elements<E> : MutableCollection<E>
abstract class Unsigned : Elements<UInt>()

// FILE: Main.kt
class Numbers : lib.Unsigned() {
    private val values = mutableListOf(7u, 7u)
    override val size get() = values.size
    override fun isEmpty() = values.isEmpty()
    override fun iterator() = values.iterator()
    override fun contains(element: UInt) = values.contains(element)
    override fun containsAll(elements: Collection<UInt>) = values.containsAll(elements)
    override fun add(element: UInt) = values.add(element)
    override fun addAll(elements: Collection<UInt>) = values.addAll(elements)
    override fun clear() = values.clear()
    override fun removeAll(elements: Collection<UInt>) = values.removeAll(elements)
    override fun retainAll(elements: Collection<UInt>) = values.retainAll(elements)
    override fun remove(element: UInt): Boolean {
        println("remove $element")
        return values.remove(element)
    }
}

@Suppress("UNCHECKED_CAST")
fun main() {
    val numbers: MutableCollection<UInt> = Numbers()
    println(numbers.remove(7u))
    println(numbers.toList())
    val any = numbers as MutableCollection<Any?>
    println(any.remove(null))
    println(any.remove(7))
    println(numbers.toList())
}

// CASE: class_between
// FILE: lib/Elements.kt
package lib

abstract class Elements<E> : MutableCollection<E>

// FILE: Main.kt
abstract class Unsigned : lib.Elements<UInt>()
abstract class Between : Unsigned()

class Numbers(private val values: MutableCollection<UInt>) : Between(), MutableCollection<UInt> by values {
    override fun remove(element: UInt): Boolean {
        println("remove $element")
        return values.remove(element)
    }
}

fun main() {
    val numbers: MutableCollection<UInt> = Numbers(mutableListOf(7u, 7u))
    println(numbers.remove(7u))
    println(numbers.toList())
    // It has none that calls the superclass's.
    println(Between::class.java.declaredMethods.toList())
}

// CASE: default_beside_abstract_class
interface Kept : MutableCollection<String> {
    override fun remove(element: String): Boolean {
        println("keep $element")
        return false
    }
}

abstract class Names : MutableCollection<String>

class Fixed : Names(), Kept {
    override val size get() = 1
    override fun isEmpty() = false
    override fun iterator() = mutableListOf("a").iterator()
    override fun contains(element: String) = element == "a"
    override fun containsAll(elements: Collection<String>) = elements.all { it == "a" }
    override fun add(element: String) = false
    override fun addAll(elements: Collection<String>) = false
    override fun clear() {}
    override fun removeAll(elements: Collection<String>) = false
    override fun retainAll(elements: Collection<String>) = false
}

@Suppress("UNCHECKED_CAST")
fun main() {
    val names: MutableCollection<String> = Fixed()
    println(names.remove("a"))
    println((names as MutableCollection<Any?>).remove(1))
}
