// CASE: with an import of all of java.util
// NAMES:
import java.util.*
fun main() {
    println(List.of(1, 2))
    println(Set.of(1))
    println(Map.of(1, 2))
    println(Map.entry(1, 2))
    println(Collection.of(1))
    println(Iterator.of(1))
    println(Map.Entry.comparingByKey<Int, Int>())
    println(List.copyOf(listOf(1)))
    println(Comparator.naturalOrder<Int>())
    println(Iterable.of(1))
    println(MutableList.of(1))
    println(List.x)
}

// CASE: with an import of all of java.lang
// NAMES:
import java.lang.*
fun main() {
    println(String.valueOf(1))
    println(Integer.valueOf(1))
    println(CharSequence.compare("a", "b"))
    println(Iterable.x)
    println(Boolean.parseBoolean("true"))
    println(Long.parseLong("1"))
    println(Double.parseDouble("1"))
    println(Character.isDigit('1'))
    println(Enum.valueOf(1))
}

// CASE: nested classes, references and full names
// NAMES:
import java.util.*
import java.lang.*
enum class C { R }
fun main() {
    println(Map.Entry.comparingByKey<Int, Int>())
    println(Entry.comparingByKey<Int, Int>())
    println(CharSequence.compare("a", "b"))
    val f: (CharSequence, CharSequence) -> Int = CharSequence::compare
    println(Enum.valueOf(C::class.java, "R"))
    println(kotlin.collections.List.of(1))
    println(kotlin.CharSequence.compare("a", "b"))
    println(List.Companion)
    println(MutableMap.entry(1, 2))
    println(entry(1, 2))
}

// CASE: aliases and subclasses
// NAMES:
typealias L<T> = java.util.List<T>
typealias K<T> = List<T>
class A : java.util.AbstractList<Int>() { override val size = 0; override fun get(index: Int) = 1; fun f() = of(1) }
fun main() {
    println(L.of(1))
    println(K.of(1))
    println(CharSequence.compare("a", "b"))
    println(A.of(1))
    println(java.util.ArrayList.of(1))
    println(java.util.Collection.of(1))
}

// CASE: beside an import of the class itself
// NAMES:
import java.util.List
import java.util.*
import java.util.Map.*
fun main() {
    println(List.of(1))
    println(Set.of(1))
    println(Entry.comparingByKey<Int, Int>())
    println(entry(1, 2))
}

// CASE: without an import
// NAMES:
fun main() {
    println(List.of(1, 2))
    println(Map.of(1, 2))
    println(Iterator.of(2))
}

// CASE: imports of the class or of its members, and full names
import java.util.Map
import java.util.Map.Entry
import java.util.Map.Entry.comparingByValue
import java.util.List.*
import java.util.Set as JSet
import java.lang.CharSequence as JC
import java.util.Map.entry as e2
typealias L<T> = java.util.List<T>
fun main() {
    println(Map.Entry.comparingByKey<Int, Int>() != null)
    println(Entry.comparingByKey<Int, Int>() != null)
    println(comparingByValue<Int, Int>() != null)
    println(of(1, 2))
    println(copyOf(listOf(3)))
    println(e2(1, 2))
    println(JC.compare("a", "b"))
    println(java.lang.CharSequence.compare("a", "b"))
    println(java.util.Map.Entry.comparingByKey<Int, Int>() != null)
    val f: (CharSequence, CharSequence) -> Int = java.lang.CharSequence::compare; println(f("b", "a"))
    val g: (CharSequence, CharSequence) -> Int = JC::compare; println(g("b", "a"))
    println(L.of(1))
    println(Integer.valueOf(3)); println(Character.valueOf('c')); println(java.lang.String.valueOf(2))
}

// CASE: imports of all members of the class
import java.util.*
import java.util.Map.*
fun main() {
    println(Entry.comparingByKey<Int, Int>() != null)
    println(entry(1, 2))
}

// CASE: full names beside an import of all of java.util
import java.util.*
fun main() {
    println(java.util.List.of(1, 2))
    println(java.util.Map.of(1, 2))
    println(java.util.Map.entry(1, 2))
    println(Objects.hash(1))
    println(Optional.of(1))
    println(Collections.emptyList<Int>())
    println(Arrays.asList(1))
    println(Locale.of("en"))
    println(java.util.Map.Entry.comparingByKey<Int, Int>() != null)
    val a: List<Int> = ArrayList(listOf(1)); println(a)
    val e: Map.Entry<Int, Int> = java.util.Map.entry(1, 2); println(e)
    println(Comparator.naturalOrder<Int>().compare(1, 2))
    println(Locale.Category.DISPLAY)
}

// CASE: the class, a member and the class by another name
import java.util.List
import java.util.Map.entry
import java.util.Set as JSet
fun main() {
    println(List.of(1, 2))
    println(entry(1, 2))
    println(JSet.of(1))
}
