// Setters whose types are the getter's to Kotlin though they are written in another way, and public ones beside a protected one of a superclass, also where the class overrides those of its interface.
import l.*
class Sub : Q() { fun set() { x = 2.0 } }
class Beside : P(), Texts { override fun setX(v: String?) {} }
class Strings : Arrays() { fun setAll(v: Array<String>) { println("Strings " + v.size) } }
class Nullables : Arrays() { fun setAll(v: Array<String?>) { println("Nullables " + v.size) } }
fun set(n: Narrow<out Number>) { n.x = null }
fun setIn(n: Narrow<in Number>) { n.x = 2.5 }
fun setLists(n: Lists<in Number>) { n.x = listOf(1); n.x = mutableListOf<Number>(2); n.x = null }
fun setNullable(n: NullableLists<in Number>) { n.x = mutableListOf<Number>(3); n.x = listOf(4); n.x = null }
fun setMaps(n: NullableMaps<in Number>) { n.x = mutableMapOf<String, Number>("i" to 8); n.x = null }
fun setAbove(n: ListsAbove<in Number>) { n.x = mutableListOf<Any>(5) }
fun setBelow(n: ListsBelow<in Number>) { n.x = listOf(6) }
fun setNested(n: Nested<in Number>) { n.x = listOf(mutableListOf<Number>(7)) }
fun copy(a: Array<out String>) { Strings().all = a }
fun main() {
    Q().x = 2.0; Sub().set(); Beside().x = 3.0
    RawBoth().x = listOf("a"); RawAny().x = listOf("b"); RawStar().x = listOf("c"); RawArguments().x = mapOf("d" to listOf(1))
    Narrow<Number>().x = 1; set(Narrow<Int>()); setIn(Narrow<Any>()); setLists(Lists<Any>())
    setNullable(NullableLists<Any>()); setMaps(NullableMaps<Any>()); setAbove(ListsAbove<Any>()); setBelow(ListsBelow<Any>()); setNested(Nested<Any>())
    Strings().all = arrayOf("e"); Nullables().all = arrayOf("f", "g"); copy(arrayOf("h"))
}
// FILE: lib/l/P.java
package l;
public class P { public double getX() { return 0; } protected void setX(Double v) { System.out.println("P box"); } public void setX(double v) { System.out.println("P " + v); } }
// FILE: lib/l/Texts.java
package l;
public interface Texts { void setX(String v); }
// FILE: lib/l/Q.java
package l;
public class Q extends P implements Texts { @Override public void setX(String v) {} }
// FILE: lib/l/Arrays.java
package l;
public class Arrays { public String[] getAll() { return null; } }
// FILE: lib/l/RawBoth.java
package l;
public class RawBoth { public java.util.List getX() { return null; } public void setX(java.util.List v) { System.out.println("RawBoth " + v); } }
// FILE: lib/l/RawAny.java
package l;
public class RawAny { public java.util.List getX() { return null; } public void setX(java.util.List<Object> v) { System.out.println("RawAny " + v); } }
// FILE: lib/l/RawStar.java
package l;
public class RawStar { public java.util.List getX() { return null; } public void setX(java.util.List<?> v) { System.out.println("RawStar " + v); } }
// FILE: lib/l/RawArguments.java
package l;
import java.util.*;
public class RawArguments { public Map<String, List> getX() { return null; } public void setX(Map<String, List> v) { System.out.println("RawArguments " + v); } }
// FILE: lib/l/Wide.java
package l;
public class Wide<T> { public Object getX() { return null; } public void setX(Object v) { System.out.println("Wide " + v); } }
// FILE: lib/l/Narrow.java
package l;
public class Narrow<T> extends Wide<T> { @Override public T getX() { return null; } }
// FILE: lib/l/Lists.java
package l;
public class Lists<T> extends Wide<T> { @Override public java.util.List<T> getX() { return null; } }
// FILE: lib/l/NullableLists.java
package l;
public class NullableLists<T> extends Wide<T> { @Override @org.jetbrains.annotations.Nullable public java.util.List<T> getX() { return null; } }
// FILE: lib/l/NullableMaps.java
package l;
public class NullableMaps<T> extends Wide<T> { @Override @org.jetbrains.annotations.Nullable public java.util.Map<String, T> getX() { return null; } }
// FILE: lib/org/jetbrains/annotations/Nullable.java
package org.jetbrains.annotations;
public @interface Nullable {}
// FILE: lib/l/ListsAbove.java
package l;
public class ListsAbove<T> extends Wide<T> { @Override public java.util.List<? super T> getX() { return null; } }
// FILE: lib/l/ListsBelow.java
package l;
public class ListsBelow<T> extends Wide<T> { @Override public java.util.List<? extends T> getX() { return null; } }
// FILE: lib/l/Nested.java
package l;
public class Nested<T> extends Wide<T> { @Override public java.util.List<java.util.List<T>> getX() { return null; } }
// FILE: lib/Lib.kt
package lib
class Lib
