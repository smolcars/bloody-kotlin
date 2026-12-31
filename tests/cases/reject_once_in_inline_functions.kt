// CASE: a property named field
// NAMES:
class Counter {
    operator fun inc() = Counter()
    operator fun plus(more: Int) = Counter()
}

open class Base {
    open var field = 1
    open var other = 1
    open fun field() = 1
}
open class Custom { open var field = Counter() }
open class Exposed { @JvmField var field = 1; @JvmField var other = 1 }
open class Listed { open val field = arrayListOf(1) }

class Child : Base() {
    inline fun set(run: () -> Unit) { super.field = 1; run() }
    inline fun twice(run: () -> Unit) { super.field = 1; super.field = 2; run() }
    inline fun increments(run: () -> Unit) { ++super.field; super.field--; println(++super.field); run() }
    inline fun plus(run: () -> Unit) { super.field += 1; run() }
    inline fun reads(run: () -> Unit) { println(super.field); super.field(); run() }
    inline fun both(run: () -> Unit) { super.field = super.field; super.field = super.other; run() }
    inline fun labels(run: () -> Unit) { super<Base>.field = 1; super@Child.field = 2; run() }
    inline fun other(run: () -> Unit) { super.other = 1; ++super.other; println(super.other); run() }
}

class CustomChild : Custom() {
    inline fun set(run: () -> Unit) { super.field = Counter(); run() }
    inline fun increments(run: () -> Unit) { ++super.field; super.field++; println(++super.field); run() }
    inline fun plus(run: () -> Unit) { super.field += 1; run() }
}

class ExposedChild : Exposed() {
    inline fun set(run: () -> Unit) { super.field = 1; super.other = 1; run() }
    inline fun increments(run: () -> Unit) { ++super.field; ++super.other; run() }
    inline fun reads(run: () -> Unit) { println(super.field); println(super.other); run() }
}

class ListedChild : Listed() {
    inline fun changes(run: () -> Unit) { super.field += 1; super.field[0] = 1; run() }
}

class JavaChild : JavaField() {
    inline fun set(run: () -> Unit) { super.field = 1; super.other = 1; run() }
    inline fun increments(run: () -> Unit) { ++super.field; ++super.other; run() }
}

class AccessorsChild : JavaAccessors() {
    inline fun set(run: () -> Unit) { super.field = 1; super.other = 1; run() }
    inline fun increments(run: () -> Unit) { ++super.field; ++super.other; run() }
    inline fun reads(run: () -> Unit) { println(super.field); println(super.other); run() }
    inline fun calls(run: () -> Unit) { super.setField(super.getField()); run() }
}
// FILE: JavaField.java
public class JavaField {
    public int field;
    public int other;
}
// FILE: JavaAccessors.java
public class JavaAccessors {
    public int getField() { return 1; }
    public void setField(int value) {}
    public int getOther() { return 1; }
    public void setOther(int value) {}
}

// CASE: getField() of Java beside an interface
// REJECT: accessing super members from public-API inline
interface Marker

class Child : JavaAccessors(), Marker {
    inline fun reads(run: () -> Unit) { println(super.field); run() }
    inline fun set(run: () -> Unit) { super.field = 1; run() }
}

class ChildOfDefault : Default, Marker {
    inline fun reads(run: () -> Unit) { println(super.field); run() }
}
// FILE: JavaAccessors.java
public class JavaAccessors {
    public int getField() { return 1; }
    public void setField(int value) {}
}
// FILE: Default.java
public interface Default {
    default int getField() { return 1; }
}

// CASE: an inline parameter
// NAMES:
operator fun <T, V> Function1<T, V>.inc() = this
operator fun <T, V> Function1<T, V>.dec() = this
operator fun <T, V> Function1<T, V>.plus(more: Any?) = this
operator fun <T, V> Function1<T, V>.not() = this

class Box {
    operator fun get(f: Any?) = 1
    operator fun set(f: Any?, value: Int) {}
}

class Adding { operator fun plusAssign(f: Any?) {} }

inline fun <T, V> prefix(s: (p: T) -> V) { ++s }
inline fun <T, V> postfix(s: (p: T) -> V) { s++ }
inline fun <T, V> used(s: (p: T) -> V) { println(++s); println(s--) }
inline fun <T, V> twice(s: (p: T) -> V, t: (p: T) -> V) { ++s; ++s; --t; println(s.hashCode()) }
inline fun <T, V> plus(s: (p: T) -> V) { s += 1; s += s }
inline fun <T, V> set(s: (p: T) -> V) { s = s }
inline fun <T, V> not(s: (p: T) -> V) { !s; println(s == s) }
inline fun <T, V> elements(s: (p: T) -> V, box: Box) { box[s]++; ++box[s]; box[s] += 1 }
inline fun <T, V> added(s: (p: T) -> V, adding: Adding) { adding += s }
inline fun <T, V> notInlined(noinline s: (p: T) -> V, run: () -> Unit) { ++s; run() }
inline fun <T, V> inLambda(s: (p: T) -> V) { val change = { ++s; 1 }; println(change()) }
inline fun <T, V> inObject(crossinline s: (p: T) -> V) { println(object { fun change() { ++s } }) }
inline fun <T, V> inDefault(s: (p: T) -> V, change: () -> Unit = { ++s }) { change() }
inline fun <T, V> copied(s: (p: T) -> V) { var copy = s; ++copy; copy += s }

// CASE: a val
// NAMES:
class Counter { operator fun inc() = Counter() }
class Wrong { operator fun inc() = "text" }

val top = Counter()

class Holder {
    val member = Counter()
    val wrong = Wrong()
    fun run() { ++member; this.member++; println(++member) }
}

fun parameter(counter: Counter) { ++counter; counter++; println(++counter); println(counter++) }

fun others(holder: Holder) {
    val local = Counter()
    ++local
    local++
    ++top
    ++holder.member
    Holder().member++
    println(++holder.member)
    ++holder.wrong
}
