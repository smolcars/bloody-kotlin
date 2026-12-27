// REJECT: type mismatch: inferred type is Int but Array<Any!>! was expected
// FILE: p/Outer.java
package p;
public class Outer<A> {
    public A value;
    public class Inner { public void put(A a) { value = a; } }
}
// FILE: p/ArrayOf.java
package p;
public class ArrayOf<T> extends Outer<T[]> {
    // An array's element can't be a wildcard, but Inner's type argument is still an array.
    public ArrayOf<?>.Inner any() { return null; }
}
// FILE: p/Main.kt
package p

fun main() {
    val array = ArrayOf<String>()
    array.any().put(1)
    println(array.value.size)
}
