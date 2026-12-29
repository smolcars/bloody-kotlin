// NAMES:
// After `is List<*>` a `Collection<String>` isn't a `List<String>`: what List declares for itself, and what an extension takes, is of a star.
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

fun <S> wrong1(x: Collection<S>): S? = if (x is List<*>) x[0] else null
fun wrong2(x: Collection<String>): String? = if (x is List<*>) x[0] else null
fun wrong3(x: Collection<String>): List<String>? = if (x is List<*>) x else null
fun wrong4(x: Collection<String>): String? = if (x is List<*>) x.first() else null
fun wrong5(x: Collection<String>): String? = if (x is List<*> && x is P) x[0] else null
fun wrong6(x: Collection<String>): Any = if (x is MutableList<*>) x.add("a") else 1
fun wrong7(x: Map<String, Int>): Any = if (x is HashMap<*, *>) x.put("a", 1) ?: 2 else 1
fun wrong8(x: Collection<String>): String? = if (x is ArrayList<*>) x.removeAt(0) else null
fun wrong9(x: Collection<String>): String? = if (x is ArrayList<*>) x.get(0) else null
fun wrong10(x: Collection<String>): String? { val y = x as List<*>; return y[0] }
fun wrong11(x: Collection<String>): String? { x as List<*>; return x[0] }
fun wrong12(x: Collection<String>): String? = (x as? List<*>)?.get(0)
fun wrong13(x: Src<String>): Sub<String>? = if (x is Sub<*>) x else null
fun wrong14(x: Box<String>): String = if (x is IntBox<*>) x.v else ""
fun wrong15(x: Box<String>) { if (x is IntBox<*>) x.v = "a" }
fun wrong16(x: Box<String>): String = if (x is IntBox<*>) x.more() else ""
fun wrong17(x: Sink<String>) { if (x is SubSink<*>) x.put2("a") }
fun wrong18(x: Collection<String>): String = if (x is List<*>) elemL(x) else ""
fun wrong19(x: Collection<String>): Int = if (x is List<*>) takeL(x) else 1
fun wrong20(x: Iterable<String>): String? = when (x) { is List<*> -> x.firstOrNull(); is Set<*> -> x.first(); else -> null }
fun wrong21(x: Map<String, Int>): Int { if (x is LinkedHashMap<*, *>) for ((k, v) in x) return k.length + v; return 1 }
fun wrong22(x: List<String>): ArrayList<String>? = if (x is ArrayList<*>) x else null
fun wrong23(x: Collection<String>): String = if (x is List<*> && x.size > 1) x.first() else ""
fun <T> wrong24(x: Collection<T>): T? = if (x is List<*>) x.lastOrNull() else null
fun wrong25(x: Collection<String>): Int { x as List<*>; return x.first().length }
fun wrong26(x: Collection<Any>): Any = if (x is List<*>) x[0] else ""
fun wrong27(x: Collection<out Number>): Number? = if (x is List<*>) x[0] else null
fun wrong28(x: MutableCollection<String>) { if (x is MutableList<*>) x[0] = "a" }
