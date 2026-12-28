// REJECT: inherited platform declarations clash
// A Java class's getFoo() doesn't implement a Kotlin interface's property that it knows nothing of.
// FILE: J.java
public class J {
    public Integer getFoo() { return 1; }
}
// FILE: Main.kt
interface A {
    val foo: Int?
}

abstract class Both : J(), A

fun main() {
    println("no")
}
