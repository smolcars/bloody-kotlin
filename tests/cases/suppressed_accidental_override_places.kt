// @Suppress may stand after a modifier, and it may be the file's, with several names.
// FILE: Modifiers.kt
open class B {
    open val s: String get() = "inherited"
}

class Public : B() {
    public @Suppress("ACCIDENTAL_OVERRIDE") fun getS(): String = "public"
}

open class Open : B() {
    open
    @Suppress("ACCIDENTAL_OVERRIDE")
    fun getS(): String = "open"
}
// FILE: OfFile.kt
@file:Suppress("UNUSED_VARIABLE", "ACCIDENTAL_OVERRIDE")

class OfFile : B() {
    fun getS(): String = "file"
}
// FILE: Main.kt
fun main() {
    println(listOf<B>(Public(), Open(), OfFile()).map { it.s })
}
