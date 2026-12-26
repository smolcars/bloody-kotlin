// REJECT: typ
import l.*
class C1 : Ada() { override fun getItemCount() = itemCount + 1 }
class C2 : Ada() { override fun getItemCount() = f(); fun f() = itemCount }
fun main() { }
// FILE: l/Ada.java
package l;
public abstract class Ada { public abstract int getItemCount(); }
