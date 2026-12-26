// The array of a Java vararg can be null, so an override may take a nullable one, unless an annotation on the array says otherwise.
// FILE: lib/androidx/annotation/NonNull.java
package androidx.annotation;
public @interface NonNull { }
// FILE: lib/androidx/annotation/Nullable.java
package androidx.annotation;
public @interface Nullable { }
// FILE: lib/Db.java
package lib;
import androidx.annotation.*;
import java.util.List;
public class Db {
  public String query(String sql, String[] a) { return "strings"; }
  public String query(String sql, Object... a) { return "objects"; }
  public String ints(int... a) { return "ints"; }
  public String lists(List<String>... a) { return "lists"; }
  public String nullable(@Nullable String... a) { return "nullable"; }
  public String nonNull(@NonNull Object... a) { return "nonNull"; }
  public static String all(Db d) { return d.query("s", new String[] { "a" }) + d.query("o", 1, 2) + d.query("n", (Object[]) null) + d.ints(1) + d.ints(null) + d.lists() + d.nullable("x") + d.nonNull(1); }
}
// FILE: lib/Ji.java
package lib;
public interface Ji<T> { String one(T... a); String two(String s, T... a); }
// FILE: lib/Lib.kt
package lib
// FILE: Main.kt
import lib.*
class A : Db() {
    override fun query(sql: String, a: Array<out String>?) = "[S$sql${a?.size}]"
    override fun query(sql: String, a: Array<out Any>?) = "[O$sql${a?.size}]"
    override fun ints(a: IntArray?) = "[${a?.size}]"
    override fun lists(a: Array<out List<String>>?) = "[${a?.size}]"
    override fun nullable(a: Array<out String?>?) = "[${a?.size}]"
    override fun nonNull(a: Array<out Any?>) = "[${a.size}]"
}
class B : Db() {
    override fun query(sql: String, a: Array<Any>?) = "[O$sql${a?.size}]"
    override fun lists(vararg a: List<String>?) = "[${a.size}]"
    override fun nullable(vararg a: String) = "[${a.size}]"
    override fun nonNull(vararg a: Any) = "[${a.size}]"
}
class C : Db() {
    override fun query(sql: String, a: Array<out Any>) = "[O$sql${a.size}]"
    override fun ints(vararg a: Int) = "[${a.size}]"
}
class D : Ji<String> {
    override fun one(a: Array<out String>?) = "1${a?.size}"
    override fun two(s: String?, a: Array<out String?>?) = "2${a?.size}"
}
fun main() {
    println(Db.all(A())); println(Db.all(B()))
    val c: Db = C(); println(c.query("c", 1, 2, 3) + c.query("c", *arrayOf<Any>("p", 2)) + c.ints() + c.ints(1, 2))
    val d: Ji<String> = D(); println(d.one("a") + d.two("a", "b", "c") + D().one(null))
}
