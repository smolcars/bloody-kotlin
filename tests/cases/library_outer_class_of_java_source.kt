// Java sources that extend a generic class of a library and name its inner classes: `Inner` in a
// class that extends Outer<String> is Outer<String>.Inner, also through other classes of the library.
// FILE: lib/p/Outer.java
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
        public Pair(B second) { this.second = second; }
        public A first() { return value; }
    }
    public static class Nested<C> {
        public C content;
        public Nested(C content) { this.content = content; }
    }
}
// FILE: lib/p/Mid.java
package p;
public class Mid<X> extends Outer<X> { public Mid(X x) { super(x); } }
// FILE: lib/p/Lists.java
package p;
import java.util.List;
public class Lists<X extends CharSequence & Comparable<X>, Y> extends Outer<List<X>> implements Runnable {
    public Lists(List<X> list) { super(list); }
    public void run() {}
}
// FILE: lib/p/RawMid.java
package p;
public class RawMid extends Outer { public RawMid(Object x) { super(x); } }
// FILE: lib/p/Table.java
package p;
public class Table<K> {
    public K key;
    public Table(K key) { this.key = key; }
    public class View { public K first() { return key; } }
    public class Cursor {}
    public class KeyCursor extends Cursor {}
    public class Two<B> {
        public B second;
        public Two(B second) { this.second = second; }
        public class Deep { public B get() { return second; } }
    }
}
// FILE: lib/p/Two2.java
package p;
public class Two2 extends Table<String>.Two<Integer> {
    public Two2(Table<String> table) { table.super(5); }
}
// FILE: lib/p/Kotlin.kt
package p

open class KOuter<A>(var held: A) {
    inner class In { fun get(): A = held }
    class Beside<B>(val content: B)
    open inner class Base
    open inner class Further : Base()
}
open class KMid<X>(x: X) : KOuter<X>(x)
// FILE: q/Sub.java
package q;
import p.*;
public class Sub extends Outer<String> {
    public Sub() { super("sub"); }
    public Inner read() { return new Inner(); }
    public <T> Pair<T> pair(T other) { return new Pair<T>(other); }
    public static Nested<Integer> nested() { return new Nested<Integer>(3); }
}
// FILE: q/SubMid.java
package q;
import p.*;
public class SubMid extends Mid<String> {
    public SubMid() { super("mid"); }
    public Inner read() { return new Inner(); }
}
// FILE: q/SubLists.java
package q;
import java.util.Arrays;
import p.*;
public class SubLists extends Lists<String, Integer> {
    public SubLists() { super(Arrays.asList("a", "bc")); }
    public Inner read() { return new Inner(); }
}
// FILE: q/Gen.java
package q;
import p.*;
public class Gen<A> extends Mid<A> {
    public Gen(A a) { super(a); }
    // The type argument is the A of Gen, not that of the method.
    public <A> Inner hidden(A other) { return new Inner(); }
    public class Deep { public Inner read() { return new Inner(); } }
}
// FILE: q/SubRaw.java
package q;
import p.*;
public class SubRaw extends Outer {
    public SubRaw() { super("raw"); }
    public Inner read() { return new Inner(); }
}
// FILE: q/SubRawMid.java
package q;
import p.*;
public class SubRawMid extends RawMid {
    public SubRawMid() { super("raw mid"); }
    public Inner read() { return new Inner(); }
}
// FILE: q/KSub.java
package q;
import p.*;
public class KSub extends KMid<String> {
    public KSub() { super("kotlin"); }
    public In read() { return new In(); }
    public static Beside<String> beside() { return new Beside<String>("beside"); }
}
// FILE: q/SubTable.java
package q;
import p.*;
public class SubTable extends Table<String> {
    public SubTable() { super("table"); }
    // The superclass of KeyCursor is an inner class as well, so its name has a part after the type arguments.
    public class MyCursor extends KeyCursor { public View view() { return new View(); } }
}
// FILE: q/SubTwo.java
package q;
import p.*;
public class SubTwo extends Two2 {
    public SubTwo() { super(new Table<String>("two")); }
    public Deep deep() { return new Deep(); }
}
// FILE: q/SubFurther.java
package q;
import p.*;
public class SubFurther extends KOuter<String> {
    public SubFurther() { super("further"); }
    public class Here extends Further { public In read() { return new In(); } }
}
// FILE: q/Names.java
package q;
import p.*;
public class Names {
    public static Sub.Inner sub() { return new Sub().read(); }
    public static Mid<String>.Inner mid() { return new SubMid().read(); }
    public static Mid.Inner raw() { return new SubMid().read(); }
}
// FILE: Main.kt
import q.*

fun main() {
    val sub: String = Sub().read().get()
    val first: String = Sub().pair(1).first()
    val second: Int = Sub().pair(1).second
    val nested: Int = Sub.nested().content
    println("$sub $first $second $nested")

    val changed = Sub()
    changed.read().put("changed")
    println(changed.value.length)

    val mid: String = SubMid().read().get()
    val list: List<String> = SubLists().read().get()
    println("$mid ${list[1].length}")

    val hidden: String = Gen("gen").hidden(1).get()
    val deep: Int = Gen(7).Deep().read().get() + 1
    println("$hidden $deep")

    val raw: Any? = SubRaw().read().get()
    SubRaw().read().put(1)
    val rawMid: Any? = SubRawMid().read().get()
    println("$raw $rawMid ${Names.raw().get()}")

    val kotlin: String = KSub().read().get()
    println("$kotlin ${KSub.beside().content.length}")

    val view: String = SubTable().MyCursor().view().first()
    val deepest: Int = SubTwo().deep().get() + 1
    val further: String = SubFurther().Here().read().get()
    println("$view $deepest $further")

    val named: String = Names.sub().get()
    val given: String = Names.mid().get()
    println("$named $given")
}
