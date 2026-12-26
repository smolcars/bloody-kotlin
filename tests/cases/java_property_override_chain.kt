import l.*

// Java properties read in the bodies their own types are inferred from.
class C1(val n: List<Int>) : Ada() { fun a() = itemCount + 1; val b get() = name.length; override fun getItemCount() = n.size; override fun getName() = "x" + a(); fun s() { name = "q"; println(name) } }
class C2 : Ada() { val c = itemCount; override fun getItemCount() = other(); private fun other() = name.length; override fun getName() = "abc" }
fun use(c: C1) = c.name.length + c.itemCount
fun main() { val c = C1(listOf(1, 2)); println(c.a()); println(c.b); println(use(c)); c.s(); println(C2().c); println(C2().name) }
// FILE: l/Ada.java
package l;
public abstract class Ada { public abstract int getItemCount(); public Object getName() { return "ada"; } public void setName(Object x) { System.out.println("set " + x); } }
