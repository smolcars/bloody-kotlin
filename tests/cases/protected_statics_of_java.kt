// A class nested in a subclass can't call a protected static method of
// another package on the JVM: the subclass has an accessor for it.
package p

class Sub : q.Base() {
    object Obj { fun f() = add(1) + add("a", "b") }
    class Nested { fun f() = add(2); fun g() = q.Base.add(3); fun gen() = same(4L) }
    inner class Inner { fun f() = add(5) + inst() }
    fun lambda() = { add(6) }
    fun anonymous() = object : Any() { override fun toString() = "${add(7)}" }
    fun sequence() = sequence { yield(add(8)); yield(add(9)) }
    fun qualified() = q.Base::add0
    fun print() { Runnable { log("logged") }.run() }
    companion object { fun f() = add(10); val field = same(FIELD) }
}

fun main() {
    println(Sub.Obj.f())
    println(listOf(Sub.Nested().f(), Sub.Nested().g(), Sub.Nested().gen(), Sub().Inner().f(), Sub().lambda()(), Sub().anonymous()))
    println(Sub().sequence().toList())
    println(Sub().qualified()(11))
    Sub().print()
    println(Sub.f() + Sub.field)
}
// FILE: q/Base.java
package q;

public class Base extends Hidden {
    protected static int FIELD = 40;
    protected static int add(int a) { return a + 100; }
    protected static int add0(int a) { return a + 100; }
    protected static int add(String... s) { return s.length; }
    protected int inst() { return 1000; }
}
// FILE: q/Hidden.java
package q;

class Hidden {
    protected static <T> T same(T t) { return t; }
    protected static void log(String s) { System.out.println(s); }
}
