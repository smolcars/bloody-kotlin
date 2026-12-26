// A call on the right of an elvis is inferred by itself where it can be: the left
// side's type is not that of a list's elements, 1 is an Int in longs ?: listOf(1).
// It is where the call returns the variable itself, or nothing else gives a type.
fun nm(x: Any?): String = when (x) {
    is Collection<*> -> x.map { nm(it) }.toString()
    is Map<*, *> -> x.entries.map { nm(it.key) + "=" + nm(it.value) }.toString()
    is Pair<*, *> -> "(" + nm(x.first) + ", " + nm(x.second) + ")"
    is Array<*> -> x.javaClass.simpleName + x.map { nm(it) }
    null -> "null"
    is Function<*> -> "fn"
    else -> (x as Any).javaClass.simpleName + " " + x
}
fun <T> id(t: T): T = t
fun <T> nullable(t: T): T? = t
fun <T> none(): T? = null
fun <T> nullables(vararg t: T): List<T>? = t.toList()
fun <T> noList(): List<T>? = null
fun <T> made(f: () -> T): List<T> = listOf(f())
fun <T> madeOf(a: T, f: (T) -> T): List<T> = listOf(f(a))
fun <T> called(f: () -> T): T? = f()
fun <T> takes(f: (T) -> Int): List<T> = listOf()
fun <T, R> conv(t: T, f: (T) -> R): R = f(t)
interface Marker<M : Marker<M>>
class Marked<C : Marker<C>> { override fun toString() = "marked" }
fun <F : Marker<F>> marked(a: Marked<F>?): Marked<F> { val r = a ?: Marked(); return r }
enum class E { A }
fun <E : Enum<E>> noEnums(): Set<E> = setOf()
fun enums(a: Set<E>?): Set<E> { val r = a ?: noEnums(); return r }
fun enums2(a: Set<E>?, c: Boolean): Set<E> { val r = a ?: if (c) noEnums() else run { noEnums() }; return r }

fun main() {
    val c = true; val z = listOf("a")
    val ll: List<Long>? = null; val ln: Long? = null; val ml: MutableList<Long>? = null; val p: Pair<String, Long>? = null; val m: Map<String, Long>? = null
    val ar: Array<Long>? = null; val st: Set<Short>? = null; val lll: List<List<Long>>? = null; val ls: List<String>? = null; val fn: ((Int) -> Int)? = null; val lf: List<(Int) -> Int>? = null; val b: Byte? = null
    val a1 = ll ?: listOf(1); println(nm(a1)); val a2 = ml ?: mutableListOf(1); println(nm(a2)); val a3 = p ?: Pair("b", 2); println(nm(a3)); val a4 = p ?: ("b" to 2); println(nm(a4)); val a5 = m ?: mapOf("a" to 1); println(nm(a5))
    val a6 = ar ?: arrayOf(1); println(nm(a6)); val a7 = st ?: setOf(1); println(nm(a7)); val a8 = lll ?: listOf(listOf(1)); println(nm(a8)); val a9 = ll ?: nullables(1, 2); println(nm(a9)); val b1 = ll ?: nullable(listOf(1)); println(nm(b1)); val b2 = ll ?: id(listOf(1)); println(nm(b2))
    // in a branch
    val c1 = ll ?: if (c) listOf(1) else emptyList(); println(nm(c1)); val c2 = ll ?: when { c -> nullables(1); else -> null }; println(nm(c2)); val c3 = ll ?: try { listOf(1) } catch (e: Exception) { listOf(2) }; println(nm(c3)); val c4 = ll ?: noList() ?: listOf(1); println(nm(c4))
    // a lambda's result
    val d1 = ll ?: z.map { 1 }; println(nm(d1)); val d2 = ll ?: z.mapNotNull { if (c) 1 else null }; println(nm(d2)); val d3 = ll ?: made { 1 }; println(nm(d3)); val d4 = ll ?: madeOf(1) { it }; println(nm(d4)); val d5 = ll ?: List(2) { 1 }; println(nm(d5)); val d6 = lll ?: z.map { listOf(1) }; println(nm(d6)); val d7 = ll ?: run { listOf(1) }; println(nm(d7)); val d8 = ll ?: run { if (c) listOf(1) else emptyList() }; println(nm(d8)); val d9 = ml ?: z.mapTo(mutableListOf()) { 1 }; println(nm(d9))
    // the variable itself
    val e1 = ln ?: id(1); println(nm(e1)); val e2 = ln ?: nullable(1); println(nm(e2)); val e3 = b ?: nullable(1); println(nm(e3)); val e4 = ln ?: if (c) nullable(1) else null; println(nm(e4)); val e5 = ln ?: conv("a") { 1 }; println(nm(e5)); val e6 = ln ?: called { 1 }; println(nm(e6)); val e7 = ln ?: none() ?: nullable(1); println(nm(e7)); val e8 = ln ?: conv(1) { it }; println(nm(e8))
    val ul: ULong? = null; val ub: UByte? = null; val lu: List<ULong>? = null
    val h1 = ul ?: id(1u); println(nm(h1)); val h2 = ub ?: id(1u); println(nm(h2)); val h3 = ul ?: run { 1u }; println(nm(h3)); val h4 = ul ?: id(if (c) 1u else 2u); println(nm(h4)); val h5 = lu ?: listOf(1u); println(nm(h5))
    // nothing else gives a type
    val f1 = ls ?: emptyList(); println(nm(f1)); val f2 = ls ?: takes { it.length }; println(nm(f2)); val f3 = ls ?: run { emptyList() }; println(nm(f3)); val f4 = lll ?: z.map { emptyList() }; println(nm(f4)); val f5 = lf ?: z.map { { x -> x } }; println(nm(f5)); val f6 = fn ?: run { { x -> x } }; println(nm(f6)); val f7 = ll ?: buildList { add(1) }; println(nm(f7)); val f8 = ls ?: if (c) emptyList() else listOf("a"); println(nm(f8))
    println(marked<Nothing>(null)); println(enums(null)); println(enums2(null, c))
    // a declared type is expected of the call
    val g1: List<Long> = ll ?: listOf(1); println(nm(g1)); val g2: Collection<Long>? = ll ?: nullables(1); println(nm(g2)); val g3: List<Long> = ll ?: z.map { 1 }; println(nm(g3)); val g4: Any = ll ?: listOf(1); println(nm(g4))
}
