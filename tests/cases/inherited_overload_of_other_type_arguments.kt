// A function doesn't hide an inherited one of its name whose parameters differ only by their type arguments, or have the
// type that a type argument gives them.
// FILE: Raw.java
import java.util.List;
public class Raw implements ForRaw {
    @SuppressWarnings("rawtypes") public Object of(List l) { return "raw"; }
}
// FILE: Main.kt
interface Repo<K> {
    fun find(ids: List<K>): Any? = "inherited $ids"
    fun own(ids: List<K>): Any? = "inherited $ids"
}

class Names : Repo<Int> {
    fun find(ids: List<String>): Int = ids.size
    override fun own(ids: List<Int>): String = "own $ids"
}

abstract class Base<K> { fun <T> pick(a: Map<K, T>): String = "inherited ${a.size}" }
class Picks : Base<Int>() { fun <T> pick(a: Map<String, T>): Int = -a.size }
open class Middle : Repo<Int> { fun find(ids: List<String>): Int = ids.size }
class Low : Middle() { override fun find(ids: List<Int>): Any? = "low $ids" }

interface Sink<K> { fun put(k: K): Any? = "inherited $k" }
class OfAny : Sink<Int> { fun put(k: Any): Int = 0 }
interface Numbers<N : Number> { fun put(n: N): Any? = "inherited $n" }
class OfNumber : Numbers<Int> { fun put(n: Number): Int = 0 }

open class Finds { open fun find(ids: List<Int>): String = "base" }
open class FindsTexts : Finds() { fun find(ids: List<String>): Int = ids.size }
interface FindsAny { fun find(ids: List<Int>): Any }
class FindsBoth : FindsTexts(), FindsAny

abstract class FindsText : Finds2() { abstract override fun find(ids: List<Int>): String }
open class Finds2 { open fun find(ids: List<Int>): Any = "any" }
abstract class BelowText : FindsText() { fun find(ids: List<String>): Int = ids.size }
class IsBelowText : BelowText() { override fun find(ids: List<Int>): String = "text" }
interface FindsString { fun find(ids: List<Int>): String }
abstract class OfInterfaces : FindsAny, FindsString { fun find(ids: List<String>): Int = ids.size }
class IsOfInterfaces : OfInterfaces() { override fun find(ids: List<Int>): String = "interfaces" }
fun lengths(a: BelowText, b: OfInterfaces) = "${a.find(listOf(1)).length} ${b.find(listOf(1)).length}"

interface ForRaw { fun of(l: List<String>): Any }
class BelowRaw : Raw() { override fun of(l: List<*>): String = "below" }

interface Texts { fun put(s: String): Any? = "inherited $s" }
class OfNullable : Texts { fun put(s: String?): Int = s?.length ?: -1 }

interface Wide { fun find(ids: List<Int>): Any = "wide" }
interface Narrow : Wide { override fun find(ids: List<Int>): String = "narrow" }
open class HasNarrow : Narrow { fun find(ids: List<String>): Int = ids.size }
class ListsWide : HasNarrow(), Wide
fun type(x: Any) = "any $x"
fun type(x: String) = "string $x"

fun main() {
    println(type(ListsWide().find(listOf(1))))
    println(Names().find(listOf(1)))
    println(Names().find(listOf("a", "b")))
    println(Names().own(listOf(1)))
    println((Names() as Repo<Int>).find(listOf(2)))
    println(Picks().pick(mapOf(1 to 2)))
    println(Picks().pick(mapOf("a" to 2)))
    println(Low().find(listOf(1)))
    println(Low().find(listOf("a")))
    println(with(Names()) { find(listOf(3)) })
    println("${OfAny().put(1)} ${OfAny().put("s")} ${OfNumber().put(1)} ${OfNumber().put(1.5)}")
    println("${OfNullable().put("text")} ${OfNullable().put(null)} ${BelowRaw().of(listOf("a")).length} ${FindsBoth().find(listOf(1)).length}")
    println(lengths(IsBelowText(), IsOfInterfaces()))
}
