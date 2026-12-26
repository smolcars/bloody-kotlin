// REJECT: cannot access 'n': it is package-private in 'Adapter'
// Nothing else has the name of the field that only its package sees.
// FILE: a/Adapter.java
package a;
public class Adapter { int n = 1; }
// FILE: b/Main.kt
package b
class S : a.Adapter() { fun f() = n }
fun main() { println(S().f()) }
