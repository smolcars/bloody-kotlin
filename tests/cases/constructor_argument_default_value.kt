// WRONG CLASSES: starts with 3 values on the stack
// The default value of an omitted argument is a part of an inline function's
// code: a try, a loop or a lambda's code in it starts with an empty stack, so
// kotlinc creates the object, and initializes its class, after the arguments.
// FILE: lib/Lib.kt
package lib

fun say(x: Int): Int { print("argument "); return x }

inline fun tries(x: Int = try { say(1) } catch (e: Exception) { 2 }) = x
inline fun loops(a: Int, x: Int = run { var s = 0; for (i in 1..2) s += say(i); s }) = a + x
inline fun plain(x: Int = say(1), y: Int = 2) = x + y
inline fun uses(block: () -> Int, x: Int = block()) = x
inline fun passes(block: () -> Int, other: () -> Int = { say(1) }) = block() + other()
class Member(val n: Int) {
    inline fun loops(x: Int = run { var s = n; for (i in 1..2) s += say(i); s }) = x
}

context(c: Int) inline fun inContext(block: () -> Int) = c + block()
context(c: Int, s: String) inline fun Int.inContexts(noinline before: () -> Int, block: (Int) -> Int = { say(it) }) =
    this + c + s.length + before() + block(this)
context(c: Int) inline fun defaults(x: Int = 0, y: Int = run { var s = c; for (i in 1..2) s += say(i); s }) = x + y
context(c: Int) inline fun unused(x: Int = 0, y: Int = run { var s = c; for (i in 1..2) s += say(i); s }) = x + y
// FILE: Main.kt
import kotlin.coroutines.*
import lib.*

inline fun ownTries(x: Int = try { say(1) } catch (e: Exception) { 2 }) = x
inline fun ownUses(block: () -> Int, x: Int = block()) = x
inline fun ownInObject(crossinline block: () -> Int, noinline other: () -> Int = { block() }) = other()
inline fun ownForwards(block: () -> Int) = ownUses(block)
inline fun ownUnused(crossinline block: () -> Int, noinline other: () -> Int = { block() }) = say(3)
context(c: Int) inline fun ownContext(block: () -> Int, x: Int = block()) = c + x

class C0(val x: Int) { companion object { init { print("class ") } } }
class C1(val x: Int) { companion object { init { print("class ") } } }
class C2(val x: Int) { companion object { init { print("class ") } } }
class C3(val x: Int) { companion object { init { print("class ") } } }
class C4(val x: Int) { companion object { init { print("class ") } } }
class C5(val x: Int) { companion object { init { print("class ") } } }
class C6(val x: Int) { companion object { init { print("class ") } } }
class C7(val x: Int) { companion object { init { print("class ") } } }
class C8(val x: Int) { companion object { init { print("class ") } } }
class C9(val x: Int) { companion object { init { print("class ") } } }
class C10(val x: Int) { companion object { init { print("class ") } } }
class C11(val x: Int) { companion object { init { print("class ") } } }
class C12(val x: Int) { companion object { init { print("class ") } } }
class C13(val x: Int) { companion object { init { print("class ") } } }
class C14(val x: Int) { companion object { init { print("class ") } } }
class C15(val x: Int) { companion object { init { print("class ") } } }
class C16(val x: Int) { companion object { init { print("class ") } } }
class C17(val x: Int) { companion object { init { print("class ") } } }
class C18(val x: Int) { companion object { init { print("class ") } } }
class C19(val x: Int) { companion object { init { print("class ") } } }
class C20(val x: Int) { companion object { init { print("class ") } } }
class C21(val x: Int) { companion object { init { print("class ") } } }

fun number(s: String) = try { s.toInt() } finally { print("finally ") }
var paused: Continuation<Unit>? = null
suspend fun pause(x: Int): Int { suspendCoroutine<Unit> { paused = it }; return x }
suspend fun suspending() = with(10) { C21(inContext { pause(1) + try { pause(2) } finally { print("finally ") } }).x }

fun main() {
    println(C0(tries()).x)
    println(C1(loops(1)).x)
    println(C2(plain()).x)
    println(C3(plain(y = 3)).x)
    println(C4(loops(1, say(5))).x)
    println(C5(uses({ say(1) })).x)
    println(C6(uses({ try { number("a") } catch (e: Exception) { 4 } })).x)
    println(C7(passes({ say(2) })).x)
    println(C8(Member(3).loops()).x)
    println(C9(ownTries()).x)
    println(C10(ownUses({ try { number("a") } catch (e: Exception) { 4 } })).x)
    println(C11(ownForwards({ say(1) })).x)
    println(C12(ownInObject({ say(1) })).x)
    println(C13(ownForwards { try { number("a") } catch (e: Exception) { 4 } }).x)
    println(C14(ownUnused({ say(1) })).x)
    println(C15(ownUses({ say(1) }, say(2))).x)
    context(10, "text") {
        println(C16(inContext { try { number("a") } catch (e: Exception) { 4 } }).x)
        println(C17(3.inContexts({ say(1) })).x)
        println(C18(3.inContexts({ say(1) }) { try { number("a") } catch (e: Exception) { it } }).x)
        println(C19(defaults()).x)
        println(C20(unused(y = say(2))).x)
        println(ownContext({ say(1) }))
    }
    suspend { println(suspending()) }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    while (paused != null) { val next = paused; paused = null; next?.resume(Unit) }
}
