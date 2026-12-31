// CASE: in_program
abstract class Mid : AbstractMutableCollection<UInt>()

class Numbers : Mid() {
    val values = mutableListOf<UInt>(7u)
    override val size get() = values.size
    override fun add(element: UInt) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: UInt): Boolean {
        println("remove $element")
        return false
    }
}

@Suppress("UNCHECKED_CAST")
fun main() {
    val direct = Numbers()
    println(direct.remove(7u))
    println(direct.values)
    val numbers: MutableCollection<UInt> = Numbers()
    println(numbers.remove(7u))
    println(numbers.toList())
    // Neither of these gets to the override.
    val any = numbers as MutableCollection<Any?>
    println(any.remove(7))
    println(any.remove("7"))
    println(any.toList())
}

// CASE: below_library_class
// FILE: lib/Mid.kt
package lib

abstract class Mid : AbstractMutableCollection<UInt>()

// FILE: Main.kt
class Numbers : lib.Mid() {
    val values = mutableListOf<UInt>(7u, 8u)
    override val size get() = values.size
    override fun add(element: UInt) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: UInt): Boolean {
        println("remove $element")
        return values.remove(element)
    }
}

@Suppress("UNCHECKED_CAST")
fun main() {
    val direct = Numbers()
    println(direct.remove(7u))
    println(direct.values)
    val numbers: MutableCollection<UInt> = Numbers()
    println(numbers.remove(7u))
    println(numbers.toList())
    // Neither of these gets to the override.
    val any = numbers as MutableCollection<Any?>
    println(any.remove(7))
    println(any.remove("7"))
    println(any.toList())
}

// CASE: called_from_another_module
// A direct call of an override that kotlinc compiled passes an int for the box, see #631.
// KNOWN BUG: jetbrains then ours: VerifyError
// FILE: lib/Numbers.kt
package lib

abstract class Mid : AbstractMutableCollection<UInt>()

class Numbers : Mid() {
    val values = mutableListOf<UInt>(7u)
    override val size get() = values.size
    override fun add(element: UInt) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: UInt): Boolean {
        println("remove $element")
        return false
    }
}

fun removeFrom(numbers: MutableCollection<UInt>) = numbers.remove(7u)

// FILE: Main.kt
import lib.Numbers

@Suppress("UNCHECKED_CAST")
fun main() {
    val direct = Numbers()
    println(direct.remove(7u))
    println(direct.values)
    val numbers: MutableCollection<UInt> = Numbers()
    println(numbers.remove(7u))
    println(lib.removeFrom(numbers))
    println(numbers.toList())
    // Neither of these gets to the override.
    val any = numbers as MutableCollection<Any?>
    println(any.remove(7))
    println(any.remove("7"))
    println(any.toList())
}

// CASE: other_elements
@JvmInline
value class Id(val number: Int)

@JvmInline
value class Name(val text: String)

abstract class IntMid : AbstractMutableCollection<Int>()
abstract class IdMid : AbstractMutableCollection<Id>()
abstract class NameMid : AbstractMutableCollection<Name>()
abstract class StringMid : AbstractMutableCollection<String>()
abstract class NullableMid : AbstractMutableCollection<Int?>()

class Ints : IntMid() {
    val values = mutableListOf<Int>(7)
    override val size get() = values.size
    override fun add(element: Int) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: Int): Boolean {
        println("remove $element")
        return false
    }
}

class Ids : IdMid() {
    val values = mutableListOf<Id>(Id(7))
    override val size get() = values.size
    override fun add(element: Id) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: Id): Boolean {
        println("remove $element")
        return false
    }
}

class Names : NameMid() {
    val values = mutableListOf<Name>(Name("a"))
    override val size get() = values.size
    override fun add(element: Name) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: Name): Boolean {
        println("remove $element")
        return false
    }
}

class Strings : StringMid() {
    val values = mutableListOf<String>("a")
    override val size get() = values.size
    override fun add(element: String) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: String): Boolean {
        println("remove $element")
        return false
    }
}

class Nullables : NullableMid() {
    val values = mutableListOf<Int?>(7, null)
    override val size get() = values.size
    override fun add(element: Int?) = values.add(element)
    override fun iterator() = values.iterator()

    // It isn't an override.
    fun remove(element: Int): Boolean {
        println("overload $element")
        return false
    }
}

fun <E> removeFrom(elements: MutableCollection<E>, element: E) {
    println(elements.remove(element))
    println(elements.toList())
}

@Suppress("UNCHECKED_CAST")
fun main() {
    removeFrom(Ints(), 7)
    removeFrom(Ids(), Id(7))
    removeFrom(Names(), Name("a"))
    removeFrom(Strings(), "a")
    removeFrom(Nullables(), 7)
    removeFrom(Nullables(), null)
    for (elements in listOf(Ints(), Ids(), Names(), Strings())) removeFrom(elements as MutableCollection<Any?>, 7L)
}

// CASE: without_override
// FILE: lib/Mid.kt
package lib

abstract class Mid : AbstractMutableCollection<UInt>()

