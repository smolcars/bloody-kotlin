// FILE: lib/Lib.kt
package lib

import java.util.concurrent.atomic.AtomicReference

enum class State { START, END }

@JvmInline value class Id<X>(val raw: Long)
@JvmInline value class Flag<X>(val raw: Boolean)
@JvmInline value class Text<X>(val raw: String)

// Values of value classes have no class to cast to
inline fun <reified T> idOf(raw: Long?): Id<T> = if (raw == null) Id<T>(-1) else Id<T>(raw)
inline fun <reified T> idElvis(raw: Id<T>?): Id<T> = raw ?: Id<T>(-1)
inline fun <reified T> flag(raw: Boolean?): Flag<T> = when (raw) { null -> Flag<T>(false); else -> Flag<T>(raw) }
inline fun <reified T> text(raw: String?): Text<T> = try { Text<T>(raw!!) } catch (_: Exception) { Text<T>("none") }

// A `try` with a value from Java
inline fun <reified T : Enum<T>> fromJava(r: AtomicReference<T>): (String) -> T = { try { enumValueOf<T>(it) } catch (_: Exception) { r.get() } }
inline fun <reified T : Enum<T>> nested(r: AtomicReference<T>): (String) -> T = {
    try { if (it == "") r.get() else enumValueOf<T>(it) } catch (_: Exception) { enumValueOf<T>("END") }
}

// Only a branch has the type parameter in its type
inline fun <reified T : Enum<T>> anyIf(d: Enum<*>): (String) -> Enum<*> = { if (it.length > 2) enumValueOf<T>(it) else d }
inline fun <reified T : Enum<T>> anyWhen(d: Enum<*>): (String) -> Enum<*> = { when { it.length > 2 -> enumValueOf<T>(it); else -> d } }
inline fun <reified T : Enum<T>> anyTry(d: Enum<*>): (String) -> Enum<*> = { try { enumValueOf<T>(it) } catch (_: Exception) { d } }
inline fun <reified T : Enum<T>> anyElvis(d: Enum<*>?): (String) -> Enum<*> = { d ?: enumValueOf<T>(it) }
inline fun <reified T : Enum<T>> arrays(d: Array<out Enum<*>>): (String) -> Array<out Enum<*>> = { if (it.isEmpty()) d else enumValues<T>() }
inline fun <reified T : Number> orZero(a: T?): (Any) -> Number = { a ?: 0 }
inline fun <reified T : Number> cast(a: Any): (Boolean) -> Number = { if (it) a as T else 0 }

// Boxes of different classes, without a type parameter
inline fun numbers(crossinline c: () -> Boolean): () -> Number = { if (c()) 1 else 2L }
inline fun numbersTry(crossinline c: () -> Int): () -> Number = { try { c() } catch (_: Exception) { 2.5 } }
inline fun numbersWhen(crossinline c: () -> Int): () -> Number = { when (c()) { 1 -> 1.toByte(); 2 -> 'b'.code; else -> 4f } }
inline fun numbersElvis(crossinline c: () -> Long?): () -> Number = { c() ?: 5 }
inline fun comparable(crossinline c: () -> Int): () -> Comparable<*> = { when (c()) { 1 -> "a"; 2 -> 5; else -> State.END } }
abstract class Source { abstract fun next(): Number }
inline fun source(crossinline c: () -> Boolean): Source = object : Source() {
    override fun next(): Number = if (c()) 1 else 2L
}
// FILE: Main.kt
import java.util.concurrent.atomic.AtomicReference
import lib.*

class Caller(val z: Int) {
    fun numbers() = "${numbers { z == 1 }()} ${numbers { z == 2 }()}"
    fun numbersTry() = "${numbersTry { z }()} ${numbersTry { z / 0 }()}"
    fun numbersWhen() = "${numbersWhen { z }()} ${numbersWhen { z + 1 }()} ${numbersWhen { z + 2 }()}"
    fun numbersElvis() = "${numbersElvis { z.toLong() }()} ${numbersElvis { null }()}"
    fun comparable() = "${comparable { z }()} ${comparable { z + 1 }()} ${comparable { z + 2 }()}"
    fun source() = "${source { z == 1 }.next()} ${source { z == 2 }.next()}"
}

fun main() {
    println("${idOf<String>(3).raw} ${idOf<Int>(null).raw} ${idElvis<String>(null).raw} ${idElvis(idOf<Int>(4)).raw}")
    println("${flag<String>(true).raw} ${flag<Int>(null).raw} ${text<String>("x").raw} ${text<Int>(null).raw}")
    val java = fromJava(AtomicReference(State.START))
    println("${java("END")} ${java("")}")
    val nested = nested(AtomicReference(State.START))
    println("${nested("END")} ${nested("")} ${nested("x")}")
    val functions = listOf(anyIf<State>(State.START), anyWhen<State>(State.START), anyTry<State>(State.START), anyElvis<State>(null))
    println(functions.map { it("END") })
    println(functions.take(3).map { it("") })
    println("${arrays<State>(arrayOf(State.END))("a").size} ${arrays<State>(arrayOf(State.END))("").size}")
    println("${orZero<Int>(3)(4)} ${orZero<Int>(null)(4)} ${cast<Int>(3)(true)} ${cast<Long>(3L)(false)}")
    with(Caller(1)) { println(listOf(numbers(), numbersTry(), numbersWhen(), numbersElvis(), comparable(), source())) }
}
