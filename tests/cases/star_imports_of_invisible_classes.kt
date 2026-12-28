// NAMES:
// FILE: a.kt
package a
private class Left
private class Only
class Pub
// FILE: b.kt
package b
private class Left
class Pub
// FILE: main.kt
import a.*
import b.*
fun f(x: Any) {
    x is Left
    x is Only
    val l: Left? = null
    Left()
    x is Pub
}
