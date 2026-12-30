// A library's typealias in the same package hides the built-in class of the same name for constructors and types.
// FILE: lib/Lib.kt
package p

class MyStr {
    override fun toString() = "MyStr"
}
class MyByte(val n: Int) {
    override fun toString() = "MyByte($n)"
}
typealias String = MyStr
typealias Byte = MyByte

// FILE: Main.kt
package p

fun main() {
    val s: String = String()
    val b: Byte = Byte(3)
    println(s)
    println(b)
}
