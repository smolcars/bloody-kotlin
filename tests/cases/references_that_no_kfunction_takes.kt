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

// CASE: a function of which the type variable is only a parameter
// NAMES:
import kotlin.reflect.*
fun <A> show(f: KFunction2<A, Boolean, Int>) = println(f)
fun <A> lists(f: KFunction1<A, List<Boolean>>) = println(f)
fun <A> drops(f: KFunction2<A, Boolean, Unit>) = println(f)
fun <A> any(f: KFunction2<A, Boolean, *>) = println(f)
fun ofInt(a: String, b: Int) = 1
fun ofBoolean(a: String, b: Boolean) = 1
fun units(a: String, b: Boolean) {}
fun ints(b: Int) = listOf(b)
fun main() { show(::ofInt); show(::ofBoolean); lists(::ints) }
fun a1() { drops(::ofInt); drops(::units); any(::ofInt); any(::ofBoolean) }

// CASE: references that would be adapted, whose parameters don't fit
// NAMES:
import kotlin.reflect.*
class C { fun member(b: Int, c: Int = 1) = listOf(1) }
class Made(b: Int, c: Int = 1)
fun String.extension(b: Int, c: Int = 1) = listOf(1)
fun default(b: Int, c: Int = 1) = listOf(1)
fun more(b: Int, c: Int) = listOf(1)
fun early(b: Int = 1, c: Int) = listOf(1)
fun elements(vararg b: Int) = listOf(1)
fun someElements(b: Int, vararg c: Int) = listOf(1)
fun elementsFirst(vararg b: Int, c: Int = 1) = listOf(1)
fun elementsAndMore(vararg b: Int, c: Int) = listOf(1)
fun plain(b: Int) = listOf(1)
fun <T> one(f: KFunction1<Boolean, List<T>>) = println(f.name)
fun <T> two(f: KFunction2<Boolean, Boolean, List<T>>) = println(f.name)
fun <T> onString(f: KFunction2<String, Boolean, List<T>>) = println(f.name)
fun <T> later(f: KSuspendFunction1<Boolean, List<T>>) = println(f.name)
fun <T> array(f: KFunction1<BooleanArray, List<T>>) = println(f.name)
fun <T> made(f: KFunction1<Boolean, T>) = println(f.name)
fun known(f: KFunction1<Boolean, List<Int>>) = println(f.name)
fun knownStrings(f: KFunction1<Boolean, List<String>>) = println(f.name)
fun knownUnit(f: KFunction1<Boolean, Unit>) = println(f.name)
fun knownLater(f: KSuspendFunction1<Boolean, List<Int>>) = println(f.name)
fun knownArray(f: KFunction1<BooleanArray, List<Int>>) = println(f.name)
fun a1() { one(::default); one(::more); one(::early); one(::elements); one(::someElements); one(::elementsFirst); one(::elementsAndMore) }
fun a2() { two(::default); two(::elements); two(::someElements); two(::elementsFirst); two(::elementsAndMore); two(::plain) }
fun a3(c: C) { one(c::member); onString(C::member); onString(String::extension); one(""::extension) }
fun a4() { later(::plain); later(::default); later(::more); later(::elements) }
fun a5() { array(::elements); array(::plain); array(::elementsFirst); made(::Made) }
fun b1(c: C) { known(::default); known(::more); known(::elements); known(c::member) }
fun b2() { knownStrings(::default); knownStrings(::plain); knownUnit(::plain); knownLater(::plain) }
fun b3() { knownArray(::elements); knownArray(::plain); knownArray(::elementsFirst) }
val c1: KFunction1<Boolean, List<Int>> = ::default
val c2: KSuspendFunction1<Boolean, List<Int>> = ::plain
fun c3(): KFunction1<Boolean, List<Int>> = ::elements

// CASE: arrays for a vararg of a reference that doesn't fit
// NAMES:
import kotlin.reflect.*
fun first(vararg x: Int, y: String = "") = 1
fun last(x: Int, vararg y: String) = 1
fun default(x: Int, y: String = "") = 1
suspend fun later(x: Int, y: String = "") = 1
fun twice(f: KFunction2<IntArray, IntArray, Unit>) = println(f)
fun named(f: KFunction2<IntArray, Boolean, Int>) = println(f)
fun more(f: KFunction3<Boolean, Array<String>, Int, Int>) = println(f)
fun one(f: KFunction1<Boolean, Int>) = println(f)
fun <T> arrays(f: KFunction2<Boolean, Array<T>, Int>) = println(f)
fun <T> any(f: KFunction2<Boolean, T, Int>) = println(f)
fun <T> nullable(f: KFunction2<Boolean, T?, Int>) = println(f)
fun <T> given(f: KFunction2<Boolean, T, Int>, x: T) = println(f)
fun main() {
    twice(::first)
    named(::first)
    more(::last)
    arrays(::last)
    any(::last)
    nullable(::last)
    given(::last, "")
    given(::last, arrayOf(""))
    given(::default, arrayOf(""))
    one(::later)
}

// CASE: references that fit without being adapted, and function types that adapt them
import kotlin.reflect.*
fun default(b: Int, c: Int = 1) = listOf(b + c)
fun elements(vararg b: Int) = b.toList()
fun <T> two(f: KFunction2<Int, Int, List<T>>) = f(1, 2)
fun <T> array(f: KFunction1<IntArray, List<T>>) = f(intArrayOf(3, 4))
fun <T> adapts(f: (Int) -> List<T>) = f(5)
fun main() { println(two(::default)); println(array(::elements)); println(adapts(::default)); println(adapts(::elements)) }

// CASE: what is said of a reference that doesn't fit
// REJECT: cannot infer type for type parameter 'T'
// REJECT: C::member is a KFunction2<C, Int, List<Int>>, which doesn't fit KFunction2<Boolean, List<T>, List<T>>
import kotlin.reflect.KFunction2
class C { fun member(b: Int) = listOf(b) }
fun <T> unbound(f: KFunction2<Boolean, List<T>, List<T>>) = println(f.name)
fun main() = unbound(C::member)
