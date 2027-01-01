// Kotlin's built-in properties of a Java class (CharSequence.length, Collection.size, Map.size/keys/entries/values,
// Throwable.message/cause, Enum.name/ordinal) and record components can't be assigned, even if the class has a
// matching setX method.

// CASE: reference to a mutable extension property with the name of a built-in one
import kotlin.reflect.*

var StringBuilder.length: Int get() = length; set(v) { setLength(v) }

fun cut0(p: KMutableProperty0<Int>) { p.set(1) }
fun <T, V> cut1(p: KMutableProperty1<T, V>, t: T, v: V) { p.set(t, v) }
fun <T : KMutableProperty0<Int>> bounded(p: T): T = p
fun <T, V> read(p: KProperty1<T, V>, t: T) = "val " + p.get(t)
fun <T, V> read(p: KMutableProperty1<T, V>, t: T) = "var " + p.get(t)

fun main() {
    val s1 = StringBuilder("abc")
    cut0(s1::length)
    println(s1)
    val s2 = StringBuilder("abc")
    cut1(StringBuilder::length, s2, 1)
    println(s2)
    val s3 = StringBuilder("abc")
    val f: KMutableProperty0<Int> = s3::length
    f.set(2)
    println(s3)
    val s4 = StringBuilder("abc")
    bounded(s4::length).set(1)
    println(s4)
    println(read(StringBuilder::length, StringBuilder("abc")))
}

// CASE: ordinary Java getter and setter and record with getX stay mutable
class KPlain : JPlain()

fun main() {
    val j = JPlain()
    j.length = 9
    j.length += 2
    j.length++
    println(j.length)
    val k = KPlain()
    k.length = 13
    k.length += 1
    println(k.length)
    val r = JRecGet(5)
    r.x = 7
    r.x += 1
    println(r.x)
}
// FILE: JPlain.java
public class JPlain {
    private int len = 3;
    public int getLength() { return len; }
    public void setLength(int n) { len = n; }
}
// FILE: JRecGet.java
public record JRecGet(int x) {
    public int getX() { return x; }
    public void setX(int v) {}
}

// CASE: Kotlin subclass overriding built-in property with var stays mutable
class KOwnVar : JSeqNoSet() {
    override var length: Int = 5
    fun bump() {
        length = 7
        this.length += 2
        length++
    }
}

class KOwnVarEx : JExNoSet() {
    override var message: String = "a"
}

fun main() {
    val s = KOwnVar()
    s.bump()
    println(s.length)
    val e = KOwnVarEx()
    e.message = "b"
    println(e.message)
}
// FILE: JSeqNoSet.java
public class JSeqNoSet implements CharSequence {
    public int length() { return 4; }
    public char charAt(int i) { return 'a'; }
    public CharSequence subSequence(int s, int e) { return this; }
}
// FILE: JExNoSet.java
public class JExNoSet extends Exception {
    public JExNoSet() { super("boom"); }
}

// CASE: StringBuilder.length cannot be assigned
// NAMES:
fun f(sb: StringBuilder, maybe: StringBuilder?, any: Any) {
    sb.length = 1
    sb.length += 1
    sb.length++
    with(sb) { length = 1 }
    maybe?.length = 1
    if (any is StringBuilder) any.length = 1
}

// CASE: extension var does not make StringBuilder.length assignable
// NAMES:
var StringBuilder.length: Int get() = length; set(v) { setLength(v) }
fun f(sb: StringBuilder) {
    sb.length = 1
    sb.length += 1
    sb.length++
}

// CASE: Java CharSequence.length cannot be assigned
// NAMES:
class KSubSeq : JSeq() {
    fun f() {
        length = 1
        this.length = 1
    }
}
fun f(s: JSeq, sub: JSubSeq) {
    s.length = 1
    s.length += 1
    s.length++
    sub.length = 1
}
// FILE: JSeq.java
public class JSeq implements CharSequence {
    public int length() { return 4; }
    public void setLength(int n) {}
    public char charAt(int i) { return 'a'; }
    public CharSequence subSequence(int s, int e) { return this; }
}
// FILE: JBaseLen.java
public class JBaseLen {
    public int length() { return 4; }
}
// FILE: JSubSeq.java
public class JSubSeq extends JBaseLen implements CharSequence {
    public void setLength(int n) {}
    public char charAt(int i) { return 'a'; }
    public CharSequence subSequence(int s, int e) { return this; }
}

// CASE: Java Collection.size cannot be assigned
// NAMES:
fun f(l: JList) {
    l.size = 1
    l.size += 1
}
// FILE: JList.java
import java.util.AbstractList;
public class JList extends AbstractList<String> {
    public String get(int i) { return "x"; }
    public int size() { return 2; }
    public void setSize(int n) {}
}

// CASE: Java Map.size cannot be assigned
// NAMES:
fun f(m: JMap) { m.size = 1 }
// FILE: JMap.java
import java.util.*;
public class JMap extends HashMap<String, Integer> {
    public void setSize(int n) {}
}

// CASE: Java Map.keys and Map.entries cannot be assigned
// NAMES:
fun f(m: JMap) {
    m.keys = mutableSetOf()
    m.entries = mutableSetOf()
}
// FILE: JMap.java
import java.util.*;
public class JMap extends HashMap<String, Integer> {
    public void setKeys(Set<String> s) {}
    public void setEntries(Set<Map.Entry<String, Integer>> s) {}
}

// CASE: Java Throwable.message and cause cannot be assigned
// NAMES:
fun f(e: JEx, p: JPrivEx) {
    e.message = "no"
    e.message += "!"
    e.cause = null
    p.message = "no"
}
// FILE: JEx.java
public class JEx extends Exception {
    public void setMessage(String m) {}
    public void setCause(Throwable c) {}
}
// FILE: JPrivEx.java
public class JPrivEx extends Exception {
    public String getMessage() { return "boom"; }
    private void setMessage(String m) {}
}

// CASE: Kotlin subclass of Java Throwable cannot assign message
// NAMES:
class KEx : JEx() {
    fun f() { message = "no" }
}
fun f(e: KEx) { e.message = "no" }
// FILE: JEx.java
public class JEx extends Exception {
    public void setMessage(String m) {}
}

// CASE: Java Enum.name and ordinal cannot be assigned
// NAMES:
enum class KEnum {
    A;
    fun setName(s: String) {}
    fun setOrdinal(n: Int) {}
}
fun f(e: JEnum, k: KEnum) {
    e.name = "Y"
    e.ordinal = 1
    k.name = "B"
    k.ordinal = 2
}
// FILE: JEnum.java
public enum JEnum {
    X;
    public void setName(String s) {}
    public void setOrdinal(int n) {}
}

// CASE: Java record component cannot be assigned
// NAMES:
fun f(r: JRec, maybe: JRec?) {
    r.x = 2
    r.x += 1
    r.x++
    with(r) { x = 3 }
    maybe?.x = 4
}
// FILE: JRec.java
public record JRec(int x) {
    public void setX(int v) {}
}
