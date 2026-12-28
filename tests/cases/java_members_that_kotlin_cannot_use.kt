// CASE: invisible abstract
// NAMES:
// FILE: base/Base.java
package base;
public abstract class Base extends Root {
    public void foo() { a(); }
    abstract void a();
    void b() {}
    protected abstract void prot();
}
// FILE: base/Root.java
package base;
public abstract class Root {
    abstract void r();
}
// FILE: impl.kt
package impl
import base.*
class Impl : Base()
object O : Base() { override fun prot() {} }
abstract class A : Base()
class B : A() { override fun prot() {} }
// CASE: named arguments of a Java method
// NAMES:
// ONLY OURS: k.kt:1:30: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY OURS: k.kt:2:37: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY OURS: k.kt:2:37: NAMED_PARAMETER_NOT_FOUND
// ONLY OURS: k.kt:3:28: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY OURS: k.kt:3:35: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY OURS: k.kt:3:35: NAMED_PARAMETER_NOT_FOUND
// ONLY OURS: k.kt:3:47: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY OURS: k.kt:4:70: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY OURS: k.kt:4:70: NAMED_PARAMETER_NOT_FOUND
// ONLY JETBRAINS: k.kt:1:19: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY JETBRAINS: k.kt:2:19: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY JETBRAINS: k.kt:2:19: NAMED_PARAMETER_NOT_FOUND
// ONLY JETBRAINS: k.kt:3:20: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY JETBRAINS: k.kt:3:31: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY JETBRAINS: k.kt:3:31: NAMED_PARAMETER_NOT_FOUND
// ONLY JETBRAINS: k.kt:3:39: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY JETBRAINS: k.kt:4:56: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY JETBRAINS: k.kt:4:56: NAMED_PARAMETER_NOT_FOUND
// FILE: J.java
public class J {
    public void foo(int javaName) {}
    public void more(int first, long second, String third) {}
}
// FILE: k.kt
fun a() = J().foo(javaName = 1)
fun b() = J().foo(nonexistentName = 4)
fun c() = J().more(first = 1, x = 2L, third = "3")
fun d() = java.util.ArrayList<String>().ensureCapacity(minCapacity = 1)
// CASE: same package
// NAMES:
// FILE: base/Base.java
package base;
public abstract class Base extends Root {
    public void foo() { a(); }
    abstract void a();
    void b() {}
    protected abstract void prot();
}
// FILE: base/Root.java
package base;
public abstract class Root {
    abstract void r();
}
// FILE: impl.kt
package base
class Impl : Base()
class Ok : Base() {
    override fun a() {}
    override fun r() {}
    override fun prot() {}
}
// CASE: override invisible
// NAMES:
// ONLY OURS: impl.kt:4:14: CANNOT_OVERRIDE_INVISIBLE_MEMBER
// ONLY OURS: impl.kt:5:14: CANNOT_OVERRIDE_INVISIBLE_MEMBER
// ONLY OURS: impl.kt:6:14: NOTHING_TO_OVERRIDE
// ONLY JETBRAINS: impl.kt:4:5: CANNOT_OVERRIDE_INVISIBLE_MEMBER
// ONLY JETBRAINS: impl.kt:5:5: CANNOT_OVERRIDE_INVISIBLE_MEMBER
// ONLY JETBRAINS: impl.kt:6:5: NOTHING_TO_OVERRIDE
// FILE: base/Base.java
package base;
public abstract class Base extends Root {
    public void foo() { a(); }
    abstract void a();
    void b() {}
    protected abstract void prot();
}
// FILE: base/Root.java
package base;
public abstract class Root {
    abstract void r();
}
// FILE: impl.kt
package impl
import base.*
abstract class C : Base() {
    override fun b() {}
    override fun a() {}
    override fun zz() {}
}
// CASE: delegation to a class
// NAMES:
// ONLY OURS: impl.kt:3:1: CANNOT_OVERRIDE_INVISIBLE_MEMBER
// ONLY OURS: impl.kt:3:1: CANNOT_OVERRIDE_INVISIBLE_MEMBER
// ONLY JETBRAINS: impl.kt:3:7: CANNOT_OVERRIDE_INVISIBLE_MEMBER
// ONLY JETBRAINS: impl.kt:3:7: CANNOT_OVERRIDE_INVISIBLE_MEMBER
// FILE: base/Base.java
package base;
public abstract class Base extends Root {
    public void foo() { a(); }
    abstract void a();
    void b() {}
    protected abstract void prot();
}
// FILE: base/Root.java
package base;
public abstract class Root {
    abstract void r();
}
// FILE: impl.kt
package impl
import base.*
class D(val x: Base) : Base by x
// CASE: hidden static field
// NAMES:
// ONLY JETBRAINS: a.kt:3:12: UNRESOLVED_REFERENCE
// FILE: J.java
public class J {
    @kotlin.Deprecated(message = "field", level = kotlin.DeprecationLevel.HIDDEN)
    public static int field = 0;
}
// FILE: a.kt
fun f() {
    J.field = 1
    J.field++
    J.nothing = 1
    val x = J.field
}
// CASE: public nested in package-private
// NAMES:
// ONLY OURS: a.kt:2:1: INVISIBLE_REFERENCE
// ONLY OURS: a.kt:4:15: EXPOSED_FUNCTION_RETURN_TYPE
// ONLY OURS: a.kt:7:1: EXPOSED_FUNCTION_RETURN_TYPE
// ONLY JETBRAINS: a.kt:2:10: INVISIBLE_REFERENCE
// ONLY JETBRAINS: a.kt:4:19: EXPOSED_FUNCTION_RETURN_TYPE
// ONLY JETBRAINS: a.kt:7:5: EXPOSED_FUNCTION_RETURN_TYPE
// FILE: p/Foo.java
package p;
class Foo {
    public static class Nested {}
}
// FILE: a.kt
package a
import p.Foo.Nested
class Bar {
    protected fun foo(): Nested? = null
    internal fun bar(): Nested? = null
}
fun top(): Nested? = null
private fun priv(): Nested? = null
// CASE: smart cast to an invisible type
// NAMES:
// ONLY OURS: bar.kt:7:11: warning: RETURN_VALUE_NOT_USED
// FILE: foo/PackagePrivateInterface.java
package foo;
interface PackagePrivateInterface {
    default void foo() {}
}
// FILE: foo/A.java
package foo;
public class A implements PackagePrivateInterface {}
// FILE: foo/B.java
package foo;
public class B implements PackagePrivateInterface {}
// FILE: bar.kt
package bar
import foo.A
import foo.B
fun f(x: Any) {
    if (x is A || x is B) {
        x.foo()
        x.hashCode()
    }
    when (x) {
        is A, is B -> x.foo()
    }
}
// FILE: same.kt
package foo
fun g(x: Any) {
    if (x is A || x is B) {
        x.foo()
    }
}
// CASE: vararg setter
// NAMES:
// FILE: J.java
public class J {
    public int[] getSomething() { return null; }
    public void setSomething(int... value) { }
    public int[] getOther() { return null; }
    public void setOther(int[] value) { }
}
// FILE: a.kt
fun f(j: J) {
    j.something = null
    j.something = intArrayOf()
    j.other = intArrayOf()
}
// CASE: interface method with a body
// NAMES:
// FILE: I.java
public interface I {
    public boolean foo(String s) { return true; }
    private void p() {}
    static void s() {}
    default void d() {}
}
// FILE: k.kt
class K : I
fun t() { val i = I { it.length > 0 } }
// CASE: nested class and static method
// NAMES:
// ONLY OURS: main.kt:6:13: warning: RETURN_VALUE_NOT_USED
// FILE: W.java
public class W {
    public static class E {
        public static String w = "";
    }
    public static String E() { return ""; }
    public static final String E = "";
    public static class F { public F(int x) {} }
    public static String F(String s) { return ""; }
}
// FILE: main.kt
fun main() {
    W.E().length
    W.E.length
    W.E.w
    W.F(1)
    W.F("").length
}
