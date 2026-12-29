// After `is List<*>` a `Collection<String>` is both: the members that it has as a Collection still give a String.
interface P { fun p(): Int }
interface Src<out T> { fun get(): T; fun all(): List<T>; val v: T }
interface Sub<out T> : Src<T> { fun sub(): T }
interface Sink<in T> { fun put(t: T) }
interface SubSink<in T> : Sink<T> { fun put2(t: T) }
open class Box<T>(var v: T) { open fun get(): T = v; open fun set(t: T) { v = t } }
class IntBox<T>(v: T) : Box<T>(v) { fun more(): T = v; override fun get(): T = v }
class Bnd<T : Number>(v: T) : Box<T>(v) { fun num(): T = v }
fun takeL(x: List<String>) = x.size
fun takeC(x: Collection<String>) = x.size
fun takeS(x: Src<String>) = x.v
fun takeB(x: Box<String>) = x.v
fun <T> elem(x: Collection<T>): T = x.first()
fun <T> elemL(x: List<T>): T = x[0]

fun <S> both1(x: Collection<S>): S? = if (x is List) x[0] else null
fun both2(x: Collection<String>): String? = if (x is List) x[0] else null
fun both3(x: Collection<String>): String? = if (x is List<*>) x.iterator().next() else null
fun both4(x: Iterable<String>): String? { if (x is List<*>) for (s in x) return s; return null }
fun both5(x: Map<String, Int>): Int? = if (x is HashMap<*, *>) x["a"] else 1
fun both6(x: Src<String>): String = if (x is Sub<*>) x.get() else ""
fun both7(x: Src<String>): Any? = if (x is Sub<*>) x.sub() else ""
fun both8(x: Src<String>): String = if (x is Sub<*>) x.v else ""
fun both9(x: Src<String>): String = if (x is Sub<*>) x.all()[0] else ""
fun both10(x: Src<String>): String = if (x is Sub<*>) takeS(x) else ""
fun both11(x: Src<String>): Src<String>? = if (x is Sub<*>) x else null
fun both12(x: Box<String>): String = if (x is IntBox<*>) x.get() else ""
fun both13(x: Box<String>) { if (x is IntBox<*>) x.set("a") }
fun both14(x: Box<String>): String = if (x is IntBox<*>) takeB(x) else ""
fun both15(x: Box<Int>): Int = if (x is Bnd<*>) x.get() else 1
fun both16(x: Box<Int>): Number = if (x is Bnd<*>) x.num() else 1
fun both17(x: Box<String>): Any = if (x is Bnd<*>) x.get() else 1
fun both18(x: Box<String>): String = if (x is Bnd<*>) x.get() else ""
fun both19(x: Sink<String>) { if (x is SubSink<*>) x.put("a") }
fun both20(x: Collection<String>): String = if (x is List<*>) elem(x) else ""
fun both21(x: Collection<String>): Any? = if (x is List<*>) elemL(x) else ""
fun both22(x: Collection<String>): Int = if (x is List<*>) takeC(x) else 1
fun both23(x: Collection<String>): Int = if (x is List<*>) x.size + x.lastIndex else 1
fun both24(x: Iterable<String>): List<String> = if (x is Collection<*>) x.map { it } else x.toList()
fun both25(x: Iterable<String>): List<Int> = if (x is Collection<*>) x.map { it.length } else listOf()
fun both26(x: Iterable<String>): Boolean = if (x is Collection<*>) x.contains("a") else false
fun both27(x: Iterable<String>): Boolean = if (x is Collection<*>) "a" in x else false
fun both28(x: Iterable<String>): Boolean = x is Collection<*> && x.isEmpty()
fun both29(x: Iterable<String>): Int { for (s in x) if (x is List<*>) return s.length; return 1 }
fun both30(x: Iterable<String>): Int { if (x is List<*>) for (s in x) return s.length; return 1 }
fun both31(x: Iterable<String>): Any? = when (x) { is List<*> -> x.firstOrNull(); is Set<*> -> x.first(); else -> null }
fun both32(x: Iterable<String>): String? = when (x) { is List -> x.firstOrNull(); is Set -> x.first(); else -> null }
fun both33(x: Map<String, Int>): Int = if (x is LinkedHashMap<*, *>) x.entries.first().value else 1
fun both34(x: Map<String, Int>): Int = if (x is LinkedHashMap<*, *>) x.values.first() else 1
fun both35(x: Map<String, Int>): Set<String> = if (x is LinkedHashMap<*, *>) x.keys else setOf()
fun both36(x: Map<String, Int>): Boolean = if (x is LinkedHashMap<*, *>) x.containsKey("a") else true
fun both37(x: List<String>): String = if (x is ArrayList<*>) x[0] else ""
fun both38(x: List<String>): String = if (x is MutableList<*>) x[0] else ""
fun both39(x: List<String>): String = if (x is RandomAccess) x[0] else ""
fun both40(x: List<String>): String = if (x is MutableList<*>) x.first() else ""
fun both41(x: List<String>): List<String> = if (x is ArrayList<*>) x else listOf()
fun <T> both43(x: Collection<T>): Collection<T> = if (x is List<*>) x else listOf()
fun <T : Comparable<T>> both44(x: Iterable<T>): List<T> = if (x is Collection<*>) x.sorted() else listOf()
fun both45(x: Collection<String>): Int { x as List<*>; return x.iterator().next().length }
fun both46(x: Collection<String>): String { require(x is List<*>); return x.joinToString { it } }
fun both47(x: Collection<String>): String { if (x !is List<*>) return ""; return x.joinToString { s -> s } }
fun both48(x: Collection<Any>): Any? = if (x is List<*>) x[0] else ""
fun both49(x: Collection<Any?>): List<Any?>? = if (x is List<*>) x else null
fun both50(x: Collection<*>): List<*>? = if (x is List<*>) x else null
fun both52(x: MutableCollection<String>) { if (x is MutableList<*>) x.add("a") }
fun both53(x: MutableCollection<String>) { if (x is MutableList<*>) x += "a" }
fun both54(x: MutableCollection<String>) { if (x is MutableList<*>) x.addAll(listOf("a")) }
fun both57(x: Collection<String>, y: Collection<*>): Any = if (x is List<*>) x == y else false

