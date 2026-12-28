// MESSAGES: -Xmulti-platform -Xexpect-actual-classes -opt-in=kotlin.ExperimentalMultiplatform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/Common.kt,jvm:$SRC/Main.kt
// Common code can't use such a class as a type or create it either.
// FILE: Common.kt
@OptionalExpectation
expect annotation class A()
typealias Renamed = A

fun f(a: A) = a.toString()
annotation class Other(val a: A)
@Other(A()) fun g() {}
@Other(Renamed()) fun h() {}
fun i() { val x = A() }
// FILE: Main.kt
fun main() {}
