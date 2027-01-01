// The wrappers of function values for Java and Kotlin functional interfaces (#1366).
// FILE: lib/Lib.kt
package lib

import java.util.function.Consumer

fun interface LibK<T> { fun accept(t: T) }
fun interface LibKSubJ : Runnable

fun takeLibJ(c: Consumer<String>): Any = c
fun takeLibK(c: LibK<String>): Any = c
inline fun libInlJ(noinline f: (String) -> Unit, after: () -> Unit): Any { after(); return takeLibJ(f) }
inline fun libInlK(noinline f: (String) -> Unit, after: () -> Unit): Any { after(); return takeLibK(f) }

// FILE: lib/LibJSub.java
package lib;

public interface LibJSub extends LibK<String> {}

// CASE: java and kotlin interface wrapper equality
// FILE: JSub.java
public interface JSub extends K<String> {}

// FILE: JSubSK.java
public interface JSubSK extends SK {}

// FILE: JSubSK1.java
public interface JSubSK1 extends SK1 {}

// FILE: JHost.java
import java.util.function.Consumer;

public class JHost {
    public static Object takeJ(Consumer<String> c) { return c; }
    public static Object takeK(K<String> c) { return c; }
}

// FILE: Main.kt
import java.util.Comparator
import java.util.function.Consumer
import kotlin.jvm.internal.FunctionAdapter
import lib.*

fun interface K<T> { fun k(t: T) }
fun interface KSubJ : Runnable
fun interface SK { suspend fun run() }
fun interface SK1 { suspend fun run(s: String) }

val all = mutableListOf<Any?>()
fun addJ(c: Consumer<String>) { all.add(c) }
fun removeJ(c: Consumer<String>) = all.remove(c)
fun addK(c: K<String>) { all.add(c) }
fun removeK(c: K<String>) = all.remove(c)

fun takeJ(c: Consumer<String>): Any = c
fun takeJFoo(c: Consumer<Foo>): Any = c
fun takeK(c: K<String>): Any = c
fun takeKFoo(c: K<Foo>): Any = c
fun takeKSubJ(r: KSubJ): Any = r
fun takeJSub(c: JSub): Any = c
fun takeSK(s: SK): Any = s
fun takeSK1(s: SK1): Any = s
fun takeJSubSK(s: JSubSK): Any = s
fun takeJSubSK1(s: JSubSK1): Any = s
fun takeLibJSub(c: LibJSub): Any = c
fun takeLibKSubJ(c: LibKSubJ): Any = c

inline fun inlWrapJ(noinline f: (String) -> Unit, after: () -> Unit): Any { after(); return takeJ(f) }
inline fun inlWrapK(noinline f: (String) -> Unit, after: () -> Unit): Any { after(); return takeK(f) }
private inline fun privInlWrapJ(noinline f: (String) -> Unit, after: () -> Unit): Any { after(); return takeJ(f) }
private inline fun privInlWrapK(noinline f: (String) -> Unit, after: () -> Unit): Any { after(); return takeK(f) }

class Foo {
    fun m(s: String) {}
    fun m0() {}
    fun def(s: String, n: Int = 1): Int = n
    fun varf(vararg xs: String) {}
}

fun topRef(s: String) {}
fun topDef(s: String, n: Int = 1): Int = n
fun topVar(vararg xs: String) {}
fun topRet(s: String): Int = s.length
suspend fun topSusp() {}
suspend fun topSusp1(s: String) {}

fun chk(name: String, a: Any, b: Any) {
    println("$name: eq=${a == b} hash=${a.hashCode() == b.hashCode()} adp=${a is FunctionAdapter}")
}

