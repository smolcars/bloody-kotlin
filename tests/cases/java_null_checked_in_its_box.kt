import l.J

// A null from Java used as a number, as a value class or in a member of a generic class.
@JvmInline value class Id(val n: Int)
@JvmInline value class Big(val n: Long)
@JvmInline value class Box(val s: String)
@JvmInline value class Opt(val s: String?)
open class Outer<T> { var v: Any? = "init"; fun set(t: T) { v = t } }
class OuterStr : Outer<String>() { inner class In { fun g() { set(J.plain()) } } }
class Host<T> { var v: Any? = "init"; fun String.f(x: T) { v = x } }

fun t(n: String, f: () -> Any?) = println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName })
fun idTry(): Id = try { J.eq(Id(1)) } catch (e: NullPointerException) { Id(2) }
fun bigTry(): Big = try { J.eq(Big(1L)) } catch (e: NullPointerException) { Big(2L) }
fun boxTry(): Box = try { J.eq(Box("a")) } catch (e: NullPointerException) { Box("caught") }
fun boxCatch(): Box = try { throw NullPointerException() } catch (e: NullPointerException) { J.eq(Box("x")) }
fun optTry(): Opt = try { J.eq(Opt("a")) } catch (e: NullPointerException) { Opt("caught") }
fun idIf(b: Boolean): Id = if (b) J.eq(Id(1)) else Id(2)
fun tryInt(): Int = try { J.boxed() } catch (e: Exception) { J.boxed() }
fun tryLong(): Long = try { J.nnLong() } catch (e: Exception) { -1L }
fun tryBranch(b: Boolean): Int = try { if (b) 1 else J.boxed() } catch (e: NullPointerException) { -1 }
fun unsigned(): UInt = try { J.eq(1u) } catch (e: Exception) { 2u }
fun unsignedBranch(b: Boolean): UInt = if (b) 1u else try { J.eq(1u) } catch (e: Exception) { 2u }
fun <T> bound(x: T) where T : Any, T : MutableList<String> { x.add(J.plain()) }
fun MutableList<String>.ext() { add(J.plain()) }

fun main() {
    t("idTry") { idTry().n }; t("bigTry") { bigTry().n }; t("boxTry") { boxTry().s }; t("boxCatch") { boxCatch().s }
    t("optTry") { optTry().s }; t("idIf") { idIf(true).n }; t("tryInt") { tryInt() }; t("tryLong") { tryLong() }
    t("tryBranch") { tryBranch(true) }; t("tryBranch null") { tryBranch(false) }
    t("inner") { val o = OuterStr(); o.In().g(); o.v }
    t("extension") { val h = Host<String>(); with(h) { "a".f(J.plain()) }; h.v }
    t("id member") { val o = Outer<Id>(); o.set(J.eq(Id(1))); o.v }; t("opt member") { mutableListOf<Opt>().add(J.eq(Opt("a"))) }
    t("nullable member") { val o = Outer<Id?>(); o.set(J.eq(Id(1))); o.v }
    t("bound") { bound(mutableListOf("a")) }; t("ext") { mutableListOf("a").ext() }
    t("nonnull box") { val o = Outer<Int>(); o.set(J.nnInt()); o.v }; t("box") { val o = Outer<Int>(); o.set(J.boxed()); o.v }
    t("any") { val x: Any = J.nnInt(); x }; t("nullable") { val x: Int? = J.nnInt(); x }
    t("getter") { with(J()) { val o = Outer<Int>(); o.set(nnGet); o.v } }; t("index") { val o = Outer<Int>(); o.set(J()[0]); o.v }
    t("unsigned") { unsigned() }; t("unsigned branch") { unsignedBranch(false) }
    t("any in try") { val x: Any = try { J.nnInt() } catch (e: NullPointerException) { "caught" }; x }
}
// FILE: javax/annotation/Nonnull.java
package javax.annotation;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) public @interface Nonnull {}
// FILE: l/J.java
package l;
import javax.annotation.Nonnull;
public class J {
  public static String plain() { return null; }
  public static Integer boxed() { return null; }
  @Nonnull public static Integer nnInt() { return null; }
  @Nonnull public static Long nnLong() { return null; }
  @Nonnull public Integer getNnGet() { return null; }
  @Nonnull public Integer get(int i) { return null; }
  public static <T> T eq(T t) { return null; }
}
