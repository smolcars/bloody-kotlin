// REJECT: this annotation is not applicable to target 'type usage' and use-site target '@receiver'
// OTHER LINES: ours goes on after the error, and doesn't find the function
// FILE: Main.kt
fun f(x: @receiver:[Mark] String) = x

fun main() {
    println(f("a") + Unit<Int>)
}
// FILE: Mark.java
public @interface Mark {}
