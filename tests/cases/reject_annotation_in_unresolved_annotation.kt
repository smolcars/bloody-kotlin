// REJECT: Main.kt:4:10: annotations cannot be used as annotation arguments
// Nothing else reads the arguments of an annotation that isn't resolved.
annotation class B

@Missing(@B()) fun f() {}

fun main() = f()
