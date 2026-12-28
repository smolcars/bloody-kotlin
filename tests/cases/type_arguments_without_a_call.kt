// CASE: unit
// NAMES:
// ONLY OURS: Main.kt:5:16: warning: UNNECESSARY_SAFE_CALL
// ONLY JETBRAINS: Main.kt:5:14: warning: UNNECESSARY_SAFE_CALL
fun use(x: Any?) {}

fun test() {
    use(Unit<Int>)
    Unit<Int>?.toString()
}
// CASE: samConstructor
// NAMES:
class K<TP> {
    fun interface I {
        fun foo()
    }
}

fun test() {
    K<Int>.I { }
    K<*>.I { }
}
// CASE: static
// NAMES:
fun test() = java.lang.Integer<String>.MAX_VALUE
// CASE: property
// NAMES:
val x = 1

fun test() = x<Int>
// CASE: escapeAfter
// NAMES:
fun test() {
    Unit<Int>
    val s = "\q"
}
// CASE: contextOnPackage
// NAMES:
// ONLY OURS: Main.kt:5:5: warning: UNUSED_EXPRESSION
// ONLY OURS: Main.kt:5:9: warning: EXPLICIT_TYPE_ARGUMENTS_IN_PROPERTY_ACCESS_WARNING
context(s: String)
package p

fun test() {
    Unit<Int>
}
