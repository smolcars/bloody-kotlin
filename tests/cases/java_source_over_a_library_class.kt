// MESSAGES:
// FILE: lib/Base.java
package p; public class Base<T> { public class Sub {} }
// FILE: lib/Outer.java
package p; public class Outer<A> { public class Inner extends Base<A> {} }
// FILE: Outer.java
package p; public class Outer<A> { public Outer<String>.Inner.Sub f() { return null; } public A same(A a) { return a; } }
// FILE: Main.kt
fun f(): String = p.Outer<String>().same("a")

fun g(s: String) = s!!
