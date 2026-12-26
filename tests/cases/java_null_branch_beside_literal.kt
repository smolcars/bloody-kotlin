// A null beside a literal makes a Java class's type argument nullable: T of
// Box(if (c) 10 else null) is Int?, and so is what get() returns.
// FILE: Box.java
import java.util.*;
import java.util.function.Supplier;
public class Box<T> {
    private final T x;
    public Box(T x) { this.x = x; }
    public T get() { return x; }
    public static <K> K id(K k) { return k; }
    public static <K> K first(K k, K l) { return k; }
    public static <K> List<K> list(K k, K l) { return new ArrayList<>(Arrays.asList(k, l)); }
    public static <K> K make(Supplier<K> k, Supplier<K> l) { return l.get(); }
}
// FILE: Main.kt
fun over(a: Int) = "Int"
fun over(a: Int?) = "Int?"
fun over(a: Long) = "Long"
fun over(a: Long?) = "Long?"
fun int(a: Int) = "Int " + a
fun long(a: Long) = "Long " + a
fun longs(a: List<Long>) = a.map { (it as Any).javaClass.simpleName }
fun nullables(a: List<Long?>) = a.map { it?.javaClass?.simpleName }
fun fail(): Nothing = throw Exception("fail")

fun main() {
    val c = true
    println(over(Box(if (c) 10 else null).get())); println(over(Box(when { c -> null; else -> 1 }).get())); println(over(Box(try { 1 } catch (e: Exception) { null }).get()))
    val a = Box.id(if (c) null else 1); println(over(a)); println(over(Box(10).get())); println(over(Box(if (c) 1 else 2).get())); println(over(Box.id(null ?: 10)))
    val b = Box.first(if (c) 1 else null, 1L); println(over(b)); val d = Box.first(if (c) null else 1, 2); println(over(d)); val e = Box.make({ if (c) 1 else null }, { 1L }); println(over(e))
    val l: Long? = Box.id(if (c) 10 else null); println(l)
    // but not where an argument's parameter type takes none
    println(int(Box.id(if (c) 2 else null))); println(long(Box.first(if (c) 2 else null, 3))); println(longs(Box.list(if (c) 1 else null, 3))); println(long(Box.make({ null }, { 3 })))
    println(nullables(Box.list(4, null))); println(nullables(Box.list(4, if (c) null else 1)))
    // nor does a value that never comes decide the literal
    try { val f: Long = Box.first(1, fail()); println(f) } catch (e: Exception) { println(e.message) }
}
