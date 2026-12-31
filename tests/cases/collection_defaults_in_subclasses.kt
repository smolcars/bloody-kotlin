// CASE: default_over_library_class
// FILE: lib/Kept.kt
package lib

interface Kept<E> : MutableCollection<E> {
    override fun remove(element: E): Boolean {
        println("keep $element")
        return false
    }
}

abstract class Elements<E> : Kept<E>
abstract class Unsigned : Elements<UInt>()

// FILE: Main.kt
abstract class Between : lib.Elements<UInt>()

class InLibrary : lib.Unsigned() {
    private val values = mutableListOf<UInt>(7u)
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
}

class InProgram : Between() {
    private val values = mutableListOf<UInt>(7u)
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
}

fun main() {
    for (numbers in listOf<MutableCollection<UInt>>(InLibrary(), InProgram())) {
        println(numbers.remove(7u))
        println(numbers.toList())
    }
}

// CASE: default_of_contains
interface Full<E> : Collection<E> {
    override fun contains(element: E): Boolean {
        println("has $element")
        return true
    }
}

abstract class Elements<E> : Full<E>

class Names : Elements<String>() {
    override val size get() = 1
    override fun isEmpty() = false
    override fun iterator() = listOf("a").iterator()
    override fun containsAll(elements: Collection<String>) = true
}

fun main() {
    val names: Collection<String> = Names()
    println(names.contains("b"))
}

// CASE: null_below_default
interface Kept<E> : MutableCollection<E> {
    override fun remove(element: E) = false
}

abstract class Elements<E> : Kept<E>
abstract class Ints : Elements<Int>()

class Numbers : Ints(), MutableCollection<Int> by mutableListOf(7) {
    override fun remove(element: Int) = false
}

@Suppress("UNCHECKED_CAST")
fun main() {
    println((Numbers() as MutableCollection<Any?>).remove(null))
}

// CASE: overload_beside_default
interface Kept<E> : MutableCollection<E> {
    override fun remove(element: E): Boolean {
        println("keep $element")
        return false
    }
}

abstract class Elements<E> : Kept<E>
abstract class Ints : Elements<Int?>()

class Numbers : Ints() {
    // It isn't an override.
    fun remove(element: Int): Boolean {
        println("overload $element")
        return true
    }

    private val values = mutableListOf<Int?>(7)
    override val size get() = values.size
    override fun isEmpty() = values.isEmpty()
    override fun iterator() = values.iterator()
    override fun contains(element: Int?) = values.contains(element)
    override fun containsAll(elements: Collection<Int?>) = values.containsAll(elements)
    override fun add(element: Int?) = values.add(element)
    override fun addAll(elements: Collection<Int?>) = values.addAll(elements)
    override fun clear() = values.clear()
    override fun removeAll(elements: Collection<Int?>) = values.removeAll(elements)
    override fun retainAll(elements: Collection<Int?>) = values.retainAll(elements)
}

fun main() {
    val numbers: MutableCollection<Int?> = Numbers()
    println(numbers.remove(7))
    println(numbers.remove(null))
}

// CASE: default_overload
// FILE: lib/Elements.kt
package lib

interface ByName {
    fun remove(element: String) = false
    fun contains(element: String) = false
}

abstract class Elements<E> : MutableCollection<E>, ByName
abstract class Unsigned : Elements<UInt>()

// FILE: Main.kt
abstract class Between : lib.Elements<UInt>()

class InLibrary : lib.Unsigned() {
    private val values = mutableListOf<UInt>(7u)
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

class InProgram : Between() {
    private val values = mutableListOf<UInt>(7u)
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

fun main() {
    for (numbers in listOf<MutableCollection<UInt>>(InLibrary(), InProgram())) {
        println(numbers.remove(7u))
        println(numbers.contains(7u))
    }
}

// CASE: default_made_abstract
// FILE: lib/Kept.kt
package lib

interface Kept<E> : MutableCollection<E> {
    override fun remove(element: E): Boolean {
        println("keep $element")
        return false
    }
}

interface Changed<E> : Kept<E> {
    abstract override fun remove(element: E): Boolean
}

abstract class Elements<E> : Changed<E>

// FILE: Main.kt
abstract class Unsigned : lib.Elements<UInt>()

class Numbers : Unsigned() {
    private val values = mutableListOf<UInt>(7u)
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

fun main() {
    val numbers: MutableCollection<UInt> = Numbers()
    println(numbers.remove(7u))
    println(numbers.toList())
}

// CASE: default_made_abstract_by_class
// FILE: lib/Kept.kt
package lib

interface Kept<E> : MutableCollection<E> {
    override fun remove(element: E): Boolean {
        println("keep $element")
        return false
    }
}

// FILE: Main.kt
abstract class Elements<E> : lib.Kept<E> {
    abstract override fun remove(element: E): Boolean
}

abstract class Unsigned : Elements<UInt>()

class Numbers : Unsigned() {
    private val values = mutableListOf<UInt>(7u)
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

fun main() {
    val numbers: MutableCollection<UInt> = Numbers()
    println(numbers.remove(7u))
    println(numbers.toList())
}

// CASE: default_below_open_class
interface Full<E> : List<E> {
    override fun contains(element: E): Boolean {
        println("has $element")
        return true
    }

