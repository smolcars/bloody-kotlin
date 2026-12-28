// REJECT: var 'foo' is implemented by an inherited val of
// The Java class only has the getter of a property that another supertype declares as var.
// FILE: Impl.java
public class Impl implements G<Integer> {
    public Integer getFoo() { return 1; }
}
// FILE: Main.kt
interface G<T> { val foo: T }
interface C : G<Int> { override var foo: Int }
abstract class Both : C, Impl()

fun main() { println("no") }
