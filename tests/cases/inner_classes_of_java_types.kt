// The inner classes that Java sources name without their outer class: in static classes, through type variables, Kotlin classes and aliases
// FILE: Outer.java
public class Outer<A> {
    A held;
    public Outer() {}
    public Outer(A a) { held = a; }
    public class Inner { public A get() { return held; } }
    public class Pair<B> { B b; public Pair(B b) { this.b = b; } public A a() { return held; } public B b() { return b; } }
    public Inner inner() { return new Inner(); }
}
// CASE: in a static class of a subclass
// FILE: Texts.java
public class Texts extends Outer<String> {
    public Texts(String s) { super(s); }
    public static class Nested {
        public Inner of(Texts t) { return t.new Inner(); }
        public Inner kept = new Texts("kept").new Inner();
        public static class Deep { public Pair<Integer> of(Texts t) { return t.new Pair<Integer>(1); } }
    }
    public static Inner make(String s) { return new Texts(s).new Inner(); }
    public static class Numbers extends Outer<Integer> {
        public Numbers() { super(7); }
        public static class Nested { public Inner of(Numbers n) { return n.new Inner(); } }
    }
    public interface Gives { Inner give(); }
    public enum One { X; public Inner give() { return make("enum"); } }
}
// FILE: Main.kt
fun main() {
    println(Texts.Nested().of(Texts("a")).get().length)
    println(Texts.Nested().kept.get().uppercase())
    val pair = Texts.Nested.Deep().of(Texts("b"))
    println(pair.a().length + pair.b())
    println(Texts.make("cc").get().length)
    println(Texts.Numbers.Nested().of(Texts.Numbers()).get() + 1)
    println(object : Texts.Gives { override fun give(): Outer<String>.Inner = Texts.make("ddd") }.give().get().length)
    println(Texts.One.X.give().get().length)
}
// CASE: through a type variable
// FILE: Texts.java
public class Texts extends Outer<String> { public Texts(String s) { super(s); } }
// FILE: Of.java
import java.util.*;
public class Of<T extends Outer<String>, U extends T> {
    public T.Inner field;
    public Of(T t) { field = t.new Inner(); }
    public T.Inner method() { return field; }
    public List<T.Inner> list() { return Collections.singletonList(field); }
    public U.Inner far() { return field; }
    public <X extends Outer<Integer>> X.Inner own(X x) { return x.new Inner(); }
    public void take(T.Inner i) { System.out.println(i.get()); }
}
// FILE: Main.kt
fun main() {
    val of = Of<Texts, Texts>(Texts("abc"))
    println(of.field.get().length)
    println(of.method().get().length)
    println(of.list()[0].get().length)
    println(of.far().get().length)
    println(of.own(Outer(1)).get() + 1)
    of.take(Texts("taken").Inner())
    of.take(of.field)
}
// CASE: only of the bound's type arguments
// REJECT
// FILE: Of.java
public class Of<T extends Outer<String>> {
    public T.Inner field;
    public void take(T.Inner i) {}
    public static class Nested extends Outer<Integer> { public static class In { public Inner give() { return null; } } }
}
// FILE: Main.kt
fun f(of: Of<Outer<String>>) {
    val a: Int = of.field.get()
    of.take(Outer(1).Inner())
    val b: String = Of.Nested.In().give().get()
}
// CASE: through aliases and inner classes of Kotlin
// FILE: Read.java
import java.util.*;
public class Read extends KBase {
    public Inner read() { return new Inner(); }
    public static class Numbers extends Outer<Integer> { public Inner read() { return new Inner(); } public Numbers() { super(5); } }
}
// FILE: Longs.java
public class Longs {
    public KG<Long>.KIn.Inner inner(KG<Long>.KIn k) { return k.new Inner(); }
    public KG<Long>.KIn.Mark mark(KG<Long>.KIn k) { return k.new Mark(); }
}
// FILE: Marks.java
public class Marks extends KT.KSC { public Marks(KT t) { t.super(); } public Mark mark() { return new Mark(); } }
// FILE: Entries.java
import java.util.*;
public class Entries extends KMap { public Entry<String, Integer> one() { return entrySet().iterator().next(); } }
// FILE: Main.kt
typealias Text = Outer<String>
typealias Of<X> = Outer<X>
open class KBase : Text("alias")
open class KG<T>(val t: T) { open inner class KIn : Of<T>(t) { inner class Mark { fun t(): T = this@KG.t } } }
open class KeyCursor { inner class Mark { val m = "mark" } }
class KT { open inner class KSC : KeyCursor() }
open class KMap : HashMap<String, Int>()
fun main() {
    println(Read().read().get().length)
    println(Read.Numbers().read().get() + 1)
    val k = KG(3L)
    println(Longs().inner(k.KIn()).get() + 1L)
    println(Longs().mark(k.KIn()).t() + 1L)
    println(Marks(KT()).mark().m)
    val e = Entries()
    e["a"] = 1
    println(e.one().key.length + e.one().value)
}
// CASE: type arguments of its own
// FILE: S.java
public class S {
    public class N<U> { public U first; public N<U> self() { return this; } public class Deep<V> { public U u() { return first; } public V v; } }
}
// FILE: Main.kt
fun main() {
    val n = S().N<String>()
    n.first = "abc"
    println(n.first.length)
    println(n.self().first.length)
    val d = n.Deep<Int>()
    d.v = 1
    println(d.u().length + d.v)
}
