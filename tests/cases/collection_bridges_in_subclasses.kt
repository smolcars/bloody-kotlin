// CASE: entry_and_collection
abstract class Entry : java.util.AbstractMap.SimpleEntry<String, String>("a", "b"), Collection<Int>

class One : Entry() {
    override val size get() = 1
    override fun isEmpty() = false
    override fun iterator() = listOf(1).iterator()
    override fun containsAll(elements: Collection<Int>) = listOf(1).containsAll(elements)
    override fun contains(element: Int): Boolean {
        println("contains $element")
        return element == 1
    }
}

fun main() {
    val numbers: Collection<Int> = One()
    println(numbers.contains(1))
    println(numbers.contains(2))
}

// CASE: bounded_map
open class Names<K : CharSequence, V> : HashMap<K, V>()
class Counts : Names<String, Int>()

fun main() {
    Caller.run(Counts())
}

// FILE: Caller.java
public class Caller {
    public static void run(Counts counts) {
        counts.put("a", 7);
        // Call the bridges returning Integer even when get(String) and remove(String) exist.
        Object key = "a";
        System.out.println(counts.get(key));
        System.out.println(counts.remove(key));
        System.out.println(counts.isEmpty());
    }
}

// CASE: delegated_map
open class Delegated<K, V> : MutableMap<K, V> by hashMapOf()

class Retained : Delegated<Int, String>() {
    fun remove(key: Int, value: String): Boolean {
        println("remove $key $value")
        return false
    }
}

fun main() {
    val map: MutableMap<Int, String> = Retained()
    map[1] = "keep"
    println(map.remove(1, "keep"))
    println(map[1])
}

// CASE: unsigned_collection
// FILE: base/Elements.kt
package base

abstract class Elements<E> : MutableCollection<E>

// FILE: lib/Unsigned.kt
package lib

abstract class Unsigned : base.Elements<UInt>()

// FILE: Main.kt
// A kotlinc consumer unboxes the argument, so the library bridge must reject null first.
class Numbers(private val values: MutableCollection<UInt>) :
    lib.Unsigned(), MutableCollection<UInt> by values {
    override fun remove(element: UInt): Boolean {
        println("remove $element")
        return values.remove(element)
    }
}

@Suppress("UNCHECKED_CAST")
fun main() {
    val numbers = Numbers(mutableListOf(7u)) as MutableCollection<Any?>
    println(numbers.remove(null))
    println(numbers.single())
}