fun main() {
    val h: (String) -> Unit = {}
    val u: () -> Unit = {}
    val su: suspend () -> Unit = {}
    val foo = Foo()

    addJ(h); println("add/remove J(h): ${removeJ(h)}")
    addK(h); println("add/remove K(h): ${removeK(h)}")
    addJ(::topRef); println("add/remove J(::ref): ${removeJ(::topRef)}")
    addK(::topRef); println("add/remove K(::ref): ${removeK(::topRef)}")

    chk("J(val)", takeJ(h), takeJ(h))
    chk("K(val)", takeK(h), takeK(h))
    chk("J(::ref)", takeJ(::topRef), takeJ(::topRef))
    chk("K(::ref)", takeK(::topRef), takeK(::topRef))
    chk("J(foo::m)", takeJ(foo::m), takeJ(foo::m))
    chk("K(foo::m)", takeK(foo::m), takeK(foo::m))
    chk("J(Foo::m0)", takeJFoo(Foo::m0), takeJFoo(Foo::m0))
    chk("K(Foo::m0)", takeKFoo(Foo::m0), takeKFoo(Foo::m0))
    chk("J(foo::def)", takeJ(foo::def), takeJ(foo::def))
    chk("K(foo::def)", takeK(foo::def), takeK(foo::def))
    chk("J(::topDef)", takeJ(::topDef), takeJ(::topDef))
    chk("K(::topDef)", takeK(::topDef), takeK(::topDef))
    chk("J(::topVar)", takeJ(::topVar), takeJ(::topVar))
    chk("K(::topVar)", takeK(::topVar), takeK(::topVar))
    chk("J(foo::varf)", takeJ(foo::varf), takeJ(foo::varf))
    chk("K(foo::varf)", takeK(foo::varf), takeK(foo::varf))
    chk("J(::topRet)", takeJ(::topRet), takeJ(::topRet))
    chk("K(::topRet)", takeK(::topRet), takeK(::topRet))

    chk("SK(su)", takeSK(su), takeSK(su))
    chk("SK(u)", takeSK(u), takeSK(u))
    chk("SK1(::topSusp1)", takeSK1(::topSusp1), takeSK1(::topSusp1))
    chk("SK1(::topRef)", takeSK1(::topRef), takeSK1(::topRef))
    chk("JSubSK(su)", takeJSubSK(su), takeJSubSK(su))
    chk("JSubSK(u)", takeJSubSK(u), takeJSubSK(u))
    chk("JSubSK(::topSusp)", takeJSubSK(::topSusp), takeJSubSK(::topSusp))
    chk("JSubSK1(::topSusp1)", takeJSubSK1(::topSusp1), takeJSubSK1(::topSusp1))
    chk("JSubSK1(::topRef)", takeJSubSK1(::topRef), takeJSubSK1(::topRef))

    val r1 = Runnable(u)
    val r2 = Runnable(u)
    chk("Runnable(u)", r1, r2)
    val k1 = K(h)
    val k2 = K(h)
    chk("K(h)", k1, k2)
    chk("Runnable{}", Runnable {}, Runnable {})
    chk("K{}", K<String> {}, K<String> {})

    chk("KSubJ(u)", takeKSubJ(u), takeKSubJ(u))
    chk("JSub(h)", takeJSub(h), takeJSub(h))
    chk("JSub(::ref)", takeJSub(::topRef), takeJSub(::topRef))

    chk("inlWrapJ", inlWrapJ(h) {}, inlWrapJ(h) {})
    chk("inlWrapK", inlWrapK(h) {}, inlWrapK(h) {})
    chk("privInlWrapJ", privInlWrapJ(h) {}, privInlWrapJ(h) {})
    chk("privInlWrapK", privInlWrapK(h) {}, privInlWrapK(h) {})

    val hn: ((String) -> Unit)? = h
    val hnull: ((String) -> Unit)? = null
    chk("JHost.takeJ(hn)", JHost.takeJ(hn), JHost.takeJ(hn))
    chk("JHost.takeK(hn)", JHost.takeK(hn), JHost.takeK(hn))
    println("JHost null: ${JHost.takeJ(hnull)} ${JHost.takeK(hnull)}")

    chk("LibK(h)", takeLibK(h), takeLibK(h))
    chk("LibKSubJ(u)", takeLibKSubJ(u), takeLibKSubJ(u))
    chk("LibJSub(h)", takeLibJSub(h), takeLibJSub(h))
    chk("LibJSub(::ref)", takeLibJSub(::topRef), takeLibJSub(::topRef))
    chk("libInlJ(h)", libInlJ(h) {}, libInlJ(h) {})
    chk("libInlK(h)", libInlK(h) {}, libInlK(h) {})
    val cmp: (String, String) -> Int = { a, b -> a.compareTo(b) }
    chk("Comparator(cmp)", Comparator(cmp), Comparator(cmp))
}
