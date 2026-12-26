// The expected type makes a call's variable equal to a type of the program's, which
// a nullable value from Java doesn't make nullable: U is Pair<Named, Shape>.
// FILE: org/jetbrains/annotations/Nullable.java
package org.jetbrains.annotations;
public @interface Nullable { }
// FILE: Shape.java
public interface Shape { }
// FILE: Pair.java
public class Pair<A, B> {
    public final A first;
    public final B second;
    Pair(A a, B b) { first = a; second = b; }
    public static <A, B> Pair<A, B> create(A a, B b) { return new Pair<>(a, b); }
}
// FILE: Source.java
import org.jetbrains.annotations.Nullable;
public class Source {
    public @Nullable Square getSquare() { return new Square(); }
    public @Nullable Square getNone() { return null; }
    public static class Square implements Shape { public String toString() { return "square"; } }
}
// FILE: Later.java
public class Later<T> {
    public final T value;
    public Later(T v) { value = v; }
    public interface Fn<T, R> { R apply(T t); }
    public <U> Later<U> then(Fn<? super T, ? extends U> fn) { return new Later<U>(fn.apply(value)); }
}
// FILE: Main.kt
interface Named { val name: String }
class Impl<N : Any>(val n: N) : Named {
    override val name get() = "impl $n"
    val source = Source()
}

fun <N : Any> later(n: N): Later<Impl<N>> = Later(Impl(n))
fun <N : Any> some(n: N): Later<Pair<Named, Shape>> = later(n).then { Pair.create(it, it.source.square) }
fun <N : Any> none(n: N): Later<Pair<Named, Shape>> {
    return later(n).then { Pair.create(it, it.source.none) }
}

fun main() {
    println(some(1).value.first.name + " " + some(1).value.second)
    val x: Later<Pair<Named, Shape>> = later("s").then { Pair.create(it, it.source.square) }
    println(x.value.first.name + " " + x.value.second)
    println(none(2).value.second)
}
