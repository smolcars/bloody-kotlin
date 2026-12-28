// NAMES:
// ONLY OURS: Main.kt:4:16: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:4:18: UNRESOLVED_REFERENCE
// FILE: lib/dep.kt
package p
private class C {
    companion object
    class N
}
// FILE: Main.kt
package p
private val a: C.Companion = C
private val b: C.N? = null
private val c: C.Missing? = null
private class C
