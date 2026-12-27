// REJECT: Main.kt:13:13:
// Another declaration's @Suppress, in two parts, has no effect here.
@DslMarker annotation class M

@M class Outer { fun outerOnly() {} }
@M class Inner

@Suppress("DSL_SCOPE_" + "VIOLATION")
fun unrelated() {}

fun bad() {
    Outer().run {
        Inner().run {
            outerOnly()
        }
    }
}
