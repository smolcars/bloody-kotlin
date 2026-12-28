import kotlin.coroutines.*
import l.*

// Library functions that take a value class unboxed before one that is boxed, and a continuation after both.
suspend fun all() {
    println(plain(Size(1f), Size(2f)))
    println(plain(Size(1f), null))
    println(between("a", Size(1f), 2, Size(3f), "b"))
    println(defaults("a"))
    println(defaults("a", Size(3f)))
    println(defaults("a", lift = null))
    println(wide(Id(1), Id(2), Ratio(3.0), null, 4L))
    println(wide(Id(1), null, Ratio(3.0), Ratio(4.0), 5L))
    println(Size(0f).on(Size(1f), null))
    println(Id(0).on(Id(1), Id(2), Id(3)))
    println(Shape().member(Size(1f), null))
    println(with(Shape()) { Size(0f).inside(Size(1f), Size(2f), null) })
    println(Shape().result(Size(1f), Result.success(1), null))
    println(context("c") { named(Size(1f), null) })
    println(SizeTaker().take(Size(1f), Size(2f), null))
    val taker: Taker<Size> = SizeTaker()
    println(taker.take(Size(1f), Size(2f), null))
    println(results(Result.success(1), Result.success(2)))
    println(copied(Size(1f), Size(2f)) { "$it" })
    val plainRef: suspend (Size, Size?) -> String = ::plain
    println(plainRef(Size(1f), Size(2f)))
    val memberRef: suspend (Size, Size?) -> String = Shape()::member
    println(memberRef(Size(1f), Size(2f)))
    println(Delegated(SizeTaker()).take(Size(1f), Size(2f), Size(3f)))
    println(Nullable<Name>().take(Name("a")))
    println(try { Nullable<Name>().take(J.nil(Name("a"))) } catch (e: NullPointerException) { "refused" })
    println(Nullable<Name?>().take(J.nil(Name("a"))))
}
class Delegated(t: Taker<Size>) : Taker<Size> by t
fun main() = ::all.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
// FILE: lib/Lib.kt
package l
@JvmInline value class Size(val value: Float)
@JvmInline value class Id(val value: Long)
@JvmInline value class Ratio(val value: Double)
suspend fun plain(size: Size, lift: Size?) = "$size $lift"
suspend fun between(a: String, size: Size, n: Int, lift: Size?, b: String) = "$a $size $n $lift $b"
suspend fun defaults(name: String, size: Size = Size(1f), lift: Size? = Size(2f)) = "$name $size $lift"
suspend fun wide(id: Id, other: Id?, ratio: Ratio, second: Ratio?, n: Long) = "$id $other $ratio $second $n"
suspend fun Size.on(size: Size, lift: Size?) = "$this $size $lift"
suspend fun Id.on(a: Id, b: Id, c: Id?) = "$this $a $b $c"
context(name: String) suspend fun named(size: Size, lift: Size?) = "$name $size $lift"
class Shape {
    suspend fun member(size: Size, lift: Size?) = "$size $lift"
    suspend fun Size.inside(a: Size, b: Size, c: Size?) = "$this $a $b $c"
    suspend fun result(size: Size, result: Result<Int>, lift: Size?) = "$size $result $lift"
}
suspend fun results(a: Result<Int>, b: Result<Int>?) = "$a $b ${a.getOrNull()}"
suspend inline fun copied(size: Size, lift: Size?, block: (Size) -> String) = block(size) + lift
@JvmInline value class Name(val value: String)
class Nullable<T : Name?> { fun take(value: T): Any? = value }
interface Taker<T> { suspend fun take(value: T, size: Size, lift: Size?): String }
class SizeTaker : Taker<Size> { override suspend fun take(value: Size, size: Size, lift: Size?) = "$value $size $lift" }
// FILE: lib/l/J.java
package l;
public class J { public static <T> T nil(T ignored) { return null; } }