class One(override val v: String) : Sub<String> { override fun get() = v; override fun all() = listOf(v); override fun sub() = v + v }
class OnlySrc(override val v: String) : Src<String> { override fun get() = v; override fun all() = listOf(v) }
class Put : SubSink<String> { override fun put(t: String) { println("put $t") }; override fun put2(t: String) { println("put2 $t") } }
fun <T> tried(f: () -> T): Any? = try { f() } catch (e: Exception) { e::class.simpleName }

fun main() {
    for (x in listOf(listOf("b", "a"), arrayListOf("b", "a"), linkedSetOf("b", "a"), listOf())) {
        println(listOf(tried { both1(x) }, tried { both2(x) }, tried { both3(x) }, both4(x), tried { both20(x) }, tried { both21(x) }, both22(x), both23(x), both24(x), both25(x), both26(x), both27(x)))
        println(listOf(both28(x), both29(x), both30(x), tried { both31(x) }, tried { both32(x) }, both43(x), both44(x), tried { both45(x) }, tried { both46(x) }, both47(x), tried { both48(x) }, both49(x), both50(x), both57(x, x)))
    }
    for (x in listOf(arrayListOf("b", "a"), java.util.LinkedList(listOf("b", "a")))) {
        println(listOf(both37(x), both38(x), both39(x), both40(x), both41(x)))
        both52(x); both53(x); both54(x)
        println(x)
    }
    for (x in listOf(linkedMapOf("a" to 1), java.util.TreeMap(mapOf("a" to 1)))) println(listOf(both5(x), both33(x), both34(x), both35(x), both36(x)))
    for (x in listOf(One("one"), OnlySrc("src"))) println(listOf(both6(x), both7(x), both8(x), both9(x), both10(x), both11(x)?.v))
    for (x in listOf(Box("box"), IntBox("int"))) { both13(x); println(listOf(both12(x), both14(x), both17(x), both18(x))) }
    for (x in listOf(Box(2), Bnd(3))) println(listOf(both15(x), both16(x)))
    both19(Put())
}