    override fun indexOf(element: E): Int {
        println("index of $element")
        return 3
    }
}

open class Elements<E>(private val values: List<E>) : Full<E> {
    override val size get() = values.size
    override fun isEmpty() = values.isEmpty()
    override fun iterator() = values.iterator()
    override fun containsAll(elements: Collection<E>) = values.containsAll(elements)
    override fun get(index: Int) = values[index]
    override fun lastIndexOf(element: E) = values.lastIndexOf(element)
    override fun listIterator() = values.listIterator()
    override fun listIterator(index: Int) = values.listIterator(index)
    override fun subList(fromIndex: Int, toIndex: Int) = values.subList(fromIndex, toIndex)
}

class Names : Elements<String>(listOf("a"))

fun main() {
    val names: List<String> = Names()
    println(names.contains("b"))
    println(names.indexOf("b"))
}

// CASE: default_of_map
interface Kept<K, V> : MutableMap<K, V> {
    override fun containsKey(key: K): Boolean {
        println("has $key")
        return true
    }

    override fun get(key: K): V? {
        println("get $key")
        return null
    }

    override fun remove(key: K): V? {
        println("keep $key")
        return null
    }
}

open class Entries<K, V>(private val map: MutableMap<K, V>) : Kept<K, V> {
    override val size get() = map.size
    override val entries get() = map.entries
    override val keys get() = map.keys
    override val values get() = map.values
    override fun isEmpty() = map.isEmpty()
    override fun containsValue(value: V) = map.containsValue(value)
    override fun put(key: K, value: V) = map.put(key, value)
    override fun putAll(from: Map<out K, V>) = map.putAll(from)
    override fun clear() = map.clear()
}

class Ages : Entries<String, Int>(mutableMapOf("a" to 1))

fun main() {
    val ages: MutableMap<String, Int> = Ages()
    println(ages.containsKey("b"))
    println(ages["a"])
    println(ages.remove("a"))
}

// CASE: default_of_java
// FILE: Full.java
import java.util.Collection;

public interface Full<E> extends Collection<E> {
    @Override
    default boolean contains(Object element) {
        System.out.println("has " + element);
        return true;
    }
}

// FILE: Main.kt
abstract class Elements<E> : Full<E>

class Names : Elements<String>() {
    private val values = mutableListOf("a")
    override val size get() = values.size
    override fun isEmpty() = values.isEmpty()
    override fun iterator() = values.iterator()
    override fun containsAll(elements: Collection<String>) = values.containsAll(elements)
    override fun add(element: String) = values.add(element)
    override fun addAll(elements: Collection<String>) = values.addAll(elements)
    override fun clear() = values.clear()
    override fun remove(element: String) = values.remove(element)
    override fun removeAll(elements: Collection<String>) = values.removeAll(elements)
    override fun retainAll(elements: Collection<String>) = values.retainAll(elements)
}

fun main() {
    val names: MutableCollection<String> = Names()
    println(names.contains("b"))
}

// CASE: default_below_bridge
// FILE: lib/Full.kt
package lib

interface Full<E> : Collection<E> {
    override fun contains(element: E): Boolean {
        println("has $element")
        return true
    }
}

abstract class Elements<E> : Collection<E>
abstract class Names : Elements<String>()
abstract class Numbers : Elements<Int>()

// FILE: Main.kt
open class Letters : lib.Names(), lib.Full<String> {
    override val size get() = 1
    override fun isEmpty() = false
    override fun iterator() = listOf("a").iterator()
    override fun containsAll(elements: Collection<String>) = true
}

class Vowels : Letters() {
    override fun contains(element: String): Boolean {
        println("is $element a vowel")
        return element == "a"
    }
}

class Digits : lib.Numbers(), lib.Full<Int> {
    override val size get() = 1
    override fun isEmpty() = false
    override fun iterator() = listOf(1).iterator()
    override fun containsAll(elements: Collection<Int>) = true
}

@Suppress("UNCHECKED_CAST")
fun main() {
    for (letters in listOf<Collection<String>>(Letters(), Vowels())) {
        println(letters.contains("b"))
        println((letters as Collection<Any?>).contains(null))
        println((letters as Collection<Any?>).contains(1))
    }
    val digits: Collection<Int> = Digits()
    println(digits.contains(2))
    println((digits as Collection<Any?>).contains(null))
    println((digits as Collection<Any?>).contains("b"))
}

// CASE: unsigned_contains_default_below_bridge
// FILE: lib/Full.kt
package lib

interface Full<E> : Collection<E> {
    override fun contains(element: E): Boolean {
        println("has $element")
        return true
    }
}

abstract class Elements<E> : Collection<E>
abstract class Unsigned : Elements<UInt>()

// FILE: Main.kt
class Numbers : lib.Unsigned(), lib.Full<UInt> {
    override val size get() = 1
    override fun isEmpty() = false
    override fun iterator() = listOf(7u).iterator()
    override fun containsAll(elements: Collection<UInt>) = true
}

@Suppress("UNCHECKED_CAST")
fun main() {
    val numbers: Collection<UInt> = Numbers()
    println(numbers.contains(7u))
    println((numbers as Collection<Any?>).contains(null))
    println((numbers as Collection<Any?>).contains(7))
}

// CASE: unsigned_remove_default_wrong_arguments
// FILE: lib/Kept.kt
package lib

interface Kept<E> : MutableCollection<E> {
    override fun remove(element: E): Boolean {
        println("keep $element")
        return false
    }
}

abstract class Elements<E> : MutableCollection<E>
abstract class Unsigned : Elements<UInt>()

// FILE: Main.kt
class Numbers : lib.Unsigned(), lib.Kept<UInt> {
    private val values = mutableListOf(7u)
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
}

// `remove(7u)` still throws, see #631.
@Suppress("UNCHECKED_CAST")
fun main() {
    val numbers: MutableCollection<UInt> = Numbers()
    println((numbers as MutableCollection<Any?>).remove(null))
    println((numbers as MutableCollection<Any?>).remove(7))
    println(numbers.contains(7u))
    println(numbers.size)
}
