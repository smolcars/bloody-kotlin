// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: org/jetbrains/annotations/Nullable.java
package org.jetbrains.annotations;
public @interface Nullable {}
// FILE: Above.java
import org.jetbrains.annotations.*;
public class Above<T> {
    public @NotNull Object sure() { return ""; }
    public @Nullable Object maybe(int x) { return null; }
    public @NotNull Above<T> self() { return this; }
    public @NotNull Number number(T x) { return 1; }
    public @NotNull Object other(int x) { return ""; }
    public @Nullable T own() { return null; }
}
// FILE: Below.java
public class Below extends Above<String> {
    public String sure() { return "sure"; }
    public String maybe(int x) { return x == 0 ? null : "maybe"; }
    public Below self() { return this; }
    public Integer number(String x) { return x.length(); }
    public String other(long x) { return null; }
    public String own() { return "own"; }
}
// FILE: OfKotlin.java
public class OfKotlin implements Made<String> {
    public String make() { return "made"; }
    public String perhaps() { return null; }
    public Integer count(String x) { return x.length(); }
    public OfKotlin next() { return this; }
}
// FILE: Made.kt
interface Made<T> { fun make(): Any; fun perhaps(): Any?; fun count(x: T): Number; fun next(): Made<T> }
// CASE: values that can't be null
// FILE: Main.kt
fun main() {
    val b = Below()
    val sure: String = b.sure()
    println("$sure ${b.sure().length} ${b.self().self().number("abc") + 1} ${b.maybe(0)} ${b.maybe(1)?.length} ${b.other(1L)}")
    val m = OfKotlin()
    val number: Int = m.count("ab")
    println("${m.make().length} ${m.perhaps()} ${number + m.next().next().count("abc")}")
}
// CASE: values that may be null
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// FILE: Main.kt
fun above(b: Below) {
    b.maybe(1).length
    b.maybe(1)?.length
    b.sure()?.length
    b.self()?.sure()
    b.number("")?.toInt()
    b.other(1L).length
    b.other(1L)?.length
    b.own().length
    val x: String = b.maybe(1)
    if (b.sure() == null) println()
}
fun kotlin(m: OfKotlin) {
    m.make()?.length
    m.count("")?.toInt()
    m.next()?.make()
}
fun main() {}
