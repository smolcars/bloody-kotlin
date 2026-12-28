// FILE: Main.kt
// A typealias of a star import doesn't hide a type like `Int` or `Unit`. One of the package or of a class around the code does.
package names

import names.other.*

typealias kotlin = kotlin.Unit
typealias Char = String
var x = 0
    set(v): kotlin { field = v }
var y: Int = 0
    set(v): Unit { field = v + 1 }
val z: Char = "z"
class Inside { typealias Long = String; val a: Long = "a" }
val w: Long = 5000000000
val k: kotlin.Int = 3

fun main() {
    x = 1
    y = 1
    println("$x $y $z ${Inside().a} $w $k")
}
// FILE: Other.kt
package names.other

typealias Unit = String
typealias Long = String
typealias Double = String
