// CASE: values read from Java's classes with projections that may be null
// FILE: Box.java
import java.util.function.*;
public class Box<L> {
    public L field;
    private L x;
    public Box(L x) { this.x = x; this.field = x; }
    public L getValue() { return x; }
    public void setValue(L x) { this.x = x; }
    public <R> Box<R> map(Function<? super L, ? extends R> f) { return new Box<>(f.apply(x)); }
    public void each(Consumer<? super L> f) { f.accept(x); }
    public void each2(Consumer<L> f) { f.accept(x); }
    public boolean test(Predicate<? super L> p) { return p.test(x); }
    public Supplier<L> later() { return () -> x; }
    public L[] array() { return null; }
    public void fill(Supplier<L> f) { x = f.get(); }
    public void fill2(Supplier<? extends L> f) { x = f.get(); }
    public L change(UnaryOperator<L> f) { x = f.apply(x); return x; }
    public L change2(Function<L, L> f) { x = f.apply(x); return x; }
    public L both(BinaryOperator<L> f) { x = f.apply(x, x); return x; }
}
// FILE: Foo.java
import java.util.*;
public class Foo<L> extends AbstractCollection<L> {
    private final L x;
    public Foo(L x) { this.x = x; }
    public L get() { return x; }
    public List<L> all() { return Arrays.asList(x); }
    public Iterator<L> iterator() { return all().iterator(); }
    public int size() { return 1; }
    public static <T> T first(Foo<T> f) { return f.x; }
    public static <T> T other(Iterable<T> f) { return f.iterator().next(); }
    public static <T> T ofList(List<T> f) { return f.get(0); }
    public static <T> List<T> many(Foo<T> f) { return f.all(); }
    public static <T> List<T> same(List<T> f) { return f; }
}
// FILE: Main.kt
import java.util.function.Supplier
fun len(b: Box<out String?>): Int = b.value.length + b.field.length + b.map { it.length }.value + b.later().get().length
fun str(b: Box<out String?>): String = b.value
fun <T> any(b: Box<out T>): T & Any = b.value
fun <T> sup(b: Supplier<out T>): T & Any = b.get()
fun each(b: Box<out String?>) { b.each { println(it.length) }; b.each2 { println(it.length) }; println(b.test { it.isEmpty() }) }
fun safe(b: Box<out String?>): Int? = b.value?.length
fun elvis(b: Box<out String?>): String = b.value ?: "none"
fun read(b: Box<out String?>) = b.value
fun loop(x: Foo<out String?>) { for (s in x) println(s.length); println(x.all()[0].length); println(Foo.first(x).length) }
fun list(b: java.util.ArrayList<out String?>): Int = b[0].length
fun nulls(b: Box<out String?>) {
    println(safe(b)); println(elvis(b)); println(read(b)); println(b.value == null)
    try { println(str(b)) } catch (e: NullPointerException) { println(e.message) }
    try { println(any(b)) } catch (e: NullPointerException) { println(e.message) }
    try { println(len(b)) } catch (e: NullPointerException) { println("null") }
}
fun main() {
    val b = Box("abc"); println(len(b)); println(str(b)); println(any(b)); println(sup(Supplier { "s" })); each(b); println(safe(b)); println(elvis(b)); println(read(b))
    loop(Foo("four")); println(list(arrayListOf("five5")))
    nulls(Box(null))
}
// CASE: lambdas for functional interfaces on values with out projections
// FILE: Box.java
import java.util.function.*;
public class Box<L> {
    public L field;
    private L x;
    public Box(L x) { this.x = x; this.field = x; }
    public L getValue() { return x; }
    public void setValue(L x) { this.x = x; }
    public <R> Box<R> map(Function<? super L, ? extends R> f) { return new Box<>(f.apply(x)); }
    public void each(Consumer<? super L> f) { f.accept(x); }
    public void each2(Consumer<L> f) { f.accept(x); }
    public boolean test(Predicate<? super L> p) { return p.test(x); }
    public Supplier<L> later() { return () -> x; }
    public L[] array() { return null; }
    public void fill(Supplier<L> f) { x = f.get(); }
    public void fill2(Supplier<? extends L> f) { x = f.get(); }
    public L change(UnaryOperator<L> f) { x = f.apply(x); return x; }
    public L change2(Function<L, L> f) { x = f.apply(x); return x; }
    public L both(BinaryOperator<L> f) { x = f.apply(x, x); return x; }
}
// FILE: Main.kt
fun interface Take<T> { fun take(t: T) }
fun interface Give<T> { fun give(): T }
fun interface Both<T> { fun both(t: T): T }
class Own<T>(var x: T) { fun each(f: Take<T>) = f.take(x); fun fill(f: Give<T>) { x = f.give() }; fun change(f: Both<T>) { x = f.both(x) } }
fun a(b: Box<out String>) {
    b.each2 { println(it.length) }
    b.each { println(it.length) }
    println(b.change { it })
    println(b.change2 { println(it.length); it }.length)
    println(b.both { x, y -> if (x.length > 1) x else y })
    b.fill { throw IllegalStateException("fill") }
}
fun k(b: Own<out String>) {
    b.each { println(it.length) }
    b.change { println(it.length); it }
    println(b.x)
}
fun <T : CharSequence> g(b: Box<out T>) { b.each2 { println(it.length) }; b.each2 { t -> println(t.isEmpty()) } }
fun s(b: Box<*>, i: Box<in String>) { b.each2 { println(it) }; b.each { println(it.hashCode()) }; i.each { println(it.toString()) }; i.each2 { println(it) } }
fun main() {
    try { a(Box("abc")) } catch (e: IllegalStateException) { println(e.message) }
    k(Own("kbox")); g(Box("gen")); s(Box(1), Box("in"))
    val o: java.util.Optional<out String> = java.util.Optional.of("opt")
    o.ifPresent { println(it.length) }
    val l: java.util.concurrent.CompletableFuture<out String?> = java.util.concurrent.CompletableFuture.completedFuture("done")
    l.thenAccept { println(it.length) }
    println(l.thenApply { it.length }.get()); println(l.get().length); println(l.join().length)
    l.whenComplete { t, e -> println(t.length); println(e) }
}
// CASE: lambdas for functional interfaces on values with stars and in projections
// FILE: Box.java
import java.util.function.*;
public class Box<L> {
    public L field;
    private L x;
    public Box(L x) { this.x = x; this.field = x; }
    public L getValue() { return x; }
    public void setValue(L x) { this.x = x; }
    public <R> Box<R> map(Function<? super L, ? extends R> f) { return new Box<>(f.apply(x)); }
    public void each(Consumer<? super L> f) { f.accept(x); }
    public void each2(Consumer<L> f) { f.accept(x); }
    public boolean test(Predicate<? super L> p) { return p.test(x); }
    public Supplier<L> later() { return () -> x; }
    public L[] array() { return null; }
    public void fill(Supplier<L> f) { x = f.get(); }
    public void fill2(Supplier<? extends L> f) { x = f.get(); }
    public L change(UnaryOperator<L> f) { x = f.apply(x); return x; }
    public L change2(Function<L, L> f) { x = f.apply(x); return x; }
    public L both(BinaryOperator<L> f) { x = f.apply(x, x); return x; }
}
// FILE: KBox.java
public class KBox<T> { T x; public KBox(T x) { this.x = x; } public T get() { return x; } public void each(java.util.function.Consumer<T> f) { f.accept(x); } }
// FILE: Java.java
import java.util.function.*;
public class Java {
    public static Box<? extends CharSequence> chars() { return new Box<>("chars"); }
    public static KBox<? extends CharSequence> kchars() { return new KBox<>("kchars"); }
    public static KBox<? extends String> kstrings() { return new KBox<>("kstrings"); }
    public static class Num<N extends Number> { N n; public Num(N n) { this.n = n; } public void each(Consumer<N> f) { f.accept(n); } public N same(UnaryOperator<N> f) { return f.apply(n); } public N get() { return n; } }
    public static class Self<S extends Self<S>> { public void each(Consumer<S> f) { } }
}
// FILE: Main.kt
fun interface Take<T> { fun take(t: T) }
fun interface Both<T> { fun both(t: T): T }
class Own<T>(var x: T) { fun each(f: Take<T>) = f.take(x); fun change(f: Both<T>) { x = f.both(x) }; fun plain(f: (T) -> Unit) = f(x) }
class Bound<T : CharSequence>(var x: T) { fun each(f: Take<T>) = f.take(x); fun change(f: Both<T>) { x = f.both(x) } }
fun stars(b: Box<*>, o: Own<*>, n: Java.Num<*>, c: Bound<*>, s: Java.Self<*>) {
    b.each { println(it) }; b.each2 { println(it) }; b.each2 { println(it.hashCode()) }
    println(b.change { it }); println(b.both { x, y -> if (x == null) x else y }); println(b.test { it == null })
    o.each { println(it) }; o.change { it }; o.plain { println(it) }
    n.each { println(it.toInt()) }; println(n.same { println(it.toDouble()); it })
    c.each { println(it.length) }; c.change { println(it.length); it }
    s.each { println(it) }
}
fun ins(b: Box<in String>, o: Own<in String>, n: Java.Num<in Int>, c: Bound<in String>) {
    b.each { println(it) }; b.each2 { println(it) }; b.each2 { println(it.hashCode()) }; println(b.test { it == null })
    o.each { println(it) }; o.plain { println(it) }
    n.each { println(it.toInt()) }
    c.each { println(it.length) }
}
fun java() {
    Java.chars().each { println(it.length) }; Java.chars().each2 { println(it.length) }; println(Java.chars().change { println(it.length); it }.length)
    Java.kchars().each { println(it.length) }; Java.kstrings().each { println(it.length) }; Java.kstrings().each { println(it.isEmpty()) }
}
fun <T : Int> ints(b: Box<T>, c: Box<out T>, d: Box<out Int>, e: Box<out Int?>) {
    println(b.value + 1); println(c.value + 1); println(d.value + 1); println(e.value + 1)
    b.each2 { println(it + 2) }; c.each2 { println(it + 2) }; d.each2 { println(it + 2) }; e.each2 { println(it + 2) }
    d.each { println(it.toLong()) }; println(d.change { println(it + 3); it })
}
fun <T : String> strings(b: Box<T>, c: Box<out T>, d: Box<out String?>, e: Own<out String?>) {
    println(b.value.length); println(c.value.length); println(b.value + 1); println(c.value.substring(1)); println(b.value < "b"); println(b.value[0])
    b.each2 { println(it.length) }; c.each2 { println(it.length); println(it < "b"); println(it[0]) }; d.each2 { println(it.length + it[0].code) }
    e.each { println(it?.length) }
}
fun main() {
    stars(Box("b"), Own("o"), Java.Num(1), Bound("c"), Java.Self<Nothing>()); ins(Box("b"), Own("o"), Java.Num(2), Bound("c")); java()
    ints(Box(1), Box(2), Box(3), Box(4)); strings(Box("s"), Box("tu"), Box("v"), Own(null))
}
// CASE: what such lambdas can't take or give
// REJECT: type mismatch: inferred type is
// REJECT: unresolved reference: length
// REJECT: on a nullable receiver of type String?
// FILE: Box.java
import java.util.function.*;
public class Box<L> {
    public L field;
    private L x;
    public Box(L x) { this.x = x; this.field = x; }
    public L getValue() { return x; }
    public void setValue(L x) { this.x = x; }
    public <R> Box<R> map(Function<? super L, ? extends R> f) { return new Box<>(f.apply(x)); }
    public void each(Consumer<? super L> f) { f.accept(x); }
    public void each2(Consumer<L> f) { f.accept(x); }
    public boolean test(Predicate<? super L> p) { return p.test(x); }
    public Supplier<L> later() { return () -> x; }
    public L[] array() { return null; }
    public void fill(Supplier<L> f) { x = f.get(); }
    public void fill2(Supplier<? extends L> f) { x = f.get(); }
    public L change(UnaryOperator<L> f) { x = f.apply(x); return x; }
    public L change2(Function<L, L> f) { x = f.apply(x); return x; }
    public L both(BinaryOperator<L> f) { x = f.apply(x, x); return x; }
}
// FILE: Main.kt
fun interface Take<T> { fun take(t: T) }
fun interface Both<T> { fun both(t: T): T }
class Own<T>(var x: T) { fun each(f: Take<T>) = f.take(x); fun change(f: Both<T>) { x = f.both(x) }; fun plain(f: (T) -> Unit) = f(x) }
class Zz
fun stars(b: Box<*>, o: Own<*>) {
    b.each2 { val z: Zz = it }
    b.change { "" }
    b.change { null }
    b.fill { "" }
    b.fill2 { "" }
    o.each { val z: Zz = it }
    o.change { "" }
    o.each { it.hashCode() + it.length }
}
fun ins(b: Box<in String>, o: Own<in String>) {
    b.each2 { val z: Zz = it }
    b.each2 { val z: String = it }
    b.change { 1 }
    b.fill { 1 }
    o.each { val z: Zz = it }
    o.change { 1 }
}
fun outs(b: Box<out String?>, o: Own<out String?>) {
    o.each { it.length }
    b.each2 { val z: Zz = it }
    b.fill { null }
    b.change { null }
}
fun <K, V> maps(m: java.util.concurrent.ConcurrentHashMap<K, V>) { m.replaceAll { k: K?, v: V? -> null } }
// CASE: values that don't fit a captured type
// REJECT: type mismatch: inferred type is String but
// FILE: Box.java
import java.util.function.*;
public class Box<L> {
    public L field;
    private L x;
    public Box(L x) { this.x = x; this.field = x; }
    public L getValue() { return x; }
    public void setValue(L x) { this.x = x; }
    public <R> Box<R> map(Function<? super L, ? extends R> f) { return new Box<>(f.apply(x)); }
    public void each(Consumer<? super L> f) { f.accept(x); }
    public void each2(Consumer<L> f) { f.accept(x); }
    public boolean test(Predicate<? super L> p) { return p.test(x); }
    public Supplier<L> later() { return () -> x; }
    public L[] array() { return null; }
    public void fill(Supplier<L> f) { x = f.get(); }
    public void fill2(Supplier<? extends L> f) { x = f.get(); }
    public L change(UnaryOperator<L> f) { x = f.apply(x); return x; }
    public L change2(Function<L, L> f) { x = f.apply(x); return x; }
    public L both(BinaryOperator<L> f) { x = f.apply(x, x); return x; }
}
// FILE: Main.kt
fun interface Take<T> { fun take(t: T) }
fun interface Give<T> { fun give(): T }
fun interface Both<T> { fun both(t: T): T }
class KBox<T>(var x: T) { fun each(f: Take<T>) = f.take(x); fun fill(f: Give<T>) { x = f.give() }; fun change(f: Both<T>) { x = f.both(x) }; fun plain(f: (T) -> T) { x = f(x) } }
fun a(b: Box<out String>) {
    b.fill { "" }
    b.fill2 { "" }
    b.change { it + "a" }
    b.change2 { "" }
    b.both { x, y -> x + y }
    b.setValue("")
}
fun k(b: KBox<out String>) {
    b.fill { "" }
    b.change { "" }
    b.change { it + "" }
    b.plain { "" }
}
fun n(b: Box<out String?>) {
    b.fill { null }
    b.change { null }
    b.setValue(null)
}
fun main() {}
