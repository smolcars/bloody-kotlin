// CASE: calls that take a supertype of a Java class know that null can come out of it
// REJECT: String?
// REJECT: U?
import java.util.AbstractList

fun <X> AbstractList<X>.same(): AbstractList<X> = this
fun <X> Box<X>.item(): X = get()
fun <X> itemOf(box: Box<X>): X = box.get()
fun <X, B : Box<X>> itemBelow(box: B): X = box.get()
fun <X> Box<out List<X>>.inner(): X = get().first()

class Texts(texts: java.util.ArrayList<String?>) {
    val kept = texts.same()
}

fun result(texts: java.util.ArrayList<String?>) = texts.same()

fun directly(texts: java.util.ArrayList<String?>) = texts.same().first().length
fun ofAResult(texts: java.util.ArrayList<String?>) = result(texts).first().length
fun ofAProperty(texts: Texts) = texts.kept.first().length
fun ofALocalVariable(texts: java.util.ArrayList<String?>): Int {
    val local = texts.same()
    val first = local.first()
    return first.length
}

fun ofAnExtension(box: Sub<String?>) = box.item().length
fun ofAnArgument(box: Sub<String?>) = itemOf(box).length
fun ofABound(box: Sub<String?>) = itemBelow(box).length
fun ofJava(box: Sub<String?>) = J.item(box).length
fun ofJavasBox(box: Sub<String?>) = J.box(box).get().length
fun ofJavasBound(box: Sub<String?>) = J.itemBelow(box).length
fun inAList(box: Lists<String?>) = box.item().first().length
fun ofAList(box: Lists<String?>) = box.inner().length
fun inAProjectedList(box: Projected<String?>) = box.item().first().length
fun ofAProjectedList(box: Projected<String?>) = box.inner().length
fun inAnArray(box: Arrays<String?>) = box.item()[0].length
fun <U> ofAParameter(box: Sub<U?>): Any = box.item()

fun notNull(box: Sub<String>) = box.item().length + itemOf(box).length + J.item(box).length
fun notNullInAList(box: Lists<String>, projected: Projected<String>) = box.item().first().length + projected.inner().length
fun <U : Any> notNullParameter(box: Sub<U>): Any = box.item()
// FILE: Box.java
public class Box<T> {
    private T value;
    public T get() { return value; }
}
// FILE: Sub.java
public class Sub<T> extends Box<T> { }
// FILE: Lists.java
public class Lists<T> extends Box<java.util.List<T>> { }
// FILE: Projected.java
public class Projected<T> extends Box<java.util.List<? extends T>> { }
// FILE: Arrays.java
public class Arrays<T> extends Box<T[]> { }
// FILE: J.java
public class J {
    public static <T> T item(Box<T> box) { return box.get(); }
    public static <T> Box<T> box(Box<T> box) { return box; }
    public static <T, B extends Box<T>> T itemBelow(B box) { return box.get(); }
}

// CASE: so do Java collections and arrays, projections and intersections that can be null
// REJECT: a nullable receiver of type
interface Named { fun name() = "n" }
interface Aged
class Dog : Named, Aged
class Cat : Named, Aged

fun <X> Box<X>.item(): X = get()
fun <X> sub(value: X): Sub<X> = Sub()
fun <X> List<Box<out X>>.firstItem(): X = first().get()

fun ofAJavaList(isThere: Boolean): Int {
    val list = if (isThere) J.strings() else null
    return sub(list).item().size
}
fun ofAJavaArray(isThere: Boolean): Int {
    val array = if (isThere) J.array() else null
    return sub(array).item().size
}
fun ofAProjection(boxes: List<Sub<out String?>>) = boxes.firstItem().length
fun ofAnIntersection(isDog: Boolean, isCat: Boolean) = sub(if (isDog) Dog() else if (isCat) Cat() else null).item().name()

fun ofAJavaListThatIsThere() = sub(J.strings()).item().size
fun ofAProjectionWithoutNull(boxes: List<Sub<out String>>) = boxes.firstItem().length
fun ofAnIntersectionWithoutNull(isDog: Boolean) = sub(if (isDog) Dog() else Cat()).item().name()
// FILE: Box.java
public class Box<T> {
    private T value;
    public T get() { return value; }
}
// FILE: Sub.java
public class Sub<T> extends Box<T> { }
// FILE: J.java
public class J {
    public static java.util.List<String> strings() { return null; }
    public static String[] array() { return null; }
}

// CASE: a library says so in the types of what it declares
// REJECT: String?
fun main() {
    println(lib.nullable.first()?.length)
    println(lib.nullable.first().length)
    println(lib.nullableOnes().first().length)
}
// FILE: lib/Lib.kt
package lib

import java.util.AbstractList

fun <X> AbstractList<X>.same(): AbstractList<X> = this

val nullable = java.util.ArrayList<String?>(listOf(null)).same()
fun nullableOnes() = java.util.ArrayList<String?>(listOf(null)).same()

// CASE: null passes through a call that takes a supertype of a Java class
import java.util.AbstractList

fun <X> AbstractList<X>.same(): AbstractList<X> = this

fun main() {
    val texts = java.util.ArrayList<String?>()
    texts.add(null)
    texts.add("a")
    val local = texts.same()
    println(local.first())
    println(local.map { it?.length })
    val vector = java.util.Stack<Int?>()
    vector.push(null)
    println(vector.same().first() == null)
    println(java.util.ArrayList(listOf("solid")).same().first().length)
    println(fromJava("a", true))
}

// What Java returns for a value that isn't null still fits an Any.
fun <U> fromJava(value: U & Any, isWanted: Boolean): Any {
    val same = J.same(value)
    return if (isWanted) same else "other"
}
// FILE: J.java
public class J {
    public static <T> T same(T value) { return value; }
}
