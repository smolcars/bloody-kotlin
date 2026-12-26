// To a lambda, a raw Function1 is a (Any?) -> Any?: a parameter of a Java
// method, or of a Kotlin one inherited through a raw Java class.
// FILE: lib/k.kt
package k
abstract class Ext<P : CharSequence>(var parent: P) {
    open fun ext(f: P.(Int) -> P): P = parent.f(1)
    open suspend fun sus(f: suspend (P) -> Unit) { f(parent) }
    open fun none(f: () -> P): P = f()
    open fun opt(f: ((P) -> Unit)? = null) { if (f != null) f(parent) else println("none") }
    open fun over(f: (P) -> Unit) { println("one"); f(parent) }
    open fun over(f: (P, P) -> Unit) { println("two"); f(parent, parent) }
}
// FILE: lib/j/N.java
package j;
import kotlin.jvm.functions.*;
public class N extends k.Ext { public N() { super("n"); }
 public Object each(Function1 f) { return f.invoke("n"); } public Object two(Function2 f, Object z) { return f.invoke(1, z); }
 public Object zero(Function0 f) { return f.invoke(); }
 public static Object st(int i, Function1<String, Integer> f) { return "typed" + f.invoke("a"); }
 public static Object st(String s, Function1 f) { return "raw" + f.invoke(s); }
}
// FILE: Main.kt
import kotlin.coroutines.*
fun show(x: Any?): String = "s$x"
fun len(x: Any?) = x.toString().length
fun go(f: suspend () -> Any?) { f.startCoroutine(object : Continuation<Any?> { override val context = EmptyCoroutineContext; override fun resumeWith(result: Result<Any?>) { println(result.getOrThrow()) } }) }
fun main() {
    val n = j.N()
    println(n.each { println("e$it"); it })
    println(n.each { x -> x?.toString()?.length })
    println(n.each { x: Any? -> println(x) })
    println(n.two({ a, b -> "$a$b" }, 3))
    println(n.each(fun(x: Any?): Any? = x))
    println(n.each(fun(x): Any? = x))
    println(n.each(::show))
    println(n.zero { 5 })
    println(n.zero { })
    println(n.ext { "$this$it" })
    go { n.sus { println("sus$it") } }
    println(n.none { "z" })
    n.opt { println("opt$it") }
    n.opt()
    n.over { a -> println(a) }
    n.over { a, b -> println("$a$b") }
    println(j.N.st(1) { it.length })
    println(j.N.st("s") { it.toString().length })
    val f: (String) -> Int = { it.length }
    println(n.each(f))
    val g = { x: Any? -> "g$x" }
    println(n.each(g))
    println(n.each { if (it is String) it.length })
}
