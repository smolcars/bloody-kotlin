// REJECT: class 'Child' is not abstract and does not implement abstract member 'foo'
// Java's foo(AtomicInteger) doesn't implement foo(AtomicInt), which is AtomicInteger only on the JVM.
// FILE: Base.kt
@file:OptIn(kotlin.concurrent.atomics.ExperimentalAtomicApi::class)
import kotlin.concurrent.atomics.AtomicInt

interface Base {
    fun foo(a: AtomicInt)
}
// FILE: Middle.java
import java.util.concurrent.atomic.AtomicInteger;

public class Middle implements Base {
    @Override public void foo(AtomicInteger a) {}
}
// FILE: Main.kt
class Child : Middle()

fun main() {
    println(Child())
}
