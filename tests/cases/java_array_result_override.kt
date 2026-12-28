// Java's T[] is an Array<(out) T>, also as the result of a method that Kotlin overrides.
import j.*
abstract class K1 : S() { override fun a(): Array<out String?> = arrayOf("a", null) }
abstract class K2 : S() { override fun a(): Array<out String> = arrayOf("a") }
abstract class K3 : S() { override fun a(): Array<String?> = arrayOf("a") }
abstract class K4 : S() { override fun a(): Array<out String?>? = null }
abstract class K8 : S() { override fun getB(): Array<out String?> = arrayOf("a") }
abstract class K9 : S() { override fun c(v: Array<out String?>) {} }
abstract class L1 : S() { override fun c(v: Array<out String?>?) {} }
abstract class L2 : S() { override fun d(): Array<out List<String?>?> = arrayOf() }
abstract class L3 : S() { override fun f(): Array<out Array<out String?>?> = arrayOf() }
abstract class L4 : S() { override fun f(): Array<Array<String>> = arrayOf() }
abstract class L5 : S() { override fun g(): Array<out Int?> = arrayOf() }
abstract class L6 : S() { override fun g(): Array<Int> = arrayOf() }
abstract class L7 : S() { override fun h(vararg v: String?) {} }
class M1 : G<String> { override fun a(): Array<out String?> = arrayOf("a", null); override fun b(v: Array<out String?>) {} }
class M2 : G<String> { override fun a(): Array<String> = arrayOf("a"); override fun b(v: Array<String>) {} }
class M3 : G<String?> { override fun a(): Array<out String?>? = arrayOf("a", null); override fun b(v: Array<String?>?) {} }
fun use(g: G<String>) { for (x in g.a()) println(x); g.b(arrayOf("a")) }
fun main() { use(M1()); use(M2()); println(M3().a()?.size) }
// FILE: lib/j/S.java
package j;
import java.util.*;
public abstract class S { public abstract String[] a(); public abstract String[] getB(); public abstract void c(String[] v); public abstract List<String>[] d(); public abstract int[] e(); public abstract String[][] f(); public abstract Integer[] g(); public abstract void h(String... v); }
// FILE: lib/j/G.java
package j;
public interface G<T> { T[] a(); void b(T[] v); }
// FILE: lib/Lib.kt
package lib
class Lib
