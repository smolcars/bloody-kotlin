// The parameters of a Java method inherit nullability, boxes and read-only collections from the methods it overrides, Java's or Kotlin's.
// FILE: lib/androidx/annotation/NonNull.java
package androidx.annotation;
public @interface NonNull { }
// FILE: lib/androidx/annotation/Nullable.java
package androidx.annotation;
public @interface Nullable { }
// FILE: lib/K.kt
package lib
abstract class K<T> {
    abstract fun list(a: List<String>): String
    abstract fun mutable(a: MutableList<String>?): String
    abstract fun gen(a: T): String
    open fun args(vararg a: Any) = "args"
    open fun any(a: Any?) = "any"
}
abstract class Ks : K<String>()
// FILE: lib/Base.java
package lib;
import androidx.annotation.*;
public class Base {
  public String box(@NonNull Integer a) { return "box" + a; }
  public String mixed(@NonNull Object a) { return "mixed"; }
  public String text(@Nullable String a) { return "text"; }
}
// FILE: lib/Sub.java
package lib;
import androidx.annotation.*;
public class Sub extends Base implements Comparable<String> {
  public String box(Integer a) { return "sub" + a; }
  public String mixed(@Nullable Object a) { return "mixed" + a; }
  public String text(String a) { return "text" + a; }
  public int compareTo(String o) { return 1; }
  public boolean equals(Object o) { return o instanceof Sub; }
}
// FILE: lib/J.java
package lib;
import androidx.annotation.*;
import java.util.*;
public class J extends Ks {
  public String list(List<String> a) { return "list" + a; }
  public String mutable(List<String> a) { return "mutable" + a; }
  public String gen(String a) { return "gen" + a; }
  public String args(Object... a) { return "args" + a.length; }
  public String any(@NonNull Object a) { return "any" + a; }
}
// FILE: lib/Jt.java
package lib;
import java.util.*;
public abstract class Jt<X> extends K<X> { public String gen(X a) { return "gen" + a; } }
// FILE: lib/Jm.java
package lib;
import java.util.*;
public class Jm extends AbstractMap<String, String> {
  public Set<Map.Entry<String, String>> entrySet() { return new HashSet<>(); }
  public String get(Object k) { return "get" + k; }
  public String put(String k, String v) { return k + v; }
}
// FILE: Main.kt
import lib.*
class A : Sub() {
    override fun box(a: Int) = "a" + (a + 1)
    override fun mixed(a: Any) = "a$a"
    override fun text(a: String?) = "a$a"
    override fun compareTo(o: String) = 2
    override fun equals(o: Any?) = o is A
}
class B : Sub() { override fun mixed(a: Any?) = "b$a"; override fun compareTo(o: String?) = 3 }
class C : J() {
    override fun list(a: List<String>) = "c$a"
    override fun mutable(a: MutableList<String>?) = "c${a?.add("m")}"
    override fun gen(a: String) = "c$a"
    override fun args(vararg a: Any) = "c${a.size}"
    override fun any(a: Any?) = "c$a"
}
class D : J() { override fun args(a: Array<out Any>) = "d${a.size}"; override fun any(a: Any) = "d$a" }
abstract class E : Jt<String>() { override fun gen(a: String?) = "e$a" }
class F : Jm() { override fun get(key: String) = "f$key"; override fun put(key: String, value: String): String? = "p" }
class G : Jm() { override fun get(key: String?) = "g$key" }
fun main() {
    println(Sub().box(5) + A().box(5) + (A() as Base).box(6)); println(A().mixed(1) + B().mixed(null) + Sub().mixed(null))
    println(A().text(null) + Sub().text(null)); println("${A().compareTo("")} ${B().compareTo(null)} ${A() == A()} ${Sub() == A()}")
    val j = J(); println(j.list(listOf("l")) + j.mutable(null) + j.mutable(mutableListOf("m")) + j.gen("g") + j.args(1, 2) + j.any("a"))
    for (k in listOf<Ks>(C(), D())) println(k.list(listOf("l")) + k.mutable(mutableListOf()) + k.gen("g") + k.args(1, 2) + k.any("a"))
    println(F().get("a") + F()["b"] + F().put("a", "b") + G().get(null) + G().put("a", "b") + (F() as Map<String, String>)["c"])
}
