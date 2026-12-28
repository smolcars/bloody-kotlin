// A copied class gets the type arguments of the calls that kotlinc makes a class of its own for. Its strings and annotations stay.
import l.*

abstract class Own<T> { val seen get() = text(javaClass.genericSuperclass) }
class Holder<T> { inline fun held(crossinline block: () -> Unit): Own<T> = object : Own<T>() { fun x() = block() } }
class `😀`
inline fun <T> plain(crossinline block: () -> T): Own<T> = object : Own<T>() { fun x() = block() }
inline fun <T, reified R> unused(r: R): Own<T> = object : Own<T>() {}
inline fun <T, reified R> reifiedInside(r: R): Own<T> = object : Own<T>() { override fun toString() = "${R::class}" }
inline fun <T, reified R> reifiedAbove(r: R): Own<Map<T, R>> = object : Own<Map<T, R>>() {}
inline fun <reified T> onlyMembers(): Any = object { fun list(): List<T>? = null }
inline fun <S> given(s: S) = plain<List<S>> { listOf(s) }
inline fun <S> taken(crossinline block: () -> S) = plain<List<S>> { listOf(block()) }
inline fun <S, reified Q> passed(q: Q) = reifiedInside<S, Q>(q)
inline fun <S, reified Q> passedArray(q: Q) = reifiedInside<S, List<Q>>(listOf(q))
// The object of `nested` creates another one, and gets a lambda that uses the one of the call around.
inline fun <S> takenByLibrary(crossinline test: (S) -> Boolean) = nestedInLibrary<S> { test(it) }
inline fun <S> givenToLibrary(s: S) = nestedInLibrary<S> { it == s }
inline fun <S, reified Q> reifiedInArgument(s: S) = nestedInLibrary<S> { println(Q::class); it == s }
// These operations have no marker for copies.
inline fun <T, reified R> castToList(r: R): Own<T> = object : Own<T>() { fun x(a: Any) = a as List<R> }
inline fun <T, reified R> isList(r: R): Own<T> = object : Own<T>() { fun x(a: List<R>) = a is ArrayList<R> }
inline fun <T, reified R> arrayOfLists(r: R): Own<T> = object : Own<T>() { fun x() = arrayOf<List<R>>() }
inline fun <reified R> nothing() {}
inline fun <reified R> printsClass() { println(R::class) }
inline fun <T, reified R> passesToNothing(r: R): Own<T> = object : Own<T>() { fun x() = nothing<R>() }
inline fun <T, reified R> passesListToNothing(r: R): Own<T> = object : Own<T>() { fun x() = nothing<List<R>>() }
inline fun <T, reified R> castToR(r: R): Own<T> = object : Own<T>() { fun x(a: Any) = a as R }
inline fun <T, reified R> arrayOfR(r: R): Own<T> = object : Own<T>() { fun x() = arrayOf<R>() }
inline fun <T, reified R> passesToPrint(r: R): Own<T> = object : Own<T>() { fun x() = printsClass<R>() }
inline fun <T, reified R> passesListToPrint(r: R): Own<T> = object : Own<T>() { fun x() = printsClass<List<R>>() }
class InClass { inline fun <T, reified R> made(r: R): Own<T> = object : Own<T>() {} }
object InObject { internal inline fun <T, reified R> List<T>.made(r: R): Own<T> = object : Own<T>() {} }
// The type parameter of a method has the name of the function's.
abstract class Makes { abstract fun <T> make(t: T): Own<T> }
inline fun <reified T, reified R> sameName(): Makes = object : Makes() { override fun <T> make(t: T): Own<T> = object : Own<T>() { override fun toString() = "${R::class}" } }
inline fun <reified T, reified R> otherName(): Makes = object : Makes() { override fun <Q> make(t: Q): Own<Q> = object : Own<Q>() { override fun toString() = "${R::class}${T::class}" } }
inline fun <reified T> ofClass(h: Holder<T>) = h.held { }
inline fun <reified T> ofClassUsed(h: Holder<T>) = h.held { println(T::class) }
inline fun <T> nested(crossinline block: () -> T): Own<T> = object : Own<T>() { fun x() = plain<Set<T>> { setOf(block()) }.seen; override fun toString() = x() }
inline fun <S> libraryGiven(s: S) = make<List<S>, Int>(1)
inline fun <S, reified Q> libraryPassed(q: Q) = make<S, Q>(q)
inline fun <S> libraryTaken(crossinline block: () -> S) = took<List<S>> { listOf(block()) }

fun <U> inLambda() = { bare<U>() }
fun <U> inTwoLambdas() = { { bare<U>() } }
fun <U> inInlined() = run { listOf(1).map { bare<U>() }.first() }
fun <U> ownInLambda() = { object : Own<U>() {} }
fun <U> inLocal(): Own<*> {
    fun local() = plain<U> { null!! }
    return local()
}
val inField = { bare<Int>() }
class InInit { val made: () -> Base<*>; init { made = { bare<String>() } } }

