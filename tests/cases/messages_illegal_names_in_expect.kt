// MESSAGES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/Common.kt,jvm:$SRC/Main.kt
// Names of `expect` declarations that have an actual one, each reported once and in its own file.
// FILE: Common.kt
expect fun f(`a>`: Int)
expect class Box<`E/`>(`v:`: `E/`) {
    val `p;`: Int
    fun <`R<`> g(`x[`: `R<`): Int
}
expect fun h(k: (`n>`: Int) -> Unit)
@Suppress("DANGEROUS_CHARACTERS") expect fun s(`q?`: Int)
// FILE: Main.kt
actual fun f(`a>`: Int) {}
actual class Box<`E/`> actual constructor(`v:`: `E/`) {
    actual val `p;`: Int = 1
    actual fun <`R<`> g(`x[`: `R<`): Int = 1
}
actual fun h(k: (`n>`: Int) -> Unit) {}
@Suppress("DANGEROUS_CHARACTERS") actual fun s(`q?`: Int) {}
