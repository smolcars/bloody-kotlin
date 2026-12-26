// Kotlin loses the names around a dot with space beside it: this is the root package.
package a
    .b

import kotlin.collections
    .ArrayDeque
import kotlin
    .collections
    .*

annotation class Inj
annotation class Num(val x: Int = 1)
class Close@Inj constructor(val x: Int)
class Closer<T>@Inj@Num(2) internal constructor(val x: T)
class Private private@Num(3) constructor(val x: Int) { companion object { val one = Private(9) } }

sealed class S { object A : S(); object B : S(); class N { object C } }
fun guard(a: Any?, b: Any) = when (a) {
    is Int
        if b is Int -> 1
    is String if b is String -> 2
    is Long
    if b is Long
    -> 4
    null
        if b == 1 -> 5
    in listOf(4.0, 5.0)
        if b == 2 -> 6
    else
        if b == 3 -> 7
    else -> 8
}
fun name(s: Any) = when (s) {
    is S
        .A -> 1
    S
        .B -> 2
    is S
        .N.C -> 3
    else -> 4
}
fun S
    .N
    .ext(s: Any): S
    .A? = s as? S
    .A
val S
    .A
    .p get() = listOf<S
    .A>(this).size

fun S.N?.q() = "q"

fun main() {
    println(ArrayDeque(listOf(1)))
    println("${Close(3).x} ${Closer(4).x} ${Private.one.x} ${Closer::class.java.constructors[0].annotations.size}")
    println(listOf(guard(1, 1), guard("", ""), guard(2L, 3L), guard(null, 1), guard(4.0, 2), guard('a', 3), guard(1, "")))
    println(listOf(name(S.A), name(S.B), name(S.N.C), name(1)))
    println("${S.N().ext(S.A) == S.A} ${S.N().ext(S.B)} ${S.A.p}")
    try { throw java.lang.IllegalStateException("caught") } catch (e: java
        .lang
        .IllegalStateException) { println(e.message) }
    val r = S
        .A::class
    println(r.java.name)
    L@ @Suppress("x") val q = S.N ? ? :: q
    M@ fun back(x: Int): Int { return@M x + 1 }
    println(q(null) + back(1))
}
