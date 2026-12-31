// A function whose parameters aren't those of a generic `KFunction1<Boolean, List<T>>` doesn't fit it whatever `T` is. kotlinc says so at the
// reference, beside the `T` that nothing gives, and also if the function's own body has an error.
// CASE: references to builders that fit
import kotlin.reflect.KFunction1
fun before(b: Boolean) = buildList { add(1); if (b) removeFirst() else add(42) }
fun whenBefore(b: Boolean) = buildList { add(1); when { b -> removeLast(); else -> "s" } }
inline fun <reified T> show(f: KFunction1<Boolean, List<T>>) = println("${f.name} ${T::class} ${f(true)} ${f(false)}")
fun main() { show(::before); show(::whenBefore) }

// CASE: references to one builder that doesn't fit, the first
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
import kotlin.reflect.KFunction1
fun before(b: Int) = buildList { add(1); if (b) removeFirst() else add(42) }
fun whenBefore(b: Boolean) = buildList { add(1); when { b -> removeLast(); else -> "s" } }
inline fun <reified T> show(f: KFunction1<Boolean, List<T>>) = println(f.name)
fun main() { show(::before); show(::whenBefore) }

// CASE: references to one builder that doesn't fit, the second
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
import kotlin.reflect.KFunction1
fun before(b: Boolean) = buildList { add(1); if (b) removeFirst() else add(42) }
fun whenBefore(b: Int) = buildList { add(1); when { b -> removeLast(); else -> "s" } }
inline fun <reified T> show(f: KFunction1<Boolean, List<T>>) = println(f.name)
fun main() { show(::before); show(::whenBefore) }

// CASE: references to two builders that don't fit
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
import kotlin.reflect.KFunction1
fun before(b: Int) = buildList { add(1); if (b) removeFirst() else add(42) }
fun whenBefore(b: Int) = buildList { add(1); when { b -> removeLast(); else -> "s" } }
inline fun <reified T> show(f: KFunction1<Boolean, List<T>>) = println(f.name)
fun main() { show(::before); show(::whenBefore) }

// CASE: references without builders that don't fit
// NAMES:
import kotlin.reflect.*
fun <T> show(f: KFunction1<Boolean, List<T>>) = println(f.name)
fun <T> pass(f: KFunction1<Boolean, List<T>>): List<T> = f(true)
fun <T> beside(x: T, f: KFunction1<Boolean, List<T>>) = println(x)
fun <T> two(f: KFunction1<Boolean, List<T>>, g: KFunction1<Boolean, List<T>>) = println(1)
fun <A> first(f: KFunction1<List<A>, Int>) = println(f.name)
fun <T> suspends(f: KSuspendFunction1<Boolean, List<T>>) = println(f.name)
fun <T> anyCount(f: KFunction<List<T>>) = println(f.name)
fun <T> projected(f: KFunction1<Boolean, out List<T>>) = println(f.name)
fun <T> unbound(f: KFunction2<Boolean, List<T>, List<T>>) = println(f.name)
fun strings(f: KFunction1<Boolean, List<String>>) = println(f.name)
fun ofInt(b: Int): List<Int> = listOf(b)
fun wrong(b: Int) = if (b) listOf(1) else listOf(2)
fun wrongAlone(b: Boolean) = if (1) listOf(b) else listOf(b)
fun unknown(b: Int) = nope
fun unknownAlone(b: Boolean) = listOf(nope)
fun ofBoolean(b: Boolean) = listOf(b)
fun none() = listOf(1)
fun more(b: Boolean, c: Int) = listOf(c)
fun oneInt(b: Boolean) = 1
fun aSet(b: Boolean) = setOf(1)
fun length(x: Int) = x
fun default(b: Boolean, c: Int = 1) = listOf(c)
fun elements(vararg b: Boolean) = listOf(1)
suspend fun later(b: Int) = listOf(b)
class C { fun member(b: Int) = listOf(b); fun fits(b: Boolean) = listOf(b) }
val property = 1

fun a1() = show(::ofInt)
fun a2() = show(::wrong)
fun a3() = show(::wrongAlone)
fun a4() = show(::unknown)
fun a5() = show(::unknownAlone)
fun a6() { show(::none); show(::more) }
fun a7() { show(::oneInt); show(::aSet) }
fun a8() { show(::default); show(::elements) }
fun a9(c: C) { show(c::member); show(C::member); show(c::fits) }
fun a10() = show(::property)
fun a11() = show(
    ::ofInt
)
fun b1() { val x: List<Int> = pass(::ofInt); println(x) }
fun b2() { val x: List<String> = pass(::ofInt); println(x) }
fun b3() = println(listOf(pass(::ofInt)))
fun b4() { beside(1, ::ofInt); beside("", ::ofInt) }
fun b5() { two(::ofInt, ::ofBoolean); two(::ofBoolean, ::ofInt); two(::ofInt, ::ofInt); two(::ofBoolean, ::ofBoolean) }
fun b6() { first(::length); strings(::ofInt) }
fun b7() { suspends(::later); suspends(::ofBoolean); show(::later) }
fun b8() { anyCount(::ofInt); anyCount(::oneInt) }
fun b9() { val x: Int = ""; show(::ofInt); val y: Int = "" }
fun c1() { projected(::ofInt); projected(::unknown); projected(::unknownAlone); projected(::ofBoolean) }
fun c2() = unbound(C::member)

// CASE: what is said of a reference that doesn't fit
// REJECT: cannot infer type for type parameter 'T'
// REJECT: C::member is a KFunction2<C, Int, List<Int>>, which doesn't fit KFunction2<Boolean, List<T>, List<T>>
import kotlin.reflect.KFunction2
class C { fun member(b: Int) = listOf(b) }
fun <T> unbound(f: KFunction2<Boolean, List<T>, List<T>>) = println(f.name)
fun main() = unbound(C::member)
