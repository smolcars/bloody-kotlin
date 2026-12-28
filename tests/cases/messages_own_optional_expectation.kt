// MESSAGES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/Common.kt,jvm:$SRC/Main.kt
// A program's own annotation class of that name isn't Kotlin's: what it marks is an ordinary class of common code.
// FILE: Common.kt
package same

annotation class OptionalExpectation
@OptionalExpectation expect annotation class Ordinary()
annotation class Other(val a: Ordinary)
@Other(Ordinary()) fun use(a: Ordinary) = a
// FILE: Main.kt
package same

actual annotation class Ordinary
fun main() {}
