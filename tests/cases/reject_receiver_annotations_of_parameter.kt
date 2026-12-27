// REJECT: this annotation is not applicable to target 'type usage' and use-site target '@receiver'
// FILE: Main.kt
fun f(x: @receiver:[Mark] String) = x

fun main() {
    println(f("a") + Unit<Int>)
}
// FILE: Mark.java
public @interface Mark {}
