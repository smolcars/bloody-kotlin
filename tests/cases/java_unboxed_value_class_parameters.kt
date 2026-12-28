import kotlin.coroutines.*
import l.*
// Java methods with parameters that Kotlin sees as a value class's value, not its box: they take the box too.
suspend fun all() {
    val j = J()
    j.name = Name("set"); println(j.name)
    j.size = Size(1f); println(j.size)
    j.name = null; println(j.name)
    println(j.bounded(Name("b"), 2))
    println(j.later(3, Name("l")))
    println(j.maybe(null, Name("m")))
    println(j.maybe(Name("a"), Name("b")))
    println(j.sure(Size(1f), Name("s")))
    println(j.result(Result.success(1)))
    println(j.Inner(Name("i"), 1, Size(2f)).held)
    println(j.all(Size(1f), Name("x"), Name("y")))
    val f: suspend (Name, Name) -> Any? = j::maybe
    println(f(Name("p"), Name("q")))
    val g: suspend (Size, Name) -> Any? = j::sure
    println(g(Size(3f), Name("q")))
    val c: (Name, Int, Size) -> J.Inner = j::Inner
    println(c(Name("r"), 5, Size(4f)).held)
}
fun main() = ::all.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
// FILE: lib/l/Lib.kt
package l
@JvmInline value class Name(val value: String)
@JvmInline value class Size(val value: Float)
class Values { fun name(s: String): Any? = Name(s) }
// FILE: lib/l/J.java
package l;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;
public class J {
    private Name name = (Name) new Values().name("start"); private Size size;
    public Name getName() { return name; }
    public void setName(Name n) { name = n; }
    public @NotNull Size getSize() { return size; }
    public void setSize(@NotNull Size n) { size = n; }
    public <T extends Name> Object bounded(T a, int n) { return a + " " + n; }
    public <T extends Name> Object later(int n, T a, Continuation<? super String> c) { return a + " " + n; }
    public Object maybe(Name a, Name b, Continuation<? super String> c) { return a + " " + b; }
    public Object sure(@NotNull Size a, @NotNull Name b, Continuation<? super String> c) { return a + " " + b; }
    public Object result(@NotNull kotlin.Result<Integer> a, Continuation<? super String> c) { return "" + a; }
    public String all(@NotNull Size a, @NotNull Name... b) { return a + " " + b.length; }
    public class Inner { public final Object held; public Inner(Name a, int n, @NotNull Size b) { held = a + " " + n + " " + b; } }
}
// FILE: lib/org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
import java.lang.annotation.*;
@Retention(RetentionPolicy.CLASS) public @interface NotNull {}
