// MESSAGES:
// A class that purely implements a collection has copies of the methods that it inherits, in which a type parameter of the superclass, whose
// values are checked by what it stands for, is the type that the class gives for it.
// FILE: org/chromium/build/annotations/NullMarked.java
package org.chromium.build.annotations;
public @interface NullMarked {}
// FILE: Base.java
@org.chromium.build.annotations.NullMarked
public abstract class Base<T, K> extends java.util.AbstractList<T> { public T get(K key) { return null; } }
// FILE: Keyed.java
@org.chromium.build.annotations.NullMarked
@kotlin.jvm.PurelyImplements("kotlin.collections.MutableList")
public abstract class Keyed<T> extends Base<T, String> {
    public abstract T get(int i);
    public int size() { return 0; }
}
// FILE: Main.kt
fun copied(k: Keyed<Int>) { k.get("a") }
fun inherited(k: Base<Int, String>) { k.get("a") }
fun ofNull(k: Base<Int, String>) { k.get(null) }
