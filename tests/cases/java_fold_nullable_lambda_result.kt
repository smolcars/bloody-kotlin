// A Java generic method taking a lambda whose body returns a nullable value adapts to an outer call's non-null parameter, choosing the specific overload and throwing on null.
// FILE: B.java
import java.util.*;
import java.util.function.*;

public class B<T> {
    private final T value;
    public B(T v) { this.value = v; }
    public <R> R fold(Function<T, R> f) { return f.apply(value); }
    public <R> R fold2(R def, Function<T, R> f) { return f.apply(value); }
    public <R> List<R> foldList(Function<T, R> f) { return Collections.singletonList(f.apply(value)); }
    public static <R> R id(R x) { return x; }
    public static <R> List<R> listOf(R x) { return Collections.singletonList(x); }
}

// CASE: overloads and parameter positions accept flexible platform result
// FILE: Main.kt
fun takeInt(x: Int) = x
fun takeStr(x: String) = x
fun takeListInt(x: List<Int>) = x.size
fun over(x: Int) = "Int:$x"
fun over(x: String) = "Str:$x"
fun over(x: Any?) = "Any?:$x"

fun main() {
    val bNull = B<String?>(null)
    val bStr = B<String?>("abc")
    val n: Int? = 5
    println(bStr.fold { it?.length })
    try {
        println(bNull.fold { it?.length })
        println("no-throw")
    } catch (e: NullPointerException) {
        println("NPE")
    }
    println(takeInt(bStr.fold { it?.length }))
    println(takeStr(bStr.fold { it }))
    println(over(bStr.fold { it?.length }))
    println(over(bStr.fold { it }))
    println(over(bStr.fold2(1) { it?.length }))
    println(over(bStr.fold2(n) { it?.length }))
    println(takeListInt(bStr.foldList { it?.length }))
    println(takeListInt(B.listOf(n)))
}

// CASE: expected types of declarations and non-lambda nullable arguments remain nullable
// NAMES:
// FILE: Main.kt
fun takeInt(x: Int) = x

fun bad(b: B<String?>, n: Int?) {
    val a: Int = b.fold { it?.length }
    val c: List<Int> = b.foldList { it?.length }
    takeInt(b.fold2(n) { it?.length })
    takeInt(run { b.fold { it?.length } })
}
