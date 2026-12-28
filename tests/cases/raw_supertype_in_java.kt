// NAMES:
// FILE: J.java
public class J implements B {
    public Object foo(Object o) { return o; }
}
// FILE: JB.java
public interface JB<T> { T foo(T t); }
// FILE: JR.java
public class JR implements JB {
    public Object foo(Object o) { return o; }
}
// FILE: a.kt
interface B<T> { fun foo(t: T): T }
class Impl<T> : B<T> { override fun foo(t: T): T = t }
class Two<T>(val b: B<T>, val c: B<T>)
fun <T> g(b: B<T>): T = b.foo(null!!)
fun <T> h(b: JB<T>): T = b.foo(null!!)
fun test() {
    Two(Impl(), J())
    val a: Any? = g(J())
    val b: Any = g(J())
    val c: Any = h(JR())
    val d: String = h(JR())
}
