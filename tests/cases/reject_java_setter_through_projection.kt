// The setter of a class that is projected takes nothing, also if a subclass declares it with a type parameter of its own.
// REJECT: Nothing
import l.H
fun set(h: H<out Number>) { h.x = 2.5 }
fun main() { set(H<Int>()) }
// FILE: lib/l/G.java
package l;
public class G<T> { public T getX() { return null; } public void setX(T v) {} }
// FILE: lib/l/H.java
package l;
public class H<T extends Number> extends G<T> { @Override public void setX(T v) {} }
// FILE: lib/Lib.kt
package lib
class Lib
