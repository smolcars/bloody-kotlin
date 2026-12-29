// FILE: lib/JMap.java
public class JMap<K, V> extends java.util.HashMap<K, V> {}
// FILE: lib/JList.java
import java.util.*;
// Reaches List, Collection and Iterable in more than one way.
public class JList<E> extends AbstractList<E> implements List<E>, Collection<E>, Iterable<E> {
    private final ArrayList<E> all = new ArrayList<>();
    public E get(int i) { return all.get(i); }
    public int size() { return all.size(); }
    public boolean add(E e) { return all.add(e); }
    public E set(int i, E e) { return all.set(i, e); }
}
// FILE: lib/JSet.java
import java.util.*;
public class JSet<E> extends HashSet<E> implements Iterable<E> {}
// FILE: lib/JBox.java
public class JBox<T> implements JTaker<T>, JGiver<T> {
    private T value;
    public void take(T t) { value = t; }
    public T give() { return value; }
    public static <U> JBox<U> of(U u) { JBox<U> box = new JBox<>(); box.take(u); return box; }
    public static <K, V> V put(java.util.Map<K, V> map, K k, V v) { map.put(k, v); return v; }
}
// FILE: lib/JGiver.java
public interface JGiver<T> { T give(); }
// FILE: lib/JTaker.java
public interface JTaker<T> extends JGiver<T> { void take(T t); }
// FILE: Main.kt
// CASE: Unit that a class of Java passes on
import java.util.*
fun <K, V> MutableMap<K, V>.own(k: K, v: V): V { this[k] = v; return getValue(k) }
fun <E> MutableList<E>.own(e: E): E { add(e); return this[0] }
fun <T> JGiver<T>.own(): T = give()
fun <T> own(taker: JTaker<T>, t: T) = taker.take(t)
fun result(m: WeakHashMap<String, Unit>): Unit = m.getValue("a")
fun main() {
    val weak = WeakHashMap<String, Unit>()
    weak["a"] = Unit
    weak.set("b", Unit)
    weak += "c" to Unit
    println(weak.toSortedMap())
    println(weak.own("d", Unit))
    println(result(weak))
    println(JBox.put(weak, "e", Unit))
    println(weak.size)
    val identity = IdentityHashMap<Unit, Unit>()
    identity[Unit] = Unit
    println(identity.own(Unit, Unit))
    for ((k, v) in identity) println("$k $v")
    val table = Hashtable<Unit, String>()
    table[Unit] = "table"
    println(table.getValue(Unit))
    val map = JMap<Unit, Unit>()
    map[Unit] = Unit
    println(map.own(Unit, Unit))
    val list = JList<Unit>()
    list += Unit
    list[0] = Unit
    println(list.own(Unit))
    println(list.first())
    println(list.map { it.toString() })
    val box = JBox<Unit>()
    own(box, Unit)
    println(box.own())
    println(JBox.of(Unit).own())
}
// CASE: variables for a Unit that are assigned again
fun <T> JGiver<T>.own(): T = give()
var top: Unit? = null
class Held { var h: Unit? = null; val o: Any = Unit }
fun nullable() { var w: Unit? = null; w = Unit; println(w); w = println("again"); println(w); w = null; println(w) }
fun ofJava(b: JBox<Unit>) {
    var w = b.own()
    w = Unit
    println(w)
    val z = w
    println(z)
    println("$w ${w.toString()}")
    println(when (w) { Unit -> "unit" })
    w = println("again")
    println(w)
}
fun inferred() { val m = java.util.WeakHashMap<String, Unit>(); m["a"] = Unit; var last = m.getValue("a"); last = println("map"); println(last) }
fun inLambda(b: JBox<Unit>) { var w = b.own(); run { w = Unit; println(w) }; println(w); val l = { w }; println(l()) }
fun inLoop(b: JBox<Unit>) { var w = b.own(); var i = 0; do { w = Unit; i++ } while (w != Unit); println("$i $w") }
fun wide(x: Any) { var w: Any? = null; w = Unit; println(w); w = println("wide"); println(w); if (x is Unit) { println(x); val y: Unit = x; println(y) } }
fun checked(x: Unit?) { if (x is Unit) println(x); if (x != null) { println(x); val y: Unit = x; println(y) }; println(x ?: "none"); println(x!!) }
fun fields() { val h = Held(); h.h = Unit; println(h.h); val o = h.o as Unit; println(o); println(h.o); top = Unit; println(top) }
fun returned(): Unit { var w: Unit? = null; w = Unit; return w }
fun object_(): Unit? { var w: Unit? = null; w = Unit; return w }
fun branch(c: Boolean) { var w: Unit?; if (c) w = Unit else w = println("else"); println(w); w = w ?: Unit; println(w) }
fun <T> generic(t: T) { var w: T? = null; w = t; println(w) }
fun main() {
    val b = JBox.of(Unit)
    nullable()
    ofJava(b)
    inferred()
    inLambda(b)
    inLoop(b)
    wide(Unit)
    checked(Unit)
    fields()
    println(returned())
    println(object_())
    branch(true)
    branch(false)
    generic(Unit)
}
// CASE: types with Unit
// Type arguments that Kotlin writes specially, passed on by classes of Java. As their supertypes have them, they are platform types.
// NAMES:
import java.util.*
fun <K, V> MutableMap<K, V>.own(k: K, v: V): V { this[k] = v; return getValue(k) }
fun <E> MutableList<E>.own(e: E): E { add(e); return this[0] }
fun <T> JGiver<T>.own(): T = give()
fun <T> own(taker: JTaker<T>, t: T) = taker.take(t)
fun f1(m: WeakHashMap<Unit, Unit>, v: Unit) { m.set(v, v); val a: Unit = m.own(v, v); val b: MutableMap<Unit, Unit> = m; for ((k, w) in m) { val c: Unit = k; val d: Unit = w }; JBox.put(m, v, v) }
fun f2(m: WeakHashMap<Unit, Unit>, v: Unit) { m[v] = v }
fun f3(m: IdentityHashMap<Unit, Unit>, v: Unit) { m.set(v, v); val a: Unit = m.own(v, v); val b: MutableMap<Unit, Unit> = m; for ((k, w) in m) { val c: Unit = k; val d: Unit = w }; JBox.put(m, v, v) }
fun f4(m: IdentityHashMap<Unit, Unit>, v: Unit) { m[v] = v }
fun f5(m: JMap<Unit, Unit>, v: Unit) { m.set(v, v); val a: Unit = m.own(v, v); val b: MutableMap<Unit, Unit> = m; for ((k, w) in m) { val c: Unit = k; val d: Unit = w }; JBox.put(m, v, v) }
fun f6(m: JMap<Unit, Unit>, v: Unit) { m[v] = v }
fun f7(m: JList<Unit>, v: Unit) { val a: Unit = m.own(v); val b: MutableList<Unit> = m; for (e in m) { val c: Unit = e }; val d: List<Unit> = m.toList(); val e: Unit = m.first() }
fun f8(m: JSet<Unit>, v: Unit) { val b: MutableSet<Unit> = m; for (e in m) { val c: Unit = e }; val d: List<Unit> = m.map { it }; val e: Unit = m.first() }
fun f9(m: JBox<Unit>, v: Unit) { own(m, v); val a: Unit = m.own(); val b: JTaker<Unit> = m; val c: Unit = JBox.of(v).own() }
fun f10(m: WeakHashMap<Unit?, Unit?>, v: Unit?) { m.set(v, v); val a: Unit? = m.own(v, v); val b: MutableMap<Unit?, Unit?> = m; for ((k, w) in m) { val c: Unit? = k; val d: Unit? = w }; JBox.put(m, v, v) }
fun f11(m: WeakHashMap<Unit?, Unit?>, v: Unit?) { m[v] = v }
fun f12(m: IdentityHashMap<Unit?, Unit?>, v: Unit?) { m.set(v, v); val a: Unit? = m.own(v, v); val b: MutableMap<Unit?, Unit?> = m; for ((k, w) in m) { val c: Unit? = k; val d: Unit? = w }; JBox.put(m, v, v) }
fun f13(m: IdentityHashMap<Unit?, Unit?>, v: Unit?) { m[v] = v }
fun f14(m: JMap<Unit?, Unit?>, v: Unit?) { m.set(v, v); val a: Unit? = m.own(v, v); val b: MutableMap<Unit?, Unit?> = m; for ((k, w) in m) { val c: Unit? = k; val d: Unit? = w }; JBox.put(m, v, v) }
fun f15(m: JMap<Unit?, Unit?>, v: Unit?) { m[v] = v }
fun f16(m: JList<Unit?>, v: Unit?) { val a: Unit? = m.own(v); val b: MutableList<Unit?> = m; for (e in m) { val c: Unit? = e }; val d: List<Unit?> = m.toList(); val e: Unit? = m.first() }
fun f17(m: JSet<Unit?>, v: Unit?) { val b: MutableSet<Unit?> = m; for (e in m) { val c: Unit? = e }; val d: List<Unit?> = m.map { it }; val e: Unit? = m.first() }
fun f18(m: JBox<Unit?>, v: Unit?) { own(m, v); val a: Unit? = m.own(); val b: JTaker<Unit?> = m; val c: Unit? = JBox.of(v).own() }
fun f19(m: WeakHashMap<Array<Unit>, Array<Unit>>, v: Array<Unit>) { m.set(v, v); val a: Array<Unit> = m.own(v, v); val b: MutableMap<Array<Unit>, Array<Unit>> = m; for ((k, w) in m) { val c: Array<Unit> = k; val d: Array<Unit> = w }; JBox.put(m, v, v) }
fun f20(m: WeakHashMap<Array<Unit>, Array<Unit>>, v: Array<Unit>) { m[v] = v }
fun f21(m: IdentityHashMap<Array<Unit>, Array<Unit>>, v: Array<Unit>) { m.set(v, v); val a: Array<Unit> = m.own(v, v); val b: MutableMap<Array<Unit>, Array<Unit>> = m; for ((k, w) in m) { val c: Array<Unit> = k; val d: Array<Unit> = w }; JBox.put(m, v, v) }
fun f22(m: IdentityHashMap<Array<Unit>, Array<Unit>>, v: Array<Unit>) { m[v] = v }
fun f23(m: JMap<Array<Unit>, Array<Unit>>, v: Array<Unit>) { m.set(v, v); val a: Array<Unit> = m.own(v, v); val b: MutableMap<Array<Unit>, Array<Unit>> = m; for ((k, w) in m) { val c: Array<Unit> = k; val d: Array<Unit> = w }; JBox.put(m, v, v) }
fun f24(m: JMap<Array<Unit>, Array<Unit>>, v: Array<Unit>) { m[v] = v }
fun f25(m: JList<Array<Unit>>, v: Array<Unit>) { val a: Array<Unit> = m.own(v); val b: MutableList<Array<Unit>> = m; for (e in m) { val c: Array<Unit> = e }; val d: List<Array<Unit>> = m.toList(); val e: Array<Unit> = m.first() }
fun f26(m: JSet<Array<Unit>>, v: Array<Unit>) { val b: MutableSet<Array<Unit>> = m; for (e in m) { val c: Array<Unit> = e }; val d: List<Array<Unit>> = m.map { it }; val e: Array<Unit> = m.first() }
fun f27(m: JBox<Array<Unit>>, v: Array<Unit>) { own(m, v); val a: Array<Unit> = m.own(); val b: JTaker<Array<Unit>> = m; val c: Array<Unit> = JBox.of(v).own() }
fun f28(m: WeakHashMap<List<Unit>, List<Unit>>, v: List<Unit>) { m.set(v, v); val a: List<Unit> = m.own(v, v); val b: MutableMap<List<Unit>, List<Unit>> = m; for ((k, w) in m) { val c: List<Unit> = k; val d: List<Unit> = w }; JBox.put(m, v, v) }
fun f29(m: WeakHashMap<List<Unit>, List<Unit>>, v: List<Unit>) { m[v] = v }
fun f30(m: IdentityHashMap<List<Unit>, List<Unit>>, v: List<Unit>) { m.set(v, v); val a: List<Unit> = m.own(v, v); val b: MutableMap<List<Unit>, List<Unit>> = m; for ((k, w) in m) { val c: List<Unit> = k; val d: List<Unit> = w }; JBox.put(m, v, v) }
fun f31(m: IdentityHashMap<List<Unit>, List<Unit>>, v: List<Unit>) { m[v] = v }
fun f32(m: JMap<List<Unit>, List<Unit>>, v: List<Unit>) { m.set(v, v); val a: List<Unit> = m.own(v, v); val b: MutableMap<List<Unit>, List<Unit>> = m; for ((k, w) in m) { val c: List<Unit> = k; val d: List<Unit> = w }; JBox.put(m, v, v) }
fun f33(m: JMap<List<Unit>, List<Unit>>, v: List<Unit>) { m[v] = v }
fun f34(m: JList<List<Unit>>, v: List<Unit>) { val a: List<Unit> = m.own(v); val b: MutableList<List<Unit>> = m; for (e in m) { val c: List<Unit> = e }; val d: List<List<Unit>> = m.toList(); val e: List<Unit> = m.first() }
fun f35(m: JSet<List<Unit>>, v: List<Unit>) { val b: MutableSet<List<Unit>> = m; for (e in m) { val c: List<Unit> = e }; val d: List<List<Unit>> = m.map { it }; val e: List<Unit> = m.first() }
fun f36(m: JBox<List<Unit>>, v: List<Unit>) { own(m, v); val a: List<Unit> = m.own(); val b: JTaker<List<Unit>> = m; val c: List<Unit> = JBox.of(v).own() }
fun f37(m: WeakHashMap<MutableList<Unit>, MutableList<Unit>>, v: MutableList<Unit>) { m.set(v, v); val a: MutableList<Unit> = m.own(v, v); val b: MutableMap<MutableList<Unit>, MutableList<Unit>> = m; for ((k, w) in m) { val c: MutableList<Unit> = k; val d: MutableList<Unit> = w }; JBox.put(m, v, v) }
fun f38(m: WeakHashMap<MutableList<Unit>, MutableList<Unit>>, v: MutableList<Unit>) { m[v] = v }
fun f39(m: IdentityHashMap<MutableList<Unit>, MutableList<Unit>>, v: MutableList<Unit>) { m.set(v, v); val a: MutableList<Unit> = m.own(v, v); val b: MutableMap<MutableList<Unit>, MutableList<Unit>> = m; for ((k, w) in m) { val c: MutableList<Unit> = k; val d: MutableList<Unit> = w }; JBox.put(m, v, v) }
fun f40(m: IdentityHashMap<MutableList<Unit>, MutableList<Unit>>, v: MutableList<Unit>) { m[v] = v }
fun f41(m: JMap<MutableList<Unit>, MutableList<Unit>>, v: MutableList<Unit>) { m.set(v, v); val a: MutableList<Unit> = m.own(v, v); val b: MutableMap<MutableList<Unit>, MutableList<Unit>> = m; for ((k, w) in m) { val c: MutableList<Unit> = k; val d: MutableList<Unit> = w }; JBox.put(m, v, v) }
fun f42(m: JMap<MutableList<Unit>, MutableList<Unit>>, v: MutableList<Unit>) { m[v] = v }
fun f43(m: JList<MutableList<Unit>>, v: MutableList<Unit>) { val a: MutableList<Unit> = m.own(v); val b: MutableList<MutableList<Unit>> = m; for (e in m) { val c: MutableList<Unit> = e }; val d: List<MutableList<Unit>> = m.toList(); val e: MutableList<Unit> = m.first() }
fun f44(m: JSet<MutableList<Unit>>, v: MutableList<Unit>) { val b: MutableSet<MutableList<Unit>> = m; for (e in m) { val c: MutableList<Unit> = e }; val d: List<MutableList<Unit>> = m.map { it }; val e: MutableList<Unit> = m.first() }
fun f45(m: JBox<MutableList<Unit>>, v: MutableList<Unit>) { own(m, v); val a: MutableList<Unit> = m.own(); val b: JTaker<MutableList<Unit>> = m; val c: MutableList<Unit> = JBox.of(v).own() }
fun f46(m: WeakHashMap<(Unit) -> Unit, (Unit) -> Unit>, v: (Unit) -> Unit) { m.set(v, v); val a: (Unit) -> Unit = m.own(v, v); val b: MutableMap<(Unit) -> Unit, (Unit) -> Unit> = m; for ((k, w) in m) { val c: (Unit) -> Unit = k; val d: (Unit) -> Unit = w }; JBox.put(m, v, v) }
fun f47(m: WeakHashMap<(Unit) -> Unit, (Unit) -> Unit>, v: (Unit) -> Unit) { m[v] = v }
fun f48(m: IdentityHashMap<(Unit) -> Unit, (Unit) -> Unit>, v: (Unit) -> Unit) { m.set(v, v); val a: (Unit) -> Unit = m.own(v, v); val b: MutableMap<(Unit) -> Unit, (Unit) -> Unit> = m; for ((k, w) in m) { val c: (Unit) -> Unit = k; val d: (Unit) -> Unit = w }; JBox.put(m, v, v) }
fun f49(m: IdentityHashMap<(Unit) -> Unit, (Unit) -> Unit>, v: (Unit) -> Unit) { m[v] = v }
fun f50(m: JMap<(Unit) -> Unit, (Unit) -> Unit>, v: (Unit) -> Unit) { m.set(v, v); val a: (Unit) -> Unit = m.own(v, v); val b: MutableMap<(Unit) -> Unit, (Unit) -> Unit> = m; for ((k, w) in m) { val c: (Unit) -> Unit = k; val d: (Unit) -> Unit = w }; JBox.put(m, v, v) }
fun f51(m: JMap<(Unit) -> Unit, (Unit) -> Unit>, v: (Unit) -> Unit) { m[v] = v }
fun f52(m: JList<(Unit) -> Unit>, v: (Unit) -> Unit) { val a: (Unit) -> Unit = m.own(v); val b: MutableList<(Unit) -> Unit> = m; for (e in m) { val c: (Unit) -> Unit = e }; val d: List<(Unit) -> Unit> = m.toList(); val e: (Unit) -> Unit = m.first() }
fun f53(m: JSet<(Unit) -> Unit>, v: (Unit) -> Unit) { val b: MutableSet<(Unit) -> Unit> = m; for (e in m) { val c: (Unit) -> Unit = e }; val d: List<(Unit) -> Unit> = m.map { it }; val e: (Unit) -> Unit = m.first() }
fun f54(m: JBox<(Unit) -> Unit>, v: (Unit) -> Unit) { own(m, v); val a: (Unit) -> Unit = m.own(); val b: JTaker<(Unit) -> Unit> = m; val c: (Unit) -> Unit = JBox.of(v).own() }
fun f55(m: WeakHashMap<suspend () -> Unit, suspend () -> Unit>, v: suspend () -> Unit) { m.set(v, v); val a: suspend () -> Unit = m.own(v, v); val b: MutableMap<suspend () -> Unit, suspend () -> Unit> = m; for ((k, w) in m) { val c: suspend () -> Unit = k; val d: suspend () -> Unit = w }; JBox.put(m, v, v) }
fun f56(m: WeakHashMap<suspend () -> Unit, suspend () -> Unit>, v: suspend () -> Unit) { m[v] = v }
fun f57(m: IdentityHashMap<suspend () -> Unit, suspend () -> Unit>, v: suspend () -> Unit) { m.set(v, v); val a: suspend () -> Unit = m.own(v, v); val b: MutableMap<suspend () -> Unit, suspend () -> Unit> = m; for ((k, w) in m) { val c: suspend () -> Unit = k; val d: suspend () -> Unit = w }; JBox.put(m, v, v) }
fun f58(m: IdentityHashMap<suspend () -> Unit, suspend () -> Unit>, v: suspend () -> Unit) { m[v] = v }
fun f59(m: JMap<suspend () -> Unit, suspend () -> Unit>, v: suspend () -> Unit) { m.set(v, v); val a: suspend () -> Unit = m.own(v, v); val b: MutableMap<suspend () -> Unit, suspend () -> Unit> = m; for ((k, w) in m) { val c: suspend () -> Unit = k; val d: suspend () -> Unit = w }; JBox.put(m, v, v) }
fun f60(m: JMap<suspend () -> Unit, suspend () -> Unit>, v: suspend () -> Unit) { m[v] = v }
fun f61(m: JList<suspend () -> Unit>, v: suspend () -> Unit) { val a: suspend () -> Unit = m.own(v); val b: MutableList<suspend () -> Unit> = m; for (e in m) { val c: suspend () -> Unit = e }; val d: List<suspend () -> Unit> = m.toList(); val e: suspend () -> Unit = m.first() }
fun f62(m: JSet<suspend () -> Unit>, v: suspend () -> Unit) { val b: MutableSet<suspend () -> Unit> = m; for (e in m) { val c: suspend () -> Unit = e }; val d: List<suspend () -> Unit> = m.map { it }; val e: suspend () -> Unit = m.first() }
fun f63(m: JBox<suspend () -> Unit>, v: suspend () -> Unit) { own(m, v); val a: suspend () -> Unit = m.own(); val b: JTaker<suspend () -> Unit> = m; val c: suspend () -> Unit = JBox.of(v).own() }
fun f64(m: WeakHashMap<String.(Int) -> Unit, String.(Int) -> Unit>, v: String.(Int) -> Unit) { m.set(v, v); val a: String.(Int) -> Unit = m.own(v, v); val b: MutableMap<String.(Int) -> Unit, String.(Int) -> Unit> = m; for ((k, w) in m) { val c: String.(Int) -> Unit = k; val d: String.(Int) -> Unit = w }; JBox.put(m, v, v) }
fun f65(m: WeakHashMap<String.(Int) -> Unit, String.(Int) -> Unit>, v: String.(Int) -> Unit) { m[v] = v }
fun f66(m: IdentityHashMap<String.(Int) -> Unit, String.(Int) -> Unit>, v: String.(Int) -> Unit) { m.set(v, v); val a: String.(Int) -> Unit = m.own(v, v); val b: MutableMap<String.(Int) -> Unit, String.(Int) -> Unit> = m; for ((k, w) in m) { val c: String.(Int) -> Unit = k; val d: String.(Int) -> Unit = w }; JBox.put(m, v, v) }
fun f67(m: IdentityHashMap<String.(Int) -> Unit, String.(Int) -> Unit>, v: String.(Int) -> Unit) { m[v] = v }
fun f68(m: JMap<String.(Int) -> Unit, String.(Int) -> Unit>, v: String.(Int) -> Unit) { m.set(v, v); val a: String.(Int) -> Unit = m.own(v, v); val b: MutableMap<String.(Int) -> Unit, String.(Int) -> Unit> = m; for ((k, w) in m) { val c: String.(Int) -> Unit = k; val d: String.(Int) -> Unit = w }; JBox.put(m, v, v) }
fun f69(m: JMap<String.(Int) -> Unit, String.(Int) -> Unit>, v: String.(Int) -> Unit) { m[v] = v }
fun f70(m: JList<String.(Int) -> Unit>, v: String.(Int) -> Unit) { val a: String.(Int) -> Unit = m.own(v); val b: MutableList<String.(Int) -> Unit> = m; for (e in m) { val c: String.(Int) -> Unit = e }; val d: List<String.(Int) -> Unit> = m.toList(); val e: String.(Int) -> Unit = m.first() }
fun f71(m: JSet<String.(Int) -> Unit>, v: String.(Int) -> Unit) { val b: MutableSet<String.(Int) -> Unit> = m; for (e in m) { val c: String.(Int) -> Unit = e }; val d: List<String.(Int) -> Unit> = m.map { it }; val e: String.(Int) -> Unit = m.first() }
fun f72(m: JBox<String.(Int) -> Unit>, v: String.(Int) -> Unit) { own(m, v); val a: String.(Int) -> Unit = m.own(); val b: JTaker<String.(Int) -> Unit> = m; val c: String.(Int) -> Unit = JBox.of(v).own() }
fun f73(m: WeakHashMap<Pair<Unit, Nothing?>, Pair<Unit, Nothing?>>, v: Pair<Unit, Nothing?>) { m.set(v, v); val a: Pair<Unit, Nothing?> = m.own(v, v); val b: MutableMap<Pair<Unit, Nothing?>, Pair<Unit, Nothing?>> = m; for ((k, w) in m) { val c: Pair<Unit, Nothing?> = k; val d: Pair<Unit, Nothing?> = w }; JBox.put(m, v, v) }
fun f74(m: WeakHashMap<Pair<Unit, Nothing?>, Pair<Unit, Nothing?>>, v: Pair<Unit, Nothing?>) { m[v] = v }
fun f75(m: IdentityHashMap<Pair<Unit, Nothing?>, Pair<Unit, Nothing?>>, v: Pair<Unit, Nothing?>) { m.set(v, v); val a: Pair<Unit, Nothing?> = m.own(v, v); val b: MutableMap<Pair<Unit, Nothing?>, Pair<Unit, Nothing?>> = m; for ((k, w) in m) { val c: Pair<Unit, Nothing?> = k; val d: Pair<Unit, Nothing?> = w }; JBox.put(m, v, v) }
fun f76(m: IdentityHashMap<Pair<Unit, Nothing?>, Pair<Unit, Nothing?>>, v: Pair<Unit, Nothing?>) { m[v] = v }
fun f77(m: JMap<Pair<Unit, Nothing?>, Pair<Unit, Nothing?>>, v: Pair<Unit, Nothing?>) { m.set(v, v); val a: Pair<Unit, Nothing?> = m.own(v, v); val b: MutableMap<Pair<Unit, Nothing?>, Pair<Unit, Nothing?>> = m; for ((k, w) in m) { val c: Pair<Unit, Nothing?> = k; val d: Pair<Unit, Nothing?> = w }; JBox.put(m, v, v) }
fun f78(m: JMap<Pair<Unit, Nothing?>, Pair<Unit, Nothing?>>, v: Pair<Unit, Nothing?>) { m[v] = v }
fun f79(m: JList<Pair<Unit, Nothing?>>, v: Pair<Unit, Nothing?>) { val a: Pair<Unit, Nothing?> = m.own(v); val b: MutableList<Pair<Unit, Nothing?>> = m; for (e in m) { val c: Pair<Unit, Nothing?> = e }; val d: List<Pair<Unit, Nothing?>> = m.toList(); val e: Pair<Unit, Nothing?> = m.first() }
fun f80(m: JSet<Pair<Unit, Nothing?>>, v: Pair<Unit, Nothing?>) { val b: MutableSet<Pair<Unit, Nothing?>> = m; for (e in m) { val c: Pair<Unit, Nothing?> = e }; val d: List<Pair<Unit, Nothing?>> = m.map { it }; val e: Pair<Unit, Nothing?> = m.first() }
fun f81(m: JBox<Pair<Unit, Nothing?>>, v: Pair<Unit, Nothing?>) { own(m, v); val a: Pair<Unit, Nothing?> = m.own(); val b: JTaker<Pair<Unit, Nothing?>> = m; val c: Pair<Unit, Nothing?> = JBox.of(v).own() }
fun f82(m: WeakHashMap<Class<Unit>, Class<Unit>>, v: Class<Unit>) { m.set(v, v); val a: Class<Unit> = m.own(v, v); val b: MutableMap<Class<Unit>, Class<Unit>> = m; for ((k, w) in m) { val c: Class<Unit> = k; val d: Class<Unit> = w }; JBox.put(m, v, v) }
fun f83(m: WeakHashMap<Class<Unit>, Class<Unit>>, v: Class<Unit>) { m[v] = v }
fun f84(m: IdentityHashMap<Class<Unit>, Class<Unit>>, v: Class<Unit>) { m.set(v, v); val a: Class<Unit> = m.own(v, v); val b: MutableMap<Class<Unit>, Class<Unit>> = m; for ((k, w) in m) { val c: Class<Unit> = k; val d: Class<Unit> = w }; JBox.put(m, v, v) }
fun f85(m: IdentityHashMap<Class<Unit>, Class<Unit>>, v: Class<Unit>) { m[v] = v }
fun f86(m: JMap<Class<Unit>, Class<Unit>>, v: Class<Unit>) { m.set(v, v); val a: Class<Unit> = m.own(v, v); val b: MutableMap<Class<Unit>, Class<Unit>> = m; for ((k, w) in m) { val c: Class<Unit> = k; val d: Class<Unit> = w }; JBox.put(m, v, v) }
fun f87(m: JMap<Class<Unit>, Class<Unit>>, v: Class<Unit>) { m[v] = v }
fun f88(m: JList<Class<Unit>>, v: Class<Unit>) { val a: Class<Unit> = m.own(v); val b: MutableList<Class<Unit>> = m; for (e in m) { val c: Class<Unit> = e }; val d: List<Class<Unit>> = m.toList(); val e: Class<Unit> = m.first() }
fun f89(m: JSet<Class<Unit>>, v: Class<Unit>) { val b: MutableSet<Class<Unit>> = m; for (e in m) { val c: Class<Unit> = e }; val d: List<Class<Unit>> = m.map { it }; val e: Class<Unit> = m.first() }
fun f90(m: JBox<Class<Unit>>, v: Class<Unit>) { own(m, v); val a: Class<Unit> = m.own(); val b: JTaker<Class<Unit>> = m; val c: Class<Unit> = JBox.of(v).own() }
fun f91(m: WeakHashMap<Map<Unit, Unit>, Map<Unit, Unit>>, v: Map<Unit, Unit>) { m.set(v, v); val a: Map<Unit, Unit> = m.own(v, v); val b: MutableMap<Map<Unit, Unit>, Map<Unit, Unit>> = m; for ((k, w) in m) { val c: Map<Unit, Unit> = k; val d: Map<Unit, Unit> = w }; JBox.put(m, v, v) }
fun f92(m: WeakHashMap<Map<Unit, Unit>, Map<Unit, Unit>>, v: Map<Unit, Unit>) { m[v] = v }
fun f93(m: IdentityHashMap<Map<Unit, Unit>, Map<Unit, Unit>>, v: Map<Unit, Unit>) { m.set(v, v); val a: Map<Unit, Unit> = m.own(v, v); val b: MutableMap<Map<Unit, Unit>, Map<Unit, Unit>> = m; for ((k, w) in m) { val c: Map<Unit, Unit> = k; val d: Map<Unit, Unit> = w }; JBox.put(m, v, v) }
fun f94(m: IdentityHashMap<Map<Unit, Unit>, Map<Unit, Unit>>, v: Map<Unit, Unit>) { m[v] = v }
fun f95(m: JMap<Map<Unit, Unit>, Map<Unit, Unit>>, v: Map<Unit, Unit>) { m.set(v, v); val a: Map<Unit, Unit> = m.own(v, v); val b: MutableMap<Map<Unit, Unit>, Map<Unit, Unit>> = m; for ((k, w) in m) { val c: Map<Unit, Unit> = k; val d: Map<Unit, Unit> = w }; JBox.put(m, v, v) }
fun f96(m: JMap<Map<Unit, Unit>, Map<Unit, Unit>>, v: Map<Unit, Unit>) { m[v] = v }
fun f97(m: JList<Map<Unit, Unit>>, v: Map<Unit, Unit>) { val a: Map<Unit, Unit> = m.own(v); val b: MutableList<Map<Unit, Unit>> = m; for (e in m) { val c: Map<Unit, Unit> = e }; val d: List<Map<Unit, Unit>> = m.toList(); val e: Map<Unit, Unit> = m.first() }
fun f98(m: JSet<Map<Unit, Unit>>, v: Map<Unit, Unit>) { val b: MutableSet<Map<Unit, Unit>> = m; for (e in m) { val c: Map<Unit, Unit> = e }; val d: List<Map<Unit, Unit>> = m.map { it }; val e: Map<Unit, Unit> = m.first() }
fun f99(m: JBox<Map<Unit, Unit>>, v: Map<Unit, Unit>) { own(m, v); val a: Map<Unit, Unit> = m.own(); val b: JTaker<Map<Unit, Unit>> = m; val c: Map<Unit, Unit> = JBox.of(v).own() }
