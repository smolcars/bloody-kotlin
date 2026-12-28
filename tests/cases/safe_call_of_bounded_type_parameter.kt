// The `invoke` of a value of a type parameter is that of its bounds. If it has type parameters, the expected type still says what they are.
open class Make { operator fun <T> invoke(x: T): List<T> = listOf(x) }
open class Both : (Int) -> Long { override fun invoke(x: Int) = x.toLong(); operator fun <T> invoke(x: T, y: Int): List<T> = listOf(x) }
open class Plain { operator fun invoke(x: Int): () -> Unit = { println("plain $x") } }
fun interface Handler { fun handle() }

class Box<F>(val make: F)
class MakeBox<F : Make>(val make: F) { fun longs(other: MakeBox<F>?): List<Long>? = other?.make(3) }

val <F> Box<F>.same: F get() = make

fun on(x: List<Long>?) = "longs $x"
fun on(x: Any?) = "any $x"
fun number(x: Long?) = "long $x"
fun number(x: Any?) = "any $x"
fun take(h: Handler?): String { h?.handle(); return "handler" }
fun take(a: Any?) = "any"

fun <F : Make> call(box: Box<F>?) = on(box?.make(3))
fun <F : Make, G : F> callBelow(box: Box<G>?): List<Long>? = box?.make(4)
fun <F : Make> callExtension(box: Box<F>?): List<Long>? = box?.same(5)
fun <F : Both> callBoth(box: Box<F>?): List<Long>? = box?.make(6, 1)
fun <F : Both> callFunction(box: Box<F>?) = number(box?.make(7) ?: 8)
fun <F : (Int) -> Long> callBound(box: Box<F>?) = number(box?.make(7) ?: 8)
fun <F : Plain> callPlain(box: Box<F>?, f: () -> Unit) = take(box?.make(9) ?: f)

fun main() {
    println(call(Box(Make())))
    println(MakeBox(Make()).longs(MakeBox(Make())))
    println(callBelow(Box(Make())))
    println(callExtension(Box(Make())))
    println(callBoth(Box(Both())))
    println(callFunction(Box(Both())))
    println(callFunction<Both>(null))
    println(callBound(Box { x: Int -> x * 2L }))
    println(callPlain(Box(Plain())) { println("f") })
    println(callPlain<Plain>(null) { println("f") })
}
