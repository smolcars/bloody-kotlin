// REJECT: cannot access 'state': it is package-private in 'Beh'
class K : p.Beh() { fun read() = state }
fun main() { println(K().read()) }
// FILE: p/Beh.java
package p; public class Beh { int state = 4; int getState() { return state; } }
