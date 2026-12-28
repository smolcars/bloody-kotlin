// REJECT: must override 'foo' because it inherits many implementations of it
// The Java class's accessor and the interface both implement the property.
// FILE: Impl.java
public class Impl implements G<Integer> {
    public Integer getFoo() { return 1; }
}
// FILE: Main.kt
interface G<T> { val foo: T }
interface C : G<Int> { override val foo: Int get() = 5 }
class Both : C, Impl()

fun main() { println(Both().foo) }
