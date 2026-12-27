// Java and Kotlin sources that extend and name each other, inner classes of a generic Java class,
// and Java classes that are comparable to themselves, one with a method that collections have.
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
// FILE: q/Node.java
package q;
public class Node<T> implements Comparable<Node<T>> {
    public int compareTo(Node<T> other) { return 1; }
}
// FILE: q/Bag.java
package q;
public class Bag<T> implements Comparable<Bag<T>> {
    public int compareTo(Bag<T> other) { return -1; }
    public boolean contains(Object o) { return "in".equals(o); }
}
// FILE: Main.kt
import q.Bag
import q.J
import q.K
import q.Node

fun main() {
    println("${p.A().f()} ${J().names().size} ${J().base().id()}")
    val k = K()
    println("${k.inner.t.length} ${k.inner.list[0].length} ${k.inner.outer.value.length} ${k.inner.get(1L).length}")
    k.nested.q = "nested"
    println(k.nested.q.length)
    val node = Node<String>()
    val bag = Bag<String>()
    println("${node.compareTo(node)} ${node > node} ${bag.compareTo(bag)} ${bag < bag} ${bag.contains("in")} ${bag.contains("out")}")
}
