// Inner classes of a generic Java class that others extend, named where a type variable of the
// class around them is in scope and where a method or a nested class has one of the same name.
// FILE: p/Outer.java
package p;
public class Outer<A> {
    public A value;
    public Outer(A value) { this.value = value; }
    public class Inner {
        public A get() { return value; }
        public void put(A a) { value = a; }
    }
    public class Pair<B> {
        public B second;
        public A first() { return value; }
        public class Deep { public B get() { return second; } }
    }
    public class Plain {
        public class Deep { public A get() { return value; } }
        public Deep deep() { return new Deep(); }
    }
    // Pair is raw, and so is Outer here.
    public Pair rawPair() {
        Pair<Integer> pair = new Pair<>();
        pair.second = 5;
        return pair;
    }
    public Pair.Deep rawDeep() { return rawPair().new Deep(); }
}
// FILE: p/Numbers.java
package p;
public class Numbers extends Outer<Integer> {
    public Numbers() { super(6); }
    // It extends Outer<T> through a raw G, so Inner isn't that of Numbers.
    public class FromRaw extends G.Q {
        public FromRaw(G g) { g.super(); }
        public Inner read() { return new Inner(); }
    }
}
// FILE: p/ArrayOf.java
package p;
public class ArrayOf<T> extends Outer<T[]> {
    public ArrayOf(T[] value) { super(value); }
    @SuppressWarnings("unchecked")
    public ArrayOf<?>.Inner any() { return (ArrayOf<?>.Inner) (Object) new Inner(); }
}
// FILE: p/Two.java
package p;
public class Two<A, B> {
    public B value;
    public class Inner { public B get() { return value; } }
}
// FILE: p/Arrays.java
package p;
public class Arrays<T> extends Two<int[], T> {
    public <T> Inner hidden(T other) { return new Inner(); }
}
// FILE: p/G.java
package p;
public class G<T> extends Outer<T> {
    public G(T value) { super(value); }
    public class Q extends Outer<T> {
        public Q() { super(G.this.value); }
        // Not in scope in the header of Q.
        public class T {}
    }

    public Inner own() { return new Inner(); }
    public Q.Inner through() { return new Q().new Inner(); }
    public <U> Q.Inner beside(U other) { return new Q().new Inner(); }
    public <T> Inner hiddenByMethod(T other) { return new Inner(); }
    public <T> Q.Inner hiddenThrough(T other) { return new Q().new Inner(); }
    public <T> Pair<T> hiddenBeside(T other) {
        Pair<T> pair = new Pair<>();
        pair.second = other;
        return pair;
    }

    // G is raw here, and so are Q and Inner.
    public G.Q.Inner raw(G<String> g) { return g.new Q().new Inner(); }
    public G<String>.Q.Inner given(G<String> g) { return g.new Q().new Inner(); }

    public class I<T> {
        public Inner field = new Inner();
        public Inner own() { return new Inner(); }
        public Q.Inner through() { return new Q().new Inner(); }
    }
    public class J<T> extends Inner { public J() { G.this.super(); } }
    public static class S<T> {
        public class R extends Outer<T> { public R(T value) { super(value); } }
        public R.Inner visible(T value) { return new R(value).new Inner(); }
    }
}
// FILE: p/H.java
package p;
public class H<T> extends G<String>.Q {
    public H(G<String> g) { g.super(); }
    public Inner read() { return new Inner(); }
}
// FILE: p/Main.kt
package p

fun typeOf(value: Any?) = "some $value"
fun typeOf(value: Int?) = "Int $value"
fun typeOf(value: String?) = "String $value"

fun main() {
    val g = G("text")
    val own: String = g.own().get()
    val through: String = g.through().get()
    val beside: String = g.beside(1).get()
    println("$own ${through.length} ${beside.length}")

    val byMethod: String = g.hiddenByMethod(1).get()
    val throughMethod: String = g.hiddenThrough(2).get()
    val pair = g.hiddenBeside(3)
    val first: String = pair.first()
    val second: Int = pair.second + 1
    println("$byMethod ${throughMethod.length} $first $second")

    val inner = g.I<Int>()
    val fromClass: String = inner.own().get()
    val fromClassThrough: String = inner.through().get()
    val fromField: String = inner.field.get()
    val fromHeader: String? = g.J<Int>().get()
    println("$fromClass ${fromClassThrough.length} ${fromField.length} $fromHeader")

    g.hiddenByMethod(true).put("other")
    println(g.value.length)

    val argument: String = H<Int>(g).read().get()
    val visible: Int = G.S<Int>().visible(3).get()
    println("$argument ${visible + 1}")

    val other = G(1)
    val raw: Any? = other.raw(g).get()
    val given: String = other.given(g).get()
    val deep: String = g.Plain().deep().get()
    val arrays = Arrays<String>()
    arrays.value = "last"
    val last: String = arrays.hidden(1).get()
    println("$raw $given $deep $last")

    println(typeOf(g.rawPair().second))
    println(typeOf(g.rawDeep().get()))
    println(typeOf(Numbers().FromRaw(g).read().get()))
    println(ArrayOf(arrayOf("one")).any().get() is Array<*>)
}
