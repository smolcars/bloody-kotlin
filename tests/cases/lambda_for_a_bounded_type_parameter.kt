// CASE: another number of parameters
// REJECT: expected 2 parameters
class M { fun <T : (Int, Int) -> Int> take(f: T) = "member" }
fun go(take: M.(() -> Int) -> String) = M().take({ 1 })
fun main() = println(go { "value" })

// CASE: another number of parameters, after a default
// REJECT: expected 2 parameters
class M { fun <T : (Int, Int) -> Int> take(p: () -> Int = { 1 }, f: T? = null) = "member" }
fun go(take: M.(() -> Int) -> String) = M().take { 1 }
fun main() = println(go { "value" })

// CASE: function reference
// REJECT: cannot infer type for type parameter
// REJECT: but KFunction0<Int> was expected
class M { fun <T : kotlin.reflect.KFunction0<Int>> take(p: () -> Int = { 1 }, f: T? = null) = "member" }
fun go(take: M.(() -> Int) -> String) = M().take { 1 }
fun main() = println(go { "value" })

// CASE: beside a function of a library
// REJECT: expected 2 parameters
fun <T : (Int, Int) -> Int> repeat(times: Long, p: () -> Int = { 1 }, f: T? = null) { println("own $times") }
fun main() { repeat(run({ 2 })) { x: Int -> x } }

// CASE: no function
class M { fun <U : Number, T : U> take(p: () -> Int = { 1 }, f: T? = null) = "member" }
fun go(take: M.((Int) -> Int) -> String) = M().take { x: Int -> x }
fun main() = println(go { "value" })

// CASE: number
class M { fun <T : Int> take(p: () -> Int = { 1 }, f: T) = "member" }
fun go(take: M.((Int) -> Int) -> String) = M().take { x: Int -> x }
fun main() = println(go { "value" })

// CASE: fits
class M { fun <U : (Int) -> Int, T : U> take(p: String = "", f: T) = "member ${f(1)}" }
fun go(take: M.((Int) -> Int) -> String) = M().take { x: Int -> x }
fun main() = println(go { "value" })

// CASE: beside another type parameter that the expected type decides
class M { fun <T : (Int) -> Int, U> take(f: T, g: (U) -> Unit): U? = null }
fun go(take: M.((Int) -> Int, (Int) -> Unit) -> Int): Int? = M().take({ it }) { }
fun main() = println(go { _, _ -> 2 })

// CASE: of the class of an unknown receiver
class M<T : () -> Int> { fun take(f: T) = 1 }
fun go(m: M<*>, take: M<*>.(() -> Int) -> Int) = m.take { 1 }
fun main() = println(go(M<() -> Int>()) { 2 })

// CASE: of the class of a known receiver
class M<T : Function<Int>> { fun take(p: String = "", f: T) = "member" }
fun go(take: M<(Int, Int) -> Int>.((Int) -> Int) -> String) = M<(Int, Int) -> Int>().take { x: Int -> x }
fun main() = println(go { "value" })

// CASE: with a bound that a projected receiver gives
class M<T : (Int, Int) -> Int> { fun <X : T> take(p: String = "", f: X) = "member" }
fun go(m: M<*>, take: M<*>.((Int) -> Int) -> String) = m.take { x: Int -> x }
fun main() = println(go(M<(Int, Int) -> Int>()) { "value" })

// CASE: of the class of a receiver that takes functions
class M<T> { fun take(p: String = "", f: T) = "member" }
fun none(m: M<in (Int) -> Int>, take: M<in (Int) -> Int>.(() -> Int) -> String) = m.take { 1 }
fun one(m: M<in (Int) -> Int>, take: M<in (Int) -> Int>.((Int) -> Int) -> String) = m.take { x: Int -> x }
fun main() { println(none(M()) { "value" }); println(one(M()) { "value" }) }

// CASE: of the class of a receiver that takes functions, beside another member
// REJECT: type mismatch
class M<T> { fun take(f: T) = 1; fun take(p: Int = 0, f: (Int) -> Int) = 3 }
fun go(m: M<in (Int) -> Int>, take: M<in (Int) -> Int>.(() -> Int) -> String): String = m.take { 1 }
fun main() = println(go(M()) { "value" })

