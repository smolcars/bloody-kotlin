// FILE: J.java
public class J {
    public String m(Object o) { return "J.Object"; }
    public String m(Runnable r) { return "J.Runnable"; }
}
// FILE: IJ.java
public interface IJ {
    String m(Object o);
    String m(Runnable r);
}
// FILE: main.kt
// A Kotlin function that overrides a Java method takes a lambda, a reference or
// a function value for a Java interface as the Java method does. Another Kotlin
// function does only if no other candidate takes it.
interface Same {
    fun m(r: Runnable): String
}

open class K1 : J() {
    override fun m(r: Runnable): String = "K1.Runnable"
}

class K2 : K1()
class K3 : K1() {
    override fun m(o: Any): String = "K3.Any"
    override fun m(r: Runnable): String = "K3.Runnable"
}

class K4 : J(), Same {
    override fun m(r: Runnable): String = "K4.Runnable"
}

interface Between : IJ
class K5 : Between {
    override fun m(o: Any): String = "K5.Any"
    override fun m(r: Runnable): String = "K5.Runnable"
}

class K6(i: IJ) : IJ by i

interface Own {
    fun m(o: Any): String
    fun m(r: Runnable): String
}

class K7 : Own {
    override fun m(o: Any): String = "K7.Any"
    override fun m(r: Runnable): String = "K7.Runnable"
}

class Box<T> {
    fun f(x: T) = "T"
    fun f(x: Any, y: Int = 0) = "Any"
}

fun unit() {}

fun main() {
    val v: () -> Unit = {}
    println(K1().m(v) + " " + K1().m({}) + " " + K1().m(::unit) + " " + K1().m(""))
    println(K2().m(v) + " " + K2().m({}) + " " + K2().m(::unit))
    println(K3().m(v) + " " + K3().m({}) + " " + K3().m(::unit))
    println(K4().m(v) + " " + K4().m({}) + " " + K4().m(::unit))
    println(K5().m(v) + " " + K5().m({}) + " " + K5().m(::unit))
    println(K6(K5()).m(v) + " " + K6(K5()).m({}))
    val local = object : J() {
        override fun m(r: Runnable): String = "local.Runnable"
    }
    println(local.m(v) + " " + local.m({}) + " " + with(K1()) { m(v) + m({}) })
    println(K7().m(v) + " " + K7().m({}) + " " + K7().m(::unit) + " " + K7().m(Runnable {}))
    // As a Runnable by its class's type argument.
    println(Box<Runnable>().f(v) + " " + Box<Runnable>().f({}) + " " + Box<Runnable>().f(::unit))
}
