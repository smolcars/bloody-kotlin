// REJECT: inherited platform declarations clash
// Another Java interface's getFoo() isn't the getter that Impl overrides the property with.
// FILE: J.java
public interface J {
    Integer getFoo();
}
// FILE: Impl.java
public class Impl implements G {
    public Integer getFoo() { return 1; }
}
// FILE: Main.kt
interface G {
    val foo: Int?
}

class Both : Impl(), J

fun main() {
    println(Both().foo)
}
