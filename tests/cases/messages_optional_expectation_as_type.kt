// MESSAGES: -Xmulti-platform -Xexpect-actual-classes -opt-in=kotlin.ExperimentalMultiplatform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/Common.kt,jvm:$SRC/Main.kt
// Common code can't use such a class as a type or create it either. Only a class literal can name it.
// FILE: Common.kt
package p

@OptionalExpectation
expect annotation class A()
typealias Renamed = A

fun f(a: A) = a.toString()
annotation class Other(val a: A)
@Other(A()) fun g() {}
@Other(Renamed()) fun h() {}
fun i() { val x = A() }
fun j() { val x = p.A() }
fun k() = A::class.toString()
fun l(a: List<p.A>) {}
typealias Opt = kotlin.OptionalExpectation
@Opt expect annotation class ByAlias()
fun m(a: ByAlias) {}
// FILE: Main.kt
fun main() {}