// FILE: Main.kt
class Numbers : lib.Mid() {
    val values = mutableListOf<UInt>(7u, 8u)
    override val size get() = values.size
    override fun add(element: UInt) = values.add(element)
    override fun iterator() = values.iterator()

    // It takes an int, too.
    fun UInt.remove(): Boolean {
        println("extension $this")
        return false
    }
}

@Suppress("UNCHECKED_CAST")
fun main() {
    val direct = Numbers()
    println(direct.remove(7u))
    println(direct.values)
    val numbers: MutableCollection<UInt> = Numbers()
    println(numbers.remove(7u))
    println(numbers.toList())
    // Neither of these gets to the override.
    val any = numbers as MutableCollection<Any?>
    println(any.remove(7))
    println(any.remove("7"))
    println(any.toList())
}

// CASE: context_beside_member
abstract class Mid : AbstractMutableCollection<UInt>()

class Numbers : Mid() {
    val values = mutableListOf<UInt>(7u, 8u)
    override val size get() = values.size
    override fun add(element: UInt) = values.add(element)
    override fun iterator() = values.iterator()

    context(element: UInt)
    fun remove(): Boolean {
        println("context $element")
        return false
    }
}

@Suppress("UNCHECKED_CAST")
fun main() {
    val direct = Numbers()
    println(direct.remove(7u))
    println(direct.values)
    val numbers: MutableCollection<UInt> = Numbers()
    println(numbers.remove(7u))
    println(numbers.toList())
    // Neither of these gets to the override.
    val any = numbers as MutableCollection<Any?>
    println(any.remove(7))
    println(any.remove("7"))
    println(any.toList())
}

// CASE: null_below_library_class
// FILE: lib/Mid.kt
package lib

abstract class Mid : AbstractMutableCollection<UInt>()

// FILE: Main.kt
class Numbers : lib.Mid() {
    val values = mutableListOf<UInt>(7u, 8u)
    override val size get() = values.size
    override fun add(element: UInt) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: UInt) = false
}

@Suppress("UNCHECKED_CAST")
fun main() {
    val numbers: MutableCollection<UInt> = Numbers()
    println((numbers as MutableCollection<Any?>).remove(null))
    println(numbers.remove(7u))
    println(numbers.toList())
}

// CASE: overridden_twice
// FILE: lib/Real.kt
package lib

abstract class Mid : AbstractMutableList<UInt>()

open class Real : Mid() {
    val values = mutableListOf(7u)
    override val size get() = values.size
    override fun get(index: Int) = values[index]
    override fun set(index: Int, element: UInt) = values.set(index, element)
    override fun add(index: Int, element: UInt) = values.add(index, element)
    override fun removeAt(index: Int) = values.removeAt(index)
    override fun remove(element: UInt): Boolean {
        println("real $element")
        return false
    }
}

// FILE: Main.kt
class Numbers : lib.Real() {
    override fun remove(element: UInt): Boolean {
        println("remove $element")
        return false
    }
}

fun main() {
    for (numbers in listOf<MutableList<UInt>>(Numbers(), lib.Real())) {
        println(numbers.remove(7u))
        println(numbers)
        println(numbers.removeAt(0))
        println(numbers)
    }
}

// CASE: abstract_again
abstract class Mid : AbstractMutableCollection<UInt>()

abstract class Again : Mid() {
    abstract override fun remove(element: UInt): Boolean
}

class Numbers : Again() {
    val values = mutableListOf<UInt>(7u)
    override val size get() = values.size
    override fun add(element: UInt) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: UInt): Boolean {
        println("remove $element")
        return false
    }
}

fun main() {
    val numbers: MutableCollection<UInt> = Numbers()
    println(numbers.remove(7u))
    println(numbers.toList())
    val again: Again = Numbers()
    println(again.remove(7u))
    println(again.toList())
}

// CASE: below_java_classes
// Kotlin has another name for the `remove` of Java's `AbstractCollection<UInt>`. An override doesn't replace it, but that of an `Int` does.
abstract class UnsignedMid : java.util.AbstractCollection<UInt>()
abstract class IntMid : java.util.AbstractCollection<Int>()
open class UnsignedList : ArrayList<UInt>()

class Unsigned : UnsignedMid() {
    val values = mutableListOf<UInt>(7u)
    override val size get() = values.size
    override fun add(element: UInt) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: UInt): Boolean {
        println("remove $element")
        return false
    }
}

class Ints : IntMid() {
    val values = mutableListOf<Int>(7)
    override val size get() = values.size
    override fun add(element: Int) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: Int): Boolean {
        println("remove $element")
        return false
    }
}

class Listed : UnsignedList() {
    override fun remove(element: UInt): Boolean {
        println("remove $element")
        return false
    }
}

fun main() {
    val unsigned: MutableCollection<UInt> = Unsigned()
    println(unsigned.remove(7u))
    println(unsigned.toList())
    val ints: MutableCollection<Int> = Ints()
    println(ints.remove(7))
    println(ints.toList())
    val listed: MutableCollection<UInt> = Listed()
    listed.add(7u)
    println(listed.remove(7u))
    println(listed.toList())
}

