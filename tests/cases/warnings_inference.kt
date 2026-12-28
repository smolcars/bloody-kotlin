// CASE: generic qualifier on constructor call, with -XXLanguage:+ProhibitGenericQualifiersOnConstructorCalls
// NAMES: -XXLanguage:+ProhibitGenericQualifiersOnConstructorCalls
class Generic<T> {
    class Nested
    inner class Inner
}
fun test() {
    Generic<Int>.Nested()
    Generic<_>.Nested()
    Generic.Nested()
    Generic<String>.Inner()
}
// CASE: generic qualifier on constructor call, with -XXLanguage:-ProhibitGenericQualifiersOnConstructorCalls
// NAMES: -XXLanguage:-ProhibitGenericQualifiersOnConstructorCalls
class Generic<T> {
    class Nested
    inner class Inner
}
fun test() {
    Generic<Int>.Nested()
    Generic<_>.Nested()
    Generic.Nested()
    Generic<String>.Inner()
}
// CASE: object type param bounds
// NAMES:
// OTHER COLUMNS: Main.kt:6:24
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class F
class Box<X : Number>
fun <R> g() {
    val a = object<T : F> {}
    val b = object<T : R, K : Comparable<K>> { fun f(t: T) {} }
    val c = object<T : T> {}
    val d = object<T : Box<String>> {}
}
// CASE: a conversion of an inferred backing field of another type than its property's
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
val a: Int
    field = 3.14
    get() = field.toInt()
val b: Int
    field = 3
    get() = field.toInt()
// CASE: an empty intersection of a call reported as a mismatch
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun interface EventHandler<E : Event> { fun handle(event: E) }
open class Event
open class WrongMouseEvent
fun consumeWrongMouseEvent(event: WrongMouseEvent) {}
fun consumeEventHandler(handler: EventHandler<Event>) {}
fun test() {
    consumeEventHandler(EventHandler(::consumeWrongMouseEvent))
    val h = EventHandler(::consumeWrongMouseEvent)
}
// CASE: an empty intersection of a call whose other type argument isn't inferred
// NAMES:
// OTHER COLUMNS: Main.kt:4:26
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class In<in K>()
fun <T, R : Comparable<R>, K> Iterable<T>.maxOf(selector: (T) -> R, vararg x: In<K>) {}
fun bar() {
    listOf(1, 2, 3).maxOf({ foo }, In<String>(), In<Int>())
    listOf(1, 2, 3).maxOf({ it }, In<String>(), In<Int>())
}
// CASE: bounds in a typealias's expansion: errors, in a constructor call too as of Kotlin 2.5
// NAMES:
// ONLY OURS: Main.kt:6:17: UPPER_BOUND_VIOLATED_IN_TYPEALIAS_EXPANSION
class NumColl<T : Collection<Number>>
class Num<T : Number>
typealias NL<T2> = NumColl<List<T2>>
typealias NA<T> = Num<T>
fun f(x: NL<Any>) {}
val direct = NA<Any>()
val nested = NL<Any>()
// CASE: no cast warning of a bare type without arguments, an error
// NAMES:
fun <E> foo(y: Any) {
    class Outer<F>
    y as Outer<*>
    y as Outer
}
// CASE: useless elvis on error type arguments
// NAMES:
// OTHER COLUMNS: Main.kt:2:12 Main.kt:4:11
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class P<A>(val a: A)
fun f() = P(unresolved)!!
fun g() = [unresolved] ?: 1
fun h() = ::unresolved ?: 1
// CASE: final upper bound
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class F
open class O
enum class E { A }
class G<T>
class GO<out T>
fun <T : F> f1() {}
fun <T : O> f2() {}
fun <T : String?> f3() {}
fun <T : E> f4() {}
fun <T : G<String>> f5() {}
fun <T : GO<String>> f6() {}
fun <T> f7() where T : Int {}
interface I { fun <T : Int> m() }
class Impl : I { override fun <T : Int> m() {} }
fun <@Suppress("FINAL_UPPER_BOUND") T : F> f8() {}
class C<T : Unit>
fun <T> f9() where T : Unresolved,
                   T : F {}
// CASE: platform class type argument
// NAMES:
fun <T> id(t: T) = t
fun f1() = java.lang.Integer::class.java
fun f2() = Integer::class.javaObjectType
fun f3() = id(java.lang.Long::class.java)
fun f4() = listOf(java.lang.Integer::class)
fun f5() = Int::class.java
fun f6() = java.lang.Character::class.java.name
// CASE: useless cast
// NAMES:
fun <T> g(): T = TODO()
fun f(s: String, a: Any) {
    s as String
    a as String
    g<String>() as String
    val x = g() as String
    1 as Int
}
// CASE: generics and platform types
// NAMES:
fun <T> f(t: T, v: T, u: List<T>) {
    t?.hashCode()
    if (v == null) return
    t!!
    System.getProperty("a")!!.length
    System.getProperty("a")?.length
    u.first()!!
}
// CASE: nested bounds
// NAMES:
// OTHER COLUMNS: Main.kt:9:16
fun <T> select(x: T, y: T): T = x
open class Inv<K>
class SubInv<V> : Inv<V>()
fun <K : Number> create(): Inv<K> = TODO()
fun take(x: Inv<String>) {}
fun f() {
    select(SubInv<String>(),
        create())
    take(create())
}
// CASE: unchecked bounds
// NAMES:
// OTHER COLUMNS: Main.kt:13:16 Main.kt:8:5
import kotlin.reflect.KProperty
class Box<V>
fun <T : CharSequence> materialize(): Box<T> = TODO()
operator fun <K : Comparable<K>> Box<K>.provideDelegate(receiver: Any?, property: KProperty<*>): K = TODO()
operator fun <Q> Q.getValue(thisRef: Any?, property: KProperty<*>): Q = TODO()
val test: CharSequence by materialize()
fun local() {
    val x: CharSequence by materialize()
}
interface Sh<V>
enum class En { A }
fun <V, T> some(): String where T : Enum<T>, T : Sh<V> = ""
fun g() = some<En>()
