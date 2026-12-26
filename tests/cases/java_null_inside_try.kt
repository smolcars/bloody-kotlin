import l.*

// A null from Java returned out of a try is noticed inside it.
fun t(n: String, f: () -> Any?) = println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName + " " + e.message?.substringBefore(',') })
fun viaTry(): String = try { when { J.n() == 1 -> J.nn(); J.n() == 2 -> J.plain(); else -> J.nna() } } catch (e: Exception) { "caught " + e.message }
fun viaTryJb(): String = try { J.jb() } catch (e: Exception) { "caught " + e.message }
fun viaTryRec(): String = try { J.rec() } catch (e: Exception) { "caught " + e.message }
fun viaTryPl(): String = try { J.plain() } catch (e: Exception) { "caught " + e.message }
fun viaIf(b: Boolean): String = try { if (b) J.nna() else "x" } catch (e: Exception) { "caught " + e.message }
fun block(): String { return try { val x = 1; J.nna() } catch (e: Exception) { "caught " + e.message } }
fun <T> id(t: T): T = t
fun main() {
    t("a") { viaTry() }; t("b") { viaTryJb() }; t("c") { viaTryRec() }; t("d") { viaTryPl() }; t("e") { viaIf(true) }; t("f") { block() }
    t("g") { J.takeNna(J.eq("x")) }; t("h") { J.takeJb(J.eq("x")) }; t("i") { J.take(J.eq("x")) }; t("j") { J.takeNna(J.plain()) }; t("k") { J.takeJb(J.plain()) }
    t("l") { J.takeNna(J.nna()) }; t("m") { J.takeJb(J.jb()) }; t("n") { J.takeNna(J.eqN("x")) }; t("o") { val s: String = J.eq("x"); s }; t("p") { val s: String = J.nna(); s }
    t("q") { J.takeTwo(J.eq("x"), J.eq("y"), J.eq(1)) }; t("r") { J.takeRec(J.eq("x")) }; t("s") { J.takeRec(J.plain()) }; t("u") { id<String>(J.nna()) }; t("v") { J.takeTwo(J.plain(), J.nna(), 1) }
    t("w") { J.takeNna(id(J.plain())) }; t("x") { J.takeNna(if (J.n() == 1) J.plain() else J.eq("s")) }; t("y") { J().inst(J.eq("s")) }; t("z") { J().inst(J.plain()) }
}
// FILE: androidx/annotation/NonNull.java
package androidx.annotation;
import java.lang.annotation.*;
@Retention(RetentionPolicy.CLASS) public @interface NonNull {}
// FILE: androidx/annotation/RecentlyNonNull.java
package androidx.annotation;
import java.lang.annotation.*;
@Retention(RetentionPolicy.CLASS) public @interface RecentlyNonNull {}
// FILE: javax/annotation/Nonnull.java
package javax.annotation;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) public @interface Nonnull {}
// FILE: l/J.java
package l;
import androidx.annotation.*;
public class J {
  public static int n() { return 1; }
  @NonNull public static String nn() { return null; }
  @NonNull public static String nna() { return null; }
  @RecentlyNonNull public static String rec() { return null; }
  @javax.annotation.Nonnull public static String jb() { return null; }
  public static String plain() { return null; }
  public static <T> T eq(T t) { return null; }
  @NonNull public static <T> T eqN(@NonNull T t) { return null; }
  public static String takeNna(@NonNull String s) { return "got " + s; }
  public static String takeRec(@RecentlyNonNull String s) { return "got " + s; }
  public static String takeJb(@javax.annotation.Nonnull String s) { return "got " + s; }
  public static String take(String s) { return "got " + s; }
  public static String takeTwo(@NonNull String a, @NonNull Object b, int c) { return "got " + a + b + c; }
  public String inst(@NonNull String s) { return "got " + s; }
}
