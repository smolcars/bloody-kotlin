// kotlinc creates an object after it evaluated the constructor's arguments, and
// so initializes the class after them, if their code starts with an empty stack:
// a try, a loop or an inlined lambda's code does, also in an inline function
// that they call as an operator, a property or a reference's receiver.
fun say(x: Int): Int { print("argument "); return x }
val enabled = say(1) == 1
val value: () -> Int = { say(1) }

open class Base(val value: Any?)
class Number(val n: Int) {
    fun show() = n
    val twice get() = n * 2
}

inline fun number(n: Int): Number = try { Number(say(12) / n) } catch (e: ArithmeticException) { Number(0) }
inline operator fun Number.plus(o: Number) = try { say(n / o.n) } catch (e: ArithmeticException) { 0 }
inline operator fun Number.compareTo(o: Number) = try { say(n / o.n) } catch (e: ArithmeticException) { 0 }
inline operator fun Number.contains(o: Int) = try { say(n / o) > 0 } catch (e: ArithmeticException) { false }
inline operator fun Number.unaryMinus() = try { say(-n) } finally { print("finally ") }
inline operator fun Number.get(i: Int) = try { say(n / i) } finally { print("finally ") }
inline operator fun Number.invoke(i: Int) = try { say(n / i) } finally { print("finally ") }
inline var Number.half: Int
    get() = try { say(n / 2) } finally { print("finally ") }
    set(value) { try { say(value / 2) } finally { print("finally ") } }
inline val top: Int get() = try { say(1) } finally { print("finally ") }

inline fun simple(x: Int): Int { if (x == 0) return 0; return say(x) }
inline fun calls(x: Int) = simple(x) + number(x).n
inline fun sum(n: Int): Int { var s = say(0); for (i in 1..n) s += i; return s }
inline fun runs(block: () -> Int) = block()
inline fun own() = runs { say(1) }
inline fun defaults(block: () -> Int = { say(1) }) = block()
inline fun unused(block: () -> Int) = say(2)
inline fun immediate(crossinline block: () -> Int) = { block() }()
inline fun later(crossinline block: () -> Int) = object { fun run() = block() }.run()

class C0(val x: Any?) { companion object { init { print("class ") } } }
class C1(val x: Any?) { companion object { init { print("class ") } } }
class C2(val x: Any?) { companion object { init { print("class ") } } }
class C3(val x: Any?) { companion object { init { print("class ") } } }
class C4(val x: Any?) { companion object { init { print("class ") } } }
class C5(val x: Any?) { companion object { init { print("class ") } } }
class C6(val x: Any?) { companion object { init { print("class ") } } }
class C7(val x: Any?) { companion object { init { print("class ") } } }
class C8(val x: Any?) { companion object { init { print("class ") } } }
class C9(val x: Any?) { companion object { init { print("class ") } } }
class C10(val x: Any?) { companion object { init { print("class ") } } }
class C11(val x: Any?) { companion object { init { print("class ") } } }
class C12(val x: Any?) { companion object { init { print("class ") } } }
class C13(val x: Any?) { companion object { init { print("class ") } } }
class C14(val x: Any?) { companion object { init { print("class ") } } }
class C15(val x: Any?) { companion object { init { print("class ") } } }
class C16(val x: Any?) { companion object { init { print("class ") } } }
class C17(val x: Any?) { companion object { init { print("class ") } } }
class C18(val x: Any?) { companion object { init { print("class ") } } }
class C19(val x: Any?) { companion object { init { print("class ") } } }
class C20(val x: Any?) { companion object { init { print("class ") } } }
class C21(val x: Any?) { companion object { init { print("class ") } } }
class C22(val x: Any?) { companion object { init { print("class ") } } }
class C23(val x: Any?) { companion object { init { print("class ") } } }
class C24(val x: Any?) { companion object { init { print("class ") } } }
class C25(val x: Any?) { companion object { init { print("class ") } } }
class C26(val x: Any?) { companion object { init { print("class ") } } }
class C27(val x: Any?) { companion object { init { print("class ") } } }

enum class Entry(val f: () -> Int) { A(number(3)::show), B(number(4)::show) { override fun toString() = "b" } }
annotation class Mark(val n: Int)

fun main() {
    println(enabled)
    C0(number(3)::show); println("reference")
    C1(number(3)::twice); println("reference to a property")
    C2(number(3)::class); println("class")
    C3(Number(6) + Number(3)); println("plus")
    C4(Number(6) < Number(3)); println("compareTo")
    C5(1 in Number(3)); println("contains")
    C6(when (1) { in Number(3) -> 1; else -> 2 }); println("when")
    C7(-Number(3)); println("unaryMinus")
    C8(Number(6)[3]); println("get")
    C9(Number(6)(3)); println("invoke")
    C10(Number(3).half); println("property")
    C11("${Number(3).half}"); println("text")
    C12(top); println("own property")
    C13(if (enabled) { Number(3).half = 2; 1 } else 2); println("setter")
    C14(object : Base(number(3)) {}.value); println("object")
    C15({ number(3) }()); println("called lambda")
    C16(calls(2)); println("nested")
    C17(sum(3)); println("loop")
    C18(defaults()); println("default")
    C19(immediate { say(1) }); println("crossinline")
    C20(listOf(1).filterIsInstance<String>().size + say(0)); println("library loop")
    C21(simple(1)); println("no try")
    C22(own()); println("own lambda")
    C23(unused { say(1) }); println("uncalled lambda")
    C24(later { say(1) }); println("lambda in an object")
    C25(runs(value)); println("function value")
    C26(listOf(say(1)).orEmpty()); println("library call")
    C27(listOf(say(1)).sortedBy { it }); println("sorted")
    println(Entry.A.f() + Entry.B.f())
    println(Mark(Number(6) + Number(3)).n)
}