// CASE: with a bound that a receiver of numbers gives
class M<T> { fun <X : T> take(p: Int = 0, f: X) = "member" }
fun go(m: M<in Int>, take: M<in Int>.(() -> Int) -> String) = m.take { 1 }
fun main() = println(go(M<Int>()) { "value" })

// CASE: of the class of a receiver that takes references
import kotlin.reflect.*
fun one() = 1
val number = 1
class M<T> { fun <X : T> take(f: X) = "member" }
fun function(m: M<in KFunction<Int>>, take: M<*>.(() -> Int) -> String) = m.take(::one)
fun property(m: M<in KProperty<Int>>, take: M<*>.(() -> Int) -> String) = m.take(::number)
fun main() { println(function(M()) { "value" }); println(property(M()) { "value" }) }

// CASE: of the class of a receiver that takes functions, with a written type argument
class M<T> {
    fun <X : T> take(f: X) = "bounded"
    fun <X> take(p: Int = 0, f: X) = "other"
    fun <X : T> only(f: X) = "bounded"
    fun only(i: Int) = "other"
}
fun go(m: M<in () -> Int>) {
    println(m.take<() -> Int> { 1 })
    println(m.only<() -> Int> { 1 })
}
fun main() = go(M())

// CASE: of the class of a projected receiver, with another argument of that type
class Box<X>(val x: X)
class M<T> {
    fun <X : T> take(a: X, f: X) = "member"
    fun <X : T> boxed(a: Box<X>, f: X) = "member"
    fun <Y, X : T> unlinked(a: Y, p: Int = 0, f: X) = "member"
    fun <X : T> listed(a: List<X>, p: Int = 0, f: X) = "member"
}
fun first(m: M<in () -> Int>, f: () -> Int, take: M<*>.(() -> Int, () -> Int) -> String) = m.take(f) { 1 }
fun second(m: M<in () -> Int>, f: () -> Int, boxed: M<*>.(Box<() -> Int>, () -> Int) -> String) = m.boxed(Box(f)) { 1 }
fun third(m: M<in () -> Int>, f: () -> Int, unlinked: M<*>.(() -> Int, () -> Int) -> String) = m.unlinked(f) { 1 }
fun fourth(m: M<in () -> Int>, listed: M<*>.(List<() -> Int>, () -> Int) -> String) = m.listed(emptyList()) { 1 }
fun fifth(m: M<out () -> Int>, f: () -> Int, boxed: M<*>.(Box<() -> Int>, () -> Int) -> String) = m.boxed(Box(f)) { 1 }
fun main() {
    println(first(M(), { 2 }) { _, _ -> "value" })
    println(second(M(), { 2 }) { _, _ -> "value" })
    println(third(M(), { 2 }) { _, _ -> "value" })
    println(fourth(M()) { _, _ -> "value" })
    println(fifth(M(), { 2 }) { _, _ -> "value" })
}

// CASE: of the class of a projected receiver, with another argument that gives the lambda's type
class M<T> { fun <X : T> take(a: X, f: X) = "member $a".length }
fun unit(m: M<in () -> Unit>, f: () -> Unit) = m.take(f) { 1 } > 0
fun long(m: M<in () -> Long>, f: () -> Long) = m.take(f) { 1 } > 0
fun parameter(m: M<in (Int) -> Int>, f: (Int) -> Int) = m.take(f) { it + 1 } > 0
fun wider(m: M<in () -> Any>, f: () -> Int) = m.take(f) { "x" } > 0
fun main() = println(listOf(unit(M()) { }, long(M()) { 1 }, parameter(M()) { it }, wider(M()) { 1 }))

// CASE: of the class of a receiver that takes other values
fun one() = 1
class M<T> {
    fun <X : T> take(a: X, p: Int = 0, f: () -> Unit) = "member"
    fun <X : T> given(a: (X) -> Unit, f: X) = "member"
}
fun reference(m: M<in Int>, take: M<*>.(() -> Int, () -> Unit) -> String) = m.take(::one) { }
fun string(m: M<in Int>, take: M<*>.(String, () -> Unit) -> String) = m.take("a") { }
fun declared(m: M<in () -> Int>, given: M<*>.((() -> Int) -> Unit, () -> Int) -> String) = m.given({ _: () -> Int -> }) { 1 }
fun main() {
    println(reference(M()) { _, _ -> "value" })
    println(string(M()) { _, _ -> "value" })
    println(declared(M()) { _, _ -> "value" })
}

