// MESSAGES: -Xjspecify-annotations=warn -Xnullability-annotations=@org.jspecify.annotations:warn -Xnullability-annotations=@kotlin.annotations.jvm:warn
// Values from Java that may be null by annotations that kotlinc only warns by.
// FILE: org/jspecify/annotations/Nullable.java
package org.jspecify.annotations;
@java.lang.annotation.Target(java.lang.annotation.ElementType.TYPE_USE) public @interface Nullable {}
// FILE: org/jspecify/annotations/NonNull.java
package org.jspecify.annotations;
@java.lang.annotation.Target(java.lang.annotation.ElementType.TYPE_USE) public @interface NonNull {}
// FILE: J.java
import org.jspecify.annotations.*;
public class J {
    public static @Nullable String text() { return null; }
    public static @NonNull String sure() { return ""; }
    public static @Nullable Integer number() { return null; }
    public static void take(@NonNull String s) {}
    public static void takeAny(@Nullable String s) {}
    public static J make() { return new J(); }
    public @NonNull String of(@NonNull String s) { return s; }
    public static @Nullable E e() { return null; }
    public static E plain() { return E.A; }
    public static @NonNull E sureE() { return E.A; }
}
// FILE: E.java
public enum E { A, B }
// FILE: Main.kt
fun arguments(s: String?) {
    J.take(J.text())
    J.take(s)
    J.take(null)
    J.takeAny(J.text())
    J.make().of(J.text())
}
fun values() {
    val a: String = J.text()
    val b: String? = J.text()
    var c: Int = J.number()
    c = J.number()
    println(a + b + c)
}
fun kept() {
    val a = J.text()
    if (a != null) println(a.length)
    println(J.text()?.length)
    val b = J.sure()
    println(b!!)
    println(b ?: "")
}
fun result(): String = J.text()
fun whens() {
    println(when (J.e()) { E.A -> 1; E.B -> 2 })
    println(when (J.plain()) { E.A -> 1; E.B -> 2 })
    println(when (J.sureE()) { E.A -> 1; E.B -> 2 })
    println(when (J.e()) { E.A -> 1; E.B -> 2; null -> 3 })
    println(when (val e = J.e()) { E.A -> 1; E.B -> e.ordinal })
}
