// REJECT: type mismatch
// FILE: Box.java
public class Box<T> {
    private final T x;
    public Box(T x) { this.x = x; }
    public T get() { return x; }
}
// FILE: Main.kt
fun main() {
    val b = Box(if (true) 10 else null)
    val x: Number = b.get()
    println(x)
}
