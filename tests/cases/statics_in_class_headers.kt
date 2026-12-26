// Statics of a class's supertypes are in scope in its header, its enum
// entries' arguments and every class nested in it.
package p

import java.util.GregorianCalendar
import java.util.concurrent.Callable

class Default(val d: Int = MONDAY) : GregorianCalendar() {
    constructor(s: String) : this(s.length + TUESDAY)

    enum class Day(val n: Int) { MON(MONDAY), SUN(SUNDAY) { override fun next() = MONDAY }; open fun next() = n + 1 }
}

open class Text(val s: String)

class Level(a: Int = PROTECTED, val b: Int = twice(a)) : q.Base(a + PROTECTED), Callable<Int> by Callable({ PROTECTED + 100 }) {
    val seen = a

    constructor(s: String) : this(s.length, object : Text(s) { val n = twice(PROTECTED) }.n)

    enum class E(val z: Int) { A(PROTECTED), B(twice(PROTECTED)) }
    inner class Inner(val i: Int = twice(50))
    class Nested(val n: Int = PROTECTED) { fun set() { PROTECTED += 1 } }
}

enum class Own(val f: () -> Any) { ONE({ entries.size }), TWO({ valueOf("ONE") }) }

class Hidden(val x: Any = NAME) : q.Base(1) { companion object { const val NAME = "companion's" } }

fun main() {
    println(listOf(Default().d, Default("ab").d, Default.Day.MON.n, Default.Day.SUN.next()))
    println(listOf(Level().seen, Level().b, Level().arg, Level().call(), Level("abc").b, Level(1, 2).b))
    println(Level.E.entries.map { it.z })
    println(Level().Inner().i)
    Level.Nested().set()
    println(Level.Nested().n)
    println(Own.entries.map { it.f() })
    println(Hidden().x)
}
// FILE: q/Base.java
package q;

public class Base {
    protected static int PROTECTED = 4;
    public static final String NAME = "Java's";
    public final int arg;
    public Base(int arg) { this.arg = arg; }
    protected static int twice(int a) { return 2 * a; }
}
