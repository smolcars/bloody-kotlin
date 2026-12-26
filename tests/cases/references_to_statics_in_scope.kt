// ::name names a static method of the classes the code is in, also where
// there is no instance of them.
package p

class Sub(val header: (Int) -> Int = ::add) : q.Base() {
    constructor(s: String) : this(::add)

    class Nested { val r = ::add; fun map() = listOf(1, 2).map(::add); fun text(f: (String) -> String) = f("a"); fun over() = text(::over) }
    object Obj { val r = ::add }
    inner class Inner { val r = { ::add } }
    companion object { val r = ::add; fun mine(a: Int) = "companion's $a" }
    class Mine { val r = ::mine; fun add(a: Int) = "own $a"; val s = ::add }
}

enum class E {
    A;

    class Nested { val v = ::valueOf; val all = ::values }
    companion object { val v = ::valueOf }
}

fun mine(a: Int) = "top-level $a"

fun main() {
    println(listOf(Sub().header(1), Sub("").header(2), Sub.Nested().r(3), Sub.Obj.r(4), Sub().Inner().r()(5), Sub.r(6)))
    println(Sub.Nested().map())
    println(Sub.Nested().over())
    println(Sub.Mine().r(7) + ", " + Sub.Mine().s(8))
    println(listOf(E.Nested().v("A"), E.Nested().all().size, E.v("A")))
}
// FILE: q/Base.java
package q;

public class Base {
    protected static int add(int a) { return a + 100; }
    protected static int over(int a) { return a; }
    protected static String over(String a) { return a + "!"; }
    protected static String mine(int a) { return "Java's " + a; }
}