// CASE: supertypes_in_order
// Kotlin takes the name of `remove` from the first supertype of the class that gets it.
abstract class JavaFirst : java.util.AbstractCollection<UInt>(), MutableCollection<UInt>
abstract class KotlinFirst : MutableCollection<UInt>, java.util.AbstractCollection<UInt>()
abstract class Below : MutableCollection<UInt>, JavaFirst()

class First : JavaFirst() {
    val values = mutableListOf(7u)
    override val size get() = values.size
    override fun add(element: UInt) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: UInt): Boolean {
        println("first $element")
        return false
    }
}

class Second : KotlinFirst() {
    val values = mutableListOf(7u)
    override val size get() = values.size
    override fun add(element: UInt) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: UInt): Boolean {
        println("second $element")
        return false
    }
}

class Third : Below() {
    val values = mutableListOf(7u)
    override val size get() = values.size
    override fun add(element: UInt) = values.add(element)
    override fun iterator() = values.iterator()
    override fun remove(element: UInt): Boolean {
        println("third $element")
        return false
    }
}

fun main() {
    for (numbers in listOf<MutableCollection<UInt>>(First(), Second(), Third())) {
        println(numbers.remove(7u))
        println(numbers.toList())
    }
}

// CASE: over_default_of_generic_interface
// FILE: lib/Kept.kt
package lib

interface Kept<E> : MutableCollection<E> {
    override fun remove(element: E): Boolean {
        println("keep $element")
        return false
    }
}

abstract class Elements<E> : Kept<E>

// FILE: Main.kt
abstract class Unsigned : lib.Elements<UInt>()
abstract class Ints : lib.Elements<Int>()

class Numbers : Unsigned(), MutableCollection<UInt> by mutableListOf(7u) {
    override fun remove(element: UInt): Boolean {
        println("remove $element")
        return true
    }
}

class Signed : Ints(), MutableCollection<Int> by mutableListOf(7) {
    override fun remove(element: Int): Boolean {
        println("remove $element")
        return true
    }
}

fun main() {
    val numbers: MutableCollection<UInt> = Numbers()
    println(numbers.remove(7u))
    println(numbers.toList())
    val signed: MutableCollection<Int> = Signed()
    println(signed.remove(7))
    println(signed.toList())
}

// CASE: below_java_class_with_element
// FILE: JavaNumbers.java
public class JavaNumbers extends java.util.ArrayList<kotlin.UInt> { }

// FILE: Main.kt
open class InterfaceFirst : MutableCollection<UInt>, JavaNumbers()
open class ClassFirst : JavaNumbers(), MutableCollection<UInt>
open class ClassAlone : JavaNumbers()

class First : InterfaceFirst() {
    override fun remove(element: UInt): Boolean { println("remove $element"); return false }
}
// Kotlin skips these two. Their superclasses take a `UInt!`.
class Second : ClassFirst() {
    override fun remove(element: UInt): Boolean { println("remove $element"); return false }
}
class Third : ClassAlone() {
    override fun remove(element: UInt): Boolean { println("remove $element"); return false }
}

fun main() {
    for (numbers in listOf<MutableCollection<UInt>>(First(), Second(), Third())) {
        numbers.add(7u)
        println(numbers.remove(7u))
        println(numbers.toList())
    }
}

// CASE: null_from_java_below_abstract_member
// FILE: Caller.java
public class Caller {
    static void remove(Mid numbers) {
        try { System.out.println(numbers.remove((Integer) null)); }
        catch (NullPointerException e) { System.out.println("null"); }
    }
}

// FILE: Main.kt
abstract class Mid : MutableCollection<Int>
class Numbers : Mid(), MutableCollection<Int> by mutableListOf(7) {
    override fun remove(element: Int): Boolean = element > 0
}

fun main() {
    Caller.remove(Numbers())
    println(Numbers().remove(7))
}

// CASE: null_below_java_class_that_throws
open class Mid : java.util.TreeSet<Int>()
class Numbers : Mid() {
    override fun remove(element: Int): Boolean = element > 0
}

@Suppress("UNCHECKED_CAST")
fun main() {
    val numbers = Numbers() as MutableCollection<Any?>
    numbers.add(7)
    try { println(numbers.remove(null)) } catch (e: NullPointerException) { println("null") }
    println(numbers.remove(7))
    println(numbers)
}

// CASE: null_below_library_class_that_throws
// KNOWN BUG: ours then jetbrains: the null got lost
// KNOWN BUG: ours then ours: the null got lost
// FILE: lib/Mid.kt
package lib

open class Mid : java.util.TreeSet<UInt>()

// FILE: Main.kt
class Numbers : lib.Mid() {
    override fun remove(element: UInt): Boolean = element > 0u
}

@Suppress("UNCHECKED_CAST")
fun main() {
    val numbers = Numbers() as MutableCollection<Any?>
    numbers.add(7u)
    val result = try { numbers.remove(null) } catch (e: NullPointerException) { "null" }
    check(result == "null") { "the null got lost" }
    println(numbers.remove(7u))
    println(numbers)
}
