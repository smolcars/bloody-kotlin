// CASE: in a folder
// NAMES: -Xjava-source-roots=$SRC/root
// ONLY OURS: Main.kt:2:8: MISSING_DEPENDENCY_CLASS
// ONLY JETBRAINS: Main.kt:2:7: MISSING_DEPENDENCY_CLASS
// FILE: root/A.java
public class A {
    public B b() { return null; }
}
class B { public void bar() {} }
// FILE: root/C.java
class D { public void baz() {} }
// FILE: root/J.java
package p;
public class J { public static void f() {} }
// FILE: root/q/Q.java
package q;
public class Q { public static void g() {} }
// FILE: Main.kt
fun main(x: A) {
    x.b().bar()
    D().baz()
    p.J.f()
    q.Q.g()
}
// CASE: given as files
// NAMES:
// FILE: A.java
public class A {
    public B b() { return null; }
}
class B { public void bar() {} }
// FILE: C.java
class D { public void baz() {} }
// FILE: J.java
package p;
public class J { public static void f() {} }
// FILE: q/Q.java
package q;
public class Q { public static void g() {} }
// FILE: Main.kt
fun main(x: A) {
    x.b().bar()
    D().baz()
    p.J.f()
    q.Q.g()
}
