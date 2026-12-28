// The classes of objects in inline functions name the arguments of type parameters that aren't reified too, where kotlinc copies them.
import l.*

abstract class Base2<T> { val seen: String get() = shown(this) }
inline fun <T> plain2(crossinline block: () -> T): Base2<T> = object : Base2<T>() { val field: List<T>? = null; fun x() = block() }
inline fun <reified T> reified2(crossinline block: () -> T): Base2<T> = object : Base2<T>() { fun x() = block() }
inline fun <reified T> only2(): Base2<T> = object : Base2<T>() {}
inline fun <T> list2(crossinline block: () -> T): Base2<List<T?>> = object : Base2<List<T?>>() { fun x() = block() }
inline fun <T> bare2(): Base2<T> = object : Base2<T>() {}
inline fun <T, reified R> both2(crossinline block: (T) -> R): Base2<Map<T, R>> = object : Base2<Map<T, R>>() { fun x(t: T): R = block(t) }
inline fun <S> through2(crossinline block: () -> S) = plain2<List<S>> { listOf(block()) }
inline fun <T> sameName2(crossinline block: () -> T) = plain2<Set<T>> { setOf(block()) }
inline fun <S> throughLibrary(crossinline block: () -> S) = plain<List<S>> { listOf(block()) }
inline fun <T> bounds2(crossinline block: () -> T) = object : Base2<T>() { fun x() = block(); fun <U : T> bound(u: U): T = block() }
class Around<A> { inline fun <T> member(crossinline block: () -> T): Base2<Map<A, T>> = object : Base2<Map<A, T>>() { fun x() = block() } }
fun <U> outer(u: U) = plain { u }.seen + " " + plain2 { u }.seen + " " + list { u }.seen
fun <U> outerBare() = bare<U>().seen + " " + bare<List<U>>().seen
class Outer<A> { fun member() = bare<A>().seen; fun <B> both() = bare<Map<A, B>>().seen }
fun <U> outerReified(u: U) = both2<U, Int> { 1 }.seen

fun main() {
    println(plain { 1 }.seen); println(list { "a" }.seen); println(bare<Int>().seen); println(reified { 'c' }.seen); println(bare<List<String>>().seen)
    println(plain2 { 1 }.seen); println(reified2 { 1 }.seen); println(only2<Int>().seen); println(list2 { "a" }.seen); println(bare2<Int>().seen)
    println(outer(1)); println(outerBare<Int>()); println(Outer<Int>().member()); println(Outer<Int>().both<Int>()); println(outerReified("a")); println(both2<String, Long> { 1 }.seen)
    println(plain2 { mutableListOf("a") }.seen); println(plain { mutableListOf("a") }.seen); println(plain2<Number?> { 1 }.seen); println(plain<Comparable<*>> { 1 }.seen)
    println(through2 { 1 }.seen); println(sameName2 { 'c' }.seen); println(throughLibrary { 1 }.seen); println(libraryThrough { "a" }.seen)
    println(plain2 { 1u }.seen); println(bounds2 { "h" }.seen); println(keptByClass<String>(Keeper<Int>()).seen); println(Around<Int>().member { "m" }.seen)
    println(1.let { plain2 { it }.seen }); println(run { plain { "lambda" } }.seen); println({ plain2 { 2L }.seen }())
}
// FILE: lib/l.kt
package l

abstract class Base<T> { val seen: String get() = shown(this) }
fun shown(a: Any) = try { signatures(a) } catch (e: NullPointerException) { "a type without a name" }
private fun signatures(a: Any) = a.javaClass.let { c -> "${c.genericSuperclass} ${c.declaredFields.map { it.genericType }.filter { "List" in "$it" }} ${c.declaredMethods.map { it.toGenericString().substringAfter("public ") }.filter { "$" !in it.substringBefore("(").substringBeforeLast(".").substringBefore(" ") }.map { it.replace(c.name, "") }.sorted()}" }
inline fun <T> plain(crossinline block: () -> T): Base<T> = object : Base<T>() { fun x() = block() }
inline fun <T> list(crossinline block: () -> T): Base<List<T?>> = object : Base<List<T?>>() { fun x() = block() }
inline fun <T> bare(): Base<T> = object : Base<T>() {}
inline fun <reified T> reified(crossinline block: () -> T): Base<List<T>> = object : Base<List<T>>() { val field: Array<T>? = null; fun x() = block() }
class Keeper<T> { inline fun kept(crossinline block: () -> Unit): Base<T> = object : Base<T>() { fun x() = block() } }
inline fun <reified T> keptByClass(keeper: Keeper<Int>) = keeper.kept { }
inline fun <S> libraryThrough(crossinline block: () -> S) = plain<List<S>> { listOf(block()) }
