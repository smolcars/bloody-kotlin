// REJECT: inherited platform declarations clash
// A Java interface's getFoo() isn't the getter of an unrelated class's property.
// FILE: J.java
public interface J {
    default Integer getFoo() { return 1; }
}
// FILE: Main.kt
open class A {
    val foo: Int? = 1
}

class Both : A(), J

fun main() {
    println(Both().foo)
}
