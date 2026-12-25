// REJECT: it is protected in
class K : r.J() { fun ok() = inst }
fun main() { r.J.stat = 1; println(r.J.stat); println(K().inst) }
// FILE: r/J.java
package r; public class J { protected int inst = 1; protected static int stat = 2; }
