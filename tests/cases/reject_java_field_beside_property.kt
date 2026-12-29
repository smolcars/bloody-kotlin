// REJECT: val cannot be reassigned
// FILE: J.java
public class J { public int x = 1; public static J make() { return new J(); } }
// FILE: p/Kept.java
package p;
public class Kept { protected int x = 1; }
// FILE: Main.kt
// The Java field isn't assigned or read where a subclass has a property of its own, or where the code doesn't see it.
class Own : J() { val x = "own" }
fun <T : J> assignOwn(t: T) { if (t is Own) t.x = "" }
open class OwnPrivate : J() { private val x = "own" }
fun readPrivate(t: Any): Any = if (t is OwnPrivate) t.x else 0
fun readPrivateOfJava(): Any { val t = J.make(); return if (t is OwnPrivate) t.x else 0 }
fun readPrivateOfNullable(t: J?): Any = if (t is OwnPrivate) t.x else 0
fun <T : J?> readPrivateOfNullableBound(t: T): Any = if (t is OwnPrivate) t.x else 0
fun <T : J> readPrivateOfNullableParam(t: T?): Any = if (t is OwnPrivate) t.x else 0
fun readPrivateInSafeCall(t: J): Any? = if (t is OwnPrivate) t?.x else 0
fun readPrivateOfSeveral(t: Any): Any = if (t is OwnPrivate && t is Runnable) t.x else 0

interface Plain { val x: Int }
open class Base { protected var y = 2 }
open class Keeps : p.Kept() {
    fun assign(t: p.Kept) { if (t is Plain) t.x = 5 }
    fun read(t: p.Kept): Any = if (t is Runnable) t.x else 0
}
open class Derived : Base() {
    fun <T> read(t: T): Any where T : Plain, T : Base = t.y
    fun readCast(t: Base): Any = if (t is Plain) t.y else 0
    fun readComparable(t: Base): Any = if (t is Comparable<*>) t.y else 0
    fun readFunction(t: Base): Any = if (t is Function0<*>) t.y else 0
}
