// A class in a lambda or an object of an inline function is copied with it: it gets the type arguments of the calls that the outermost one
// is made for. Otherwise it stays the inline function's.
// FILE: Own.kt
import java.lang.reflect.*

fun text(t: Type): String = when (t) {
    is ParameterizedType -> "${(t.rawType as Class<*>).simpleName}<${t.actualTypeArguments.joinToString { text(it) }}>"
    is TypeVariable<*> -> "$t of ${(t.genericDeclaration as? Method)?.name}"
    is WildcardType -> "? extends ${text(t.upperBounds[0])}"
    else -> "$t"
}
abstract class Own<T> { val seen get() = text(javaClass.genericSuperclass) }
interface Maker { fun seen(): String }

// FILE: Part.kt
@file:JvmMultifileClass
@file:JvmName("Parts")
inline fun <T, reified R> inPart(r: R): Own<T> = object : Own<T>() {}

// FILE: Main.kt
import kotlin.coroutines.*

inline fun <T, reified R> inLambda(r: R): () -> Own<T> = { object : Own<T>() {} }
inline fun <T, reified R> usedInObject(r: R): () -> Own<T> = { object : Own<T>() { override fun toString() = "${R::class}" } }
inline fun <T, reified R> usedInLambda(r: R): () -> Own<T> = { println(R::class); object : Own<T>() {} }
inline fun <reified T> usedAndNamed(): () -> Own<List<T>> = { println(T::class); object : Own<List<T>>() {} }
inline fun <T, reified R> inTwoLambdas(r: R): () -> (() -> Own<T>) = { { object : Own<T>() {} } }
inline fun <T, reified R> usedInOuterLambda(r: R): () -> (() -> Own<T>) = { println(R::class); { object : Own<T>() {} } }
inline fun <T, reified R> inSuspendLambda(r: R): suspend () -> Own<T> = { object : Own<T>() {} }
inline fun <S, reified Q> passedOn(q: Q) = usedInLambda<List<S>, Q>(q)
fun <T> withOtherT() = inLambda<Int, String>("")().seen

inline fun <T, reified R> inObject(r: R): Maker = object : Maker {
    override fun seen() = object : Own<T>() {}.seen
    override fun toString() = "${R::class}"
}
inline fun <T, reified R> onlyInner(r: R): Maker = object : Maker {
    override fun seen() = object : Own<T>() { override fun toString() = "${R::class}" }.seen
}
inline fun <reified T> inMember(): Maker = object : Maker {
    override fun seen() = object : Own<T>() { fun list(): List<T>? = null }.run { seen + text(javaClass.getMethod("list").genericReturnType) }
    override fun toString() = "${T::class}"
}
inline fun <T, reified R> besideBlock(r: R, crossinline block: () -> Unit): Maker = object : Maker {
    override fun seen() = object : Own<T>() {}.run { block(); seen }
    override fun toString() = "${R::class}"
}
inline fun <T, reified R> inLambdaOfObject(r: R): Maker = object : Maker {
    override fun seen() = { object : Own<T>() {} }().seen
    override fun toString() = "${R::class}"
}
// The object of a function that is called there is copied along.
inline fun <T, reified R> unused(r: R): Own<T> = object : Own<T>() {}
inline fun <T, reified R> callsOther(r: R): Maker = object : Maker {
    override fun seen() = unused<T, String>("").seen
    override fun toString() = "${R::class}"
}

fun main() {
    println(inPart<Int, String>("").seen)
    println(inLambda<Int, String>("")().seen)
    println(usedInObject<Int, String>("")().run { seen + this })
    println(usedInLambda<Int, String>("")().seen)
    println(usedAndNamed<Int>()().seen)
    println(inTwoLambdas<Int, String>("")()().seen)
    println(usedInOuterLambda<Int, String>("")()().seen)
    val lambda = inSuspendLambda<Int, String>("")
    lambda.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrThrow().seen) })
    println(passedOn<Int, String>("")().seen)
    println(withOtherT<Long>())

    println(inObject<Int, String>("").run { seen() + this })
    println(onlyInner<Int, String>("").seen())
    println(inMember<Int>().run { seen() + this })
    println(besideBlock<Int, String>("") { println("block") }.run { seen() + this })
    println(inLambdaOfObject<Int, String>("").run { seen() + this })
    println(callsOther<Int, Long>(1).run { seen() + this })
}
