// REJECT: accidental override: the following declarations have the same JVM signature (foo(Ljava/util/concurrent/atomic/AtomicInteger;)V)
// Java's foo(AtomicInteger) neither overrides nor hides foo(AtomicInt), which is AtomicInteger only on the JVM.
// FILE: Base.kt
@file:OptIn(kotlin.concurrent.atomics.ExperimentalAtomicApi::class)
import kotlin.concurrent.atomics.AtomicInt

open class Base {
    open fun foo(a: AtomicInt) {}
}
// FILE: Middle.java
import java.util.concurrent.atomic.AtomicInteger;

public class Middle extends Base {
    @Override public void foo(AtomicInteger a) {}
}
// FILE: Main.kt
@file:OptIn(kotlin.concurrent.atomics.ExperimentalAtomicApi::class)

import kotlin.concurrent.atomics.AtomicInt

class Child : Middle() {
    // The override itself is fine; the clash of the two methods isn't.
    override fun foo(a: AtomicInt) {}
}

fun main() {
    Child().foo(AtomicInt(0))
}
