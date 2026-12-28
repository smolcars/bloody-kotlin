// CASE: unit
// NAMES:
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
// OPTIONS: -Xrender-internal-diagnostic-names
// REJECT: [UNSUPPORTED]
context(s: String)
package p

fun test() {
    Unit<Int>
}
