// REJECT: does not implement
// A superclass's private extension doesn't implement a Java method.
import l.J

open class P { private fun String.f(): Int = 7 }
class C : P(), J
// FILE: l/J.java
package l;
public interface J { int f(String s); }
