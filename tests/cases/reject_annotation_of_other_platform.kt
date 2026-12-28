// REJECT: can only be used in common module sources
// The JVM has no class for an annotation of Kotlin/Native.
import kotlin.native.concurrent.ThreadLocal

@ThreadLocal
val x = 1

fun main() = println(x)
