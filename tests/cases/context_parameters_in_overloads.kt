// A context parameter counts among the parameters of the overloads that
// @JvmOverloads makes, and among the bits of their masks.
// FILE: lib/lib.kt
class Ctx(val n: Int)
class J {
    companion object {
        context(c: Ctx) @JvmStatic @JvmOverloads fun h(a: Int, b: Int = 1) = "$a ${c.n} $b"
    }
    context(c: Ctx, d: String) @JvmOverloads fun String.g(a: Int, b: Int = 2, e: String = "e$b") = this + a + c.n + b + d + e
}
context(c: Ctx) @JvmOverloads fun String.t(a: Int, b: Int = 2) = this + a + c.n + b
context(c: Ctx) @JvmOverloads fun u(b: Int = 2, d: Long = 3L) = "$b ${c.n} $d"
// FILE: lib/Use.java
public class Use {
    public static void run() {
        Ctx c = new Ctx(5);
        System.out.println(J.h(c, 1) + J.Companion.h(c, 2) + J.h(c, 1, 4));
        System.out.println(new J().g(c, "d", "s", 1) + new J().g(c, "d", "s", 1, 7) + new J().g(c, "d", "s", 1, 7, "f"));
        System.out.println(LibKt.t(c, "s", 1) + LibKt.t(c, "s", 1, 4) + LibKt.u(c) + LibKt.u(c, 6) + LibKt.u(c, 6, 7L));
    }
}
// FILE: Main.kt
fun main() {
    Use.run()
    for (c in listOf(Class.forName("LibKt"), J::class.java, J.Companion::class.java))
        c.declaredMethods.map { it.toString() }.sorted().forEach(::println)
    context(Ctx(1), "x") { println("s".t(1) + u() + J.h(1) + with(J()) { "s".g(1) }) }
}
