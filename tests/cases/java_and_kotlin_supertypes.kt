// Java and Kotlin sources that extend and name each other, and inner classes of a generic Java class.
// FILE: p/Base.kt
package p

open class Base { open fun id() = 1 }

class A { fun f(): Int { val j = q.J(); return j.n + j.id() } }
// FILE: q/J.java
package q;
public class J extends p.Base {
    public int n = 2;
    public java.util.List<String> names() { return java.util.List.of("a", "b"); }
    public p.Base base() { return this; }
}
// FILE: q/Outer.java
package q;
import java.util.List;
public class Outer<T, P> {
    public T value;
    public Outer(T value) { this.value = value; }
    public class Inner<P> {
        public T t = value;
        public List<T> list = List.of(value);
        public Outer<T, P> outer = new Outer<>(value);
        public T get(P p) { return p == null ? null : value; }
    }
    public static class Nested<Q> { public Q q; }
}
// FILE: q/K.java
package q;
public class K {
    public Outer<String, Integer>.Inner<Long> inner = new Outer<String, Integer>("text").new Inner<Long>();
    public Outer.Nested<String> nested = new Outer.Nested<>();
}
// FILE: Main.kt
import q.J
import q.K

fun main() {
    println("${p.A().f()} ${J().names().size} ${J().base().id()}")
    val k = K()
    println("${k.inner.t.length} ${k.inner.list[0].length} ${k.inner.outer.value.length} ${k.inner.get(1L).length}")
    k.nested.q = "nested"
    println(k.nested.q.length)
}
