// MESSAGES: -Xmulti-platform -Xreturn-value-checker=full -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/Common.kt,jvm:$SRC/Main.kt
// The clone of an array says neither that its value must be used nor that it may stay unused, so it fits both.
// FILE: Common.kt
expect class Numbers { fun clone(): Numbers }

expect class Marked {
    @IgnorableReturnValue fun clone(): Marked
}

expect class Own {
    fun marked(): Int
}
// FILE: Main.kt
actual typealias Numbers = IntArray

actual typealias Marked = LongArray

actual class Own {
    @IgnorableReturnValue actual fun marked(): Int = 1
}

fun main() {}