fun main() {
    println(token<String>().toString() + token<String>().seen)
    println(token2<String, Int>().toString() + token2<String, Int>().seen)
    println(described<Int>().run { toString() + seen })
    println(annotated<Long>().run { seen + javaClass.declaredMethods.first { it.name == "m" }.run { getAnnotation(Named::class.java).toString() + genericReturnType } })
    println(hiding<Int>().run { seen + javaClass.declaredMethods.filter { it.name == "same" }.map { it.toGenericString().substringAfter("public ").replace(javaClass.name, "") } })
    println(make<Int, String>("a").run { seen + this })
    println(bare<`😀`>().seen + took { `😀`() }.seen + plain { `😀`() }.seen + make<`😀`, `😀`>(`😀`()).run { seen + this })
    println(defaultObject<Int>().seen + defaultObject<Int>(bare()).seen + defaultObjectAndLambda<Int>().run { seen + this })
    println(bareInGetter<Int>().seen + Long.shown)

    println(unused<Int, String>("").seen); println(reifiedInside<Int, String>("").run { seen + this }); println(reifiedAbove<Int, String>("").seen)
    println(onlyMembers<Int>().javaClass.declaredMethods.first { it.name == "list" }.genericReturnType.let { text(it) })
    println(given(1).seen); println(taken { 1 }.seen); println(passed<Int, String>("").run { seen + this }); println(passedArray<Int, String>("").run { seen + this })
    println(ofClass(Holder<Int>()).seen); println(ofClassUsed(Holder<Int>()).seen); println(nested { 1 }.run { seen + this })
    println(libraryGiven(1).run { seen + this }); println(libraryPassed<Int, String>("").run { seen + this }); println(libraryTaken { 1 }.seen)

    println(takenByLibrary<Int> { it > 1 }.seen); println(givenToLibrary(1).seen); println(reifiedInArgument<Int, String>(1).seen)
    println(castToList<Int, String>("").seen); println(isList<Int, String>("").seen); println(arrayOfLists<Int, String>("").seen)
    println(passesToNothing<Int, String>("").seen); println(passesListToNothing<Int, String>("").seen)
    println(castToR<Int, String>("").seen); println(arrayOfR<Int, String>("").seen)
    println(passesToPrint<Int, String>("").seen); println(passesListToPrint<Int, String>("").seen)
    println(InClass().made<Int, String>("").seen); println(InObject.run { listOf(1).made("") }.seen)
    println(sameName<Int, String>().make(1L).seen); println(otherName<Int, String>().make(1L).seen)
    println(innerNames<Int>().seen())

    println(inLambda<Int>()().run { seen + javaClass.enclosingMethod }); println(inTwoLambdas<Int>()()().run { seen + javaClass.enclosingMethod })
    println(inInlined<Int>().run { seen + javaClass.enclosingMethod }); println(ownInLambda<Int>()().run { seen + javaClass.enclosingMethod })
    println(inLocal<Int>().run { seen + javaClass.enclosingMethod }); println(inField().run { seen + javaClass.enclosingMethod })
    println(InInit().made().run { seen + javaClass.enclosingMethod + javaClass.enclosingConstructor })
}
// FILE: lib/l.kt
package l

import java.lang.reflect.*

@Retention(AnnotationRetention.RUNTIME) annotation class Named(val name: String)
abstract class Base<T> { val seen get() = text(javaClass.genericSuperclass) }
// Java's own `toString` fails for a type parameter that reflection can't find.
fun text(t: Type?): String = when (t) {
    is ParameterizedType -> "${t.rawType}<${t.actualTypeArguments.joinToString { text(it) }}>"
    is TypeVariable<*> -> "$t of ${(t.genericDeclaration as? Method)?.name}"
    is WildcardType -> "? extends ${text(t.upperBounds[0])}"
    else -> "$t"
}
abstract class Outer<T> : Base<T>() { abstract fun inner(): Any; abstract fun test(value: T): Boolean }
inline fun <T> nestedInLibrary(crossinline block: (T) -> Boolean): Outer<T> = object : Outer<T>() {
    override fun inner(): Any = object : Base<T>() { fun x(value: T) = block(value) }
    override fun test(value: T) = block(value)
}
interface Maker { fun seen(): String }
inline fun <T> innerNames(): Maker = object : Maker { override fun seen() = object : Base<T>() {}.seen }
inline fun <T> bare(): Base<T> = object : Base<T>() {}
inline fun <T> took(crossinline block: () -> T): Base<T> = object : Base<T>() { fun x() = block() }
inline fun <T> token(): Base<T> = object : Base<T>() { override fun toString() = "TT; <T:Ljava/lang/Object;>Ljava/lang/Object; " }
inline fun <T, reified R> token2(): Base<T> = object : Base<T>() { override fun toString() = "TT;TR;" + R::class }
inline fun <reified T> described(): Base<T> = object : Base<T>() { override fun toString() = "TT;" + T::class }
inline fun <T> annotated(): Base<T> = object : Base<T>() { @Named("Ljava/util/List<TT;>;") fun m(): List<T>? = null }
inline fun <T> hiding(): Base<T> = object : Base<T>() { fun <T> same(t: T, list: List<T>): T = t }
inline fun <T, reified R> make(r: R): Base<T> = object : Base<T>() { override fun toString() = "${R::class}" }
inline fun <T> defaultObject(b: Base<T> = object : Base<T>() {}) = b
inline fun <T> defaultObjectAndLambda(b: Base<T> = object : Base<T>() { override fun toString() = "object" }, crossinline f: (Base<T>) -> Base<T> = { it }) = f(b)
val <T : Any> T.asBase: Base<T> inline get() = object : Base<T>() {}
inline val <reified T> T.shown: String get() = T::class.toString()
inline fun <T> bareInGetter(): Base<T> { listOf(1).asBase.seen; return object : Base<T>() {} }
