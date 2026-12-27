// The header of a Java class, its supertypes and the bounds of its type
// parameters, is read outside of the class. An inner class of a generic class
// is raw there, but has type arguments in the class's body.
// FILE: Main.kt
package p

open class KotlinOuter<T> { inner class KotlinInner(val value: T) }
open class KotlinMiddle : KotlinOuter<String>()

fun main() {
    val header = Header()
    println((header as java.util.function.Supplier<*>).get())
    println(header.own().value().length)
    println(Through().item?.value() == null)
    println(Plain().item?.value() == null)
    println(Header.Nested().item?.value()?.length)
    println(Header().Within().item?.value()?.length)
    println(Argument().own().value().length)
    println(Generic.Fixed<Int>().item?.value() == null)
    println(Generic<String>().Within().item?.value()?.length)
    println(Hidden.User().get()?.first)
    val names: java.util.function.Supplier<Names.Member> = Hidden.User()
    println(names.get())
    println(Bounded<Outer<String>.Inner>().item?.value() == null)
    println(FromKotlin().item?.value?.length)
    println(FromKotlin.Nested().item?.value?.length)
    println(GenericFromKotlin.Nested<Int>().item?.value == null)
    val erased = Erased<Names.Member>()
    erased.put(Names.Member())
    println(erased.read().first + erased.Within().read().first)
    println(OwnString().item?.length)
    println(Fixed.Nested().item?.value()?.length)
    println(Open<Int>().Middle().read<String>(Open.Middle.Nested())?.length)
    println(Named.Same<String>().item?.own()?.length)
    println(Wild().own().value()?.values?.first()?.length)
}
// FILE: Base.java
package p;
public class Base<T> { public T item; }
// FILE: Outer.java
package p;
public class Outer<T> {
    public T text;
    public class Inner { public T value() { return text; } }
}
// FILE: Middle.java
package p;
public class Middle<X> extends Outer<X> { public X item; }
// FILE: Header.java
package p;
import p.Outer.Inner;
public class Header extends Outer<String> implements java.util.function.Supplier<Inner> {
    public Inner own() { text = "own"; return new Inner(); }
    public Inner get() { return null; }
    public static class Nested extends Base<Inner> {}
    public class Within extends Base<Inner> {}
}
// FILE: Through.java
package p;
import p.Outer.Inner;
public class Through extends Middle<Inner> {}
// FILE: Plain.java
package p;
import p.Outer.Inner;
public class Plain extends Base<Inner> {}
// FILE: Argument.java
package p;
public class Argument extends Holder.Between<String> {
    public Inner own() { text = "argument"; return new Inner(); }
}
// FILE: Holder.java
package p;
public class Holder { public static class Between<X> extends Outer<X> {} }
// FILE: Generic.java
package p;
public class Generic<T> extends Outer<T> {
    public static class Fixed<N> extends Base<Inner> {}
    public class Within extends Base<Inner> {}
}
// FILE: Hidden.java
package p;
public class Hidden extends Names {
    public static class User extends Others implements java.util.function.Supplier<Member> {
        public p.Names.Member get() { return null; }
    }
}
// FILE: Names.java
package p;
public class Names { public static class Member { public int first; } }
// FILE: Others.java
package p;
public class Others { public static class Member { public int first; } }
// FILE: Bounded.java
package p;
import p.Outer.Inner;
public class Bounded<T extends Inner> extends Base<T> {}
// FILE: FromKotlin.java
package p;
public class FromKotlin extends KotlinMiddle {
    public KotlinInner item;
    public static class Nested extends Base<KotlinInner> {}
}
// FILE: GenericFromKotlin.java
package p;
public class GenericFromKotlin<T> extends KotlinOuter<T> {
    public static class Nested<N> extends Base<KotlinInner> {}
}
// FILE: Erased.java
package p;
import p.Names.Member;
public class Erased<T extends Member> extends Others {
    private T last;
    public void put(T value) { last = value; }
    public T read() { return last; }
    public class Within { public T read() { return last; } }
}
// FILE: OwnString.java
package p;
public class OwnString extends Base<String> { public static class String {} }
// FILE: Fixed.java
package p;
public class Fixed<T> extends Outer<String> { public static class Nested extends Base<Inner> {} }
// FILE: Open.java
package p;
public class Open<T> {
    public class Middle extends Outer<T> {
        public static class Nested<N> extends Base<Inner> { public N own() { return null; } }
        public <N> N read(Nested<N> from) { return from.own(); }
    }
}
// FILE: Named.java
package p;
public class Named<Same> { public static class Same<N> extends Base<Same<N>> { public N own() { return null; } } }
// FILE: Wild.java
package p;
public class Wild extends WildBase<String> {
    public Inner own() { return new Inner(); }
}
// FILE: WildBase.java
package p;
public class WildBase<X> extends Outer<java.util.Map<?, X>> {}
