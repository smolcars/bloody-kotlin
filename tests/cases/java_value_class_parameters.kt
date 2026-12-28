import kotlin.coroutines.*
import l.*

// Java methods take the box of a value class, suspend functions with a continuation after it too.
class By(j: Named) : Named by j
class Sub : J() { override suspend fun two(a: Size, b: Size) = "sub " + super.two(b, a) }
suspend fun all() {
    val j = J(Size(9f), 1)
    println(j.size)
    j.size = Size(8f)
    println(j.size)
    println(j.plain(Size(1f), 2, Size(3f)))
    println(J.fixed(Size(1f), Size(2f)))
    println(j.one(Size(1f)))
    println(j.two(Size(1f), Size(2f)))
    println(j.mixed(5L, Size(1f), "s", Name("n")))
    println(Sub().two(Size(1f), Size(2f)))
    val o = Own(Size(9f), 1)
    println(o.size)
    o.size = Size(8f)
    println(o.size)
    println(o.plain(Size(1f), 2, Size(3f)))
    println(Own.fixed(Size(1f), Size(2f)))
    println(o.one(Size(1f)))
    println(o.two(Size(1f), Size(2f)))
    println(o.mixed(5L, Size(1f), "s", Name("n")))
    println(j.bounded(Size(1f), 2))
    println(j.maybe(Name("n"), null))
    println(j.results(Result.success(1)))
    println(j.Inner(Size(1f)).held)
    println(By(NamedImpl()).name(Size(1f), Name("n")))
    val f: suspend (Size, Size) -> Any? = j::two
    println(f(Size(6f), Size(7f)))
}
fun main() = ::all.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
// FILE: Own.java
import l.*;
import kotlin.coroutines.Continuation;
public class Own {
    private Size size;
    public Own(Size a, int n) { size = a; }
    public Size getSize() { return size; }
    public void setSize(Size a) { size = a; }
    public String plain(Size a, int n, Size b) { return a + " " + n + " " + b; }
    public static String fixed(Size a, Size b) { return a + " " + b; }
    public Object one(Size a, Continuation<? super String> c) { return "one " + a; }
    public Object two(Size a, Size b, Continuation<? super String> c) { return a + " " + b; }
    public Object mixed(long n, Size a, String s, Name b, Continuation<? super String> c) { return n + " " + a + " " + s + " " + b; }
}
// FILE: lib/l/Lib.kt
package l
@JvmInline value class Size(val value: Float)
@JvmInline value class Name(val value: String)
// FILE: lib/l/J.java
package l;
import kotlin.coroutines.Continuation;
public class J {
    private Size size;
    public J() {}
    public J(Size a, int n) { size = a; }
    public Size getSize() { return size; }
    public void setSize(Size a) { size = a; }
    public String plain(Size a, int n, Size b) { return a + " " + n + " " + b; }
    public static String fixed(Size a, Size b) { return a + " " + b; }
    public Object one(Size a, Continuation<? super String> c) { return "one " + a; }
    public Object two(Size a, Size b, Continuation<? super String> c) { return a + " " + b; }
    public Object mixed(long n, Size a, String s, Name b, Continuation<? super String> c) { return n + " " + a + " " + s + " " + b; }
    public <T extends Size> Object bounded(T a, int n, Continuation<? super String> c) { return a + " " + n; }
    public Object maybe(Name a, Name b, Continuation<? super String> c) { return a + " " + b; }
    public Object results(kotlin.Result<Integer> a, Continuation<? super String> c) { return "" + a; }
    public class Inner { public final Size held; public Inner(Size a) { held = a; } }
}
// FILE: lib/l/Named.java
package l;
public interface Named { Object name(Size a, Name b, kotlin.coroutines.Continuation<? super String> c); }
// FILE: lib/l/NamedImpl.java
package l;
public class NamedImpl implements Named { public Object name(Size a, Name b, kotlin.coroutines.Continuation<? super String> c) { return "name " + a + " " + b; } }
