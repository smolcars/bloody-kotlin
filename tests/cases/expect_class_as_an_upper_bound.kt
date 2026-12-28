// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes
// FILE: common.kt
expect class Foo
expect fun getFoo(): Foo
fun <T : Foo> bar() {}
// FILE: Main.kt
actual open class Foo
class Bar : Foo()
actual fun getFoo(): Foo = Bar()