// CASE: of the class of a receiver that takes functions, with a written type argument for its bound
class M<T> {
    fun <Y : T, X : Y> take(f: X) = "bounded"
    fun <Y, X> take(p: Int = 0, f: X) = "other"
}
fun go(m: M<in () -> Int>) = m.take<() -> Int, _> { 1 }
fun main() = println(go(M()))

// CASE: of a type parameter that an argument for a list doesn't fit
class M<T> { fun <Y : T, X : Y> take(a: List<X>, p: Int = 0, f: () -> Unit) = "member" }
fun go(m: M<() -> Int>, take: M<*>.(Any, () -> Unit) -> String) = m.take(listOf(1)) { }
fun main() = println(go(M()) { _, _ -> "value" })

// CASE: of two members that a reference fits neither of
fun one() = 1
class M {
    fun <X : Number> take(a: X, p: Int = 0, f: () -> Int) = "first"
    fun <X : Number> take(a: X, p: Int = 0, f: Any) = "second"
}
fun go(m: M, take: M.(() -> Int, () -> Int) -> String) = m.take(::one) { 1 }
fun main() = println(go(M()) { _, _ -> "value" })

// CASE: that returns what isn't within the bound
// REJECT: type mismatch
class Sink<in X>
class M { fun <X : List<Int>> take(a: Sink<X>, p: Int = 0, f: () -> X) = "member" }
fun go(m: M, take: M.(Any, (Int) -> Int) -> String) = m.take(Sink<Any>()) { "x" }
fun main() = println(go(M()) { _, _ -> "value" })

// CASE: of a function that takes a value of a projected receiver
fun one() = 1
class M<T>(val x: T, val use: (T) -> Unit) {
    fun take(a: (T) -> Unit, p: Int = 0, f: () -> Unit) = a(x)
    fun <X : () -> T> bounded(a: X, p: Int = 0, f: () -> Unit) = use(a())
    fun each(p: Int = 0, f: (T) -> Unit) = f(x)
}
fun parameter(m: M<*>, take: M<*>.((Int) -> Unit, () -> Unit) -> Unit) = m.take({ i: Int -> println(i) }) { }
fun bound(m: M<*>, bounded: M<*>.(() -> Int, () -> Unit) -> Unit) = m.bounded(::one) { }
fun lambda(m: M<out String>, each: M<*>.((String) -> Unit) -> Unit) = m.each { println(it.length) }
fun main() {
    val m = M("str") { println(it.length) }
    parameter(m) { _, _ -> println("value") }
    bound(m) { _, _ -> println("value") }
    lambda(m) { println("value") }
}

// CASE: whose bounds all lead to each other
interface Mark<A, B, C, D, E, F, G, H, I, J, K, L>
class Item : Mark<Item, Item, Item, Item, Item, Item, Item, Item, Item, Item, Item, Item>
class M {
    fun <
        A : Mark<A, B, C, D, E, F, G, H, I, J, K, L>,
        B : Mark<A, B, C, D, E, F, G, H, I, J, K, L>,
        C : Mark<A, B, C, D, E, F, G, H, I, J, K, L>,
        D : Mark<A, B, C, D, E, F, G, H, I, J, K, L>,
        E : Mark<A, B, C, D, E, F, G, H, I, J, K, L>,
        F : Mark<A, B, C, D, E, F, G, H, I, J, K, L>,
        G : Mark<A, B, C, D, E, F, G, H, I, J, K, L>,
        H : Mark<A, B, C, D, E, F, G, H, I, J, K, L>,
        I : Mark<A, B, C, D, E, F, G, H, I, J, K, L>,
        J : Mark<A, B, C, D, E, F, G, H, I, J, K, L>,
        K : Mark<A, B, C, D, E, F, G, H, I, J, K, L>,
        L : Mark<A, B, C, D, E, F, G, H, I, J, K, L>,
    > take(a: A, p: Int = 0, f: () -> Unit) = "member"
}
fun go(take: M.(Item, () -> Unit) -> String) = M().take(Item()) { }
fun main() = println(go { _, _ -> "value" })
